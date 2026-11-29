package com.selfguide.android

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.selfguide.presentation.ui.permissions.PermissionRequester
import com.selfguide.presentation.ui.permissions.PermissionResult

// Must be created before the activity is started, as required to register the launchers.
class ActivityPermissionRequester(private val activity: ComponentActivity) : PermissionRequester {

    // One prompt at a time. The manifest keeps the activity alive on rotation and theme changes;
    // any other recreation while a prompt is open still loses the callback.
    private var pending: ((Boolean) -> Unit)? = null

    private val multipleLauncher =
        activity.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            deliver(result[Manifest.permission.ACCESS_FINE_LOCATION] == true)
        }

    private val singleLauncher =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            deliver(granted)
        }

    override fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    override fun requestLocation(onResult: (PermissionResult) -> Unit) {
        awaitResult(Manifest.permission.ACCESS_FINE_LOCATION, onResult)
        multipleLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    // Android 11+ only accepts this on its own, and shows the "allow all the time" settings screen.
    override fun requestBackgroundLocation(onResult: (PermissionResult) -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return onResult(PermissionResult.GRANTED)
        awaitResult(Manifest.permission.ACCESS_BACKGROUND_LOCATION, onResult)
        singleLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
    }

    override fun requestNotifications(onResult: (PermissionResult) -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return onResult(PermissionResult.GRANTED)
        awaitResult(Manifest.permission.POST_NOTIFICATIONS, onResult)
        singleLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    // Android has no "denied for good" query: no rationale both before and after the request means
    // no prompt was shown. A first prompt closed without an answer looks the same.
    private fun awaitResult(permission: String, onResult: (PermissionResult) -> Unit) {
        val rationaleBefore = activity.shouldShowRequestPermissionRationale(permission)
        pending = { granted ->
            onResult(
                when {
                    granted -> PermissionResult.GRANTED
                    !rationaleBefore && !activity.shouldShowRequestPermissionRationale(permission) ->
                        PermissionResult.BLOCKED
                    else -> PermissionResult.DENIED
                }
            )
        }
    }

    private fun deliver(granted: Boolean) {
        val callback = pending
        pending = null
        callback?.invoke(granted)
    }
}
