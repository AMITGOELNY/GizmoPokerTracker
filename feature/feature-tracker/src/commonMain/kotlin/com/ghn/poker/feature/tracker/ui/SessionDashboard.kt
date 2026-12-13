package com.ghn.poker.feature.tracker.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.poker.core.ui.components.Velvet.Gold
import com.ghn.poker.core.ui.components.Velvet.Hairline
import com.ghn.poker.core.ui.components.Velvet.Inkwell
import com.ghn.poker.core.ui.components.Velvet.Ivory
import com.ghn.poker.core.ui.components.Velvet.Mist
import com.ghn.poker.feature.tracker.domain.model.SessionData
import com.ghn.poker.feature.tracker.presentation.Period
import com.ghn.poker.feature.tracker.presentation.SessionResults
import com.ghn.poker.feature.tracker.presentation.money
import gizmopoker.feature.feature_tracker.generated.resources.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Clock

@Composable
internal fun SessionDashboard(sessions: List<SessionData>) {
    var period by rememberSaveable { mutableStateOf(Period.ALL) }
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val today = Clock.System.todayIn(TimeZone.UTC)
    val results = remember(sessions, period, today) { SessionResults(sessions, period, today) }
    val history = if (newestFirst) results.history else results.history.asReversed()
    val scroll = rememberLazyListState()

    val preview = LocalInspectionMode.current
    val reveal = remember(period) { Animatable(if (preview) 1f else 0f) }
    LaunchedEffect(reveal) { reveal.animateTo(1f, tween(860)) }

    LazyColumn(Modifier.fillMaxSize(), state = scroll) {
        item {
            Column(Modifier.padding(horizontal = 22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        PeriodSelector(period) {
                            period = it
                            scroll.requestScrollToItem(0)
                        }
                        Text(
                            results.total.money(signed = true),
                            color = Ivory,
                            fontFamily = FontFamily.Serif,
                            letterSpacing = (-1).sp,
                            autoSize = TextAutoSize.StepBased(18.sp, 50.sp),
                            maxLines = 1
                        )
                    }
                    ChipStack(Modifier.size(88.dp))
                }
                if (results.total != null) {
                    BalanceChart(results, reveal.asState())
                    ResultStats(results)
                } else {
                    Box(Modifier.fillMaxWidth().padding(vertical = 36.dp), Alignment.Center) {
                        Text(
                            stringResource(if (history.isEmpty()) Res.string.no_period_sessions else Res.string.missing_results),
                            color = Mist
                        )
                    }
                }
            }
        }
        if (history.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth(), Alignment.Center) {
                    TextButton(onClick = { period = Period.ALL }) {
                        Text(stringResource(Res.string.period_all), color = Gold)
                    }
                }
            }
        } else {
            item {
                Row(
                    Modifier.fillMaxWidth().background(Inkwell, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .padding(start = 22.dp, end = 12.dp, top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(Res.string.history),
                        Modifier.weight(1f),
                        fontFamily = FontFamily.Serif,
                        fontSize = 23.sp,
                        color = Ivory
                    )
                    TextButton(onClick = { newestFirst = !newestFirst }) {
                        Text(stringResource(if (newestFirst) Res.string.newest else Res.string.oldest), color = Gold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.SwapVert, null, Modifier.size(18.dp), tint = Gold)
                    }
                }
            }
            items(history) { result ->
                SessionListItem(result, showYear = result.date.year != today.year)
            }
        }
    }
}

@Composable
private fun PeriodSelector(period: Period, onSelect: (Period) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val labels = mapOf(
        Period.ALL to Res.string.period_all,
        Period.MONTH to Res.string.period_month,
        Period.QUARTER to Res.string.period_quarter
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), itemVerticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(Res.string.net_profit).uppercase(),
            color = Gold,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            letterSpacing = 1.6.sp
        )
        Box {
            Row(
                Modifier.clip(CircleShape).clickable { expanded = true }.padding(vertical = 6.dp)
                    .border(1.dp, Hairline, CircleShape).background(Color(0x0AFFFFFF), CircleShape)
                    .padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(labels.getValue(period)), color = Ivory, fontSize = 13.sp)
                Icon(Icons.Default.KeyboardArrowDown, null, Modifier.size(18.dp), tint = Gold)
            }
            DropdownMenu(expanded, onDismissRequest = { expanded = false }, containerColor = Inkwell) {
                labels.forEach { (option, label) ->
                    DropdownMenuItem(
                        text = { Text(stringResource(label), color = if (option == period) Gold else Ivory) },
                        onClick = {
                            expanded = false
                            onSelect(option)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultStats(results: SessionResults) {
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 21.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Stat(stringResource(Res.string.sessions), results.history.size.toString())
        VerticalDivider(Modifier.height(32.dp), color = Hairline)
        Stat(stringResource(Res.string.win_rate), "${results.winRate}%")
        VerticalDivider(Modifier.height(32.dp), color = Hairline)
        Stat(stringResource(Res.string.average), results.average.money(signed = true))
    }
}

@Composable
private fun RowScope.Stat(label: String, value: String) {
    Column(Modifier.weight(1f).padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, autoSize = TextAutoSize.StepBased(9.sp, 14.sp), maxLines = 1, color = Mist)
        Text(
            value,
            autoSize = TextAutoSize.StepBased(12.sp, 22.sp),
            maxLines = 1,
            fontWeight = FontWeight.SemiBold,
            color = Ivory
        )
    }
}

private fun LocalDate.caption(includeYear: Boolean): String {
    val monthName = month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
    return if (includeYear) "$monthName $day, $year" else "$monthName $day"
}

@Composable
private fun BalanceChart(results: SessionResults, reveal: State<Float>) {
    val balances = results.balances
    val first = results.completed.first().date
    val last = results.completed.last().date
    val start = first.caption(first.year != last.year)
    val end = last.caption(first.year != last.year)
    val description = stringResource(Res.string.chart_range, start, end)
    var selected by remember(results) { mutableIntStateOf(0) }

    Spacer(
        Modifier.fillMaxWidth().height(120.dp)
            .semantics { contentDescription = description }
            .pointerInput(results) {
                // Observe the finger without consuming vertical list scrolls.
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val step = (size.width - 12.dp.toPx()) / balances.lastIndex
                    try {
                        var touch = down
                        while (touch.pressed && !touch.isConsumed) {
                            selected = (touch.position.x / step).roundToInt().coerceIn(1, balances.lastIndex)
                            touch = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        }
                    } finally {
                        selected = 0
                    }
                }
            }.drawWithCache {
                val max = balances.max()
                val min = balances.min()
                val inset = 12.dp.toPx()
                val dx = (size.width - inset) / balances.lastIndex
                fun y(value: Long): Float = if (max == min) {
                    size.height / 2
                } else {
                    inset + (size.height - 2 * inset) * (max - value).toFloat() / (max - min)
                }
                val baseline = y(0)
                val line = Path().apply {
                    moveTo(0f, baseline)
                    for (i in 1..balances.lastIndex) {
                        val x = dx * i
                        cubicTo(x - dx * .65f, y(balances[i - 1]), x - dx * .35f, y(balances[i]), x, y(balances[i]))
                    }
                }
                val measure = PathMeasure().apply { setPath(line, false) }
                val end = Offset(size.width - inset, y(balances.last()))
                val fill = Path().apply {
                    addPath(line)
                    lineTo(end.x, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                val wash = Brush.verticalGradient(listOf(Color(0x52F4CD83), Color.Transparent))
                val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 5.dp.toPx()))
                val stroke = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round)
                val halo = Brush.radialGradient(listOf(Gold, Color.Transparent), Offset.Zero, 20.dp.toPx())
                onDrawBehind {
                    drawLine(Mist.copy(.4f), Offset(0f, baseline), Offset(size.width, baseline), 1.dp.toPx(), pathEffect = dash)
                    val index = selected
                    val progress = if (index == 0) reveal.value else 1f
                    val head = if (progress == 1f) end else measure.getPosition(measure.length * progress)
                    clipRect(right = head.x) {
                        drawPath(fill, wash)
                        drawPath(line, Gold, style = stroke)
                    }
                    if (index > 0) {
                        val point = Offset(index * dx, y(balances[index]))
                        drawLine(Gold, Offset(point.x, 0f), Offset(point.x, size.height), 1.dp.toPx(), pathEffect = dash)
                        drawCircle(Inkwell, 7.dp.toPx(), point)
                        drawCircle(Ivory, 5.dp.toPx(), point)
                        return@onDrawBehind
                    }
                    translate(head.x, head.y) {
                        drawCircle(halo, 20.dp.toPx(), Offset.Zero, .55f)
                        drawCircle(Inkwell, 7.dp.toPx(), Offset.Zero)
                        drawCircle(Gold, 5.dp.toPx(), Offset.Zero)
                    }
                }
            }
    )
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (selected != 0 || first == last) Arrangement.Center else Arrangement.SpaceBetween
    ) {
        if (selected == 0) {
            Text(start, fontSize = 12.sp, color = Mist)
            if (first != last) Text(end, fontSize = 12.sp, color = Mist)
        } else {
            val date = results.completed[selected - 1].date.caption(first.year != last.year)
            val amount = balances[selected].money(signed = true)
            Text(stringResource(Res.string.chart_selected, date, selected, amount), fontSize = 12.sp, color = Gold)
        }
    }
}
