package com.ghn.poker.feature.cards.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.poker.core.ui.components.Velvet
import com.ghn.poker.core.ui.components.VelvetHeader
import com.ghn.poker.core.ui.components.VelvetSurface
import gizmopoker.feature.feature_cards.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal enum class CardsTab(val title: StringResource) {
    FIVE_CARD(Res.string.five_card),
    HOLD_EM(Res.string.hold_em_game),
    EQUITY(Res.string.equity)
}

@Composable
fun CardsScreen() {
    var tab by remember { mutableStateOf(CardsTab.FIVE_CARD) }
    CardsLayout(tab, onSelect = { tab = it }) {
        when (tab) {
            CardsTab.FIVE_CARD -> FiveCardGame()
            CardsTab.HOLD_EM -> HoldemGame()
            CardsTab.EQUITY -> EquityCalculator()
        }
    }
}

@Composable
internal fun CardsLayout(tab: CardsTab, onSelect: (CardsTab) -> Unit, content: @Composable () -> Unit) {
    VelvetSurface {
        VelvetHeader(stringResource(Res.string.poker_trainer))
        Row(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth()
                .background(Velvet.Inkwell, RoundedCornerShape(16.dp))
                .border(1.dp, Velvet.Hairline, RoundedCornerShape(16.dp))
                .selectableGroup().padding(4.dp)
        ) {
            CardsTab.entries.forEach { item ->
                val selected = item == tab
                val fill by animateColorAsState(if (selected) Velvet.Gold else Color.Transparent, tween(180))
                val ink by animateColorAsState(if (selected) Velvet.Inkwell else Velvet.Mist, tween(180))
                Box(
                    Modifier.weight(if (item == CardsTab.HOLD_EM) 1.25f else 1f)
                        .clip(RoundedCornerShape(12.dp)).background(fill)
                        .selectable(selected, role = Role.Tab, onClick = { onSelect(item) })
                        .heightIn(min = 40.dp).padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stringResource(item.title),
                        color = ink,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(10.sp, 14.sp)
                    )
                }
            }
        }
        if (tab == CardsTab.EQUITY) {
            content()
        } else {
            Box(Modifier.padding(top = 8.dp).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                content()
            }
        }
    }
}
