package com.selfguide.presentation.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.selfguide.platform.openAppSettings
import com.selfguide.presentation.mvi.MviViewModel
import com.selfguide.presentation.strings.LocalStrings
import com.selfguide.presentation.ui.home.HomeDestination
import com.selfguide.presentation.ui.home.HomeEffect
import com.selfguide.presentation.ui.home.HomeIntent
import com.selfguide.presentation.ui.home.HomeViewModel
import com.selfguide.presentation.ui.city.CitySearchContent
import com.selfguide.presentation.ui.city.CitySearchViewModel
import com.selfguide.presentation.ui.onboarding.DegradedModeScreen
import com.selfguide.presentation.ui.onboarding.DegradedModeViewModel
import com.selfguide.presentation.ui.onboarding.DownloadPreferencesScreen
import com.selfguide.presentation.ui.onboarding.DownloadPreferencesViewModel
import com.selfguide.presentation.ui.onboarding.LocationSelectionScreen
import com.selfguide.presentation.ui.onboarding.LocationSelectionViewModel
import com.selfguide.presentation.ui.onboarding.OnboardingScreen
import com.selfguide.presentation.ui.onboarding.OnboardingViewModel
import com.selfguide.presentation.ui.permissions.AutoAlertsBanner
import com.selfguide.presentation.ui.permissions.AutoAlertsViewModel
import com.selfguide.presentation.ui.permissions.PermissionRequester
import org.koin.core.parameter.parametersOf
import org.koin.mp.KoinPlatform
import androidx.compose.runtime.key
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.selfguide.domain.usecase.GetCurrentUserUseCase
import com.selfguide.domain.usecase.GetReputationUseCase
import com.selfguide.domain.repository.GeofenceOrchestrator
import com.selfguide.presentation.ui.profile.ProfileScreen
import com.selfguide.presentation.ui.profile.ProfileViewModel
import com.selfguide.presentation.ui.points.PointAudioPlayerSection
import com.selfguide.presentation.ui.points.PointAudioPlayerViewModel
import com.selfguide.presentation.ui.points.PointDetailScreen
import com.selfguide.presentation.ui.points.PointDetailViewModel
import com.selfguide.presentation.ui.points.PointListViewModel
import com.selfguide.presentation.ui.points.PointListScreen
import com.selfguide.domain.repository.AuthRepository
import com.selfguide.domain.repository.ReputationRepository
import com.selfguide.domain.model.AuthUser
import com.selfguide.domain.model.UserReputation

object AppNavigation {
    var orchestrator: GeofenceOrchestrator? = null
    var reputationRepository: ReputationRepository? = null
    var permissionRequester: PermissionRequester? = null
    val currentScreen: MutableState<Screen> = mutableStateOf(Screen.Start)
    internal val resumeCount: MutableState<Int> = mutableStateOf(0)
    private var homeScreen: Screen? = null
    private var notificationEntries = 0
    private var pendingAutoPlayEntry = 0

    sealed class Screen {
        /** Nothing to draw while the home screen is being resolved. */
        data object Start : Screen()
        data object Onboarding : Screen()
        data object LocationSelection : Screen()
        data object DownloadPreferences : Screen()
        data object CitySearch : Screen()
        data object DegradedMode : Screen()
        data object List : Screen()
        data object Map : Screen()
        /** [notificationEntry] tells apart each opening from a notification; zero for the others. */
        data class Detail(val pointId: String, val notificationEntry: Int = 0) : Screen()
        data object Profile : Screen()
    }

    fun navigateTo(screen: Screen) {
        currentScreen.value = screen
    }

    /** Entry point of the detail: the screen loads the point from the local cache by its id. */
    fun navigateToDetail(pointId: String) {
        currentScreen.value = Screen.Detail(pointId)
    }

    /** Entry from a point notification: the audio starts playing as soon as it is available. */
    fun openDetailFromNotification(pointId: String) {
        pendingAutoPlayEntry = ++notificationEntries
        currentScreen.value = Screen.Detail(pointId, pendingAutoPlayEntry)
    }

    /** True only once per notification, so a recreated screen does not start playing again. */
    internal fun consumeAutoPlay(notificationEntry: Int): Boolean {
        if (notificationEntry == 0 || notificationEntry != pendingAutoPlayEntry) return false
        pendingAutoPlayEntry = 0
        return true
    }

    fun navigateBack() {
        currentScreen.value = homeScreen ?: Screen.Start
    }

    /** Called by the host when the app returns to the foreground, e.g. from the system settings. */
    fun onAppResumed() {
        resumeCount.value++
    }

    // Moves only who is waiting for the home screen or is on the previous one.
    internal fun showHome(screen: Screen) {
        val previous = homeScreen
        homeScreen = screen
        if (currentScreen.value == Screen.Start || currentScreen.value == previous) {
            currentScreen.value = screen
        }
    }
}

@Composable
fun AppNavigation.Content(
    authRepository: AuthRepository? = null,
    reputationRepository: ReputationRepository? = null
) {
    val reputationRepo = reputationRepository ?: AppNavigation.reputationRepository
    val currentScreen = AppNavigation.currentScreen.value
    HomeResolver(atStart = currentScreen == AppNavigation.Screen.Start)
    when (currentScreen) {
        is AppNavigation.Screen.Start -> Unit
        is AppNavigation.Screen.Onboarding -> {
            val onboardingViewModel = rememberViewModel { KoinPlatform.getKoin().get<OnboardingViewModel>() }
            OnboardingScreen(
                viewModel = onboardingViewModel,
                onFinished = { AppNavigation.navigateTo(AppNavigation.Screen.LocationSelection) }
            )
        }
        is AppNavigation.Screen.LocationSelection -> {
            val locationViewModel = rememberViewModel { KoinPlatform.getKoin().get<LocationSelectionViewModel>() }
            LocationSelectionScreen(
                viewModel = locationViewModel,
                permissionRequester = AppNavigation.permissionRequester ?: return,
                onUseCurrentLocation = { AppNavigation.navigateTo(AppNavigation.Screen.DownloadPreferences) },
                onSelectCity = { AppNavigation.navigateTo(AppNavigation.Screen.DownloadPreferences) }
            )
        }
        is AppNavigation.Screen.DownloadPreferences -> {
            val preferencesViewModel = rememberViewModel { KoinPlatform.getKoin().get<DownloadPreferencesViewModel>() }
            DownloadPreferencesScreen(
                viewModel = preferencesViewModel,
                onModeSelected = { _, _ -> AppNavigation.navigateTo(AppNavigation.Screen.Start) }
            )
        }
        is AppNavigation.Screen.CitySearch -> {
            val strings = LocalStrings.current
            val citySearchViewModel = rememberViewModel { KoinPlatform.getKoin().get<CitySearchViewModel>() }
            CitySearchContent(
                citySearchViewModel,
                strings.chooseCity,
                strings.chooseCityDesc,
                onOpenPoint = AppNavigation::navigateToDetail
            )
        }
        is AppNavigation.Screen.DegradedMode -> {
            val degradedViewModel = rememberViewModel { KoinPlatform.getKoin().get<DegradedModeViewModel>() }
            val citySearchViewModel = rememberViewModel { KoinPlatform.getKoin().get<CitySearchViewModel>() }
            val strings = LocalStrings.current
            DegradedModeScreen(
                viewModel = degradedViewModel,
                onOpenSettings = { openAppSettings() }
            ) { modifier ->
                CitySearchContent(
                    citySearchViewModel,
                    strings.manualSearchTitle,
                    strings.manualSearchDesc,
                    onOpenPoint = AppNavigation::navigateToDetail,
                    modifier = modifier
                )
            }
        }
        is AppNavigation.Screen.List -> {
            val permissionRequester = AppNavigation.permissionRequester ?: return
            val autoAlertsViewModel = rememberViewModel { KoinPlatform.getKoin().get<AutoAlertsViewModel>() }
            val pointListViewModel = rememberViewModel { KoinPlatform.getKoin().get<PointListViewModel>() }
            Column {
                AutoAlertsBanner(
                    viewModel = autoAlertsViewModel,
                    permissionRequester = permissionRequester,
                    resumeCount = AppNavigation.resumeCount.value,
                    onOpenSettings = { openAppSettings() }
                )
                PointListScreen(
                    viewModel = pointListViewModel,
                    onOpenPoint = AppNavigation::navigateToDetail,
                    modifier = Modifier.weight(1f),
                    showAds = true,
                    isUserAuthenticated = false,
                    userId = null,
                    accessToken = null
                )
            }
        }
        is AppNavigation.Screen.Map -> {
            val pointListViewModel = rememberViewModel { KoinPlatform.getKoin().get<PointListViewModel>() }
            PointListScreen(
                viewModel = pointListViewModel,
                onOpenPoint = AppNavigation::navigateToDetail,
                showAds = true,
                isUserAuthenticated = false,
                userId = null,
                accessToken = null
            )
        }
        is AppNavigation.Screen.Detail -> {
            // A new entry, e.g. from a notification while a detail is open, restarts the screen.
            key(currentScreen) {
                val pointDetailViewModel = rememberViewModel {
                    KoinPlatform.getKoin().get<PointDetailViewModel> { parametersOf(currentScreen.pointId) }
                }
                PointDetailScreen(
                    viewModel = pointDetailViewModel,
                    onBack = AppNavigation::navigateBack,
                    onConsumed = AppNavigation::navigateBack,
                    onReportIssue = {},
                    audioPlayer = { point ->
                        val audioViewModel = rememberViewModel {
                            val autoPlay = AppNavigation.consumeAutoPlay(currentScreen.notificationEntry)
                            KoinPlatform.getKoin().get<PointAudioPlayerViewModel> {
                                parametersOf(point, autoPlay)
                            }
                        }
                        PointAudioPlayerSection(audioViewModel)
                    }
                )
            }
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

@Composable
private fun HomeResolver(atStart: Boolean) {
    val homeViewModel = rememberViewModel { KoinPlatform.getKoin().get<HomeViewModel>() }
    LaunchedEffect(homeViewModel) {
        homeViewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.Show -> AppNavigation.showHome(effect.destination.toScreen())
            }
        }
    }
    // Runs on the first composition and on every return to the foreground.
    val resumeCount = AppNavigation.resumeCount.value
    LaunchedEffect(homeViewModel, resumeCount) { homeViewModel.onIntent(HomeIntent.Refresh) }
    // Runs when the onboarding ends.
    LaunchedEffect(homeViewModel, atStart) {
        if (atStart) homeViewModel.onIntent(HomeIntent.Refresh)
    }
}

private fun HomeDestination.toScreen(): AppNavigation.Screen = when (this) {
    HomeDestination.ONBOARDING -> AppNavigation.Screen.Onboarding
    HomeDestination.POINT_LIST -> AppNavigation.Screen.List
    HomeDestination.CITY_SEARCH -> AppNavigation.Screen.CitySearch
    HomeDestination.DEGRADED_MODE -> AppNavigation.Screen.DegradedMode
}

@Composable
private fun <T : MviViewModel<*, *, *>> rememberViewModel(create: () -> T): T {
    val viewModel = remember { create() }
    DisposableEffect(viewModel) {
        onDispose { viewModel.clear() }
    }
    return viewModel
}

