package com.selfguide.data.local

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.tasks.Task
import com.selfguide.shared.R
import com.selfguide.domain.model.Coordinates
import com.selfguide.domain.model.GeofenceState
import com.selfguide.domain.model.InitializationResult
import com.selfguide.domain.model.SubstitutionResult
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.domain.repository.TouristSpotRepository
import com.selfguide.platform.debugUserId
import com.selfguide.domain.repository.LocalNotifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.selfguide.domain.repository.AudioDownloader
import com.selfguide.domain.repository.AppSettingsStore
import com.selfguide.domain.model.DownloadMode
import com.selfguide.domain.model.AudioVersion

private const val POINTS_REQUEST_CODE = 0
private const val MACRO_REQUEST_CODE = 1
private const val MACRO_GEOFENCE_ID = "MACRO_GEOFENCE"
private const val MACRO_RADIUS_METERS = 1000f
private const val DWELL_TIME_MS = 30_000
// A receiver has little time to finish before the system gives up on it.
private const val EVENT_TIMEOUT_MS = 9_000L
private const val CONSUMED_STATUS = "consumido"
private const val DEFAULT_LANGUAGE = "pt-BR"
private const val TAG = "Geofence"

class GeofenceOrchestratorImpl(
    private val context: Context,
    private val repository: TouristSpotRepository,
    private val localDb: com.selfguide.database.LocalDatabase,
    private val connectivityService: ConnectivityService,
    private val audioDownloader: AudioDownloader,
    private val appSettings: AppSettingsStore,
    private val notificationService: LocalNotifier = LocalNotifierImpl(context)
) : GeofenceOrchestrator {

    private val geofencingClient: GeofencingClient = LocationServices.getGeofencingClient(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val stateStore = GeofenceStateStore(context)
    // The app and the receiver may change the geofences at the same time.
    private val mutex = Mutex()
    private val _currentState = MutableStateFlow(
        GeofenceState(
            activePoints = emptyList(),
            substitutePoints = emptyList(),
            pendingSync = emptyList(),
            lastPosition = Coordinates(0.0, 0.0)
        )
    )
    private var syncJob: kotlinx.coroutines.Job? = null

    // In memory: whoever remembers a registration does not outlive the process either.
    @Volatile
    override var isRegistrationValid: Boolean = false
        private set

    override suspend fun initialize(
        position: Coordinates,
        userId: String,
        language: String
    ): InitializationResult = mutex.withLock { initializeLocked(position, userId, language) }

    private suspend fun initializeLocked(
        position: Coordinates,
        userId: String,
        language: String
    ): InitializationResult {
        // Only a complete registration makes it valid again, even if this one is cancelled.
        isRegistrationValid = false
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
            // A failed fetch keeps the geofences already registered.
            val points = fetched.getOrThrow()
            if (cacheFromCity) appSettings.clearSelectedCity()
            val activePoints = points.filter { it.isActive }
            val substitutePoints = points.filter { !it.isActive }

            _currentState.value = GeofenceState(
                activePoints = activePoints,
                substitutePoints = substitutePoints,
                pendingSync = emptyList(),
                lastPosition = position
            )

            stateStore.enabled = true
            // Registering again restarts the dwell: points the user never left stay silent.
            stateStore.keepNotified(activePoints.filter { it.contains(position) }.map { it.id }.toSet())

            syncJob?.cancel()
            syncJob = scope.launch {
                connectivityService.isConnected.collect { connected ->
                    if (connected) {
                        syncPending(userId)
                    }
                }
            }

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
                            localDb.pontoLocalQueries.markQuickAudioCached(cachedAt = now, id = point.id)
                        } else {
                            localDb.pontoLocalQueries.markFullAudioCached(cachedAt = now, id = point.id)
                        }
                    }
                }
            }

            // Once the old geofences are gone, the new ones must be added.
            withContext(NonCancellable) {
                geofencingClient.removeGeofences(geofencePendingIntent(POINTS_REQUEST_CODE)).awaitSuccess()
                registerNativeGeofences(activePoints)
                registerMacroGeofence(position)
                isRegistrationValid = true
            }

            InitializationResult(success = true, registeredPoints = activePoints.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val error = describe(e)
            Log.w(TAG, "Geofence initialization failed: $error")
            InitializationResult(success = false, registeredPoints = 0, error = error)
        }
    }

    // Not cancellable: leaving the screen must not drop or split the consumption.
    override suspend fun markConsumed(pointId: String, userId: String): SubstitutionResult =
        withContext(NonCancellable) { mutex.withLock { consumeLocked(pointId, userId) } }

    private suspend fun consumeLocked(pointId: String, userId: String): SubstitutionResult {
        val promotedSubstitute = repository.markAsConsumed(userId, pointId).getOrThrow()
        removeNativeGeofence(pointId)
        // City points never get geofences.
        if (stateStore.enabled && appSettings.getSelectedCity() == null) {
            // The consumption is already stored: a failure here must not undo it for the caller.
            promotedSubstitute?.let {
                try {
                    registerNativeGeofences(listOf(it))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    isRegistrationValid = false
                    Log.w(TAG, "Substitute geofence registration failed: ${describe(e)}")
                }
            }
        }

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
    ): InitializationResult = mutex.withLock {
        // Never recalculates on top of a city search.
        if (!stateStore.enabled || appSettings.getSelectedCity() != null) {
            return@withLock InitializationResult(success = false, registeredPoints = 0, error = "Geofences are off")
        }
        // Read from the cache: a process started by the receiver has no points in memory.
        val oldIds = cachedActiveIds()
        val result = initializeLocked(newPosition, userId, language)

        val newIds = cachedActiveIds()
        if (oldIds != newIds) {
            audioDownloader.deleteRemovedAudios(oldIds, newIds)
        }

        result
    }

    private suspend fun cachedActiveIds(): List<String> =
        repository.getCachedPoints().getOrElse { emptyList() }.map { it.id }

    override suspend fun stop() = withContext(NonCancellable) { mutex.withLock { stopLocked() } }

    private suspend fun stopLocked() {
        isRegistrationValid = false
        syncJob?.cancel()
        syncJob = null
        // Events still in flight are ignored from here on, even if the removal fails.
        stateStore.enabled = false
        stateStore.keepNotified(emptySet())
        // The PendingIntents match the ones used to register, even by a previous process.
        listOf(POINTS_REQUEST_CODE, MACRO_REQUEST_CODE).forEach { requestCode ->
            try {
                geofencingClient.removeGeofences(geofencePendingIntent(requestCode)).awaitSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Geofence removal failed: ${describe(e)}")
            }
        }
        _currentState.value = _currentState.value.copy(activePoints = emptyList(), substitutePoints = emptyList())
    }

    /**
     * Entry point of the broadcast receiver. The process may have just started, so only persisted
     * data is used. [onDone] is always called.
     */
    fun handleSystemEvent(intent: Intent, onDone: () -> Unit) {
        scope.launch {
            try {
                withTimeout(EVENT_TIMEOUT_MS) { handleEvent(intent) }
            } catch (e: Exception) {
                Log.e(TAG, "Geofence event failed: ${describe(e)}")
            } finally {
                onDone()
            }
        }
    }

    private suspend fun handleEvent(intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) {
            // E.g. location turned off: the system dropped the geofences.
            isRegistrationValid = false
            Log.e(TAG, "Geofencing event error: ${GeofenceStatusCodes.getStatusCodeString(event.errorCode)}")
            return
        }
        val ids = event.triggeringGeofences?.map { it.requestId } ?: return
        if (!stateStore.enabled || appSettings.getSelectedCity() != null) {
            Log.d(TAG, "Ignoring geofence event: geofences are off")
            return
        }

        val pointIds = ids.filter { it != MACRO_GEOFENCE_ID }
        when (event.geofenceTransition) {
            Geofence.GEOFENCE_TRANSITION_DWELL -> pointIds.forEach { notifyPoint(it) }
            Geofence.GEOFENCE_TRANSITION_EXIT -> {
                pointIds.forEach {
                    Log.d(TAG, "Exited geofence of point $it")
                    stateStore.unmarkNotified(it)
                }
                if (MACRO_GEOFENCE_ID in ids) {
                    // Before anything that may fail or time out: the macro will not fire again.
                    isRegistrationValid = false
                    val location = event.triggeringLocation ?: return
                    // There is no login yet: only the debug build has a user.
                    val userId = debugUserId ?: return
                    Log.d(TAG, "Left the macro geofence: recalculating")
                    val result = recalculateOnMovement(
                        Coordinates(location.latitude, location.longitude),
                        userId,
                        DEFAULT_LANGUAGE
                    )
                    Log.d(TAG, "Recalculation: success=${result.success} points=${result.registeredPoints}")
                }
            }
        }
    }

    private suspend fun notifyPoint(pointId: String) {
        Log.d(TAG, "Dwell on point $pointId")
        val point = repository.findPointById(pointId, DEFAULT_LANGUAGE).getOrThrow()
        if (point == null || point.status == CONSUMED_STATUS) {
            // Stale geofence of a point that left the list.
            removeNativeGeofence(pointId)
            return
        }
        if (!canNotify()) {
            Log.w(TAG, "Notifications are disabled: point $pointId not announced")
            return
        }
        // Claimed in one step: events are handled concurrently.
        if (!stateStore.claimNotification(pointId)) return
        notificationService.showLocalNotification(
            pointId = point.id,
            title = point.localizedTitle ?: point.name,
            message = context.getString(R.string.point_notification_message)
        )
        Log.d(TAG, "Notification shown for point $pointId")
    }

    // A blocked channel drops the notification silently, like disabled notifications.
    private fun canNotify(): Boolean {
        val manager = NotificationManagerCompat.from(context)
        return manager.areNotificationsEnabled() &&
            manager.getNotificationChannelCompat(POINT_CHANNEL_ID)?.importance != NotificationManagerCompat.IMPORTANCE_NONE
    }

    override suspend fun syncPending(userId: String) {
        repository.syncConsumptionHistory(userId)
    }

    override val currentState: Flow<GeofenceState> = _currentState

    // Throws when the system refuses the geofences, e.g. without background location.
    @SuppressLint("MissingPermission")
    private suspend fun registerNativeGeofences(points: List<TouristSpot>) {
        // The system rejects a request without geofences.
        if (points.isEmpty()) return

        val geofenceList = points.map { point ->
            Geofence.Builder()
                .setRequestId(point.id)
                .setCircularRegion(
                    point.latitude,
                    point.longitude,
                    point.triggerRadiusMeters.toFloat()
                )
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                // The exit only tells that a later dwell is a new visit.
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_DWELL or Geofence.GEOFENCE_TRANSITION_EXIT)
                .setLoiteringDelay(DWELL_TIME_MS)
                .build()
        }

        val geofencingRequest = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_DWELL)
            .addGeofences(geofenceList)
            .build()

        geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent(POINTS_REQUEST_CODE)).awaitSuccess()
        Log.d(TAG, "Registered ${points.size} point geofences")
    }

    // The system fills the event into the intent, so it must be mutable (explicit intent only).
    private fun geofencePendingIntent(requestCode: Int): PendingIntent {
        val intent = Intent().setClassName("com.selfguide.android", "com.selfguide.android.GeofenceBroadcastReceiver")
        val mutability = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or mutability
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun registerMacroGeofence(position: Coordinates) {
        val macroGeofence = Geofence.Builder()
            .setRequestId(MACRO_GEOFENCE_ID)
            .setCircularRegion(
                position.latitude,
                position.longitude,
                MACRO_RADIUS_METERS
            )
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT)
            .build()

        val geofencingRequest = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_EXIT)
            .addGeofences(listOf(macroGeofence))
            .build()

        geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent(MACRO_REQUEST_CODE)).awaitSuccess()
        Log.d(TAG, "Registered the macro geofence")
    }

    // By id: the point geofences share one PendingIntent.
    private suspend fun removeNativeGeofence(pointId: String) {
        stateStore.unmarkNotified(pointId)
        try {
            geofencingClient.removeGeofences(listOf(pointId)).awaitSuccess()
            Log.d(TAG, "Removed geofence of point $pointId")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // A later dwell on it removes it again.
            Log.w(TAG, "Geofence removal failed: ${describe(e)}")
        }
    }

    private fun TouristSpot.contains(position: Coordinates): Boolean {
        val distance = FloatArray(1)
        Location.distanceBetween(position.latitude, position.longitude, latitude, longitude, distance)
        return distance[0] <= triggerRadiusMeters
    }

    // Only the type or status code: network error messages may carry keys.
    private fun describe(error: Exception): String =
        if (error is ApiException) GeofenceStatusCodes.getStatusCodeString(error.statusCode)
        else error.javaClass.simpleName

    private suspend fun Task<Void>.awaitSuccess(): Unit = suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                continuation.resume(Unit)
            } else {
                continuation.resumeWithException(task.exception ?: IllegalStateException("Task cancelled"))
            }
        }
    }
}
