package com.ghn.poker.tracker.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.ghn.poker.core.common.navigation.TabDestination
import com.ghn.poker.core.ui.theme.GizmoTheme
import com.ghn.poker.feature.auth.domain.usecase.impl.AppState
import com.ghn.poker.feature.auth.domain.usecase.impl.MainAction
import com.ghn.poker.feature.auth.domain.usecase.impl.MainViewModel
import com.ghn.poker.feature.auth.navigation.CreateAccount
import com.ghn.poker.feature.auth.navigation.Login
import com.ghn.poker.feature.auth.navigation.authEntryBuilder
import com.ghn.poker.feature.cards.navigation.cardsEntryBuilder
import com.ghn.poker.feature.feed.navigation.WebView
import com.ghn.poker.feature.feed.navigation.feedEntryBuilder
import com.ghn.poker.feature.tracker.navigation.SessionInsert
import com.ghn.poker.feature.tracker.navigation.TrackerHome
import com.ghn.poker.feature.tracker.navigation.trackerEntryBuilder
import com.ghn.poker.tracker.navigation.AppNavigationState
import com.ghn.poker.tracker.navigation.rememberAppNavigationState
import com.ghn.poker.tracker.ui.shared.bottomNavTabs
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

@Composable
fun App() {
    App(koinInject<MainViewModel>())
}

@Composable
fun App(viewModel: MainViewModel) {
    val navState = rememberAppNavigationState()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.appState) {
        when (state.appState) {
            AppState.Init -> Unit

            AppState.LoggedIn -> navState.navigateAndClearBackStack(TrackerHome)

            AppState.LoggedOut -> {
                // Keep the launch composition alive so the chips settle into the login header.
                if (navState.currentDestination != Login) navState.navigateAndClearBackStack(Login)
            }
        }
    }

    GizmoTheme {
        val showBottomBar by remember {
            derivedStateOf { navState.shouldShowBottomBar() }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                BottomNavigationBar(navState, showBottomBar)
            },
        ) { padding ->
            NavDisplay(
                backStack = navState.backStack,
                modifier = if (navState.currentDestination == Login) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier.padding(bottom = padding.calculateBottomPadding())
                },
                entryProvider = entryProvider {
                    // Auth feature navigation
                    authEntryBuilder(
                        isLaunching = { state.appState == AppState.Init },
                        onSplashScreenFinished = { viewModel.onDispatch(MainAction.CheckForToken) },
                        onNavigateToCreateAccount = { navState.navigate(CreateAccount) },
                        onBackClick = { navState.popBackStack() },
                        onSignOutClick = { viewModel.onDispatch(MainAction.SignOut) }
                    )

                    // Tracker feature navigation (Home tab)
                    trackerEntryBuilder(
                        onCreateSessionClick = { navState.navigate(SessionInsert) },
                        onBackClick = { navState.popBackStack() }
                    )

                    // Feed feature navigation (News tab)
                    feedEntryBuilder(
                        onNavigateToWebView = { url -> navState.navigate(WebView(url)) },
                        onBackClick = { navState.popBackStack() }
                    )

                    // Cards feature navigation (Cards tab)
                    cardsEntryBuilder()
                }
            )
        }
    }
}

@Composable
fun BottomNavigationBar(navState: AppNavigationState, visible: Boolean) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        content = {
            NavigationBar(containerColor = Color(0xFF061412)) {
                val currentDestination = navState.currentDestination

                bottomNavTabs.forEach { tab ->
                    val selected by remember(currentDestination) {
                        derivedStateOf {
                            currentDestination is TabDestination &&
                                currentDestination.tabIndex == tab.destination.tabIndex
                        }
                    }
                    NavigationBarItem(
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(tab.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFF4D497),
                            selectedTextColor = Color(0xFFF4D497),
                            unselectedIconColor = Color(0xFFA2B5AF),
                            unselectedTextColor = Color(0xFFA2B5AF),
                            indicatorColor = Color(0x20F4D497),
                        ),
                        alwaysShowLabel = true,
                        selected = selected,
                        onClick = {
                            navState.navigateToTab(tab.destination)
                        },
                    )
                }
            }
        }
    )
}
