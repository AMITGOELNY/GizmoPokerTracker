package com.ghn.poker.feature.tracker

import com.ghn.poker.feature.tracker.data.repository.SessionRepositoryImpl
import com.ghn.poker.feature.tracker.data.sources.remote.SessionRemoteDataSource
import com.ghn.poker.feature.tracker.data.sources.remote.SessionRemoteDataSourceImpl
import com.ghn.poker.feature.tracker.domain.repository.SessionRepository
import com.ghn.poker.feature.tracker.domain.usecase.SessionUseCase
import com.ghn.poker.feature.tracker.domain.usecase.impl.SessionUseCaseImpl
import com.ghn.poker.feature.tracker.presentation.SessionEntryViewModel
import com.ghn.poker.feature.tracker.presentation.SessionListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val trackerModule = module {
    single { SessionRepositoryImpl(get(), get()) } bind SessionRepository::class
    single { SessionRemoteDataSourceImpl(get()) } bind SessionRemoteDataSource::class
    factory { SessionUseCaseImpl(get()) } bind SessionUseCase::class
    viewModel { SessionEntryViewModel(get()) }
    viewModel { SessionListViewModel(get()) }
}
