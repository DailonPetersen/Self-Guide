package com.selfguide.di

import com.selfguide.data.local.AudioFileLocatorImpl
import com.selfguide.data.local.TouristSpotLocalDataSource
import com.selfguide.data.local.TouristSpotLocalDataSourceImpl
import com.selfguide.data.remote.AuthRemoteDataSource
import com.selfguide.data.remote.AuthRemoteDataSourceImpl
import com.selfguide.data.remote.PlaceSearchDataSource
import com.selfguide.data.remote.PlaceSearchDataSourceImpl
import com.selfguide.data.remote.ReputationRemoteDataSource
import com.selfguide.data.remote.ReputationRemoteDataSourceImpl
import com.selfguide.data.remote.SuggestionRemoteDataSource
import com.selfguide.data.remote.SuggestionRemoteDataSourceImpl
import com.selfguide.data.remote.SupabaseConfig
import com.selfguide.data.remote.TouristSpotRemoteDataSource
import com.selfguide.data.remote.TouristSpotRemoteDataSourceImpl
import com.selfguide.data.remote.createPlacesHttpClient
import com.selfguide.data.repository.AuthRepositoryImpl
import com.selfguide.data.repository.PlaceSearchRepositoryImpl
import com.selfguide.data.repository.ReputationRepositoryImpl
import com.selfguide.data.repository.SuggestionRepositoryImpl
import com.selfguide.data.repository.TouristSpotRepositoryImpl
import com.selfguide.domain.repository.AudioFileLocator
import com.selfguide.domain.repository.AuthRepository
import com.selfguide.domain.repository.PlaceSearchRepository
import com.selfguide.domain.repository.ReputationRepository
import com.selfguide.domain.repository.SuggestionRepository
import com.selfguide.domain.repository.TouristSpotRepository
import org.koin.dsl.module

val dataModule = module {
    single<AudioFileLocator> { AudioFileLocatorImpl() }

    single<TouristSpotRemoteDataSource> { TouristSpotRemoteDataSourceImpl(get(), get()) }
    single<TouristSpotLocalDataSource> { TouristSpotLocalDataSourceImpl(get()) }
    single<TouristSpotRepository> { TouristSpotRepositoryImpl(get(), get()) }

    single<AuthRemoteDataSource> { AuthRemoteDataSourceImpl(get(), get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }

    single<ReputationRemoteDataSource> { ReputationRemoteDataSourceImpl(get(), get()) }
    single<ReputationRepository> { ReputationRepositoryImpl(get()) }

    single<SuggestionRemoteDataSource> { SuggestionRemoteDataSourceImpl(get(), get()) }
    single<SuggestionRepository> { SuggestionRepositoryImpl(get()) }

    single<PlaceSearchDataSource> {
        PlaceSearchDataSourceImpl(createPlacesHttpClient(), get<SupabaseConfig>().googlePlacesApiKey)
    }
    single<PlaceSearchRepository> { PlaceSearchRepositoryImpl(get()) }
}