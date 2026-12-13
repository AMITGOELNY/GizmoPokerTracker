package com.ghn.poker.core.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.test.runTest
import session.Session
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class SessionDaoTest {
    @Test
    fun replaceAndReopenExistingDatabase() = runTest {
        val file = Files.createTempFile("gizmo-sessions", ".db")
        val url = "jdbc:sqlite:$file"
        val initial = Session("session-1", "2026-03-01T04:05:06", "12.25", null)
        val updated = initial.copy(startAmount = null, endAmount = "21.00")
        try {
            JdbcSqliteDriver(url).use { driver ->
                GizmoPokerDb.Schema.create(driver)
                val dao = SessionDao(DatabaseProvider(driver))
                dao.insertSession(initial)
                assertEquals(listOf(initial), dao.getSessions())
                dao.insertSession(updated)
            }
            JdbcSqliteDriver(url).use { driver ->
                assertEquals(listOf(updated), SessionDao(DatabaseProvider(driver)).getSessions())
            }
        } finally {
            Files.deleteIfExists(file)
        }
    }
}
