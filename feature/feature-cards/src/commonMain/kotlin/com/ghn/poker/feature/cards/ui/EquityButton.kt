package com.ghn.poker.feature.cards.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ghn.poker.core.ui.components.Velvet

@Composable
internal fun EquityButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val gold = Brush.horizontalGradient(listOf(Color(0xFFE4B56E), Color(0xFFFFE4AD), Color(0xFFE6B979)))
    Button(
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp)
            .background(gold, shape, alpha = if (enabled) 1f else .18f),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = Velvet.Inkwell,
            disabledContentColor = if (loading) Velvet.Inkwell else Velvet.Mist
        ),
        enabled = enabled && !loading,
        onClick = onClick,
        content = content
    )
}
