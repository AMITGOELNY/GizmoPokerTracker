package com.ghn.poker.tracker

import androidx.compose.runtime.mutableStateListOf
import com.ghn.poker.feature.auth.navigation.CreateAccount
import com.ghn.poker.feature.auth.navigation.Login
import com.ghn.poker.feature.auth.navigation.SettingsHome
import com.ghn.poker.feature.cards.navigation.CardsHome
import com.ghn.poker.feature.feed.navigation.FeedHome
import com.ghn.poker.feature.feed.navigation.WebView
import com.ghn.poker.feature.tracker.navigation.SessionInsert
import com.ghn.poker.feature.tracker.navigation.TrackerHome
import com.ghn.poker.tracker.navigation.AppNavigationState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NavigationTest {
    @Test
    fun tabsReplaceTheRootAndNestedRoutesPopWithoutLosingIt() {
        val state = AppNavigationState(mutableStateListOf(Login))
        state.navigate(CreateAccount)
        assertTrue(state.popBackStack())
        assertEquals(Login, state.backStack.single())
        assertFalse(state.popBackStack())
        assertFalse(state.shouldShowBottomBar())
        state.navigateAndClearBackStack(TrackerHome)
        state.navigate(SessionInsert)
        assertFalse(state.shouldShowBottomBar())
        assertTrue(state.popBackStack())
        for (tab in listOf(FeedHome, CardsHome, SettingsHome, TrackerHome)) {
            state.navigateToTab(tab)
            assertEquals(tab, state.backStack.single())
            assertTrue(state.shouldShowBottomBar())
            assertFalse(state.popBackStack())
            if (tab == FeedHome) {
                state.navigate(WebView("http://localhost/article"))
                assertFalse(state.shouldShowBottomBar())
                state.navigateToTab(FeedHome)
                assertEquals(FeedHome, state.backStack.single())
            }
        }
        state.navigateAndClearBackStack(Login)
        assertEquals(Login, state.backStack.single())
    }
}
