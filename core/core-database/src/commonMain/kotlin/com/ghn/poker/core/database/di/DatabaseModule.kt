package com.ghn.poker.core.database.di

import com.ghn.poker.core.database.DatabaseProvider
import com.ghn.poker.core.database.SessionDao
import org.koin.dsl.module

val databaseModule = module {
    single { DatabaseProvider(get()) }
    single { SessionDao(get()) }
}
