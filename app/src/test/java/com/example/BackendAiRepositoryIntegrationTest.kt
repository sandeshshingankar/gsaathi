package com.example

import com.example.data.ai.AiStreamEvent
import com.example.data.ai.BackendAiRepository
import com.example.data.ai.BackendServiceException
import com.example.data.model.AppLanguage
import com.example.data.model.ChatMessage
import com.example.data.model.UserProfile
import com.example.data.network.GSaathiBackendClient
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.nio.charset.StandardCharsets
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors

class BackendAiRepositoryIntegrationTest {

    private data class RecordedHttpRequest(
        val method: String,
        val path: String,
        val body: String,
    )

    private class LocalHttpTestServer(
        private val handler: (RecordedHttpRequest) -> HttpTestReply,
    ) : AutoCloseable {
        data class HttpTestReply(
            val statusLine: String,
            val contentType: String,
            val body: String,
            val delayMillis: Long = 0L,
        )

        private val serverSocket = ServerSocket(0, 10, InetAddress.getByName("127.0.0.1"))
        private val executor = Executors.newCachedThreadPool()
        val recordedRequests = CopyOnWriteArrayList<RecordedHttpRequest>()
        val baseUrl: String get() = "http://127.0.0.1:${serverSocket.localPort}"

        init {
            executor.submit {
                while (!serverSocket.isClosed) {
                    val socket = runCatching { serverSocket.accept() }.getOrNull() ?: break
                    executor.submit {
                        socket.use { client ->
                            val input = BufferedInputStream(client.getInputStream())
                            val request = readHttpRequest(input) ?: return@use
                            recordedRequests.add(request)
                            val reply = handler(request)
                            if (reply.delayMillis > 0L) {
                                runCatching { Thread.sleep(reply.delayMillis) }
                            }
                            val bodyBytes = reply.body.toByteArray(StandardCharsets.UTF_8)
                            val headers = buildString {
                                append("HTTP/1.1 ${reply.statusLine}\r\n")
                                append("Content-Type: ${reply.contentType}\r\n")
                                append("Content-Length: ${bodyBytes.size}\r\n")
                                append("Connection: close\r\n")
                                append("\r\n")
                            }.toByteArray(StandardCharsets.US_ASCII)
                            runCatching {
                                client.getOutputStream().apply {
                                    write(headers)
                                    write(bodyBytes)
                                    flush()
                                }
                            }
                        }
                    }
                }
            }
        }

        private fun readHttpRequest(input: BufferedInputStream): RecordedHttpRequest? {
            val headerBytes = ByteArrayOutputStream()
            var prev3 = 0
            var prev2 = 0
            var prev1 = 0
            while (true) {
                val b = input.read()
                if (b == -1) return null
                headerBytes.write(b)
                if (prev3 == '\r'.code && prev2 == '\n'.code && prev1 == '\r'.code && b == '\n'.code) {
                    break
                }
                prev3 = prev2
                prev2 = prev1
                prev1 = b
            }

            val headerText = headerBytes.toString(StandardCharsets.ISO_8859_1.name())
            val lines = headerText.split("\r\n")
            val requestLineParts = lines.firstOrNull()?.split(" ") ?: return null
            val method = requestLineParts.getOrElse(0) { "GET" }
            val path = requestLineParts.getOrElse(1) { "/" }

            var contentLength = 0
            for (line in lines.drop(1)) {
                val idx = line.indexOf(':')
                if (idx > 0) {
                    val name = line.substring(0, idx).trim()
                    val value = line.substring(idx + 1).trim()
                    if (name.equals("Content-Length", ignoreCase = true)) {
                        contentLength = value.toIntOrNull() ?: 0
                    }
                }
            }

            val bodyBuf = ByteArray(contentLength)
            var offset = 0
            while (offset < contentLength) {
                val read = input.read(bodyBuf, offset, contentLength - offset)
                if (read == -1) break
                offset += read
            }
            val body = String(bodyBuf, 0, offset, StandardCharsets.UTF_8)
            return RecordedHttpRequest(method, path, body)
        }

        override fun close() {
            runCatching { serverSocket.close() }
            executor.shutdownNow()
        }
    }

    @Test
    fun readinessProbe_parsesReadyAndDegradedStates() = runBlocking {
        LocalHttpTestServer { req ->
            when (req.path) {
                "/ready" -> LocalHttpTestServer.HttpTestReply(
                    statusLine = "200 OK",
                    contentType = "application/json",
                    body = """{"status":"ready","database_ready":true,"database_error":null,"gemini_configured":true,"gemini_model":"gemini-2.5-flash"}""",
                )
                else -> LocalHttpTestServer.HttpTestReply("404 Not Found", "application/json", """{"detail":"Not found"}""")
            }
        }.use { server ->
            val service = GSaathiBackendClient.createService(server.baseUrl).getOrThrow()
            val ready = service.checkReadiness()
            assertTrue(ready.isSuccessful)
            assertEquals(true, ready.body()?.databaseReady)
            assertEquals(true, ready.body()?.geminiConfigured)
            assertEquals("gemini-2.5-flash", ready.body()?.geminiModel)
        }

        LocalHttpTestServer {
            LocalHttpTestServer.HttpTestReply(
                statusLine = "503 Service Unavailable",
                contentType = "application/json",
                body = """{"status":"not_ready","database_ready":true,"database_error":null,"gemini_configured":false,"gemini_model":"gemini-2.5-flash"}""",
            )
        }.use { server ->
            val service = GSaathiBackendClient.createService(server.baseUrl).getOrThrow()
            val degraded = service.checkReadiness()
            assertFalse(degraded.isSuccessful)
            assertEquals(503, degraded.code())
            val parsed = GSaathiBackendClient.parseReadinessError(degraded.errorBody()?.string())
            assertNotNull(parsed)
            assertEquals(true, parsed?.databaseReady)
            assertEquals(false, parsed?.geminiConfigured)
        }
    }

    @Test
    fun streamChat_deliversIncrementalChunksAndSendsContext() = runBlocking {
        val ssePayload = buildString {
            append("""data: {"type":"chunk","delta":"PM-KISAN provides "}""")
            append("\n\n")
            append("""data: {"type":"chunk","delta":"Rs. 6,000 per year via DBT."}""")
            append("\n\n")
            append(
                """data: {"type":"done","conversation_id":"conv-42","reply":"PM-KISAN provides Rs. 6,000 per year via DBT.","detected_language":"roman_marathi","scheme_name":"PM-KISAN Samman Nidhi","portal_url":"https://pmkisan.gov.in","suggested_follow_ups":["Check Aadhaar seeding","List documents needed"],"model_name":"gemini-2.5-flash"}"""
            )
            append("\n\n")
        }

        LocalHttpTestServer { req ->
            assertEquals("/api/v1/chat/stream", req.path)
            assertTrue(req.body.contains(""""conversation_key":"conv-42""""))
            assertTrue(req.body.contains(""""preferred_language":"roman_marathi""""))
            assertTrue(req.body.contains(""""full_name":"Sandesh""""))
            assertTrue(req.body.contains("Earlier user turn"))
            LocalHttpTestServer.HttpTestReply(
                statusLine = "200 OK",
                contentType = "text/event-stream",
                body = ssePayload,
            )
        }.use { server ->
            val repo = BackendAiRepository()
            val events = repo.generateReplyStream(
                prompt = "mala shetkari yojana pahije",
                attachmentName = "7_12_extract.pdf",
                language = AppLanguage.AUTO,
                userProfile = UserProfile(fullName = "Sandesh", backendBaseUrl = server.baseUrl),
                history = listOf(
                    ChatMessage(conversationId = 42L, isFromUser = true, text = "Earlier user turn"),
                ),
                conversationKey = "conv-42",
            ).toList()

            val chunks = events.filterIsInstance<AiStreamEvent.Chunk>()
            val completed = events.filterIsInstance<AiStreamEvent.Completed>().single()

            assertEquals(2, chunks.size)
            assertEquals("PM-KISAN provides ", chunks[0].accumulatedText)
            assertEquals("PM-KISAN provides Rs. 6,000 per year via DBT.", chunks[1].accumulatedText)
            assertEquals("PM-KISAN provides Rs. 6,000 per year via DBT.", completed.fullText)
            assertEquals("PM-KISAN Samman Nidhi", completed.schemeName)
            assertEquals("https://pmkisan.gov.in", completed.portalUrl)
            assertEquals(listOf("Check Aadhaar seeding", "List documents needed"), completed.suggestedFollowUps)
            assertFalse(completed.isPlaceholderNotice)
        }
    }

    @Test
    fun streamChat_fallsBackToNonStreamingJsonEndpointOn404() = runBlocking {
        LocalHttpTestServer { req ->
            when (req.path) {
                "/api/v1/chat/stream" -> LocalHttpTestServer.HttpTestReply(
                    statusLine = "404 Not Found",
                    contentType = "application/json",
                    body = """{"detail":"Stream disabled"}""",
                )
                "/api/v1/chat" -> LocalHttpTestServer.HttpTestReply(
                    statusLine = "200 OK",
                    contentType = "application/json",
                    body = """{"conversation_id":"conv-7","reply":"MAHA-DBT Post-Matric Scholarship covers tuition fees.","detected_language":"english","scheme_name":"MAHA-DBT Scholarship","portal_url":"https://mahadbt.maharashtra.gov.in","suggested_follow_ups":["Check income limit"],"model_name":"gemini-2.5-flash"}""",
                )
                else -> LocalHttpTestServer.HttpTestReply("404 Not Found", "application/json", "{}")
            }
        }.use { server ->
            val repo = BackendAiRepository()
            val events = repo.generateReplyStream(
                prompt = "Find scholarships for me",
                attachmentName = null,
                language = AppLanguage.AUTO,
                userProfile = UserProfile(backendBaseUrl = server.baseUrl),
                history = emptyList(),
                conversationKey = "conv-7",
            ).toList()

            val completed = events.filterIsInstance<AiStreamEvent.Completed>().single()
            assertEquals("MAHA-DBT Post-Matric Scholarship covers tuition fees.", completed.fullText)
            assertEquals("MAHA-DBT Scholarship", completed.schemeName)
            assertFalse(completed.isPlaceholderNotice)
            assertEquals(2, server.recordedRequests.size)
        }
    }

    @Test
    fun serviceUnavailable503_throwsExplicitExceptionWithoutFakeResponse() = runBlocking {
        LocalHttpTestServer {
            LocalHttpTestServer.HttpTestReply(
                statusLine = "503 Service Unavailable",
                contentType = "application/json",
                body = """{"detail":"GEMINI_API_KEY is not configured on the GSaathi backend."}""",
            )
        }.use { server ->
            val repo = BackendAiRepository()
            var caught: BackendServiceException? = null
            val emitted = mutableListOf<AiStreamEvent>()
            try {
                repo.generateReplyStream(
                    prompt = "Farmers scheme",
                    attachmentName = null,
                    language = AppLanguage.AUTO,
                    userProfile = UserProfile(backendBaseUrl = server.baseUrl),
                    history = emptyList(),
                    conversationKey = "conv-503",
                ).toList(emitted)
            } catch (e: BackendServiceException) {
                caught = e
            }

            assertTrue(emitted.isEmpty())
            assertNotNull(caught)
            assertEquals(503, caught?.httpCode)
            assertTrue(caught?.message?.contains("GEMINI_API_KEY") == true)
        }
    }

    @Test
    fun socketReadTimeout_throwsTimeoutBackendServiceException() = runBlocking {
        LocalHttpTestServer {
            LocalHttpTestServer.HttpTestReply(
                statusLine = "200 OK",
                contentType = "application/json",
                body = """{"reply":"too late"}""",
                delayMillis = 2_000L,
            )
        }.use { server ->
            val shortTimeoutClient = GSaathiBackendClient.buildDefaultOkHttpClient(
                connectTimeoutSeconds = 2L,
                readTimeoutSeconds = 1L,
                writeTimeoutSeconds = 2L,
            )
            val repo = BackendAiRepository { url ->
                GSaathiBackendClient.createService(url, clientOverride = shortTimeoutClient)
            }

            var caught: BackendServiceException? = null
            try {
                repo.generateReplyStream(
                    prompt = "Help me apply",
                    attachmentName = null,
                    language = AppLanguage.AUTO,
                    userProfile = UserProfile(backendBaseUrl = server.baseUrl),
                    history = emptyList(),
                    conversationKey = "conv-timeout",
                ).toList()
            } catch (e: BackendServiceException) {
                caught = e
            }

            assertNotNull(caught)
            assertTrue(caught?.message?.contains("timed out", ignoreCase = true) == true)
        }
    }
}
