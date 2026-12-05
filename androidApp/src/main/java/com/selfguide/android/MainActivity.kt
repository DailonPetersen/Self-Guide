package com.selfguide.android

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.selfguide.presentation.navigation.AppNavigation
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.domain.repository.ReputationRepository
import com.selfguide.di.AuthEventNotifier
import com.selfguide.di.getKoinApplication
import com.selfguide.auth.GoogleSignInHelper
import com.selfguide.data.remote.BillingActivityHolder
import com.selfguide.shared.ComposeApp
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var googleSignInLauncher: ActivityResultLauncher<android.content.Intent>
    private lateinit var geofenceOrchestrator: GeofenceOrchestrator
    private lateinit var reputationRepository: ReputationRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val koin = getKoinApplication().koin
        geofenceOrchestrator = koin.get(GeofenceOrchestrator::class)
        reputationRepository = koin.get(ReputationRepository::class)
        val permissionRequester = ActivityPermissionRequester(this)

        CoroutineScope(Dispatchers.IO).launch {
            MobileAds.initialize(this@MainActivity)
        }

        googleSignInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult(),
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                AuthEventNotifier.notifyGoogleSignInResult(result.data)
            }
        }

        setContent {
            // The system back leaves the detail instead of closing the app.
            BackHandler(enabled = AppNavigation.currentScreen.value is AppNavigation.Screen.Detail) {
                AppNavigation.navigateBack()
            }
            ComposeApp(
                onSignInClick = {
                    val signInIntent = GoogleSignInHelper.getSignInIntent(
                        this,
                        BuildConfig.GOOGLE_WEB_CLIENT_ID,
                    )
                    googleSignInLauncher.launch(signInIntent)
                },
                geofenceOrchestrator = geofenceOrchestrator,
                reputationRepository = reputationRepository,
                permissionRequester = permissionRequester
            )
        }

        // A recreated activity keeps the intent that was already handled.
        if (savedInstanceState == null) handleNotificationIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        BillingActivityHolder.activity = this
        AppNavigation.onAppResumed()
    }

    override fun onDestroy() {
        if (BillingActivityHolder.activity === this) BillingActivityHolder.activity = null
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent) {
        // Reopening from the recent apps replays the old intent.
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
        val pontoId = intent.getStringExtra("ponto_id")
        val action = intent.getStringExtra("action")
        if (action == "open_details" && pontoId != null) {
            AppNavigation.openDetailFromNotification(pontoId)
        }
    }
}
