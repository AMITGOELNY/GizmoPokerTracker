package com.ghn.poker.feature.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.ghn.poker.feature.auth.presentation.CreateAccountAction
import com.ghn.poker.feature.auth.presentation.CreateAccountViewModel
import org.koin.compose.koinInject

@Composable
fun SignUpScreen(
    viewModel: CreateAccountViewModel = koinInject(),
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val time = rememberUpdatedState(LAUNCH_END)
    VelvetScreen(time) { ready ->
        CredentialsForm(
            creating = true,
            ready = ready,
            time = time,
            username = state.username,
            password = state.password,
            loading = state.authenticating,
            failed = state.failed,
            onUsernameChange = { viewModel.onDispatch(CreateAccountAction.OnUsernameChange(it)) },
            onPasswordChange = { viewModel.onDispatch(CreateAccountAction.OnPasswordChange(it)) },
            onSubmit = { viewModel.onDispatch(CreateAccountAction.OnSubmit) },
            onSwitch = onBackClick
        )
    }
}
