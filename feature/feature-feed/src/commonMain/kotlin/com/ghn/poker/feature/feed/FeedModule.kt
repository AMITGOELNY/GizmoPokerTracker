package com.ghn.poker.feature.feed

import com.ghn.poker.feature.feed.data.repository.FeedRepositoryImpl
import com.ghn.poker.feature.feed.data.sources.remote.FeedRemoteDataSource
import com.ghn.poker.feature.feed.data.sources.remote.FeedRemoteDataSourceImpl
import com.ghn.poker.feature.feed.domain.repository.FeedRepository
import com.ghn.poker.feature.feed.domain.usecase.FeedUseCase
import com.ghn.poker.feature.feed.domain.usecase.impl.FeedUseCaseImpl
import com.ghn.poker.feature.feed.presentation.FeedViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val feedModule = module {
    single { FeedRepositoryImpl(get()) } bind FeedRepository::class
    single { FeedRemoteDataSourceImpl(get()) } bind FeedRemoteDataSource::class
    factory { FeedUseCaseImpl(get()) } bind FeedUseCase::class
    viewModel { FeedViewModel(get()) }
}
