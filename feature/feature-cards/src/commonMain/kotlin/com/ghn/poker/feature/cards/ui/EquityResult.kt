package com.ghn.poker.feature.cards.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.poker.core.ui.components.Velvet
import com.ghn.poker.feature.cards.presentation.HandStatus
import com.ghn.poker.feature.cards.presentation.PlayerResult
import gizmopoker.feature.feature_cards.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun ResultOdds(result: PlayerResult, accent: Color) {
    val win = stringResource(Res.string.win_chance, "${result.winPercent}%")
    val tie = stringResource(Res.string.tie_chance, "${result.tiePercent}%")
    val split = result.status == HandStatus.SPLIT
    val detail = when {
        split -> stringResource(Res.string.tie_chance_label)
        result.tiePercent == "0" -> stringResource(Res.string.win_chance_label)
        else -> tie
    }
    Column(
        Modifier.clearAndSetSemantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = "$win, $tie"
        }
    ) {
        Text(
            if (split) "${result.tiePercent}%" else "${result.winPercent}%",
            color = accent,
            fontWeight = FontWeight.Bold,
            autoSize = TextAutoSize.StepBased(12.sp, 24.sp),
            maxLines = 1
        )
        Text(detail, color = Velvet.Mist, autoSize = TextAutoSize.StepBased(10.sp, 12.sp), maxLines = 1)
    }
}

@Composable
internal fun ResultChip(result: PlayerResult, accent: Color, chip: @Composable () -> Unit) {
    val label = when (result.status) {
        HandStatus.WINNER -> Res.string.winner
        HandStatus.FAVORITE -> Res.string.favorite
        HandStatus.SPLIT -> Res.string.split
        HandStatus.EVEN -> Res.string.even
        HandStatus.BEHIND -> null
    }
    val emoji = when (result.status) {
        HandStatus.WINNER -> "😂"
        HandStatus.FAVORITE -> "😄"
        HandStatus.BEHIND -> "😢"
        HandStatus.SPLIT, HandStatus.EVEN -> "🤝"
    }
    val preview = LocalInspectionMode.current
    val reveal = remember(result) { Animatable(if (preview) 1f else 0f) }
    LaunchedEffect(reveal) {
        if (!preview) reveal.animateTo(1f, tween(1500, easing = LinearEasing))
    }
    Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.offset(y = if (label == null) 0.dp else (-6).dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.requiredSize(60.dp).drawBehind {
                    val stroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(accent, alpha = .18f, style = stroke)
                    val progress = (reveal.value * 2).coerceAtMost(1f)
                    val fraction = if (result.status == HandStatus.SPLIT) 1f else result.winFraction
                    drawArc(accent, -90f, 360f * progress * fraction, false, style = stroke)
                },
                contentAlignment = Alignment.Center
            ) {
                chip()
            }
            if (!preview) {
                Box(
                    Modifier.size(35.dp).clearAndSetSemantics {}.graphicsLayer {
                        val t = reveal.value
                        val pop = sin(t * PI.toFloat())
                        alpha = (pop * 4f).coerceIn(0f, 1f)
                        scaleX = .95f + .35f * pop
                        scaleY = scaleX
                        rotationZ = 12f * sin(t * 2f * PI.toFloat())
                    }.background(Velvet.Inkwell, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, autoSize = TextAutoSize.StepBased(12.sp, 26.sp), maxLines = 1)
                }
            }
        }
        if (label != null) {
            Box(
                Modifier.offset(y = 24.dp).requiredWidth(62.dp)
                    .background(Velvet.Gold, CircleShape).padding(horizontal = 4.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(label),
                    color = Velvet.Inkwell,
                    fontWeight = FontWeight.Bold,
                    autoSize = TextAutoSize.StepBased(8.sp, 11.sp),
                    lineHeight = 13.sp,
                    maxLines = 1
                )
            }
        }
    }
}
