package com.ghn.poker.feature.cards.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.gizmodb.common.models.Card
import com.ghn.gizmodb.common.models.CardSuit
import com.ghn.poker.core.ui.components.AnimatedBottomSheet
import com.ghn.poker.core.ui.components.Velvet
import com.ghn.poker.core.ui.preview.SurfacePreview
import com.ghn.poker.feature.cards.presentation.CardRowType
import com.ghn.poker.feature.cards.presentation.EquityCalculatorAction
import com.ghn.poker.feature.cards.presentation.EquityCalculatorState
import com.ghn.poker.feature.cards.presentation.SelectorInfo
import com.ghn.poker.feature.cards.presentation.model.color
import com.ghn.poker.feature.cards.presentation.model.drawable
import gizmopoker.feature.feature_cards.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val SheetGreen = Color(0xFF0A372F)
private val SuitShape = RoundedCornerShape(14.dp)

@Composable
internal fun EquityCardPicker(state: EquityCalculatorState, onDispatch: (EquityCalculatorAction) -> Unit) {
    AnimatedBottomSheet(
        isVisible = state.showBottomSheet,
        onDismissRequest = { onDispatch(EquityCalculatorAction.BottomSheetClose) },
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = SheetGreen,
        contentColor = Velvet.Ivory,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Velvet.Gold.copy(.55f)) }
    ) {
        PickerContent(state, onDispatch)
    }
}

@Composable
private fun PickerContent(state: EquityCalculatorState, onDispatch: (EquityCalculatorAction) -> Unit) {
    val selected = state.selectorInfo?.selectedCard
    val cards = state.sheetDisplayCards
    val initialIndex = cards.indexOfFirst { it.card == selected }
    val scroll = rememberLazyListState(initialFirstVisibleItemIndex = (initialIndex - 1).coerceAtLeast(0))
    Column(
        Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(SheetGreen, Velvet.Inkwell)))
            .verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(Res.string.pick_a_suit), color = Velvet.Ivory, style = Velvet.FeatureTitle)
        Row(
            Modifier.padding(horizontal = 20.dp, vertical = 16.dp).fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CardSuit.entries.forEach { suit ->
                SuitButton(suit, suit == state.selectedSuit, Modifier.weight(1f)) {
                    onDispatch(EquityCalculatorAction.UpdateSuit(suit))
                }
            }
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            state = scroll,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(cards, key = { it.card.value }) { item ->
                val chosen = item.card == selected
                PickerCard(item.card, chosen, enabled = !item.disabled) {
                    onDispatch(EquityCalculatorAction.OnCardSelected(item.card))
                }
            }
        }
        ConfirmCard(selected) { onDispatch(EquityCalculatorAction.OnConfirmSelected) }
    }
}

@Composable
private fun SuitButton(suit: CardSuit, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val red = suit == CardSuit.HEARTS || suit == CardSuit.DIAMONDS
    val fill by animateColorAsState(if (selected) Velvet.Gold else Velvet.Inkwell, tween(160))
    val tint = when {
        selected -> suit.color
        red -> Color(0xFFFFA18F)
        else -> Velvet.Ivory
    }
    Box(
        modifier.height(54.dp).clip(SuitShape).background(fill).border(1.dp, Velvet.Hairline, SuitShape)
            .selectable(selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(suit.drawable), suit.label(), Modifier.size(32.dp), tint = tint)
    }
}

@Composable
private fun PickerCard(card: Card, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val lift by animateDpAsState(if (selected) 7.dp else 0.dp, tween(180))
    val description = stringResource(Res.string.card_description, card.name, card.suit.label())
    val shape = RoundedCornerShape(13.dp)
    CardFace(
        card,
        Modifier.offset(y = -lift).clip(shape)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description }
            .border(2.dp, if (selected) Velvet.Gold else Color.Transparent, shape)
            .padding(4.dp).width(56.dp)
            .alpha(if (enabled || selected) 1f else .32f)
    )
}

@Composable
private fun ConfirmCard(selected: Card?, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val gold = Brush.horizontalGradient(listOf(Color(0xFFE4B56E), Color(0xFFFFE4AD), Color(0xFFE6B979)))
    Button(
        modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth().heightIn(min = 52.dp)
            .background(gold, shape, alpha = if (selected == null) .18f else 1f),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = Velvet.Inkwell,
            disabledContentColor = Velvet.Mist
        ),
        enabled = selected != null,
        onClick = onClick
    ) {
        Text(stringResource(Res.string.confirm), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        if (selected != null) {
            Spacer(Modifier.width(8.dp))
            Text(selected.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = selected.suit.color)
            Icon(painterResource(selected.suit.drawable), selected.suit.label(), Modifier.size(20.dp), tint = selected.suit.color)
        }
    }
}

@Composable
private fun CardSuit.label() = stringResource(
    when (this) {
        CardSuit.HEARTS -> Res.string.suit_hearts
        CardSuit.DIAMONDS -> Res.string.suit_diamonds
        CardSuit.SPADES -> Res.string.suit_spades
        CardSuit.CLUBS -> Res.string.suit_clubs
    }
)

@Preview(name = "Equity • Card picker", widthDp = 360)
@Composable
private fun EquityCardPickerPreview() = SurfacePreview {
    val state = EquityCalculatorState()
    PickerContent(
        state.copy(
            deck = state.deck.replacingAt(7, state.deck[7].copy(disabled = true)),
            selectorInfo = SelectorInfo(CardRowType.HERO, 0, Card(CardSuit.HEARTS, "10", 10))
        ),
        onDispatch = {}
    )
}
