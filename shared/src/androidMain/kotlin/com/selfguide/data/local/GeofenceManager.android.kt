package com.selfguide.data.local

import android.content.Context
import android.app.PendingIntent
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.GeofencingRequest
import com.selfguide.domain.model.Coordinates
import com.selfguide.domain.model.GeofenceState
import com.selfguide.domain.model.InitializationResult
import com.selfguide.domain.model.SubstitutionResult
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.domain.repository.TouristSpotRepository
import com.selfguide.data.mapper.toDomain
import com.selfguide.geofence.GeofenceOrchestratorHolder
import com.selfguide.domain.repository.LocalNotifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.selfguide.domain.repository.AudioDownloader
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.model.DownloadMode
import com.selfguide.domain.model.AudioVersion

actual class GeofenceManager {
    actual fun startTracking(userId: String, points: List<TouristSpot>) {
        GeofenceOrchestratorHolder.orchestrator?.let { orchestrator ->
            // Track via orchestrator if needed
        }
    }

    actual fun stopTracking() {
        GeofenceOrchestratorHolder.orchestrator?.let { orchestrator ->
            // Stop tracking via orchestrator if needed
        }
    }

    actual fun dispose() {
        GeofenceOrchestratorHolder.orchestrator = null
    }
}

class GeofenceOrchestratorImpl(
    private val context: Context,
    private val repository: TouristSpotRepository,
    private val localDb: com.selfguide.database.LocalDatabase,
    private val connectivityService: ConnectivityService,
    private val audioDownloader: AudioDownloader,
    private val appSettings: AppSettingsStore,
    private val notificationService: LocalNotifier = LocalNotifierImpl(context)
) : GeofenceOrchestrator {

    init {
        GeofenceOrchestratorHolder.orchestrator = this
    }

    private val geofencingClient: GeofencingClient = LocationServices.getGeofencingClient(context)
    private val scope = CoroutineScope(Dispatchers.IO)
    private val _currentState = MutableStateFlow(
        GeofenceState(
            activePoints = emptyList(),
            substitutePoints = emptyList(),
            pendingSync = emptyList(),
            lastPosition = Coordinates(0.0, 0.0)
        )
    )
    private val dwellTimers = mutableMapOf<String, kotlinx.coroutines.Job>()
    private val pendingGeofenceRequests = mutableMapOf<String, PendingIntent>()
    private var syncJob: kotlinx.coroutines.Job? = null

    override suspend fun initialize(
        position: Coordinates,
        userId: String,
        language: String
    ): InitializationResult {
        return try {
            val points = repository.findNearbyPoints(userId, position.latitude, position.longitude, language)
                .getOrElse { emptyList() }
            val activePoints = points.filter { it.isActive }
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
                    val now = System.currentTimeMillis().toString()
                    activePoints.forEach { point ->
                        if (version == AudioVersion.FAST) {
                            localDb.pontoLocalQueries.markQuickAudioCached(point.id, now)
                        } else {
                            localDb.pontoLocalQueries.markFullAudioCached(point.id, now)
                        }
                    }
                }
            }

            result
        } catch (e: Exception) {
            InitializationResult(success = false, registeredPoints = 0, error = e.message)
        }
    }

    override suspend fun markConsumed(pointId: String, userId: String): SubstitutionResult {
        val consumedPoint = _currentState.value.activePoints.find { it.id == pointId }
        val releasedRank = consumedPoint?.rank?.toInt() ?: 0

        localDb.pontoLocalQueries.markConsumed(pointId)

        val nextSubstituteEntity = localDb.pontoLocalQueries.nextSubstitute().executeAsOneOrNull()
        val promotedSubstitute: TouristSpot? = if (nextSubstituteEntity != null) {
            localDb.pontoLocalQueries.moveSubstituteToActive(releasedRank.toLong(), nextSubstituteEntity.id)
            val updatedSubstitute = localDb.pontoLocalQueries.activePoints()
                .executeAsList()
                .first { it.id == nextSubstituteEntity.id }
            val point = updatedSubstitute.toDomain()
            registerNativeGeofences(listOf(point))
            point
        } else {
            null
        }

        removeNativeGeofence(pointId)

        val newActive = if (promotedSubstitute != null) {
            _currentState.value.activePoints.filter { it.id != pointId } + promotedSubstitute
        } else {
            _currentState.value.activePoints.filter { it.id != pointId }
        }

        val removedSubstituteId = nextSubstituteEntity?.id
        val newSubstitutes = if (removedSubstituteId != null) {
            _currentState.value.substitutePoints.filter { it.id != removedSubstituteId }
        } else {
            _currentState.value.substitutePoints
        }

        _currentState.value = _currentState.value.copy(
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
        val oldIds = _currentState.value.activePoints.map { it.id }
        val result = initialize(newPosition, userId, language)

        val newIds = _currentState.value.activePoints.map { it.id }
        if (oldIds != newIds) {
            audioDownloader.deleteRemovedAudios(oldIds, newIds)
        }

        return result
    }

    override fun onGeofenceEnter(pointId: String) {
        dwellTimers[pointId] = scope.launch {
            delay(30_000)
            showLocalNotification(pointId)
        }
    }

    override fun onGeofenceExit(pointId: String) {
        dwellTimers[pointId]?.cancel()
        dwellTimers.remove(pointId)
    }

    override suspend fun syncPending(userId: String) {
        repository.syncConsumptionHistory(userId)
    }

    override val currentState: Flow<GeofenceState> = _currentState

    private fun registerNativeGeofences(points: List<TouristSpot>) {
        val geofenceList = points.map { point ->
            Geofence.Builder()
                .setRequestId(point.id)
                .setCircularRegion(
                    point.latitude,
                    point.longitude,
                    point.triggerRadiusMeters.toFloat()
                )
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
                .build()
        }

        val geofencingRequest = GeofencingRequest.Builder()
            .setInitialTrigger(Geofence.GEOFENCE_TRANSITION_ENTER)
            .addGeofences(geofenceList)
            .build()

        val intent = Intent().setClassName("com.selfguide.android", "com.selfguide.android.GeofenceBroadcastReceiver")
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        geofencingClient.addGeofences(geofencingRequest, pendingIntent)
            .addOnSuccessListener {
                points.forEach { point ->
                    pendingGeofenceRequests[point.id] = pendingIntent
                }
            }
    }

    private fun registerMacroGeofence(position: Coordinates) {
        val macroGeofence = Geofence.Builder()
            .setRequestId("MACRO_GEOFENCE")
            .setCircularRegion(
                position.latitude,
                position.longitude,
                1000f
            )
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT)
            .build()

        val geofencingRequest = GeofencingRequest.Builder()
            .setInitialTrigger(Geofence.GEOFENCE_TRANSITION_EXIT)
            .addGeofences(listOf(macroGeofence))
            .build()

        val intent = Intent().setClassName("com.selfguide.android", "com.selfguide.android.GeofenceBroadcastReceiver")
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        geofencingClient.addGeofences(geofencingRequest, pendingIntent)
    }

    private fun removeNativeGeofence(pointId: String) {
        val pendingIntent = pendingGeofenceRequests[pointId]
        if (pendingIntent != null) {
            geofencingClient.removeGeofences(pendingIntent)
            pendingGeofenceRequests.remove(pointId)
        }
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
}