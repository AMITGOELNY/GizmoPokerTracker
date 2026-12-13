package com.ghn.poker.feature.cards.presentation

import com.ghn.gizmodb.common.models.Card
import com.ghn.gizmodb.common.models.CardSuit
import com.ghn.gizmodb.common.models.EvaluatorResponse
import com.ghn.poker.core.common.util.DecimalFormat
import com.ghn.poker.core.network.ApiResponse
import com.ghn.poker.core.testing.BaseViewModelTest
import com.ghn.poker.feature.cards.domain.usecase.EquityCalculationUseCase
import dev.mokkery.answering.returns
import dev.mokkery.coroutines.answering.awaits
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class EquityCalculatorViewModelTest : BaseViewModelTest() {

    private lateinit var calculatorUseCase: EquityCalculationUseCase

    override fun onSetup() {
        calculatorUseCase = mock<EquityCalculationUseCase>()
    }

    @Test
    fun initial_state_has_empty_cards_and_deck() = runTest(testDispatcher) {
        val viewModel = EquityCalculatorViewModel(calculatorUseCase)
        advanceUntilIdle()

        val state = viewModel.state.value
        state.deck.size shouldBe 52
        state.heroCard.all { it == null }.shouldBeTrue()
        state.villainCard.all { it == null }.shouldBeTrue()
        state.boardCards.all { it == null }.shouldBeTrue()
        state.showBottomSheet.shouldBeFalse()
        state.isCalculating.shouldBeFalse()
        state.results.shouldBeNull()
    }

    @Test
    fun dispatch_UpdateSuit_changes_selected_suit() = runTest(testDispatcher) {
        val viewModel = EquityCalculatorViewModel(calculatorUseCase)
        advanceUntilIdle()

        viewModel.state.value.selectedSuit shouldBe CardSuit.HEARTS

        viewModel.onDispatch(EquityCalculatorAction.UpdateSuit(CardSuit.SPADES))
        advanceUntilIdle()

        viewModel.state.value.selectedSuit shouldBe CardSuit.SPADES
    }

    @Test
    fun dispatch_BottomSheetUpdate_shows_bottom_sheet_with_selector_info() = runTest(testDispatcher) {
        val viewModel = EquityCalculatorViewModel(calculatorUseCase)
        advanceUntilIdle()

        viewModel.onDispatch(
            EquityCalculatorAction.BottomSheetUpdate(
                showBottomSheet = true,
                cardRowType = CardRowType.HERO,
                index = 0
            )
        )
        advanceUntilIdle()

        val state = viewModel.state.value
        state.showBottomSheet.shouldBeTrue()
        val selector = state.selectorInfo.shouldNotBeNull()
        selector.cardRowType shouldBe CardRowType.HERO
        selector.index shouldBe 0
    }

    @Test
    fun dispatch_BottomSheetClose_hides_bottom_sheet() = runTest(testDispatcher) {
        val viewModel = EquityCalculatorViewModel(calculatorUseCase)
        advanceUntilIdle()

        viewModel.onDispatch(
            EquityCalculatorAction.BottomSheetUpdate(
                showBottomSheet = true,
                cardRowType = CardRowType.HERO,
                index = 0
            )
        )
        advanceUntilIdle()

        viewModel.onDispatch(EquityCalculatorAction.BottomSheetClose)
        advanceUntilIdle()

        val state = viewModel.state.value
        state.showBottomSheet.shouldBeFalse()
        state.selectorInfo.shouldBeNull()
    }

    @Test
    fun dispatch_OnCardSelected_updates_selector_info_with_selected_card() = runTest(testDispatcher) {
        val viewModel = EquityCalculatorViewModel(calculatorUseCase)
        advanceUntilIdle()

        viewModel.onDispatch(
            EquityCalculatorAction.BottomSheetUpdate(
                showBottomSheet = true,
                cardRowType = CardRowType.HERO,
                index = 0
            )
        )
        advanceUntilIdle()

        val card = Card(suit = CardSuit.HEARTS, name = "A", value = 14) // Ace of Hearts
        viewModel.onDispatch(EquityCalculatorAction.OnCardSelected(card))
        advanceUntilIdle()

        viewModel.state.value.selectorInfo?.selectedCard shouldBe card
    }

    @Test
    fun dispatch_OnConfirmSelected_adds_card_to_hero_and_disables_in_deck() = runTest(testDispatcher) {
        val viewModel = EquityCalculatorViewModel(calculatorUseCase)
        advanceUntilIdle()

        viewModel.onDispatch(
            EquityCalculatorAction.BottomSheetUpdate(
                showBottomSheet = true,
                cardRowType = CardRowType.HERO,
                index = 0
            )
        )
        advanceUntilIdle()

        val card = Card(suit = CardSuit.HEARTS, name = "A", value = 14) // Ace of Hearts
        viewModel.onDispatch(EquityCalculatorAction.OnCardSelected(card))
        advanceUntilIdle()

        viewModel.onDispatch(EquityCalculatorAction.OnConfirmSelected)
        advanceUntilIdle()

        val state = viewModel.state.value
        state.heroCard[0] shouldBe card
        state.showBottomSheet.shouldBeFalse()
        // Card should be disabled in deck
        val aceOfHeartsInDeck = state.deck.find { it.card == card }
        aceOfHeartsInDeck?.disabled.shouldBeTrue()
    }

    @Test
    fun dispatch_CalculateEquity_calls_use_case_and_updates_results() = runTest(testDispatcher) {
        val response = EvaluatorResponse(
            heroResult = 25000,
            villainResult = 20000,
            tiedResult = 5000
        )

        everySuspend {
            calculatorUseCase.getResults(any(), any(), any(), any())
        } returns ApiResponse.Success(response)

        val viewModel = readyCalculator()

        viewModel.onDispatch(EquityCalculatorAction.CalculateEquity)
        advanceUntilIdle()

        val state = viewModel.state.value
        state.isCalculating.shouldBeFalse()
        val results = state.results.shouldNotBeNull()
        results.hero.status shouldBe HandStatus.FAVORITE
        results.hero.winFraction shouldBe 0.5f
        results.villain.status shouldBe HandStatus.BEHIND
        results.villain.winFraction shouldBe 0.4f
        results.hero.tiePercent shouldBe DecimalFormat().format(10.0)
        results.villain.tiePercent shouldBe results.hero.tiePercent

        verifySuspend { calculatorUseCase.getResults(any(), any(), any(), any()) }
    }

    @Test
    fun complete_board_marks_only_the_winner_and_recognizes_a_split_pot() {
        val river = HandResults.fromCounts(0, 50000, 0, boardComplete = true).shouldNotBeNull()
        river.hero.status shouldBe HandStatus.BEHIND
        river.villain.status shouldBe HandStatus.WINNER
        river.villain.winPercent shouldBe "100"

        val split = HandResults.fromCounts(0, 0, 50000, boardComplete = true).shouldNotBeNull()
        split.hero.status shouldBe HandStatus.SPLIT
        split.villain.status shouldBe HandStatus.SPLIT
        split.hero.tiePercent shouldBe "100"
    }

    @Test
    fun equal_displayed_odds_have_no_favorite() {
        val even = HandResults.fromCounts(25001, 24999, 0, boardComplete = false).shouldNotBeNull()
        even.hero.status shouldBe HandStatus.EVEN
        even.villain.status shouldBe HandStatus.EVEN
        HandResults.fromCounts(0, 0, 0, boardComplete = false).shouldBeNull()
    }

    @Test
    fun results_survive_cancel_but_clear_when_a_card_changes() = runTest(testDispatcher) {
        everySuspend {
            calculatorUseCase.getResults(any(), any(), any(), any())
        } returns ApiResponse.Success(EvaluatorResponse(30000, 20000, 0))

        val viewModel = readyCalculator()
        val ace = viewModel.state.value.heroCard.first().shouldNotBeNull()
        val replacement = Card(CardSuit.CLUBS, "9", 9)
        viewModel.onDispatch(EquityCalculatorAction.CalculateEquity)
        advanceUntilIdle()
        val results = viewModel.state.value.results.shouldNotBeNull()

        viewModel.onDispatch(EquityCalculatorAction.BottomSheetUpdate(true, CardRowType.HERO, 0))
        advanceUntilIdle()
        viewModel.onDispatch(EquityCalculatorAction.OnCardSelected(replacement))
        advanceUntilIdle()
        viewModel.onDispatch(EquityCalculatorAction.BottomSheetClose)
        advanceUntilIdle()
        viewModel.state.value.results shouldBe results
        viewModel.state.value.deck.first { it.card == ace }.disabled.shouldBeTrue()

        setupCard(viewModel, CardRowType.HERO, 0, replacement)
        viewModel.state.value.results.shouldBeNull()
        viewModel.state.value.deck.first { it.card == ace }.disabled.shouldBeFalse()
        viewModel.state.value.calculateEnabled.shouldBeTrue()
    }

    @Test
    fun calculateEnabled_returns_false_when_hero_cards_incomplete() = runTest(testDispatcher) {
        val viewModel = EquityCalculatorViewModel(calculatorUseCase)
        advanceUntilIdle()

        viewModel.state.value.calculateEnabled.shouldBeFalse()
    }

    @Test
    fun calculateEnabled_returns_true_when_hero_and_villain_cards_complete() = runTest(testDispatcher) {
        val viewModel = readyCalculator()

        viewModel.state.value.calculateEnabled.shouldBeTrue()
    }

    @Test
    fun sheet_displays_all_thirteen_cards_of_each_suit() {
        for (suit in CardSuit.entries) {
            val cards = EquityCalculatorState(selectedSuit = suit).sheetDisplayCards
            cards.map { it.card.value } shouldBe (2..14).toList()
            cards.all { it.card.suit == suit }.shouldBeTrue()
        }
    }

    @Test
    fun replacing_a_board_card_releases_the_original_only_after_confirmation() = runTest(testDispatcher) {
        val viewModel = readyCalculator()
        val original = Card(CardSuit.DIAMONDS, "8", 8)
        val replacement = Card(CardSuit.CLUBS, "6", 6)
        setupCard(viewModel, CardRowType.BOARD, 2, original)
        viewModel.onDispatch(EquityCalculatorAction.BottomSheetUpdate(true, CardRowType.BOARD, 2))
        advanceUntilIdle()
        viewModel.state.value.selectorInfo shouldBe SelectorInfo(CardRowType.BOARD, 2, original)

        viewModel.onDispatch(EquityCalculatorAction.OnCardSelected(replacement))
        advanceUntilIdle()
        val pending = viewModel.state.value
        pending.boardCards[2] shouldBe original
        pending.deck.first { it.card == original }.disabled.shouldBeTrue()
        pending.deck.first { it.card == replacement }.disabled.shouldBeFalse()

        viewModel.onDispatch(EquityCalculatorAction.OnConfirmSelected)
        advanceUntilIdle()
        val confirmed = viewModel.state.value
        confirmed.boardCards shouldBe listOf(null, null, replacement, null, null)
        confirmed.deck.first { it.card == original }.disabled.shouldBeFalse()
        confirmed.deck.first { it.card == replacement }.disabled.shouldBeTrue()
        confirmed.showBottomSheet.shouldBeFalse()
        confirmed.selectorInfo.shouldBeNull()
    }

    @Test
    fun calculation_uses_board_order_skips_empty_slots_and_invalidates_odds_on_a_new_card() = runTest(testDispatcher) {
        val viewModel = readyCalculator()
        val first = Card(CardSuit.CLUBS, "4", 4)
        val third = Card(CardSuit.DIAMONDS, "K", 13)
        setupCard(viewModel, CardRowType.BOARD, 2, third)
        setupCard(viewModel, CardRowType.BOARD, 0, first)
        val hero = viewModel.state.value.heroCard.filterNotNull()
        val villain = viewModel.state.value.villainCard.filterNotNull()
        everySuspend {
            calculatorUseCase.getResults(hero, listOf(first, third), villain, 50000)
        } returns ApiResponse.Success(EvaluatorResponse(35000, 15000, 0))

        viewModel.onDispatch(EquityCalculatorAction.CalculateEquity)
        advanceUntilIdle()
        viewModel.state.value.results.shouldNotBeNull().hero.status shouldBe HandStatus.FAVORITE
        setupCard(viewModel, CardRowType.BOARD, 1, Card(CardSuit.HEARTS, "7", 7))
        viewModel.state.value.results.shouldBeNull()
        viewModel.state.value.calculateEnabled.shouldBeTrue()
    }

    @Test
    fun failed_recalculation_clears_stale_odds_and_keeps_the_full_board_for_retry() = runTest(testDispatcher) {
        val viewModel = readyCalculator()
        for (index in 0..4) {
            val rank = index + 2
            setupCard(viewModel, CardRowType.BOARD, index, Card(CardSuit.CLUBS, rank.toString(), rank))
        }
        val ready = viewModel.state.value
        val success = ApiResponse.Success(EvaluatorResponse(0, 0, 50000))
        everySuspend { calculatorUseCase.getResults(any(), any(), any(), any()) } returns success
        viewModel.onDispatch(EquityCalculatorAction.CalculateEquity)
        advanceUntilIdle()
        viewModel.state.value.results.shouldNotBeNull().hero.status shouldBe HandStatus.SPLIT

        val response = CompletableDeferred<ApiResponse<EvaluatorResponse, Exception>>()
        everySuspend { calculatorUseCase.getResults(any(), any(), any(), any()) } awaits response
        viewModel.onDispatch(EquityCalculatorAction.CalculateEquity)
        advanceUntilIdle()
        viewModel.state.value.isCalculating.shouldBeTrue()
        viewModel.state.value.results.shouldBeNull()

        response.complete(ApiResponse.Error.NetworkError)
        advanceUntilIdle()
        viewModel.state.value shouldBe ready
        viewModel.state.value.calculateEnabled.shouldBeTrue()

        everySuspend { calculatorUseCase.getResults(any(), any(), any(), any()) } returns success
        viewModel.onDispatch(EquityCalculatorAction.CalculateEquity)
        advanceUntilIdle()
        viewModel.state.value.isCalculating.shouldBeFalse()
        viewModel.state.value.results.shouldNotBeNull().villain.status shouldBe HandStatus.SPLIT
    }

    private fun TestScope.readyCalculator(): EquityCalculatorViewModel {
        val viewModel = EquityCalculatorViewModel(calculatorUseCase)
        advanceUntilIdle()

        // Set up hero cards
        setupCard(viewModel, CardRowType.HERO, 0, Card(CardSuit.HEARTS, "A", 14))
        setupCard(viewModel, CardRowType.HERO, 1, Card(CardSuit.HEARTS, "K", 13))

        // Set up villain cards
        setupCard(viewModel, CardRowType.VILLAIN, 0, Card(CardSuit.SPADES, "Q", 12))
        setupCard(viewModel, CardRowType.VILLAIN, 1, Card(CardSuit.SPADES, "J", 11))
        return viewModel
    }

    private fun TestScope.setupCard(
        viewModel: EquityCalculatorViewModel,
        rowType: CardRowType,
        index: Int,
        card: Card
    ) {
        viewModel.onDispatch(
            EquityCalculatorAction.BottomSheetUpdate(
                showBottomSheet = true,
                cardRowType = rowType,
                index = index
            )
        )
        advanceUntilIdle()

        viewModel.onDispatch(EquityCalculatorAction.OnCardSelected(card))
        advanceUntilIdle()

        viewModel.onDispatch(EquityCalculatorAction.OnConfirmSelected)
        advanceUntilIdle()
    }
}
