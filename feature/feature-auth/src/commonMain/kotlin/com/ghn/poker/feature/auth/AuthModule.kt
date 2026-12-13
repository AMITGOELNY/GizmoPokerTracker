package com.ghn.poker.feature.auth

import com.ghn.poker.core.common.presentation.MviViewModel
import com.ghn.poker.feature.auth.data.repository.LoginRepositoryImpl
import com.ghn.poker.feature.auth.data.sources.remote.LoginRemoteDataSource
import com.ghn.poker.feature.auth.data.sources.remote.LoginRemoteDataSourceImpl
import com.ghn.poker.feature.auth.domain.repository.LoginRepository
import com.ghn.poker.feature.auth.domain.usecase.CreateAccountUseCase
import com.ghn.poker.feature.auth.domain.usecase.LoginUseCase
import com.ghn.poker.feature.auth.domain.usecase.impl.CreateAccountUseCaseImpl
import com.ghn.poker.feature.auth.domain.usecase.impl.LoginUseCaseImpl
import com.ghn.poker.feature.auth.presentation.CreateAccountViewModel
import com.ghn.poker.feature.auth.presentation.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val authModule = module {
    single { LoginRepositoryImpl(get()) } bind LoginRepository::class
    single { LoginRemoteDataSourceImpl(get()) } bind LoginRemoteDataSource::class
    factory { CreateAccountUseCaseImpl(get()) } bind CreateAccountUseCase::class
    factory { LoginUseCaseImpl(get()) } bind LoginUseCase::class
    viewModel { CreateAccountViewModel(get()) }
    viewModel { LoginViewModel(get()) } bind MviViewModel::class
}
