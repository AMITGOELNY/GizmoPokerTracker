package com.ghn.poker.tracker.di

import androidx.lifecycle.viewModelScope
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ghn.poker.core.database.GizmoPokerDb
import com.ghn.poker.core.network.GizmoApiClient
import com.ghn.poker.core.preferences.DEFAULT_SETTINGS_NAME
import com.ghn.poker.core.preferences.ENCRYPTED_SETTINGS_NAME
import com.ghn.poker.core.preferences.NewsPreferences
import com.ghn.poker.feature.auth.domain.repository.LoginRepository
import com.ghn.poker.feature.auth.domain.usecase.LoginUseCase
import com.ghn.poker.feature.auth.domain.usecase.impl.MainViewModel
import com.ghn.poker.feature.auth.presentation.CreateAccountViewModel
import com.ghn.poker.feature.auth.presentation.LoginViewModel
import com.ghn.poker.feature.cards.presentation.CardScreenHoldEmViewModel
import com.ghn.poker.feature.cards.presentation.CardScreenViewModel
import com.ghn.poker.feature.cards.presentation.EquityCalculatorViewModel
import com.ghn.poker.feature.feed.presentation.FeedViewModel
import com.ghn.poker.feature.tracker.presentation.SessionEntryViewModel
import com.ghn.poker.feature.tracker.presentation.SessionListViewModel
import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.ObservableSettings
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.stopKoin
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AppGraphTest {
    @Test
    fun newsLayoutPersistsAcrossAppLaunches() {
        val settings = MapSettings()
        val preferences = NewsPreferences(settings)
        assertFalse(preferences.compactLayout.value)
        preferences.setCompactLayout(true)
        assertTrue(preferences.compactLayout.value)
        val reopened = NewsPreferences(settings)
        assertTrue(reopened.compactLayout.value)
        reopened.setCompactLayout(false)
        assertFalse(NewsPreferences(settings).compactLayout.value)
    }

    @Test
    fun recreatingStandaloneHostReusesTheApplication() {
        try {
            assertSame(initStandaloneKoin(), initStandaloneKoin())
        } finally {
            stopKoin()
        }
    }

    @Test
    fun resolveEveryScreenWithIsolatedStores() {
        Dispatchers.setMain(StandardTestDispatcher())
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        GizmoPokerDb.Schema.create(driver)
        val engine = MockEngine { respond("[]", headers = headersOf(HttpHeaders.ContentType, "application/json")) }
        val platform = module {
            single<SqlDriver> { driver }
            single<HttpClientEngine> { engine }
            single<ObservableSettings>(named(ENCRYPTED_SETTINGS_NAME)) { MapSettings() }
            single<ObservableSettings>(named(DEFAULT_SETTINGS_NAME)) { MapSettings() }
        }
        val application = koinApplication { modules(clientModules(platform)) }
        try {
            with(application.koin) {
                assertSame(get<NewsPreferences>(), get<NewsPreferences>())
                assertSame(get<LoginRepository>(), get<LoginRepository>())
                assertNotSame(get<LoginUseCase>(), get<LoginUseCase>())
                listOf(
                    get<MainViewModel>(),
                    get<LoginViewModel>(),
                    get<CreateAccountViewModel>(),
                    get<CardScreenViewModel>(),
                    get<CardScreenHoldEmViewModel>(),
                    get<EquityCalculatorViewModel>(),
                    get<FeedViewModel>(),
                    get<SessionListViewModel>(),
                    get<SessionEntryViewModel>()
                ).forEach { it.viewModelScope.cancel() }
                get<GizmoApiClient>().http.close()
                get<HttpClient>().close()
            }
        } finally {
            application.close()
            engine.close()
            driver.close()
            Dispatchers.resetMain()
        }
    }
}
