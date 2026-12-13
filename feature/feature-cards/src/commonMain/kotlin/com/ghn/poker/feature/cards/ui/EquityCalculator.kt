package com.ghn.poker.feature.cards.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.gizmodb.common.models.Card
import com.ghn.gizmodb.common.models.CardSuit
import com.ghn.poker.core.ui.components.Velvet
import com.ghn.poker.core.ui.preview.SurfacePreview
import com.ghn.poker.feature.cards.presentation.EquityCalculatorAction
import com.ghn.poker.feature.cards.presentation.EquityCalculatorState
import com.ghn.poker.feature.cards.presentation.EquityCalculatorViewModel
import com.ghn.poker.feature.cards.presentation.HandResults
import gizmopoker.feature.feature_cards.generated.resources.Res
import gizmopoker.feature.feature_cards.generated.resources.calculate
import gizmopoker.feature.feature_cards.generated.resources.calculating
import gizmopoker.feature.feature_cards.generated.resources.equity_hint
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun EquityCalculator(
    viewModel: EquityCalculatorViewModel = koinInject()
) {
    val state by viewModel.state.collectAsState()
    EquityCalculatorContent(state, viewModel::onDispatch)
}

@Composable
private fun EquityCalculatorContent(
    state: EquityCalculatorState,
    onDispatch: (EquityCalculatorAction) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val compact = maxHeight < 520.dp
        val inset = if (compact) 12.dp else 20.dp
        Column(Modifier.widthIn(max = 500.dp).fillMaxSize().padding(horizontal = 16.dp)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = inset, bottom = 12.dp)) {
                EquityTable(state, compact) { type, index ->
                    onDispatch(EquityCalculatorAction.BottomSheetUpdate(true, type, index))
                }
                if (!state.calculateEnabled) {
                    Text(
                        stringResource(Res.string.equity_hint),
                        Modifier.fillMaxWidth().padding(top = inset),
                        color = Velvet.Mist,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            AnimatedVisibility(state.calculateEnabled) {
                EquityButton(
                    onClick = { onDispatch(EquityCalculatorAction.CalculateEquity) },
                    modifier = Modifier.padding(top = 6.dp, bottom = inset),
                    loading = state.isCalculating
                ) {
                    if (state.isCalculating) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = Velvet.Inkwell, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Calculate, null, Modifier.size(21.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(if (state.isCalculating) Res.string.calculating else Res.string.calculate),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    EquityCardPicker(state, onDispatch)
}

@Preview(name = "Equity • Empty", widthDp = 360, heightDp = 700)
@Composable
private fun EquityEmptyPreview() = EquityPreview(EquityCalculatorState())

@Preview(name = "Equity • River", widthDp = 320, heightDp = 560)
@Composable
private fun EquityRiverPreview() = EquityPreview(
    EquityCalculatorState(
        boardCards = persistentListOf(
            Card(CardSuit.HEARTS, "10", 10),
            Card(CardSuit.CLUBS, "7", 7),
            Card(CardSuit.SPADES, "Q", 12),
            Card(CardSuit.DIAMONDS, "4", 4),
            Card(CardSuit.HEARTS, "K", 13)
        ),
        heroCard = persistentListOf(Card(CardSuit.SPADES, "A", 14), Card(CardSuit.HEARTS, "A", 14)),
        villainCard = persistentListOf(Card(CardSuit.CLUBS, "K", 13), Card(CardSuit.DIAMONDS, "K", 13)),
        results = HandResults.fromCounts(0, 50000, 0, boardComplete = true)
    )
)

@Preview(name = "Equity • Flop", widthDp = 390, heightDp = 740)
@Composable
private fun EquityFlopPreview() = EquityPreview(
    EquityCalculatorState(
        boardCards = persistentListOf(Card(CardSuit.HEARTS, "10", 10), Card(CardSuit.CLUBS, "7", 7), Card(CardSuit.SPADES, "Q", 12), null, null),
        heroCard = persistentListOf(Card(CardSuit.SPADES, "A", 14), Card(CardSuit.HEARTS, "A", 14)),
        villainCard = persistentListOf(Card(CardSuit.CLUBS, "K", 13), Card(CardSuit.DIAMONDS, "J", 11)),
        results = HandResults.fromCounts(31640, 18210, 150, boardComplete = false)
    )
)

@Composable
private fun EquityPreview(state: EquityCalculatorState) = SurfacePreview {
    CardsLayout(CardsTab.EQUITY, onSelect = {}) {
        EquityCalculatorContent(state, onDispatch = {})
    }
}
