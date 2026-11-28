package com.selfguide.di

import com.selfguide.presentation.ui.auth.AuthViewModel
import com.selfguide.presentation.ui.points.PointListViewModel
import com.selfguide.presentation.ui.profile.ProfileViewModel
import org.koin.dsl.module

val presentationModule = module {
    factory { PointListViewModel(get()) }
    factory { AuthViewModel(get(), get(), get(), get(), get()) }
    factory { ProfileViewModel(get(), get()) }
}