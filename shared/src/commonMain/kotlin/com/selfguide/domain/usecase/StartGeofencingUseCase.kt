package com.selfguide.domain.usecase

import com.selfguide.domain.model.InitializationResult
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.domain.repository.LocationProvider
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Initializes the geofences at the current position, once per process. */
class StartGeofencingUseCase(
    private val orchestrator: GeofenceOrchestrator,
    private val locationProvider: LocationProvider
) {
    private val mutex = Mutex()
    private var startedResult: InitializationResult? = null
    private var startedWithBackground = false

    fun hasLocationPermission(): Boolean = locationProvider.hasLocationPermission()

    suspend operator fun invoke(userId: String, language: String = "pt-BR"): InitializationResult = mutex.withLock {
        if (!locationProvider.hasLocationPermission()) return@withLock failure("Location permission not granted")

        // Geofences registered before the background permission was granted must be registered again.
        val background = locationProvider.hasBackgroundLocationPermission()
        startedResult?.let { if (startedWithBackground == background) return@withLock it }

        val position = locationProvider.currentPosition()
            ?: return@withLock failure("Current position unavailable")
        val result = orchestrator.initialize(position, userId, language)
        // A run without points is not remembered, so the next call tries again.
        if (result.success && result.registeredPoints > 0) {
            startedResult = result
            startedWithBackground = background
        }
        result
    }

    /** Removes the geofences; the next start registers them again. */
    suspend fun stop() = mutex.withLock {
        orchestrator.stop()
        startedResult = null
    }

    private fun failure(error: String) = InitializationResult(success = false, registeredPoints = 0, error = error)
}
