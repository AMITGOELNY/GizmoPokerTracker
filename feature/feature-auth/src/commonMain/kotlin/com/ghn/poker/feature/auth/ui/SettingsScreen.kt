package com.ghn.poker.feature.auth.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.poker.core.preferences.NewsPreferences
import com.ghn.poker.core.ui.components.Velvet.ControlSize
import com.ghn.poker.core.ui.components.Velvet.FeatureTitle
import com.ghn.poker.core.ui.components.Velvet.Gold
import com.ghn.poker.core.ui.components.Velvet.Hairline
import com.ghn.poker.core.ui.components.Velvet.Inkwell
import com.ghn.poker.core.ui.components.Velvet.Ivory
import com.ghn.poker.core.ui.components.Velvet.Mist
import com.ghn.poker.core.ui.components.VelvetHeader
import com.ghn.poker.core.ui.components.VelvetSectionTitle
import com.ghn.poker.core.ui.components.VelvetSurface
import com.ghn.poker.core.ui.preview.SurfacePreview
import gizmopoker.core.core_resources.generated.resources.velvet_chip_top
import gizmopoker.feature.feature_auth.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import gizmopoker.core.core_resources.generated.resources.Res as CoreRes

private const val APP_VERSION = "1.0"
private const val BUILD_NUMBER = "1"
private val Panel = RoundedCornerShape(20.dp)

@Composable
fun SettingsScreen(onSignOutClick: () -> Unit) {
    val preferences = koinInject<NewsPreferences>()
    val compact by preferences.compactLayout.collectAsState()
    SettingsScreenContent(compact, preferences::setCompactLayout, onSignOutClick)
}

@Composable
private fun SettingsScreenContent(compact: Boolean, onLayoutChange: (Boolean) -> Unit, onSignOutClick: () -> Unit) {
    var confirming by remember { mutableStateOf(false) }
    VelvetSurface {
        VelvetHeader(stringResource(Res.string.settings_title))
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 24.dp)
        ) {
            AppearanceCard()
            val sectionSpacing = Modifier.padding(top = 22.dp, bottom = 10.dp)
            VelvetSectionTitle(stringResource(Res.string.settings_news_layout), sectionSpacing)
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LayoutOption(compact = false, selected = !compact) { onLayoutChange(false) }
                LayoutOption(compact = true, selected = compact) { onLayoutChange(true) }
            }
            VelvetSectionTitle(stringResource(Res.string.settings_app_info), sectionSpacing)
            Column(Modifier.background(Inkwell, Panel).border(1.dp, Hairline, Panel).padding(horizontal = 18.dp)) {
                InfoRow(Icons.Outlined.Info, stringResource(Res.string.settings_version), APP_VERSION)
                HorizontalDivider(color = Hairline)
                InfoRow(Icons.Outlined.Layers, stringResource(Res.string.settings_build), BUILD_NUMBER)
            }
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier.fillMaxWidth().clip(Panel).clickable(role = Role.Button) { confirming = true }
                    .border(1.dp, Hairline, Panel).padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, Modifier.size(18.dp), tint = Gold)
                Text(stringResource(Res.string.settings_sign_out), color = Gold, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            containerColor = Inkwell,
            title = {
                Text(stringResource(Res.string.settings_confirm_sign_out), color = Ivory, style = FeatureTitle)
            },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    onSignOutClick()
                }) {
                    Text(stringResource(Res.string.settings_sign_out), color = Gold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) {
                    Text(stringResource(Res.string.settings_cancel), color = Mist)
                }
            }
        )
    }
}

@Composable
private fun AppearanceCard() {
    val preview = LocalInspectionMode.current
    val entrance = remember { Animatable(if (preview) 1f else 0f) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, tween(720)) }
    Box(
        Modifier.fillMaxWidth().clip(Panel)
            .background(Brush.linearGradient(listOf(Color(0xFF0B493D), Color(0xFF03201D), Color(0xFF17634F))))
            .border(1.dp, Gold.copy(.42f), Panel)
            .drawBehind {
                val center = Offset(size.width * .81f, size.height * .55f)
                val radius = size.width * .255f
                for (i in 0..2) {
                    drawCircle(Gold, radius + i * 4.dp.toPx(), center, .38f, style = Stroke(.75.dp.toPx()))
                }
                val dotted = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 6.dp.toPx()))
                drawCircle(Gold, radius + 23.dp.toPx(), center, .38f, style = Stroke(1.dp.toPx(), pathEffect = dotted))
            }
    ) {
        Image(
            painterResource(CoreRes.drawable.velvet_chip_top),
            null,
            Modifier.align(Alignment.CenterEnd).fillMaxWidth(.38f).aspectRatio(1f)
                .graphicsLayer {
                    rotationZ = 28f * (entrance.value - 1)
                    translationX = size.width * (.02f + .56f * (1 - entrance.value))
                    translationY = size.height * .02f
                }
        )
        Column(Modifier.fillMaxWidth(.58f).padding(start = 20.dp, top = 22.dp, bottom = 22.dp)) {
            Text(
                stringResource(Res.string.settings_appearance).uppercase(),
                color = Gold,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
            Text(
                stringResource(Res.string.settings_theme),
                Modifier.padding(top = 6.dp, bottom = 12.dp),
                style = FeatureTitle,
                autoSize = TextAutoSize.StepBased(14.sp, FeatureTitle.fontSize),
                maxLines = 1,
                color = Ivory
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.DarkMode, null, Modifier.size(15.dp), tint = Gold)
                Text(stringResource(Res.string.settings_dark_mode), color = Mist, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun RowScope.LayoutOption(compact: Boolean, selected: Boolean, onClick: () -> Unit) {
    val accent by animateColorAsState(if (selected) Gold else Mist, label = "Layout accent")
    val background by animateColorAsState(if (selected) Color(0xFF103D32) else Inkwell, label = "Layout background")
    Column(
        Modifier.weight(1f).clip(Panel).background(background)
            .border(1.dp, if (selected) Gold else Hairline, Panel)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.fillMaxWidth().height(53.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!compact) {
                Box(
                    Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(6.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF1A7460), Color(0xFF062621))))
                ) {
                    Image(
                        painterResource(CoreRes.drawable.velvet_chip_top),
                        null,
                        Modifier.align(Alignment.CenterEnd).padding(end = 8.dp).size(34.dp).graphicsLayer {
                            scaleX = 1.6f
                            scaleY = 1.6f
                        }
                    )
                    Spacer(Modifier.align(Alignment.BottomStart).padding(8.dp).fillMaxWidth(.44f).height(4.dp).background(Ivory, CircleShape))
                }
            }
            repeat(if (compact) 3 else 1) { row ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Spacer(Modifier.fillMaxWidth(if (row == 1) .7f else .86f).height(5.dp).background(accent.copy(.75f), CircleShape))
                    Spacer(Modifier.fillMaxWidth(if (row == 1) .54f else .4f).height(4.dp).background(accent.copy(.32f), CircleShape))
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(if (compact) Res.string.settings_compact else Res.string.settings_visual),
                Modifier.weight(1f),
                autoSize = ControlSize,
                maxLines = 1,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ivory
            )
            Box(
                Modifier.size(20.dp).border(1.dp, accent, CircleShape)
                    .background(if (selected) Gold else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (selected) Icon(Icons.Default.Check, null, Modifier.size(15.dp), tint = Inkwell)
            }
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, title: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(18.dp), tint = Gold)
        Text(title, Modifier.weight(1f).padding(horizontal = 12.dp), style = MaterialTheme.typography.bodyMedium, color = Ivory)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Mist)
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() = SurfacePreview {
    SettingsScreenContent(false, {}, {})
}
