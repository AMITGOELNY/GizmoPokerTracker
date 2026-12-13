package com.ghn.di

import com.ghn.client.GizmoRSSClient
import com.ghn.repository.RefreshTokenRepository
import com.ghn.repository.RefreshTokenRepositoryImpl
import com.ghn.repository.SessionRepository
import com.ghn.repository.SessionRepositoryImpl
import com.ghn.repository.UserRepository
import com.ghn.repository.UserRepositoryImpl
import com.ghn.service.RefreshTokenService
import com.ghn.service.RefreshTokenServiceImpl
import com.ghn.service.SessionService
import com.ghn.service.SessionServiceImpl
import com.ghn.service.UserService
import com.ghn.service.UserServiceImpl
import org.koin.dsl.bind
import org.koin.dsl.module

val serverModule = module {
    single { RefreshTokenRepositoryImpl(get()) } bind RefreshTokenRepository::class
    single { SessionRepositoryImpl(get()) } bind SessionRepository::class
    single { UserRepositoryImpl(get(), get()) } bind UserRepository::class
    single { RefreshTokenServiceImpl(get()) } bind RefreshTokenService::class
    single { SessionServiceImpl(get()) } bind SessionService::class
    single { UserServiceImpl(get()) } bind UserService::class
    single { GizmoRSSClient(get()) }
}
