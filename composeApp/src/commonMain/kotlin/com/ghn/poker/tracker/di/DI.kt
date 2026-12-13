package com.ghn.poker.tracker.di

import com.ghn.poker.core.database.di.databaseModule
import com.ghn.poker.core.network.di.networkModule
import com.ghn.poker.core.preferences.di.preferencesModule
import com.ghn.poker.feature.auth.authModule
import com.ghn.poker.feature.auth.domain.usecase.impl.MainViewModel
import com.ghn.poker.feature.cards.cardsModule
import com.ghn.poker.feature.feed.feedModule
import com.ghn.poker.feature.tracker.trackerModule
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

fun initKoin(appModule: () -> Module): KoinApplication = startKoin { modules(clientModules(platformModule) + appModule()) }

// Desktop may recompose and SwiftUI may recreate its controller in the same process.
private val standaloneKoin by lazy { initKoin { module {} } }

internal fun initStandaloneKoin(): KoinApplication = standaloneKoin

internal fun clientModules(platform: Module): List<Module> = listOf(
    module {
        single { HttpClient(get<HttpClientEngine>()) }
        viewModel { MainViewModel(get(), get()) }
    },
    platform,
    databaseModule,
    networkModule,
    preferencesModule,
    authModule,
    trackerModule,
    feedModule,
    cardsModule
)

internal expect val platformModule: Module
