package com.ghn.poker.feature.auth.presentation

import com.ghn.poker.core.common.presentation.MviViewModel
import com.ghn.poker.core.network.ApiResponse
import com.ghn.poker.feature.auth.domain.usecase.LoginUseCase

class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : MviViewModel<LoginState, LoginAction, LoginEffect>() {

    override val initialState = LoginState()

    override suspend fun handleAction(action: LoginAction) {
        when (action) {
            is LoginAction.OnUsernameChange -> updateState { copy(username = action.username, failed = false) }
            is LoginAction.OnPasswordChange -> updateState { copy(password = action.password, failed = false) }
            LoginAction.OnSubmit -> onSubmit()
        }
    }

    private suspend fun onSubmit() {
        if (currentState.username.isBlank() || currentState.password.isEmpty()) return
        updateState { copy(authenticating = true, failed = false) }

        val (username, password) = currentState
        when (loginUseCase.login(username, password)) {
            is ApiResponse.Error -> {
                updateState { copy(authenticating = false, failed = true) }
            }

            is ApiResponse.Success -> {
                updateState { copy(authenticating = false) }
                emitEffect(LoginEffect.NavigateToDashboard)
            }
        }
    }
}

data class LoginState(
    val username: String = "",
    val password: String = "",
    val authenticating: Boolean = false,
    val failed: Boolean = false,
)

sealed interface LoginAction {
    data class OnUsernameChange(val username: String) : LoginAction {
        override fun toString() = "OnUsernameChange"
    }

    data class OnPasswordChange(val password: String) : LoginAction {
        override fun toString() = "OnPasswordChange"
    }

    data object OnSubmit : LoginAction
}

sealed interface LoginEffect {
    data object NavigateToDashboard : LoginEffect
}
