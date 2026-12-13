package com.ghn.poker.core.network.di

import com.ghn.poker.core.network.GizmoApiClient
import org.koin.dsl.module

val networkModule = module {
    single { GizmoApiClient(get(), get()) }
}
