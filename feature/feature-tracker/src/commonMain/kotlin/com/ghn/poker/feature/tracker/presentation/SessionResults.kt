package com.ghn.poker.feature.tracker.presentation

import com.ghn.poker.feature.tracker.domain.model.SessionData
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

internal enum class Period(val days: Int?) { ALL(null), MONTH(30), QUARTER(90) }

internal class SessionResult(val session: SessionData) {
    // The session date picker stores calendar dates at midnight UTC.
    val date = session.date.toLocalDateTime(TimeZone.UTC).date
    val buyIn = session.startAmount.toCents()
    val cashOut = session.endAmount.toCents()
    val profit = if (buyIn != null && cashOut != null) cashOut - buyIn else null
}

internal class SessionResults(sessions: List<SessionData>, period: Period, today: LocalDate) {
    val history = sessions.map(::SessionResult)
        .filter { period.days == null || it.date.daysUntil(today) in 0 until period.days }
        .sortedByDescending { it.session.date }

    // Incomplete sessions still belong in history, but have no known outcome.
    val completed = history.asReversed().filter { it.profit != null }
    private val outcomes = completed.mapNotNull { it.profit }
    val balances = outcomes.runningFold(0L) { total, profit -> total + profit }
    val total = balances.last().takeIf { outcomes.isNotEmpty() }
    val average = total?.let { (it.toDouble() / outcomes.size).roundToLong() }
    val winRate = total?.let { (100.0 * outcomes.count { it > 0 } / outcomes.size).roundToInt() }
}

private fun String?.toCents(): Long? = this?.toDoubleOrNull()?.takeIf { it.isFinite() }?.let { (it * 100).roundToLong() }

internal fun Long?.money(signed: Boolean = false): String {
    if (this == null) return "—"
    val prefix = when {
        this < 0 -> "−"
        signed && this > 0 -> "+"
        else -> ""
    }
    val dollars = abs(this / 100).toString().reversed().chunked(3).joinToString(",").reversed()
    val cents = abs(this % 100)
    val fraction = if (cents == 0L) "" else "." + cents.toString().padStart(2, '0')
    return "$prefix$$dollars$fraction"
}
