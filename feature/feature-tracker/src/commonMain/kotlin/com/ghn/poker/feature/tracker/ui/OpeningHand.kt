package com.ghn.poker.feature.tracker.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.ghn.poker.core.ui.components.Velvet.Gold
import com.ghn.poker.core.ui.components.Velvet.Ivory
import gizmopoker.core.core_resources.generated.resources.Res
import gizmopoker.core.core_resources.generated.resources.velvet_chip_base
import gizmopoker.core.core_resources.generated.resources.velvet_chip_middle
import gizmopoker.core.core_resources.generated.resources.velvet_chip_top
import org.jetbrains.compose.resources.imageResource
import kotlin.math.PI
import kotlin.math.sin

@Composable
private fun chipImages() = listOf(
    imageResource(Res.drawable.velvet_chip_base),
    imageResource(Res.drawable.velvet_chip_middle),
    imageResource(Res.drawable.velvet_chip_top)
)

@Composable
internal fun ChipStack(modifier: Modifier) {
    val chips = chipImages()
    Canvas(modifier) {
        translate(center.x, center.y) {
            scale(size.width / 246f, Offset.Zero) { drawChips(chips) }
        }
    }
}

private fun DrawScope.drawChips(chips: List<ImageBitmap>) {
    chips.forEachIndexed { index, chip ->
        drawImage(
            chip,
            dstOffset = IntOffset(if (index == 1) -120 else -109, -70 - index * 25),
            dstSize = IntSize(224, 228),
            filterQuality = FilterQuality.Medium
        )
    }
}

@Composable
internal fun OpeningHand(modifier: Modifier) {
    val chips = chipImages()
    val preview = LocalInspectionMode.current
    val time = remember { Animatable(if (preview) 1f else 0f) }
    LaunchedEffect(Unit) { time.animateTo(1f, tween(1000, easing = LinearEasing)) }

    Canvas(modifier.fillMaxWidth().aspectRatio(390f / 302f)) {
        val deal = settle(time.value / .68f)
        val stack = settle((time.value - .19f) / .59f)
        translate(center.x, center.y) {
            scale(size.width / 390f, Offset.Zero) {
                val rail = Offset(0f, -256f)
                for (radius in listOf(309f, 314f, 317f)) {
                    drawCircle(Gold, radius, rail, .34f, style = Stroke(if (radius == 314f) 1.4f else .6f))
                }
                drawCircle(
                    Gold,
                    332f,
                    rail,
                    .3f,
                    style = Stroke(.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.5f, 6f)))
                )
                scale(1f, .32f, Offset(0f, 82f)) {
                    val shadow = Brush.radialGradient(listOf(Color.Black, Color.Transparent), Offset(0f, 82f), 170f)
                    drawCircle(shadow, 170f, Offset(0f, 82f), .65f)
                }
                scale(.77f + .23f * deal, Offset.Zero) {
                    translate(-52 * deal, 5 - 20 * deal) {
                        rotate(-17 * deal, Offset.Zero) { drawAce(heart = true) }
                    }
                    translate(17 * deal, 10 - 36 * deal) {
                        rotate(10 * deal, Offset.Zero) { drawAce(heart = false) }
                    }
                }
                translate(78 + 65 * (1 - stack), 59 + 35 * (1 - stack)) {
                    scale(.62f * stack, Offset.Zero) { drawChips(chips) }
                }
                val sparkle = sin(PI * settle((time.value - .38f) / .62f)).toFloat()
                star(-139f, -58f, 5f + 4f * sparkle)
                star(132f, -75f, 4f + 2f * sparkle)
                star(118f, -46f, 2.5f)
                star(-104f, 74f, 3f)
            }
        }
    }
}

private fun settle(progress: Float): Float {
    val left = 1 - progress.coerceIn(0f, 1f)
    return 1 - left * left * left * left
}

private fun DrawScope.star(x: Float, y: Float, radius: Float) {
    val point = Offset(x, y)
    val glow = Brush.radialGradient(listOf(Gold, Color.Transparent), point, radius * 5)
    drawCircle(glow, radius * 5, point, .44f)
    drawPath(
        Path().apply {
            moveTo(x, y - radius * 1.4f)
            quadraticTo(x, y, x + radius, y)
            quadraticTo(x, y, x, y + radius * 1.4f)
            quadraticTo(x, y, x - radius, y)
            quadraticTo(x, y, x, y - radius * 1.4f)
        },
        Ivory
    )
}

// The card and its indices share a fixed drawing space so the fan scales as one piece.
private fun DrawScope.drawAce(heart: Boolean) {
    val ink = if (heart) Color(0xFFAF3736) else Color(0xFF132926)
    val card = Size(128f, 182f)
    val corner = CornerRadius(10f)
    for (i in 1..8) {
        val margin = i.toFloat()
        drawRoundRect(Color(0x07000000), Offset(-66 - margin, -86 - margin), Size(128 + 2 * margin, 182 + 2 * margin), corner)
    }
    drawRoundRect(Color(0xFFB99057), Offset(-64f, -89f), card, corner)
    val paper = Brush.linearGradient(listOf(Color.White, Ivory, Gold), Offset(-30f, -84f), Offset(80f, 120f))
    drawRoundRect(paper, Offset(-64f, -91f), card, corner)
    drawRoundRect(Color(0xFFCCAB72), Offset(-59f, -86f), Size(118f, 172f), CornerRadius(7f), style = Stroke(.8f))
    val suit = Path().apply {
        moveTo(0f, -38f)
        cubicTo(10f, -23f, 33f, -13f, 33f, 6f)
        cubicTo(33f, 25f, 12f, 30f, 3f, 16f)
        if (heart) {
            quadraticTo(0f, 12f, -3f, 16f)
        } else {
            quadraticTo(4f, 29f, 15f, 34f)
            lineTo(-15f, 34f)
            quadraticTo(-4f, 29f, -3f, 16f)
        }
        cubicTo(-12f, 30f, -33f, 25f, -33f, 6f)
        cubicTo(-33f, -13f, -10f, -23f, 0f, -38f)
    }
    val rotation = if (heart) 180f else 0f
    rotate(rotation, Offset.Zero) { drawPath(suit, ink) }
    repeat(2) { index ->
        rotate(index * 180f, Offset.Zero) {
            translate(-46f, -68f) {
                drawLine(ink, Offset(-7f, 8f), Offset(0f, -10f), 1.7f)
                drawLine(ink, Offset(0f, -10f), Offset(7f, 8f), 3f)
                drawLine(ink, Offset(-5f, 2f), Offset(5f, 2f), 1.6f)
                drawLine(ink, Offset(-10f, 8f), Offset(-4f, 8f), 1.6f)
                drawLine(ink, Offset(3f, 8f), Offset(10f, 8f), 1.6f)
                translate(0f, 21f) {
                    rotate(rotation, Offset.Zero) { scale(.22f, Offset.Zero) { drawPath(suit, ink) } }
                }
            }
        }
    }
}
