package com.selfguide.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.selfguide.domain.usecase.GetCurrentUserUseCase
import com.selfguide.domain.usecase.GetReputationUseCase
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.presentation.ui.profile.ProfileScreen
import com.selfguide.presentation.ui.profile.ProfileViewModel
import com.selfguide.presentation.ui.points.PointDetailScreen
import com.selfguide.presentation.ui.points.PointDetailViewModel
import com.selfguide.presentation.ui.points.PointListScreen
import com.selfguide.domain.repository.AuthRepository
import com.selfguide.domain.repository.ReputationRepository
import com.selfguide.domain.model.AuthUser
import com.selfguide.domain.model.TouristSpot
import com.selfguide.domain.model.UserReputation

object AppNavigation {
    var orchestrator: GeofenceOrchestrator? = null
    var reputationRepository: ReputationRepository? = null
    val currentScreen: MutableState<Screen> = mutableStateOf(Screen.List)

    sealed class Screen {
        data object List : Screen()
        data object Map : Screen()
        data class Detail(val pointId: String) : Screen()
        data object Profile : Screen()
    }

    fun navigateTo(screen: Screen) {
        currentScreen.value = screen
    }

    fun navigateToDetail(pointId: String) {
        currentScreen.value = Screen.Detail(pointId)
    }

    fun navigateBack() {
        currentScreen.value = Screen.List
    }
}

@Composable
fun AppNavigation.Content(
    authRepository: AuthRepository? = null,
    reputationRepository: ReputationRepository? = null
) {
    val geofenceOrchestrator = AppNavigation.orchestrator
    val reputationRepo = reputationRepository ?: AppNavigation.reputationRepository
    val currentScreen = AppNavigation.currentScreen.value
    when (currentScreen) {
        is AppNavigation.Screen.List -> {
            PointListScreen(
                geofenceOrchestrator = geofenceOrchestrator ?: return,
                showAds = true,
                isUserAuthenticated = false,
                userId = null,
                accessToken = null
            )
        }
        is AppNavigation.Screen.Map -> {
            PointListScreen(
                geofenceOrchestrator = geofenceOrchestrator ?: return,
                showAds = true,
                isUserAuthenticated = false,
                userId = null,
                accessToken = null
            )
        }
        is AppNavigation.Screen.Detail -> {
            val pointDetailViewModel = remember { PointDetailViewModel() }
            DisposableEffect(pointDetailViewModel) {
                onDispose { pointDetailViewModel.clear() }
            }
            PointDetailScreen(
                viewModel = pointDetailViewModel,
                point = TouristSpot(
                    id = currentScreen.pointId,
                    name = "Tourist Spot",
                    latitude = 0.0,
                    longitude = 0.0,
                    triggerRadiusMeters = 50,
                    primaryCategory = null,
                    placeId = null,
                    contentHash = null,
                    status = "not_seen",
                    language = "pt-BR",
                    localizedTitle = null,
                    quickScript = null,
                    fullScript = null,
                    quickAudioUrl = null,
                    fullAudioUrl = null,
                    imageUrl = null,
                    openingHours = null,
                    ticketCost = null,
                    categories = emptyList(),
                    sourceUrl = null,
                    distanceMeters = 0,
                    rank = 0,
                    isPremium = false,
                    isActive = true
                ),
                geofenceOrchestrator = geofenceOrchestrator ?: return,
                onMarkConsumed = { AppNavigation.navigateBack() },
                onReportIssue = {}
            )
        }
        is AppNavigation.Screen.Profile -> {
            val profileViewModel = remember {
                val profileAuthRepository = authRepository ?: object : AuthRepository {
                    override suspend fun signUp(email: String, password: String): Result<AuthUser> =
                        Result.success(AuthUser(id = "", email = ""))
                    override suspend fun signIn(email: String, password: String): Result<Unit> =
                        Result.success(Unit)
                    override suspend fun signInWithGoogle(idToken: String): Result<AuthUser> =
                        Result.success(AuthUser(id = "", email = ""))
                    override suspend fun signInWithApple(idToken: String): Result<AuthUser> =
                        Result.success(AuthUser(id = "", email = ""))
                    override suspend fun signOut(): Result<Unit> = Result.success(Unit)
                    override suspend fun getCurrentUser(): AuthUser? = null
                    override suspend fun restoreSession(): Boolean = false
                }
                val profileReputationRepository = reputationRepo ?: object : ReputationRepository {
                    override suspend fun getReputation(userId: String): Result<UserReputation?> =
                        Result.success(null)
                }
                ProfileViewModel(
                    GetCurrentUserUseCase(profileAuthRepository),
                    GetReputationUseCase(profileReputationRepository)
                )
            }
            DisposableEffect(profileViewModel) {
                onDispose { profileViewModel.clear() }
            }
            ProfileScreen(
                viewModel = profileViewModel,
                modifier = androidx.compose.ui.Modifier
            )
        }
    }
}