package com.ghn.poker.feature.cards.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ghn.gizmodb.common.models.Card
import com.ghn.gizmodb.common.models.CardSuit
import com.ghn.poker.core.ui.components.Velvet.Inkwell
import com.ghn.poker.core.ui.preview.SurfacePreview
import com.ghn.poker.feature.cards.presentation.model.color
import com.ghn.poker.feature.cards.presentation.model.drawable
import org.jetbrains.compose.resources.painterResource

internal val EquityCardShape = RoundedCornerShape(9.dp)
internal const val EQUITY_CARD_RATIO = .71f

@Composable
internal fun CardFace(card: Card, modifier: Modifier = Modifier) {
    val ink = card.suit.color
    BoxWithConstraints(
        modifier.aspectRatio(EQUITY_CARD_RATIO)
            .background(Brush.linearGradient(listOf(Color.White, Color(0xFFFFF5E2))), EquityCardShape)
            .border(1.dp, Color(0xFFE2CDA7), EquityCardShape)
    ) {
        // Keep the indices proportional to the printed face, including at large system font scales.
        val rankSize = with(LocalDensity.current) { (maxWidth * .27f).toSp() }
        // Match the heart's visible height across vectors with different amounts of padding.
        val suitSize = when (card.suit) {
            CardSuit.HEARTS -> .405f
            CardSuit.DIAMONDS -> .27f
            CardSuit.SPADES, CardSuit.CLUBS -> .305f
        }
        Icon(painterResource(card.suit.drawable), null, Modifier.align(Alignment.Center).fillMaxSize(suitSize), tint = ink)
        repeat(2) { corner ->
            Text(
                card.name,
                Modifier.align(if (corner == 0) Alignment.TopStart else Alignment.BottomEnd)
                    .rotate(corner * 180f).padding(horizontal = 4.dp, vertical = 2.dp),
                color = ink,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = rankSize,
                lineHeight = 1.em,
                maxLines = 1
            )
        }
    }
}

@Preview(name = "Equity • Card faces")
@Composable
private fun CardFacePreview() = SurfacePreview {
    Row(Modifier.background(Inkwell).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val size = Modifier.width(60.dp)
        CardFace(Card(CardSuit.HEARTS, "10", 10), size)
        CardFace(Card(CardSuit.SPADES, "A", 14), size)
        CardFace(Card(CardSuit.DIAMONDS, "4", 4), size)
        CardFace(Card(CardSuit.CLUBS, "Q", 12), size)
    }
}
