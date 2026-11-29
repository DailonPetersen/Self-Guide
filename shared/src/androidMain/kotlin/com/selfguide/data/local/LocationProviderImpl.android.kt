package com.selfguide.data.local

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import com.selfguide.domain.model.Coordinates
import com.selfguide.domain.repository.LocationProvider
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

class LocationProviderImpl(private val context: Context) : LocationProvider {

    private val client = LocationServices.getFusedLocationProviderClient(context)

    override fun hasLocationPermission(): Boolean = isGranted(Manifest.permission.ACCESS_FINE_LOCATION)

    override fun hasBackgroundLocationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || isGranted(Manifest.permission.ACCESS_BACKGROUND_LOCATION)

    // The permission is checked right before the calls.
    @SuppressLint("MissingPermission")
    override suspend fun currentPosition(): Coordinates? {
        if (!hasLocationPermission()) return null
        val cancellation = CancellationTokenSource()
        val current = withTimeoutOrNull(CURRENT_LOCATION_TIMEOUT_MS) {
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellation.token).awaitOrNull()
        }
        if (current == null) cancellation.cancel()
        val location = current ?: client.lastLocation.awaitOrNull()
        return location?.let { Coordinates(it.latitude, it.longitude) }
    }

    private fun isGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private suspend fun <T> Task<T>.awaitOrNull(): T? = suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            continuation.resume(if (task.isSuccessful) task.result else null)
        }
    }

    private companion object {
        const val CURRENT_LOCATION_TIMEOUT_MS = 15_000L
    }
}
