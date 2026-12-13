package com.ghn.poker.feature.tracker.presentation

import com.ghn.gizmodb.common.models.GameType
import com.ghn.gizmodb.common.models.Venue
import com.ghn.poker.core.network.ApiResponse
import com.ghn.poker.core.testing.BaseViewModelTest
import com.ghn.poker.feature.tracker.domain.usecase.SessionUseCase
import dev.mokkery.answering.returns
import dev.mokkery.coroutines.answering.awaits
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

class SessionEntryViewModelTest : BaseViewModelTest() {
    private val date = Instant.parse("2026-07-18T00:00:00Z")
    private lateinit var useCase: SessionUseCase
    private lateinit var viewModel: SessionEntryViewModel

    override fun onSetup() {
        useCase = mock<SessionUseCase>()
        viewModel = SessionEntryViewModel(useCase)
    }

    @Test
    fun new_session_starts_empty_with_default_game_and_venue() = runTest(testDispatcher) {
        val state = viewModel.state.value
        state.startAmount shouldBe null
        state.endAmount shouldBe null
        state.gameType shouldBe GameType.PLO_2_2
        state.venue shouldBe Venue.HARD_ROCK_FL
        state.isCreatingSession shouldBe false
    }

    @Test
    fun displayed_date_changes_at_midnight_utc() = runTest(testDispatcher) {
        dispatch(SessionEntryAction.UpdateDate(date))
        val label = viewModel.state.value.dateFormatted
        assertTrue(label.isNotBlank())
        dispatch(SessionEntryAction.UpdateDate(Instant.parse("2026-07-18T23:59:59Z")))
        viewModel.state.value.dateFormatted shouldBe label
        dispatch(SessionEntryAction.UpdateDate(Instant.parse("2026-07-19T00:00:00Z")))
        assertNotEquals(label, viewModel.state.value.dateFormatted)
    }

    @Test
    fun clearing_optional_fields_preserves_the_other_edits() = runTest(testDispatcher) {
        enterSession()
        dispatch(SessionEntryAction.UpdateLocation("Table 4"))
        viewModel.state.value.location shouldBe "Table 4"
        dispatch(SessionEntryAction.UpdateLocation(null))
        dispatch(SessionEntryAction.UpdateStartAmount(null))
        dispatch(SessionEntryAction.UpdateEndAmount(null))

        viewModel.state.value shouldBe SessionEntryState(date = date, gameType = GameType.NO_LIMIT, venue = Venue.MAGIC_CITY)
    }

    @Test
    fun save_submits_the_edited_fields_and_navigates_only_after_success() = runTest(testDispatcher) {
        val result = CompletableDeferred<ApiResponse<Unit, Exception>>()
        everySuspend { useCase.createSession(date, 300.0, 517.25, GameType.NO_LIMIT, Venue.MAGIC_CITY) } awaits result
        val effects = collectEffects()
        enterSession()
        dispatch(SessionEntryAction.SaveSession)

        verifySuspend { useCase.createSession(date, 300.0, 517.25, GameType.NO_LIMIT, Venue.MAGIC_CITY) }
        viewModel.state.value.isCreatingSession shouldBe true
        effects shouldBe emptyList<SessionEntryEffect>()

        result.complete(ApiResponse.Success(Unit))
        runCurrent()
        viewModel.state.value.isCreatingSession shouldBe false
        effects shouldBe listOf(SessionEntryEffect.OnSessionCreated)
    }

    @Test
    fun failed_save_preserves_the_form_and_allows_retry_without_navigating_early() = runTest(testDispatcher) {
        everySuspend { useCase.createSession(date, 300.0, 517.25, GameType.NO_LIMIT, Venue.MAGIC_CITY) } returns ApiResponse.Error.NetworkError
        val effects = collectEffects()
        enterSession()
        val before = viewModel.state.value
        dispatch(SessionEntryAction.SaveSession)

        viewModel.state.value shouldBe before
        effects shouldBe emptyList<SessionEntryEffect>()

        everySuspend { useCase.createSession(date, 300.0, 517.25, GameType.NO_LIMIT, Venue.MAGIC_CITY) } returns ApiResponse.Success(Unit)
        dispatch(SessionEntryAction.SaveSession)
        effects shouldBe listOf(SessionEntryEffect.OnSessionCreated)
    }

    private fun TestScope.collectEffects(): List<SessionEntryEffect> {
        val effects = mutableListOf<SessionEntryEffect>()
        backgroundScope.launch { viewModel.effects.toList(effects) }
        runCurrent()
        return effects
    }

    private fun TestScope.enterSession() {
        dispatch(SessionEntryAction.UpdateDate(date))
        dispatch(SessionEntryAction.UpdateStartAmount(300.0))
        dispatch(SessionEntryAction.UpdateEndAmount(517.25))
        dispatch(SessionEntryAction.UpdateGameType(GameType.NO_LIMIT))
        dispatch(SessionEntryAction.UpdateVenue(Venue.MAGIC_CITY))
    }

    private fun TestScope.dispatch(action: SessionEntryAction) {
        viewModel.onDispatch(action)
        runCurrent()
    }
}
