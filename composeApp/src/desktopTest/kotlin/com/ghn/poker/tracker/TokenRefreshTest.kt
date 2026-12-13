package com.ghn.poker.tracker

import com.ghn.poker.core.network.ApiResponse
import com.ghn.poker.core.network.GizmoApiClient
import com.ghn.poker.core.preferences.Preferences
import com.ghn.poker.core.preferences.PrefsManager
import com.russhwolf.settings.MapSettings
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class TokenRefreshTest {
    @Test
    fun retriesOnceWithRotatedTokensAndClearsThemAfterRejection() = runTest {
        val secure = MapSettings()
        val requests = mutableListOf<Pair<String, String?>>()
        var reject = false
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            requests += path to request.headers[HttpHeaders.Authorization]
            val headers = headersOf(HttpHeaders.ContentType, "application/json")
            when {
                path == "/poker-api/refresh" && reject -> respond("{}", HttpStatusCode.Unauthorized, headers)

                path == "/poker-api/refresh" -> respond(
                    """{"accessToken":"new","refreshToken":"rotated"}""",
                    headers = headers
                )

                else -> respond("[]", headers = headers)
            }
        }
        val client = HttpClient(engine)
        val api = GizmoApiClient(client, PrefsManager(secure, MapSettings()))
        try {
            api.storeTokens("expired", "initial")
            val unauthorized = ApiResponse.Error.HttpError<Exception>(401, null)
            api.executeWithAutoRefresh<Unit> {
                api.http.get("sessions")
                unauthorized
            }
            assertEquals(
                listOf(
                    "/poker-api/sessions" to "Bearer expired",
                    "/poker-api/refresh" to null,
                    "/poker-api/sessions" to "Bearer new"
                ),
                requests
            )
            assertEquals("rotated", api.getRefreshToken())
            reject = true
            assertIs<ApiResponse.Error.HttpError<*>>(api.executeWithAutoRefresh<Unit> { unauthorized })
            assertEquals(4, requests.size)
            assertEquals("", api.getRefreshToken())
            assertEquals("", secure.getStringOrNull(Preferences.USER_TOKEN_KEY))
        } finally {
            api.http.close()
            client.close()
            engine.close()
        }
    }
}
