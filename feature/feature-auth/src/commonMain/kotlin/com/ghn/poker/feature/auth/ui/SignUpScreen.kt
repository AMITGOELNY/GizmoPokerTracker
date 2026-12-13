package com.ghn.poker.feature.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.tooling.preview.Preview
import com.ghn.poker.core.ui.preview.PHONE_HEIGHT
import com.ghn.poker.core.ui.preview.PHONE_WIDTH
import com.ghn.poker.core.ui.preview.PreviewDevices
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

@PreviewDevices
@Composable
private fun SignUpPreview() = AuthPreview(creating = true)

@Preview(name = "Loading", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun SignUpLoadingPreview() = AuthPreview(creating = true, form = FormPreviewState.LOADING)

@Preview(name = "Missing password", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun SignUpValidationPreview() = AuthPreview(creating = true, form = FormPreviewState.MISSING_PASSWORD)

@Preview(name = "Error", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun SignUpErrorPreview() = AuthPreview(creating = true, form = FormPreviewState.ERROR)
