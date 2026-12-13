package com.ghn.poker.feature.tracker.presentation

import com.ghn.poker.feature.tracker.domain.model.SessionData
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

class SessionResultsTest {
    private val today = LocalDate(2026, 1, 1)

    private fun session(daysAgo: Int, end: String?, start: String? = "100") = SessionData(
        Instant.parse("2026-01-01T00:00:00Z") - daysAgo.days,
        start,
        end,
        null
    )

    @Test
    fun historyIsNewestFirstAndBalancesRunForwardFromZero() {
        val sessions = listOf(session(2, "80"), session(0, "100"), session(1, "130.05"))
        val results = SessionResults(sessions, Period.ALL, today)
        assertEquals(listOf(0L, -2000L, 1005L, 1005L), results.balances)
        assertEquals(today, results.history.first().date)
        assertEquals(1005L, results.total)
        assertEquals(335L, results.average)
        assertEquals(33, results.winRate)
    }

    @Test
    fun rollingRangesIncludeTodayAndCrossYearBoundaries() {
        val sessions = listOf(0, 29, 30, 89, 90, -1).map { session(it, "101") }
        assertEquals(200L, SessionResults(sessions, Period.MONTH, today).total)
        assertEquals(400L, SessionResults(sessions, Period.QUARTER, today).total)
        assertNull(SessionResults(listOf(session(30, "120")), Period.MONTH, today).total)
    }

    @Test
    fun unknownOutcomesDoNotCountAsLossesOrWins() {
        val unknown = listOf(session(0, null), session(1, "500", null), session(2, "invalid"), session(3, "NaN"))
        val incomplete = SessionResults(unknown, Period.ALL, today)
        assertNull(incomplete.average)
        assertNull(incomplete.total)
        assertNull(incomplete.winRate)
        val mixed = SessionResults(unknown + session(4, "0.30", "0.10"), Period.ALL, today)
        assertEquals(5, mixed.history.size)
        assertEquals(20L, mixed.average)
        assertEquals(100, mixed.winRate)
    }

    @Test
    fun amountsKeepCentsAndDistinguishLossesFromBreakEven() {
        assertEquals("+$1,240", 124000L.money(signed = true))
        assertEquals("−$0.05", (-5L).money(signed = true))
        assertEquals("$0", 0L.money(signed = true))
        assertEquals("$42.50", 4250L.money())
        assertEquals("—", null.money())
    }
}
