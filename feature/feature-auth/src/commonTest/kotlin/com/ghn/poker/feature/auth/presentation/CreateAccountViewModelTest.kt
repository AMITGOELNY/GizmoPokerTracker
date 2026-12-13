package com.ghn.poker.feature.auth.presentation

import com.ghn.poker.core.network.ApiResponse
import com.ghn.poker.core.testing.BaseViewModelTest
import com.ghn.poker.feature.auth.domain.usecase.CreateAccountUseCase
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class CreateAccountViewModelTest : BaseViewModelTest() {
    @Test
    fun failed_registration_clears_on_edit_and_allows_retry() = runTest(testDispatcher) {
        val useCase = mock<CreateAccountUseCase>()
        everySuspend { useCase.create("first", "example") } returns ApiResponse.Error.NetworkError
        everySuspend { useCase.create("second", "example") } returns ApiResponse.Success(Unit)
        val model = CreateAccountViewModel(useCase)
        advanceUntilIdle()

        fun dispatch(action: CreateAccountAction) {
            model.onDispatch(action)
            advanceUntilIdle()
        }

        dispatch(CreateAccountAction.OnUsernameChange("first"))
        dispatch(CreateAccountAction.OnPasswordChange("example"))
        dispatch(CreateAccountAction.OnSubmit)
        model.state.value.failed shouldBe true
        model.state.value.authenticating shouldBe false

        dispatch(CreateAccountAction.OnUsernameChange("second"))
        model.state.value.failed shouldBe false
        dispatch(CreateAccountAction.OnSubmit)
        model.state.value shouldBe CreateAccountState(username = "second", password = "example")
    }
}
