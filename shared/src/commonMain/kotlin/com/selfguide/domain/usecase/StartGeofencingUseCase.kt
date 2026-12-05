package com.selfguide.domain.usecase

import com.selfguide.domain.model.InitializationResult
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.domain.repository.LocationProvider
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Initializes the geofences at the current position, once per process. */
class StartGeofencingUseCase(
    private val orchestrator: GeofenceOrchestrator,
    private val locationProvider: LocationProvider
) {
    private val mutex = Mutex()
    private var startedResult: InitializationResult? = null
    private var startedWithBackground = false
    private val _lastResult = MutableStateFlow<InitializationResult?>(null)

    /** Result of the latest start; `null` while one is running or before the first one. */
    val lastResult: StateFlow<InitializationResult?> = _lastResult.asStateFlow()

    fun hasLocationPermission(): Boolean = locationProvider.hasLocationPermission()

    suspend operator fun invoke(userId: String, language: String = "pt-BR"): InitializationResult = mutex.withLock {
        if (!locationProvider.hasLocationPermission()) return@withLock finish(failure("Location permission not granted"))

        // Geofences registered before the background permission was granted must be registered again.
        val background = locationProvider.hasBackgroundLocationPermission()
        // Neither can a registration lost or outdated since then, e.g. a failed recalculation.
        startedResult?.let {
            if (startedWithBackground == background && orchestrator.isRegistrationValid) return@withLock finish(it)
        }

        startedResult = null
        _lastResult.value = null
        val position = locationProvider.currentPosition()
            ?: return@withLock finish(failure("Current position unavailable"))
        val result = orchestrator.initialize(position, userId, language)
        // A run without points is not remembered, so the next call tries again.
        if (result.success && result.registeredPoints > 0) {
            startedResult = result
            startedWithBackground = background
        }
        finish(result)
    }

    /** Removes the geofences; the next start registers them again. */
    suspend fun stop() = withContext(NonCancellable) {
        mutex.withLock {
            orchestrator.stop()
            startedResult = null
            _lastResult.value = null
        }
    }

    private fun finish(result: InitializationResult) = result.also { _lastResult.value = it }

    private fun failure(error: String) = InitializationResult(success = false, registeredPoints = 0, error = error)
}
