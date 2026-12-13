package com.ghn.poker.feature.tracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.gizmodb.common.models.Venue
import com.ghn.poker.core.ui.components.Velvet.Gold
import com.ghn.poker.core.ui.components.Velvet.Hairline
import com.ghn.poker.core.ui.components.Velvet.Inkwell
import com.ghn.poker.core.ui.components.Velvet.Ivory
import com.ghn.poker.core.ui.components.Velvet.Mist
import com.ghn.poker.feature.tracker.presentation.SessionResult
import com.ghn.poker.feature.tracker.presentation.money
import gizmopoker.feature.feature_tracker.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SessionListItem(result: SessionResult, showYear: Boolean) {
    val venue = when (result.session.venue) {
        Venue.HARD_ROCK_FL -> Res.string.venue_hard_rock
        Venue.HIALEAH_PARK -> Res.string.venue_hialeah
        Venue.MAGIC_CITY -> Res.string.venue_magic
        Venue.OTHER -> Res.string.venue_other
        null -> Res.string.venue_unknown
    }
    val profit = result.profit
    val amountColor = when {
        profit == null -> Mist
        profit > 0 -> Color(0xFF77E2B5)
        profit < 0 -> Color(0xFFFF9989)
        else -> Ivory
    }
    Column(Modifier.background(Inkwell).padding(horizontal = 22.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 13.dp).semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val shape = RoundedCornerShape(12.dp)
            Column(
                Modifier.background(Color(0xFF102F2A), shape).border(1.dp, Hairline, shape)
                    .widthIn(min = 48.dp).padding(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    result.date.month.name.take(3),
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    color = Gold
                )
                Text(
                    result.date.day.toString(),
                    fontSize = 20.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Ivory
                )
                if (showYear) Text(result.date.year.toString(), fontSize = 11.sp, lineHeight = 14.sp, color = Mist)
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(venue), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Ivory)
                val start = result.buyIn.money()
                val end = result.cashOut.money()
                val amounts = stringResource(Res.string.session_amounts, start, end)
                Text(
                    "$start  →  $end",
                    Modifier.clearAndSetSemantics { contentDescription = amounts },
                    fontSize = 14.sp,
                    color = Mist
                )
            }
            Text(
                profit.money(signed = true),
                Modifier.widthIn(max = 116.dp),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(12.sp, 19.sp),
                color = amountColor
            )
        }
        HorizontalDivider(color = Hairline)
    }
}
