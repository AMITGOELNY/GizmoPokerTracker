package com.ghn.poker.feature.cards

import com.ghn.poker.feature.cards.data.repository.HandEvaluatorRepositoryImpl
import com.ghn.poker.feature.cards.data.sources.remote.EvaluatorRemoteDataSource
import com.ghn.poker.feature.cards.data.sources.remote.EvaluatorRemoteDataSourceImpl
import com.ghn.poker.feature.cards.domain.repository.HandEvaluatorRepository
import com.ghn.poker.feature.cards.domain.usecase.EquityCalculationUseCase
import com.ghn.poker.feature.cards.domain.usecase.FiveCardSimulatedEvaluationUseCase
import com.ghn.poker.feature.cards.domain.usecase.impl.EquityCalculationUseCaseImpl
import com.ghn.poker.feature.cards.presentation.CardScreenHoldEmViewModel
import com.ghn.poker.feature.cards.presentation.CardScreenViewModel
import com.ghn.poker.feature.cards.presentation.EquityCalculatorViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val cardsModule = module {
    single { HandEvaluatorRepositoryImpl(get()) } bind HandEvaluatorRepository::class
    single { EvaluatorRemoteDataSourceImpl(get()) } bind EvaluatorRemoteDataSource::class
    factory { FiveCardSimulatedEvaluationUseCase(get()) }
    factory { EquityCalculationUseCaseImpl(get()) } bind EquityCalculationUseCase::class
    viewModel { CardScreenHoldEmViewModel(get()) }
    viewModel { CardScreenViewModel(get()) }
    viewModel { EquityCalculatorViewModel(get()) }
}
