package com.ghn.repository

import com.ghn.runMigrations
import org.jooq.DSLContext
import org.jooq.SQLDialect
import org.jooq.impl.DSL
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager

abstract class RepositoryTestBase {
    protected lateinit var db: DSLContext
    private lateinit var connection: Connection

    @TempDir
    lateinit var directory: Path

    @BeforeEach
    fun setupDatabase() {
        val url = "jdbc:sqlite:${directory.resolve("repository.db")}"
        check(runMigrations(url))
        connection = DriverManager.getConnection(url)
        db = DSL.using(connection, SQLDialect.SQLITE)
    }

    @AfterEach
    fun tearDownDatabase() {
        // Close the connection to cleanup the in-memory database
        if (::connection.isInitialized && !connection.isClosed) {
            connection.close()
        }
    }

    /**
     * Helper method to clear all data from tables between tests if needed.
     * Useful for tests that need a fresh database state.
     */
    protected fun clearAllTables() {
        db.execute("DELETE FROM refresh_token")
        db.execute("DELETE FROM session")
        db.execute("DELETE FROM user")
    }
}
