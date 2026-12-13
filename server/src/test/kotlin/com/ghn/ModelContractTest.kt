package com.ghn

import com.ghn.gizmodb.common.models.FeedDTO
import com.ghn.gizmodb.common.models.RefreshTokenDTO
import com.ghn.gizmodb.common.models.SessionDTO
import com.ghn.gizmodb.common.models.UserDTO
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class ModelContractTest {
    private inline fun <reified T> roundTrip(document: String): T {
        val model = Json.decodeFromString<T>(document)
        assertEquals(Json.parseToJsonElement(document), Json.parseToJsonElement(Json.encodeToString(model)))
        return model
    }

    @Test
    fun sessionPreservesPrecisionAndOmitsDefaultEndAmount() {
        val session = roundTrip<SessionDTO>(
            """{"id":"s","date":"2026-03-08T07:00:00.123456789Z","startamount":"10.50",
               "gametype":"NO_LIMIT","venue":"OTHER","userid":3}"""
        )
        assertEquals(null, session.endamount)
        assertEquals(7, session.date.toLocalDateTime(TimeZone.UTC).hour)
        assertEquals(3, session.date.toLocalDateTime(TimeZone.of("America/New_York")).hour)
    }

    @Test
    fun feedAndAccountModelsKeepTheirWireNames() {
        val now = "2026-03-08T07:00:00Z"
        roundTrip<FeedDTO>(
            """{"id":1,"link":"article","image":"icon","title":"sample","pubDate":"2026-03-08",
               "category":"STRATEGY","site":"local","createdAt":"$now","updatedAt":"$now"}"""
        )
        roundTrip<UserDTO>(
            """{"username":"test","password":"fixture","createdAt":"$now","updatedAt":"$now"}"""
        )
        roundTrip<RefreshTokenDTO>(
            """{"id":"fixture","userId":2,"tokenHash":"sample","expiresAt":"$now","createdAt":"$now"}"""
        )
    }
}
