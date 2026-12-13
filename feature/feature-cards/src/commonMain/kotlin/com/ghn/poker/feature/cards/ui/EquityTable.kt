package com.ghn.poker.feature.cards.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.gizmodb.common.models.Card
import com.ghn.gizmodb.common.models.CardSuit
import com.ghn.poker.core.ui.components.Velvet.Gold
import com.ghn.poker.core.ui.components.Velvet.Inkwell
import com.ghn.poker.core.ui.components.Velvet.Ivory
import com.ghn.poker.core.ui.components.Velvet.Mist
import com.ghn.poker.core.ui.components.VelvetSectionTitle
import com.ghn.poker.feature.cards.presentation.CardRowType
import com.ghn.poker.feature.cards.presentation.model.drawable
import gizmopoker.feature.feature_cards.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val Rose = Color(0xFFFFA18F)
private val PanelShape = RoundedCornerShape(20.dp)

@Composable
internal fun EquityTable(
    board: List<Card?>,
    hero: List<Card?>,
    villain: List<Card?>,
    compact: Boolean,
    onPick: (CardRowType, Int) -> Unit
) {
    val title = stringResource(Res.string.community_cards)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        VelvetSectionTitle(title, Modifier.weight(1f).padding(end = 10.dp))
        Text(stringResource(Res.string.board_optional), color = Mist, fontSize = 13.sp)
    }
    Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
    val gap = 8.dp
    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
        board.forEachIndexed { index, card ->
            EquitySlot(card, title, index, Gold, Modifier.weight(1f)) { onPick(CardRowType.BOARD, index) }
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = if (compact) 4.dp else 8.dp)) {
        val cardWidth = (maxWidth - gap * 4) / 5
        Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                val line = Modifier.weight(1f).height(1.dp).background(Gold.copy(.32f))
                Spacer(line)
                Street(stringResource(Res.string.flop), Modifier.padding(horizontal = 10.dp))
                Spacer(line)
            }
            Street(stringResource(Res.string.turn), Modifier.width(cardWidth))
            Street(stringResource(Res.string.river), Modifier.width(cardWidth))
        }
    }
    Spacer(Modifier.height(if (compact) 14.dp else 24.dp))
    PlayerHand(CardRowType.HERO, hero, compact, onPick)
    Spacer(Modifier.height(if (compact) 10.dp else 14.dp))
    PlayerHand(CardRowType.VILLAIN, villain, compact, onPick)
}

@Composable
private fun Street(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier,
        color = Gold,
        textAlign = TextAlign.Center,
        autoSize = TextAutoSize.StepBased(8.sp, 10.sp),
        lineHeight = 14.sp,
        letterSpacing = 1.4.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1
    )
}

@Composable
private fun PlayerHand(type: CardRowType, cards: List<Card?>, compact: Boolean, onPick: (CardRowType, Int) -> Unit) {
    val hero = type == CardRowType.HERO
    val accent = if (hero) Gold else Rose
    val name = stringResource(if (hero) Res.string.hero_title else Res.string.villain_title)
    Row(
        Modifier.fillMaxWidth().clip(PanelShape).background(Inkwell)
            .drawBehind {
                val origin = Offset(40.dp.toPx(), center.y)
                drawCircle(Brush.radialGradient(listOf(accent.copy(.19f), Color.Transparent), origin, size.height), size.height, origin)
                for (radius in listOf(31.dp, 34.dp)) {
                    drawCircle(accent, radius.toPx(), origin, .12f, style = Stroke(1.dp.toPx()))
                }
            }
            .border(1.dp, accent.copy(.26f), PanelShape)
            .padding(horizontal = 14.dp, vertical = if (compact) 9.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayerChip(if (hero) CardSuit.SPADES else CardSuit.HEARTS, accent)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(
                name,
                color = Ivory,
                fontFamily = FontFamily.Serif,
                autoSize = TextAutoSize.StepBased(14.sp, 21.sp),
                maxLines = 1
            )
            Text(
                stringResource(if (hero) Res.string.your_hand else Res.string.opponent),
                color = Mist,
                autoSize = TextAutoSize.StepBased(10.sp, 13.sp),
                maxLines = 1
            )
        }
        Row(Modifier.fillMaxWidth(.59f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            cards.forEachIndexed { index, card ->
                EquitySlot(card, name, index, accent, Modifier.weight(1f)) { onPick(type, index) }
            }
        }
    }
}

@Composable
private fun PlayerChip(suit: CardSuit, accent: Color) {
    val enamel = if (suit == CardSuit.SPADES) Color(0xFF28231B) else Color(0xFF6C2628)
    val rim = Brush.linearGradient(listOf(accent, Ivory, accent, accent.copy(.52f), Ivory, accent))
    Box(
        Modifier.size(52.dp).shadow(5.dp, CircleShape)
            .background(rim, CircleShape)
            .drawBehind {
                val radius = size.width / 2
                drawCircle(Brush.linearGradient(listOf(enamel, Color(0xFF14100F), enamel)), radius - 1.dp.toPx())
                repeat(8) { edge ->
                    rotate(45f * edge) {
                        drawLine(rim, Offset(center.x, 0f), Offset(center.x, 6.dp.toPx()), 8.dp.toPx())
                        rotate(22.5f) {
                            drawCircle(accent, .9.dp.toPx(), Offset(center.x, 3.5.dp.toPx()))
                        }
                    }
                }
                drawCircle(rim, radius - 6.dp.toPx(), style = Stroke(1.dp.toPx()))
                drawCircle(accent, radius - 8.dp.toPx(), alpha = .55f, style = Stroke(.6.dp.toPx()))
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(suit.drawable), null, Modifier.size(26.dp), tint = accent)
    }
}

@Composable
private fun EquitySlot(card: Card?, row: String, index: Int, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    val description = if (card == null) {
        stringResource(Res.string.empty_slot, row, index + 1)
    } else {
        stringResource(Res.string.filled_slot, row, index + 1, card.name, card.suit.name.lowercase())
    }
    AnimatedContent(
        targetState = card,
        modifier = modifier.aspectRatio(EQUITY_CARD_RATIO).clip(EquityCardShape)
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description },
        transitionSpec = {
            (fadeIn(tween(170)) + scaleIn(tween(240), initialScale = .84f)) togetherWith fadeOut(tween(100))
        },
        label = "Deal card"
    ) { face ->
        if (face == null) {
            Box(
                Modifier.fillMaxSize().background(Color(0xFF0B302B))
                    .border(1.dp, accent.copy(.55f), EquityCardShape)
                    .drawBehind {
                        val step = 12.dp.toPx()
                        var x = -size.height
                        while (x < size.width) {
                            drawLine(accent.copy(.06f), Offset(x, 0f), Offset(x + size.height, size.height))
                            drawLine(accent.copy(.06f), Offset(x, size.height), Offset(x + size.height, 0f))
                            x += step
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, null, Modifier.size(24.dp), tint = accent)
            }
        } else {
            CardFace(face)
        }
    }
}
