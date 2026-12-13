package com.ghn.poker.feature.cards.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.ghn.gizmodb.common.models.Card
import com.ghn.gizmodb.common.models.CardSuit
import com.ghn.gizmodb.common.models.Deck
import com.ghn.poker.core.common.util.DecimalFormat
import com.ghn.poker.core.network.ApiResponse
import com.ghn.poker.feature.cards.domain.usecase.EquityCalculationUseCase
import com.ghn.poker.feature.cards.presentation.model.CardState
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EquityCalculatorViewModel(
    private val calculatorUseCase: EquityCalculationUseCase
) : ViewModel() {

    val state: StateFlow<EquityCalculatorState>
        field = MutableStateFlow(EquityCalculatorState())

    private val actions = MutableSharedFlow<EquityCalculatorAction>(replay = 1)

    init {
        viewModelScope.launch {
            actions.collect { action ->
                Logger.d("EquityCalculatorViewModel") { "Action: $action" }
                handleAction(action)
            }
        }
        onDispatch(EquityCalculatorAction.Init)
    }

    fun onDispatch(action: EquityCalculatorAction) {
        actions.tryEmit(action)
    }

    private suspend fun handleAction(action: EquityCalculatorAction) {
        when (action) {
            EquityCalculatorAction.Init -> distributeCards()
            is EquityCalculatorAction.BottomSheetUpdate -> bottomSheetUpdate(action)
            is EquityCalculatorAction.OnCardSelected -> onCardSelected(action)
            EquityCalculatorAction.OnConfirmSelected -> onConfirmSelected()
            is EquityCalculatorAction.UpdateSuit -> state.update { it.copy(selectedSuit = action.cardSuit) }
            EquityCalculatorAction.BottomSheetClose -> state.update { it.copy(showBottomSheet = false, selectorInfo = null) }
            EquityCalculatorAction.CalculateEquity -> calculateEquity()
        }
    }

    private suspend fun calculateEquity() {
        state.update { it.copy(isCalculating = true, results = null) }

        val simulationCount = 50000
        val result = calculatorUseCase.getResults(
            heroCards = state.value.heroCard.filterNotNull(),
            boardCardsFiltered = state.value.boardCards.filterNotNull(),
            villainCards = state.value.villainCard.filterNotNull(),
            simulationCount = simulationCount
        )

        when (result) {
            is ApiResponse.Error -> {
                state.update { it.copy(isCalculating = false) }
            }

            is ApiResponse.Success -> {
                val (hero, villain, tied) = result.body
                state.update {
                    it.copy(
                        isCalculating = false,
                        results = HandResults.fromCounts(hero, villain, tied, it.boardCards.all { card -> card != null })
                    )
                }
            }
        }
    }

    private fun onConfirmSelected() {
        val (type, index, card) = state.value.selectorInfo ?: return
        card ?: return
        state.update { current ->
            val updated = when (type) {
                CardRowType.BOARD -> current.copy(boardCards = current.boardCards.replacingAt(index, card))
                CardRowType.HERO -> current.copy(heroCard = current.heroCard.replacingAt(index, card))
                CardRowType.VILLAIN -> current.copy(villainCard = current.villainCard.replacingAt(index, card))
            }
            updated.copy(
                results = if (updated == current) current.results else null,
                selectorInfo = null,
                showBottomSheet = false
            )
        }
    }

    private fun onCardSelected(action: EquityCalculatorAction.OnCardSelected) {
        state.update { it.copy(selectorInfo = it.selectorInfo?.copy(selectedCard = action.card)) }
    }

    private fun bottomSheetUpdate(action: EquityCalculatorAction.BottomSheetUpdate) {
        val selectedCard = when (action.cardRowType) {
            CardRowType.BOARD -> state.value.boardCards.getOrNull(action.index)
            CardRowType.HERO -> state.value.heroCard.getOrNull(action.index)
            CardRowType.VILLAIN -> state.value.villainCard.getOrNull(action.index)
        }

        state.update {
            it.copy(
                showBottomSheet = action.showBottomSheet,
                selectorInfo = SelectorInfo(
                    cardRowType = action.cardRowType,
                    index = action.index,
                    selectedCard = selectedCard
                )
            )
        }
    }

    private fun distributeCards() {
        state.value.deck.shuffled()
    }
}

data class EquityCalculatorState(
    val item: String = "",
    val heroCard: PersistentList<Card?> = persistentListOf(null, null),
    val villainCard: PersistentList<Card?> = persistentListOf(null, null),
    val boardCards: PersistentList<Card?> = persistentListOf(null, null, null, null, null),
    val selectedSuit: CardSuit = CardSuit.HEARTS,
    val showBottomSheet: Boolean = false,
    val selectorInfo: SelectorInfo? = null,
    val isCalculating: Boolean = false,
    val results: HandResults? = null,
) {
    // A tentative picker selection must not release a card until the change is confirmed.
    val deck: PersistentList<CardState> by lazy {
        Deck.cards.map { card ->
            CardState(card, card in boardCards || card in heroCard || card in villainCard)
        }.toPersistentList()
    }

    val sheetDisplayCards: List<CardState>
        get() = when (selectedSuit) {
            CardSuit.HEARTS -> deck.subList(0, 13)
            CardSuit.DIAMONDS -> deck.subList(13, 26)
            CardSuit.SPADES -> deck.subList(26, 39)
            CardSuit.CLUBS -> deck.subList(39, 52)
        }

    val calculateEnabled: Boolean
        get() = heroCard.all { it != null } && villainCard.all { it != null }
}

data class SelectorInfo(
    val cardRowType: CardRowType,
    val index: Int,
    val selectedCard: Card? = null
)

enum class HandStatus { WINNER, FAVORITE, BEHIND, EVEN, SPLIT }

data class PlayerResult(
    val winPercent: String,
    val tiePercent: String,
    val status: HandStatus,
    val winFraction: Float
)

data class HandResults(val hero: PlayerResult, val villain: PlayerResult) {
    companion object {
        fun fromCounts(hero: Int, villain: Int, tied: Int, boardComplete: Boolean): HandResults? {
            val total = hero + villain + tied
            if (total == 0) return null
            val formatter = DecimalFormat()
            fun percent(count: Int) = when (count) {
                0 -> "0"
                total -> "100"
                else -> formatter.format(100.0 * count / total)
            }

            val tiePercent = percent(tied)
            val heroPercent = percent(hero)
            val villainPercent = percent(villain)

            fun result(wins: Int, percent: String): PlayerResult {
                val status = when {
                    tied == total -> HandStatus.SPLIT
                    heroPercent == villainPercent -> HandStatus.EVEN
                    wins < maxOf(hero, villain) -> HandStatus.BEHIND
                    boardComplete -> HandStatus.WINNER
                    else -> HandStatus.FAVORITE
                }
                return PlayerResult(percent, tiePercent, status, wins.toFloat() / total)
            }

            return HandResults(result(hero, heroPercent), result(villain, villainPercent))
        }
    }
}

sealed interface EquityCalculatorAction {
    data object Init : EquityCalculatorAction
    data class UpdateSuit(val cardSuit: CardSuit) : EquityCalculatorAction
    data class BottomSheetUpdate(
        val showBottomSheet: Boolean,
        val cardRowType: CardRowType,
        val index: Int,
    ) : EquityCalculatorAction

    data class OnCardSelected(val card: Card) : EquityCalculatorAction

    data object OnConfirmSelected : EquityCalculatorAction

    data object BottomSheetClose : EquityCalculatorAction

    data object CalculateEquity : EquityCalculatorAction
}

sealed interface EquityCalculatorEffect

enum class CardRowType(val count: Int) {
    BOARD(5),
    HERO(2),
    VILLAIN(2)
}
