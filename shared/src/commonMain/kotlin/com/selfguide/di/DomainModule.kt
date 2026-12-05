package com.selfguide.di

import com.selfguide.domain.usecase.FindNearbyPointsUseCase
import com.selfguide.domain.usecase.GetCachedPointsUseCase
import com.selfguide.domain.usecase.GetCurrentUserUseCase
import com.selfguide.domain.usecase.GetPointByIdUseCase
import com.selfguide.domain.usecase.GetReputationUseCase
import com.selfguide.domain.usecase.LoadCityPointsUseCase
import com.selfguide.domain.usecase.LoadPointAudioUseCase
import com.selfguide.domain.usecase.OfflineAudiosUseCase
import com.selfguide.domain.usecase.RecordConsumptionUseCase
import com.selfguide.domain.usecase.RestoreSessionUseCase
import com.selfguide.domain.usecase.SignInUseCase
import com.selfguide.domain.usecase.SignInWithAppleUseCase
import com.selfguide.domain.usecase.SignInWithGoogleUseCase
import com.selfguide.domain.usecase.SignOutUseCase
import com.selfguide.domain.usecase.SignUpUseCase
import com.selfguide.domain.usecase.StartGeofencingUseCase
import com.selfguide.domain.usecase.SubmitSuggestionUseCase
import com.selfguide.domain.usecase.SyncConsumptionHistoryUseCase
import com.selfguide.domain.usecase.VerifyContentHashUseCase
import org.koin.dsl.module

val domainModule = module {
    single { FindNearbyPointsUseCase(get()) }
    single { GetPointByIdUseCase(get()) }
    single { GetCachedPointsUseCase(get(), get()) }
    single { RecordConsumptionUseCase(get()) }
    single { SyncConsumptionHistoryUseCase(get()) }
    single { VerifyContentHashUseCase(get()) }
    single { StartGeofencingUseCase(get(), get()) }
    single { LoadCityPointsUseCase(get(), get(), get(), get()) }
    single { LoadPointAudioUseCase(get(), get()) }
    single { OfflineAudiosUseCase(get(), get(), get()) }

    single { SignInUseCase(get()) }
    single { SignUpUseCase(get()) }
    single { SignInWithGoogleUseCase(get()) }
    single { SignInWithAppleUseCase(get()) }
    single { SignOutUseCase(get()) }
    single { GetCurrentUserUseCase(get()) }
    single { RestoreSessionUseCase(get()) }

    single { GetReputationUseCase(get()) }
    single { SubmitSuggestionUseCase(get()) }
}