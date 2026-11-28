package com.selfguide.android

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.selfguide.presentation.navigation.AppNavigation
import com.selfguide.geofence.GeofenceOrchestratorImpl
import com.selfguide.domain.repository.ReputationRepository
import com.selfguide.di.AuthEventNotifier
import com.selfguide.di.getKoinApplication
import com.selfguide.auth.GoogleSignInHelper
import com.selfguide.di.initKoin
import com.selfguide.data.local.AndroidPreferences
import com.selfguide.shared.ComposeApp
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var googleSignInLauncher: ActivityResultLauncher<android.content.Intent>
    private lateinit var geofenceOrchestrator: GeofenceOrchestratorImpl
    private lateinit var reputationRepository: ReputationRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidPreferences.init(this)
        initKoin(this)

        val koin = getKoinApplication().koin
        geofenceOrchestrator = koin.get(GeofenceOrchestratorImpl::class)
        reputationRepository = koin.get(ReputationRepository::class)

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
            ComposeApp(
                onSignInClick = {
                    val signInIntent = GoogleSignInHelper.getSignInIntent(
                        this,
                        BuildConfig.GOOGLE_WEB_CLIENT_ID,
                    )
                    googleSignInLauncher.launch(signInIntent)
                },
                geofenceOrchestrator = geofenceOrchestrator,
                reputationRepository = reputationRepository
            )
        }

        handleNotificationIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val pontoId = intent?.getStringExtra("ponto_id")
        val action = intent?.getStringExtra("action")
        if (action == "open_details" && pontoId != null) {
            AppNavigation.navigateToDetail(pontoId)
        }
    }
}
