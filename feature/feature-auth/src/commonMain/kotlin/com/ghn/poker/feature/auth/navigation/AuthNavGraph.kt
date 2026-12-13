package com.ghn.poker.feature.auth.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.ghn.poker.core.common.navigation.GizmoNavKey
import com.ghn.poker.feature.auth.ui.LoginScreen
import com.ghn.poker.feature.auth.ui.SettingsScreen
import com.ghn.poker.feature.auth.ui.SignUpScreen

fun EntryProviderScope<GizmoNavKey>.authEntryBuilder(
    isLaunching: () -> Boolean,
    onSplashScreenFinished: () -> Unit,
    onNavigateToCreateAccount: () -> Unit,
    onBackClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    entry<Login> {
        LoginScreen(
            // NavDisplay retains this entry. Read the live launch state inside its composition.
            launching = isLaunching(),
            onSplashScreenFinished = onSplashScreenFinished,
            onCreateAccountClick = onNavigateToCreateAccount
        )
    }

    entry<CreateAccount> {
        SignUpScreen(onBackClick = onBackClick)
    }

    entry<SettingsHome> {
        SettingsScreen(onSignOutClick = onSignOutClick)
    }
}
