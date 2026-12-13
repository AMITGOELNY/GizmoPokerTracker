package com.ghn

import org.flywaydb.core.Flyway
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.sql.DriverManager
import java.sql.SQLException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MigrationTest {
    @TempDir
    lateinit var directory: Path

    @Test
    fun existingFilesRetainRowsAndMigrationChecksums() {
        for (version in 1..3) {
            val url = "jdbc:sqlite:${directory.resolve("v$version.db")}"
            Flyway.configure().dataSource(url, null, null).target(version.toString()).load().migrate()
            val insert = "INSERT INTO user(username, password, created_at, updated_at) VALUES ('sample', 'fixture', 1, 1)"
            DriverManager.getConnection(url).use { it.createStatement().executeUpdate(insert) }

            assertTrue(runMigrations(url))
            val flyway = Flyway.configure().dataSource(url, null, null).load()
            flyway.validate()
            assertEquals(0, flyway.migrate().migrationsExecuted)
            assertEquals(listOf(-1225515197, -1875240760, -2129951762), flyway.info().applied().map { it.checksum })

            DriverManager.getConnection(url).use { connection ->
                connection.createStatement().use { statement ->
                    statement.executeQuery("PRAGMA integrity_check").use {
                        assertTrue(it.next())
                        assertEquals("ok", it.getString(1))
                    }
                    statement.executeQuery("SELECT username FROM user").use {
                        assertTrue(it.next())
                        assertEquals("sample", it.getString(1))
                    }
                    assertFailsWith<SQLException> { statement.executeUpdate(insert) }
                }
            }
        }
    }
}
