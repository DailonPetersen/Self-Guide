package com.selfguide.di

import com.selfguide.presentation.ui.auth.AuthViewModel
import com.selfguide.presentation.ui.city.CitySearchViewModel
import com.selfguide.presentation.ui.home.HomeViewModel
import com.selfguide.presentation.ui.monetization.PaywallViewModel
import com.selfguide.presentation.ui.onboarding.DegradedModeViewModel
import com.selfguide.presentation.ui.onboarding.DownloadPreferencesViewModel
import com.selfguide.presentation.ui.onboarding.LocationSelectionViewModel
import com.selfguide.presentation.ui.onboarding.OnboardingViewModel
import com.selfguide.presentation.ui.permissions.AutoAlertsViewModel
import com.selfguide.presentation.ui.points.PointAudioPlayerViewModel
import com.selfguide.presentation.ui.points.PointDetailViewModel
import com.selfguide.presentation.ui.points.PointListViewModel
import com.selfguide.presentation.ui.points.ReportIssueViewModel
import com.selfguide.presentation.ui.points.SuggestPlaceViewModel
import com.selfguide.presentation.ui.profile.ProfileViewModel
import com.selfguide.presentation.ui.settings.SettingsCacheViewModel
import org.koin.dsl.module

val presentationModule = module {
    factory { PointListViewModel(get(), get(), get()) }
    factory { AuthViewModel(get(), get(), get(), get(), get()) }
    factory { ProfileViewModel(get(), get()) }
    factory { SettingsCacheViewModel(get(), get()) }
    factory { DownloadPreferencesViewModel(get()) }
    factory { params -> PointAudioPlayerViewModel(params.get(), params.get(), get(), get(), get()) }
    factory { PaywallViewModel() }
    factory { ReportIssueViewModel() }
    factory { SuggestPlaceViewModel(get(), get()) }
    factory { params -> PointDetailViewModel(params.get(), get(), get()) }
    factory { OnboardingViewModel() }
    factory { LocationSelectionViewModel(get(), get()) }
    factory { HomeViewModel(get(), get()) }
    factory { AutoAlertsViewModel(get(), get()) }
    factory { DegradedModeViewModel() }
    factory { CitySearchViewModel(get(), get(), get()) }
}