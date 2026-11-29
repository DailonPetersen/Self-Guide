package com.selfguide.android

import android.Manifest
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.selfguide.presentation.ui.permissions.PermissionRequester

// Must be created before the activity is started, as required to register the launchers.
class ActivityPermissionRequester(activity: ComponentActivity) : PermissionRequester {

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

    override fun requestLocation(onResult: (Boolean) -> Unit) {
        pending = onResult
        multipleLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    // Android 11+ only accepts this on its own, and shows the "allow all the time" settings screen.
    override fun requestBackgroundLocation(onResult: (Boolean) -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return onResult(true)
        pending = onResult
        singleLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
    }

    override fun requestNotifications(onResult: (Boolean) -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return onResult(true)
        pending = onResult
        singleLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun deliver(granted: Boolean) {
        val callback = pending
        pending = null
        callback?.invoke(granted)
    }
}
