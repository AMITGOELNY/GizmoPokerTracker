package com.ghn.poker.feature.auth.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.ghn.poker.core.ui.preview.PHONE_HEIGHT
import com.ghn.poker.core.ui.preview.PHONE_WIDTH
import com.ghn.poker.core.ui.preview.PreviewDevices
import gizmopoker.core.core_resources.generated.resources.app_name
import gizmopoker.core.core_resources.generated.resources.velvet_chip_base
import gizmopoker.core.core_resources.generated.resources.velvet_chip_middle
import gizmopoker.core.core_resources.generated.resources.velvet_chip_top
import gizmopoker.core.core_resources.generated.resources.velvet_felt
import gizmopoker.core.core_resources.generated.resources.velvet_wordmark
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import gizmopoker.core.core_resources.generated.resources.Res as CoreRes

internal val Champagne = Color(0xFFECC889)
internal const val LIFT_START = 1220
internal const val LIFT_END = 2040
internal const val FORM_START = LIFT_END - 260
internal const val ROW_STAGGER = 44
internal const val ROW_DURATION = 320
internal const val LAUNCH_END = FORM_START + 5f * ROW_STAGGER + ROW_DURATION

// Pause on the complete lockup until the session check resolves. On a warm return
// from registration or sign-out we start at the final frame.
@Composable
internal fun rememberLaunchTime(launching: Boolean, onSplashFinished: () -> Unit): State<Float> {
    val clock = remember { Animatable(if (launching) 0f else LAUNCH_END) }
    val onFinished = rememberUpdatedState(onSplashFinished)
    LaunchedEffect(launching) {
        val end = if (launching) LIFT_START.toFloat() else LAUNCH_END
        if (clock.value < end) {
            clock.animateTo(end, tween((end - clock.value).toInt(), easing = LinearEasing))
        }
        if (launching) onFinished.value()
    }
    return clock.asState()
}

internal fun Float.between(start: Int, end: Int) = ((this - start) / (end - start)).coerceIn(0f, 1f)

internal fun Float.easeOut(): Float {
    val remaining = 1f - this
    return 1f - remaining * remaining * remaining * remaining
}

// Zero velocity and acceleration at both ends, with no change of curve mid-lift.
internal fun Float.liftProgress(): Float {
    val u = between(LIFT_START, LIFT_END).toDouble()
    return (u * u * u * (10 + u * (6 * u - 15))).toFloat()
}

@Composable
internal fun VelvetBackground() {
    val felt = imageResource(CoreRes.drawable.velvet_felt)
    val keyboard = WindowInsets.ime
    Box(
        Modifier.fillMaxSize().drawWithCache {
            val unit = minOf(size.width / 390f, size.height / 650f, 1.35.dp.toPx())
            val glow = Brush.radialGradient(
                listOf(Color(0xFF11634F), Color(0xFF084539), Color(0xFF05312A), Color(0xFF031E1C), Color(0xFF021614)),
                center = Offset(size.width / 2 - 26 * unit, 117 * unit),
                radius = 640 * unit
            )
            val shade = Brush.verticalGradient(listOf(Color.Transparent, Color(0xA1000B09)), startY = size.height * .45f)
            val grain = ShaderBrush(ImageShader(felt, TileMode.Repeated, TileMode.Repeated))
            val dotted = Stroke(1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 6f)))
            val center = Offset(0f, -87f)
            onDrawBehind {
                drawRect(glow)
                drawRect(shade)
                drawRect(grain, alpha = .048f)
                // Keep the gold rules above the wordmark when the keyboard compresses the header.
                val available = size.height - keyboard.getBottom(this)
                val lift = (400.dp.toPx() + 350 * unit - available).coerceAtLeast(0f)
                translate(size.width / 2, -lift) {
                    scale(unit, pivot = Offset.Zero) {
                        drawCircle(Champagne, 328f, center, alpha = .35f, style = Stroke(.75f))
                        drawCircle(Champagne, 334f, center, alpha = .45f, style = Stroke(1.5f))
                        drawCircle(Champagne, 339f, center, alpha = .22f, style = Stroke(.7f))
                        drawCircle(Champagne, 358f, center, alpha = .22f, style = dotted)
                        for (i in -4..4) {
                            val a = i * .24f
                            drawStar(334 * sin(a), 334 * cos(a) - 87, 6f, Champagne)
                        }
                    }
                }
            }
        }
    )
}

private fun GraphicsLayerScope.positionArtwork(
    viewportHeight: Dp,
    progress: Float,
    splashOffset: Float,
    headerY: Float,
    splashScale: Float,
    headerScale: Float
) {
    val splash = minOf(size.width / 390f, viewportHeight.toPx() / 750f, 1.2.dp.toPx())
    val header = size.height / 356f
    val startY = viewportHeight.toPx() / 2 + splashOffset * splash
    translationY = lerp(startY, headerY * header, progress) - size.height / 2
    scaleX = lerp(splashScale * splash, headerScale * header, progress) / density
    scaleY = scaleX
}

// Stop recording the chip artwork once the last sparkle settles. The lift only
// changes the two layers' transforms, keeping subpixel positions throughout.
@Composable
internal fun VelvetHeader(time: State<Float>, viewportHeight: Dp, modifier: Modifier) {
    val chips = listOf(
        imageResource(CoreRes.drawable.velvet_chip_base),
        imageResource(CoreRes.drawable.velvet_chip_middle),
        imageResource(CoreRes.drawable.velvet_chip_top)
    )
    val wordmark = imageResource(CoreRes.drawable.velvet_wordmark)
    val name = stringResource(CoreRes.string.app_name)
    val entryTime = remember(time) {
        derivedStateOf { time.value.coerceAtMost(LIFT_START.toFloat()) }
    }
    Box(modifier.semantics { contentDescription = name }) {
        Canvas(
            Modifier.fillMaxSize().graphicsLayer {
                positionArtwork(
                    viewportHeight,
                    time.value.liftProgress(),
                    splashOffset = -102f,
                    headerY = 110f,
                    splashScale = 1.11f,
                    headerScale = .93f
                )
            }
        ) {
            translate(center.x, center.y) {
                scale(density, pivot = Offset.Zero) { drawStack(chips, entryTime.value) }
            }
        }
        Canvas(
            Modifier.fillMaxSize().graphicsLayer {
                val t = time.value
                val reveal = t.between(360, 1000)
                val overshoot = reveal - 1f
                val pop = 1f + 2.15f * overshoot * overshoot * overshoot + 1.15f * overshoot * overshoot
                positionArtwork(
                    viewportHeight,
                    t.liftProgress(),
                    splashOffset = 95 + 26 * (1 - reveal.easeOut()),
                    headerY = 274f,
                    splashScale = 1.22f * pop,
                    headerScale = 1f
                )
                alpha = (2 * reveal).coerceAtMost(1f)
            }
        ) {
            translate(center.x, center.y) {
                scale(density, pivot = Offset.Zero) {
                    drawImage(
                        wordmark,
                        dstOffset = IntOffset(-127, -50),
                        dstSize = IntSize(254, 100),
                        filterQuality = FilterQuality.Medium
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawStack(chips: List<ImageBitmap>, t: Float) {
    scale(1f, .35f, pivot = Offset(0f, 73f)) {
        drawCircle(
            Brush.radialGradient(listOf(Color.Black, Color.Transparent), Offset(0f, 73f), 130f),
            radius = 130f,
            center = Offset(0f, 73f),
            alpha = t.between(0, 400)
        )
    }
    chips.forEachIndexed { index, chip ->
        val start = index * 154
        val u = t.between(start, start + 510)
        if (u == 0f) return@forEachIndexed
        val fall = 1f - u.easeOut()
        val bounce = 8f * sin(u * PI * 3).toFloat() * sin(u * PI).toFloat()
        val x = if (index == 1) -8 - 80 * fall else 3 + 85 * fall
        translate(x, 38 - index * 25 - 280 * fall - bounce) {
            rotate(fall * 92f, Offset.Zero) {
                scale(1f, 1f - .36f * fall, Offset.Zero) {
                    drawImage(
                        chip,
                        dstOffset = IntOffset(-112, -108),
                        dstSize = IntSize(224, 228),
                        alpha = (u * 5).coerceAtMost(1f),
                        filterQuality = FilterQuality.Medium
                    )
                }
            }
        }
    }
    if (t in 690f..1190f) {
        val x = t.between(690, 1190) * 360 - 180
        val shine = Brush.linearGradient(
            listOf(Color.Transparent, Color(0x68FFFEEE), Color.Transparent),
            Offset(x - 47, -10f),
            Offset(x + 47, 18f)
        )
        rotate(-13f, Offset(3f, -12f)) {
            scale(.93f, .82f, Offset(3f, -12f)) {
                drawCircle(shine, 99f, Offset(3f, -12f))
            }
        }
    }
    fun sparkle(index: Int, x: Float, y: Float, radius: Float) {
        val start = 470 + index * 40
        val progress = t.between(start, start + 550)
        val intensity = sin(progress * PI).toFloat() + if (index < 4) .55f * progress else 0f
        if (intensity <= .001f) return
        val halo = Brush.radialGradient(listOf(Color(0x77FFCF69), Color.Transparent), Offset(x, y), radius * 2)
        drawCircle(halo, radius * 2, Offset(x, y), alpha = (intensity * 1.8f).coerceAtMost(1f))
        drawStar(x, y, radius * intensity, Color(0xFFFFF4CD))
    }
    sparkle(0, -120f, -37f, 12f)
    sparkle(1, 116f, 24f, 9f)
    sparkle(2, 97f, -86f, 5f)
    sparkle(3, -91f, 79f, 5f)
    sparkle(4, 82f, -56f, 16f)
    sparkle(5, -57f, 39f, 10f)
}

private fun DrawScope.drawStar(x: Float, y: Float, radius: Float, color: Color) {
    val star = Path().apply {
        moveTo(x, y - radius)
        quadraticTo(x, y, x + radius * .77f, y)
        quadraticTo(x, y, x, y + radius)
        quadraticTo(x, y, x - radius * .77f, y)
        quadraticTo(x, y, x, y - radius)
        close()
    }
    drawPath(star, color)
}

@Preview(name = "Chip entry", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun SplashChipsPreview() = AuthPreview(frame = 400f)

@PreviewDevices
@Composable
private fun SplashPreview() = AuthPreview(frame = LIFT_START.toFloat())

@Preview(name = "Mid-lift", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun SplashLiftPreview() = AuthPreview(frame = (LIFT_START + LIFT_END) / 2f)

@Preview(name = "Form reveal", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun SplashRevealPreview() = AuthPreview(frame = LIFT_END.toFloat())
