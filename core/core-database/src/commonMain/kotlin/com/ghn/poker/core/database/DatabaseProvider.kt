package com.ghn.poker.core.database

import app.cash.sqldelight.db.SqlDriver

internal const val DB_NAME = "GizmoPokerDb"

class DatabaseProvider(sqlDriver: SqlDriver) {
    val database: GizmoPokerDb = GizmoPokerDb(driver = sqlDriver)
}

internal expect class DataBaseDriver {
    fun createDriver(): SqlDriver
}
