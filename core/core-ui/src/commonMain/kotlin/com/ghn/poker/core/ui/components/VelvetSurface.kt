package com.ghn.poker.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gizmopoker.core.core_resources.generated.resources.Res
import gizmopoker.core.core_resources.generated.resources.app_name
import gizmopoker.core.core_resources.generated.resources.velvet_felt
import gizmopoker.core.core_resources.generated.resources.velvet_wordmark
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

object Velvet {
    val Gold = Color(0xFFF4D497)
    val Ivory = Color(0xFFFFF5DF)
    val Mist = Color(0xFFB2C7BF)
    val Inkwell = Color(0xFF071B19)
    val Hairline = Color(0x20F4D497)

    val FeatureTitle = TextStyle(fontFamily = FontFamily.Serif, fontSize = 20.sp, lineHeight = 24.sp)
    val ControlSize = TextAutoSize.StepBased(12.sp, 15.sp)
}

@Composable
fun VelvetSurface(centerGlow: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val felt = imageResource(Res.drawable.velvet_felt)
    Box(
        Modifier.fillMaxSize().drawWithCache {
            val glow = Brush.radialGradient(
                listOf(Color(0xFF10604C), Color(0xFF073E34), Color(0xFF032622), Color(0xFF021413)),
                center = Offset(size.width * .47f, if (centerGlow) size.height * .34f else 0f),
                radius = 580.dp.toPx()
            )
            val grain = ShaderBrush(ImageShader(felt, TileMode.Repeated, TileMode.Repeated))
            onDrawBehind {
                drawRect(glow)
                drawRect(grain, alpha = .048f)
            }
        },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxSize().statusBarsPadding().displayCutoutPadding(),
            content = content
        )
    }
}

@Composable
fun VelvetHeader(title: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            title,
            Modifier.weight(1f).semantics { heading() },
            color = Velvet.Ivory,
            fontFamily = FontFamily.Serif,
            autoSize = TextAutoSize.StepBased(17.sp, 22.sp),
            maxLines = 1
        )
        Image(
            painterResource(Res.drawable.velvet_wordmark),
            stringResource(Res.string.app_name),
            Modifier.width(90.dp).aspectRatio(2.54f)
        )
    }
}

@Composable
fun VelvetSectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        title,
        modifier.semantics { heading() },
        color = Velvet.Ivory,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 22.sp
    )
}
