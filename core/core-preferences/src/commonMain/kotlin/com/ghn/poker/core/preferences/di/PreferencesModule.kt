package com.ghn.poker.core.preferences.di

import com.ghn.poker.core.preferences.DEFAULT_SETTINGS_NAME
import com.ghn.poker.core.preferences.ENCRYPTED_SETTINGS_NAME
import com.ghn.poker.core.preferences.NewsPreferences
import com.ghn.poker.core.preferences.PreferenceManager
import com.ghn.poker.core.preferences.PrefsManager
import com.russhwolf.settings.ObservableSettings
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val preferencesModule = module {
    single { NewsPreferences(get<ObservableSettings>(named(DEFAULT_SETTINGS_NAME))) }
    single { PrefsManager(get(named(ENCRYPTED_SETTINGS_NAME)), get(named(DEFAULT_SETTINGS_NAME))) } bind PreferenceManager::class
}
