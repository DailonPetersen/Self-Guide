package com.selfguide.data.local

import com.selfguide.domain.model.Coordinates
import com.selfguide.domain.model.GeofenceState
import com.selfguide.domain.model.InitializationResult
import com.selfguide.domain.model.SubstitutionResult
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.domain.repository.TouristSpotRepository
import com.selfguide.domain.repository.LocalNotifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.selfguide.domain.repository.AudioDownloader
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.model.DownloadMode
import com.selfguide.domain.model.AudioVersion
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegate
import platform.CoreLocation.CLCircularRegion
import platform.CoreLocation.CLLocationCoordinate2D
import platform.Foundation.NSDate
import platform.Foundation.NSTimer

class GeofenceOrchestratorImpl(
    private val repository: TouristSpotRepository,
    private val localDb: com.selfguide.database.LocalDatabase,
    private val connectivityService: ConnectivityService,
    private val audioDownloader: AudioDownloader,
    private val appSettings: AppSettingsStore,
    private val notificationService: LocalNotifier = LocalNotifierImpl()
) : GeofenceOrchestrator, CLLocationManagerDelegate {

    private val locationManager = CLLocationManager()
    private val scope = CoroutineScope(Dispatchers.IO)
    private val _currentState = MutableStateFlow(
        GeofenceState(
            activePoints = emptyList(),
            substitutePoints = emptyList(),
            pendingSync = emptyList(),
            lastPosition = Coordinates(0.0, 0.0)
        )
    )
    private val dwellTimers = mutableMapOf<String, NSTimer>()
    private var syncJob: kotlinx.coroutines.Job? = null

    init {
        locationManager.delegate = this
    }

    override suspend fun initialize(
        position: Coordinates,
        userId: String,
        language: String
    ): InitializationResult {
        return try {
            // A cache left by a city search must not become geofences.
            val cacheFromCity = appSettings.getSelectedCity() != null
            val fetched = repository.findNearbyPoints(
                userId,
                position.latitude,
                position.longitude,
                language,
                useCacheOnFailure = !cacheFromCity
            )
            if (cacheFromCity && fetched.isSuccess) appSettings.clearSelectedCity()
            val points = fetched.getOrElse { emptyList() }
            val activePoints = points.filter { it.isActive }.take(19)
            val substitutePoints = points.filter { !it.isActive }

            _currentState.value = GeofenceState(
                activePoints = activePoints,
                substitutePoints = substitutePoints,
                pendingSync = emptyList(),
                lastPosition = position
            )

            registerNativeGeofences(activePoints)
            registerMacroGeofence(position)

            connectivityService.startMonitoring()

            syncJob?.cancel()
            syncJob = scope.launch {
                connectivityService.isConnected.collect { connected ->
                    if (connected) {
                        syncPending(userId)
                    }
                }
            }

            val result = InitializationResult(success = true, registeredPoints = activePoints.size)

            if (appSettings.getDownloadMode() == DownloadMode.OFFLINE) {
                scope.launch {
                    val version = appSettings.getAudioVersion()
                    audioDownloader.startDownloadForPoints(
                        activePoints,
                        offlineMode = true,
                        defaultVersion = version
                    )
                    val now = (NSDate().timeIntervalSince1970 * 1000).toLong().toString()
                    activePoints.forEach { point ->
                        if (version == AudioVersion.FAST) {
                            localDb.pontoLocalQueries.markQuickAudioCached(cachedAt = now, id = point.id)
                        } else {
                            localDb.pontoLocalQueries.markFullAudioCached(cachedAt = now, id = point.id)
                        }
                    }
                }
            }

            result
        } catch (e: Exception) {
            InitializationResult(success = false, registeredPoints = 0, error = e.message?.toString())
        }
    }

    override suspend fun markConsumed(pointId: String, userId: String): SubstitutionResult {
        val promotedSubstitute = repository.markAsConsumed(userId, pointId).getOrThrow()
        // City points never get geofences.
        if (appSettings.getSelectedCity() == null) {
            promotedSubstitute?.let { registerNativeGeofences(listOf(it)) }
        }

        removeNativeGeofence(pointId)

        val state = _currentState.value
        val remaining = state.activePoints.filter { it.id != pointId }
        // The substitute only joins a list that held the consumed point: after a city search
        // or before any initialization there is no list in memory to complete.
        val newActive = if (promotedSubstitute != null && remaining.size < state.activePoints.size) {
            // The cache has no distance: keep the one already known for the substitute.
            val known = state.substitutePoints.find { it.id == promotedSubstitute.id }
            remaining + promotedSubstitute.copy(distanceMeters = known?.distanceMeters)
        } else {
            remaining
        }

        val newSubstitutes = state.substitutePoints.filter { it.id != pointId && it.id != promotedSubstitute?.id }

        _currentState.value = state.copy(
            activePoints = newActive,
            substitutePoints = newSubstitutes
        )

        return SubstitutionResult(
            removedPointId = pointId,
            insertedPointId = promotedSubstitute?.id,
            syncedRemotely = false
        )
    }

    override suspend fun recalculateOnMovement(
        newPosition: Coordinates,
        userId: String,
        language: String
    ): InitializationResult {
        // Never recalculates on top of a city search.
        if (appSettings.getSelectedCity() != null) {
            return InitializationResult(success = false, registeredPoints = 0, error = "Browsing a city")
        }
        val oldIds = _currentState.value.activePoints.map { it.id }
        val result = initialize(newPosition, userId, language)

        val newIds = _currentState.value.activePoints.map { it.id }
        if (oldIds != newIds) {
            audioDownloader.deleteRemovedAudios(oldIds, newIds)
        }

        return result
    }

    override suspend fun stop() {
        syncJob?.cancel()
        syncJob = null
        dwellTimers.values.forEach { it.invalidate() }
        dwellTimers.clear()
        locationManager.monitoredRegions
            .forEach { locationManager.stopMonitoringForRegion(it as platform.CoreLocation.CLRegion) }
        _currentState.value = _currentState.value.copy(activePoints = emptyList(), substitutePoints = emptyList())
    }

    private fun onGeofenceEnter(pointId: String) {
        dwellTimers[pointId] = NSTimer.scheduledTimerWithTimeInterval(30.0, repeats = false) {
            showLocalNotification(pointId)
        }
    }

    private fun onGeofenceExit(pointId: String) {
        dwellTimers[pointId]?.invalidate()
        dwellTimers.remove(pointId)
    }

    override suspend fun syncPending(userId: String) {
        repository.syncConsumptionHistory(userId)
    }

    override val currentState: Flow<GeofenceState> = _currentState

    override val isRegistrationValid: Boolean = true

    private fun registerNativeGeofences(points: List<TouristSpot>) {
        points.forEach { point ->
            val region = CLCircularRegion(
                center = CLLocationCoordinate2D(point.latitude, point.longitude),
                radius = point.triggerRadiusMeters.toDouble(),
                identifier = point.id
            )
            region.notifyOnEntry = true
            region.notifyOnExit = true
            locationManager.startMonitoringForRegion(region)
        }
    }

    private fun registerMacroGeofence(position: Coordinates) {
        val macroGeofence = CLCircularRegion(
            center = CLLocationCoordinate2D(position.latitude, position.longitude),
            radius = 1000.0,
            identifier = "MACRO_GEOFENCE"
        )
        macroGeofence.notifyOnExit = true
        locationManager.startMonitoringForRegion(macroGeofence)
    }

    private fun removeNativeGeofence(pointId: String) {
        locationManager.monitoredRegions
            .filter { it.identifier == pointId }
            .forEach { locationManager.stopMonitoringForRegion(it) }
    }

    private fun showLocalNotification(pointId: String) {
        val activePoints = _currentState.value.activePoints
        val point = activePoints.find { it.id == pointId }
        point?.let {
            notificationService.showLocalNotification(
                pointId = it.id,
                title = it.localizedTitle ?: it.name,
                message = "Tap to listen to this place's story"
            )
        }
    }

    override fun locationManager(manager: CLLocationManager, didEnterRegion region: platform.CoreLocation.CLRegion) {
        val pointId = region.identifier
        if (pointId != "MACRO_GEOFENCE") {
            onGeofenceEnter(pointId)
        }
    }

    override fun locationManager(manager: CLLocationManager, didExitRegion region: platform.CoreLocation.CLRegion) {
        val pointId = region.identifier
        if (pointId != "MACRO_GEOFENCE") {
            onGeofenceExit(pointId)
        }
    }
}