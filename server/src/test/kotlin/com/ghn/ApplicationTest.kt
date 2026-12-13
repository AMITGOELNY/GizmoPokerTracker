package com.ghn

import com.ghn.model.TokenResponse
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals

class ApplicationTest {
    @TempDir
    lateinit var directory: Path

    private fun ApplicationTestBuilder.configureTestServer() {
        environment {
            config = MapApplicationConfig(
                "ktor.SECRET_JWT" to "test-secret-key",
                "ktor.databaseUrl" to "jdbc:sqlite:${directory.resolve("server.db")}",
                "ktor.infoFetch.enabled" to "false"
            )
        }
        application { module() }
    }

    @Test
    fun testRoot() = testApplication {
        configureTestServer()
        val result = client.get("/")
        assertEquals(HttpStatusCode.OK, result.status)
        assertEquals("Hello World!", result.bodyAsText())
    }

    @Test
    fun sessionRoundTripAfterRefresh() = testApplication {
        configureTestServer()
        val user = """{"username":"fixture","password":"fixture-password"}"""
        suspend fun postJson(path: String, json: String, access: String? = null) =
            client.post(path) {
                contentType(ContentType.Application.Json)
                access?.let { bearerAuth(it) }
                setBody(json)
            }

        assertEquals(HttpStatusCode.Created, postJson("/register", user).status)
        assertEquals(HttpStatusCode.Conflict, postJson("/register", user).status)
        val login = Json.decodeFromString<TokenResponse>(postJson("/login", user).bodyAsText())
        val refresh = postJson("/refresh", """{"refreshToken":"${login.refreshToken}"}""")
        assertEquals(HttpStatusCode.OK, refresh.status)
        val access = Json.decodeFromString<TokenResponse>(refresh.bodyAsText()).accessToken
        val session = """
            {"id":"s1","date":"2026-03-01T04:05:06Z","startamount":"12.25","endamount":null,
             "gametype":"NO_LIMIT","venue":"OTHER","userid":-1}
        """.trimIndent()
        assertEquals(HttpStatusCode.OK, postJson("/sessions", session, access).status)
        val response = client.get("/sessions") { bearerAuth(access) }
        val saved = Json.parseToJsonElement(response.bodyAsText()).jsonArray.single().jsonObject
        for ((key, value) in Json.parseToJsonElement(session).jsonObject) {
            if (key != "userid") assertEquals(value, saved[key], key)
        }
        assertEquals("1", saved.getValue("userid").jsonPrimitive.content)
        assertEquals(HttpStatusCode.OK, postJson("/logout", "{}", access).status)
    }
}
