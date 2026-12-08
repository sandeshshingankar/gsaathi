package com.example.data.ai

import com.example.data.model.AppLanguage
import com.example.data.model.ChatMessage
import com.example.data.model.UserProfile
import com.example.data.network.BackendChatRequest
import com.example.data.network.BackendCitizenProfileDto
import com.example.data.network.BackendHistoryTurnDto
import com.example.data.network.GSaathiApiService
import com.example.data.network.GSaathiBackendClient
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed interface AiStreamEvent {
    data class Chunk(val accumulatedText: String) : AiStreamEvent
    data class Completed(
        val fullText: String,
        val schemeName: String?,
        val portalUrl: String?,
        val categoryTag: String,
        val suggestedFollowUps: List<String>,
        val isPlaceholderNotice: Boolean,
    ) : AiStreamEvent
}

class BackendServiceException(
    message: String,
    val httpCode: Int? = null,
    cause: Throwable? = null,
) : IOException(message, cause)

interface AiRepository {
    val isLiveAiEnabled: Boolean
    fun generateReplyStream(
        prompt: String,
        attachmentName: String?,
        language: AppLanguage,
        userProfile: UserProfile,
        history: List<ChatMessage>,
        conversationKey: String = "default-thread",
    ): Flow<AiStreamEvent>
}

object QueryLanguageDetector {
    private val marathiDevanagariHints = listOf(
        "माझ्या", "मला", "आहे", "आहेत", "सांगा", "कसा", "कशी", "कसे",
        "तुमच्या", "तुम्ही", "कागदपत्रे", "शेतकरी", "शेतकऱ्यां", "शिष्यवृत्ती",
        "अर्ज", "नोंद", "मिळेल", "हवी", "कोणत्या", "माहिती", "पाहिजे", "योजना", "शिक्षणासाठी",
    )
    private val hindiDevanagariHints = listOf(
        "मुझे", "मेरी", "मेरा", "किसान", "किसानों", "छात्रवृत्ति", "बताएं", "बताइए",
        "कैसे", "के लिए", "हूँ", "है", "हैं", "करें", "करना", "दस्तावेज़",
        "दस्तावेज", "आवेदन", "जांचें", "मिलेगी", "योजनाएँ", "योजनाओं",
    )
    private val romanMarathiHints = listOf(
        "mala", "majha", "majhi", "majhya", "shetkari", "shishyavritti",
        "kagazpatre", "kashi", "kasa", "pahije", "ahe", "aahe", "sanga", "sang", "shikshan",
    )
    private val romanHindiHints = listOf(
        "mujhe", "meri", "mera", "kisan", "chhatravritti", "kaise", "aavedan",
        "dastavez", "bataiye", "batao", "hai", "hain", "nahi", "chahiye",
    )

    fun detectResponseLanguage(prompt: String, preferred: AppLanguage): AppLanguage {
        if (preferred != AppLanguage.AUTO) return preferred
        val hasDevanagari = prompt.any { it in '\u0900'..'\u097F' }
        if (hasDevanagari) {
            val marathiScore = marathiDevanagariHints.count { it in prompt }
            val hindiScore = hindiDevanagariHints.count { it in prompt }
            return if (marathiScore >= hindiScore) AppLanguage.MARATHI else AppLanguage.HINDI
        }
        val words = prompt.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.isNotEmpty() }
            .toSet()
        val romanMrScore = romanMarathiHints.count { it in words }
        val romanHiScore = romanHindiHints.count { it in words }
        return when {
            romanMrScore > 0 && romanMrScore >= romanHiScore -> AppLanguage.MARATHI
            romanHiScore > romanMrScore -> AppLanguage.HINDI
            else -> AppLanguage.ENGLISH
        }
    }

    fun detectBackendLanguageCode(prompt: String, preferred: AppLanguage): String {
        if (preferred != AppLanguage.AUTO) return preferred.name.lowercase()
        val hasDevanagari = prompt.any { it in '\u0900'..'\u097F' }
        if (hasDevanagari) {
            val marathiScore = marathiDevanagariHints.count { it in prompt }
            val hindiScore = hindiDevanagariHints.count { it in prompt }
            return if (marathiScore >= hindiScore) "marathi" else "hindi"
        }
        val words = prompt.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.isNotEmpty() }
            .toSet()
        val romanMrScore = romanMarathiHints.count { it in words }
        val romanHiScore = romanHindiHints.count { it in words }
        return when {
            romanMrScore > 0 && romanMrScore >= romanHiScore -> "roman_marathi"
            romanHiScore > romanMrScore -> "roman_hindi"
            else -> "english"
        }
    }
}

/**
 * Real Retrofit/OkHttp repository communicating with the FastAPI + PostgreSQL + Gemini backend.
 * Never returns fabricated or placeholder AI responses when the backend or Gemini credentials are unavailable.
 */
class BackendAiRepository(
    private val serviceFactory: (String) -> Result<GSaathiApiService> = { url ->
        GSaathiBackendClient.createService(url)
    },
) : AiRepository {

    override val isLiveAiEnabled: Boolean = true

    override fun generateReplyStream(
        prompt: String,
        attachmentName: String?,
        language: AppLanguage,
        userProfile: UserProfile,
        history: List<ChatMessage>,
        conversationKey: String,
    ): Flow<AiStreamEvent> = flow {
        val baseUrl = userProfile.backendBaseUrl.trim()
        val apiService = serviceFactory(baseUrl).getOrElse { err ->
            throw BackendServiceException(err.message ?: "Invalid backend URL configured.")
        }

        val backendLangCode = QueryLanguageDetector.detectBackendLanguageCode(prompt, language)
        val requestPayload = BackendChatRequest(
            conversationKey = conversationKey,
            message = prompt,
            preferredLanguage = backendLangCode,
            attachmentName = attachmentName,
            profile = BackendCitizenProfileDto(
                citizenId = userProfile.phoneNumber.filter { it.isDigit() }.ifEmpty { "android-citizen" },
                fullName = userProfile.fullName,
                location = userProfile.location,
                occupation = userProfile.occupation,
                annualIncome = userProfile.annualIncome,
                category = userProfile.category,
            ),
            history = history.takeLast(10).map { msg ->
                BackendHistoryTurnDto(
                    role = if (msg.isFromUser) "user" else "assistant",
                    content = msg.text,
                )
            },
        )

        try {
            val streamResponse = apiService.streamChat(requestPayload)
            if (streamResponse.isSuccessful) {
                val body = streamResponse.body()
                    ?: throw BackendServiceException("Backend stream returned an empty response.")

                var completedEvent: AiStreamEvent.Completed? = null
                val accumulated = StringBuilder()

                body.use { responseBody ->
                    val source = responseBody.source()
                    while (!source.exhausted()) {
                        val line = source.readUtf8Line() ?: break
                        if (!line.startsWith("data:")) continue
                        val rawJson = line.removePrefix("data:").trim()
                        if (rawJson.isEmpty()) continue

                        val eventJson = sseAdapter.fromJson(rawJson) ?: continue
                        when (eventJson.type) {
                            "chunk" -> {
                                val delta = eventJson.delta.orEmpty()
                                if (delta.isNotEmpty()) {
                                    accumulated.append(delta)
                                    emit(AiStreamEvent.Chunk(accumulated.toString()))
                                }
                            }
                            "done" -> {
                                val finalReply = eventJson.reply.orEmpty().ifEmpty { accumulated.toString() }
                                completedEvent = AiStreamEvent.Completed(
                                    fullText = finalReply,
                                    schemeName = eventJson.schemeName?.takeIf { it.isNotBlank() && it != "null" },
                                    portalUrl = eventJson.portalUrl?.takeIf { it.isNotBlank() && it != "null" },
                                    categoryTag = "Gemini AI",
                                    suggestedFollowUps = eventJson.suggestedFollowUps.orEmpty().filter { it.isNotBlank() },
                                    isPlaceholderNotice = false,
                                )
                            }
                            "error" -> {
                                val detail = eventJson.detail?.takeIf { it.isNotBlank() } ?: "Backend AI stream error."
                                throw BackendServiceException(detail)
                            }
                        }
                    }
                }

                val finalPayload = completedEvent
                if (finalPayload != null) {
                    emit(finalPayload)
                    return@flow
                }
                if (accumulated.isNotEmpty()) {
                    emit(
                        AiStreamEvent.Completed(
                            fullText = accumulated.toString(),
                            schemeName = null,
                            portalUrl = null,
                            categoryTag = "Gemini AI",
                            suggestedFollowUps = emptyList(),
                            isPlaceholderNotice = false,
                        )
                    )
                    return@flow
                }
                throw BackendServiceException("Backend stream ended without completing a response.")
            } else if (streamResponse.code() == 404 || streamResponse.code() == 405) {
                // Fallback to non-streaming /api/v1/chat endpoint if SSE route is disabled
                val jsonResponse = apiService.sendChat(requestPayload)
                if (!jsonResponse.isSuccessful) {
                    throw mapHttpError(jsonResponse.code(), jsonResponse.errorBody()?.string())
                }
                val dto = jsonResponse.body()
                    ?: throw BackendServiceException("Backend returned an empty JSON payload.")
                emit(AiStreamEvent.Chunk(dto.reply))
                emit(
                    AiStreamEvent.Completed(
                        fullText = dto.reply,
                        schemeName = dto.schemeName,
                        portalUrl = dto.portalUrl,
                        categoryTag = "Gemini AI",
                        suggestedFollowUps = dto.suggestedFollowUps,
                        isPlaceholderNotice = false,
                    )
                )
            } else {
                throw mapHttpError(streamResponse.code(), streamResponse.errorBody()?.string())
            }
        } catch (e: BackendServiceException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw BackendServiceException(
                "Request timed out waiting for GSaathi backend ($baseUrl). Please tap Retry.",
                cause = e,
            )
        } catch (e: ConnectException) {
            throw BackendServiceException(
                "Could not connect to GSaathi backend at $baseUrl. Ensure FastAPI is running or update Backend URL in Profile & Settings.",
                cause = e,
            )
        } catch (e: UnknownHostException) {
            throw BackendServiceException(
                "Backend host unreachable ($baseUrl). Check your network or Backend URL in Profile & Settings.",
                cause = e,
            )
        } catch (e: IOException) {
            throw BackendServiceException(
                "Network error communicating with GSaathi backend: ${e.localizedMessage ?: "Connection failed"}.",
                cause = e,
            )
        }
    }.flowOn(Dispatchers.IO)

    private fun mapHttpError(code: Int, rawBody: String?): BackendServiceException {
        val detail = extractErrorDetail(rawBody)
        val msg = when (code) {
            503 -> detail ?: "Backend AI service is unavailable (503). Verify PostgreSQL and GEMINI_API_KEY on the server."
            504 -> detail ?: "Gemini AI timed out on the backend server (504). Please retry."
            502 -> detail ?: "Upstream Gemini API error (502). Please check server logs and retry."
            422 -> detail ?: "Invalid chat request parameters (422)."
            else -> detail ?: "Backend server returned HTTP $code."
        }
        return BackendServiceException(msg, httpCode = code)
    }

    private fun extractErrorDetail(rawBody: String?): String? {
        if (rawBody.isNullOrBlank()) return null
        return runCatching {
            errorAdapter.fromJson(rawBody)?.detail?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    private data class SseEventPayload(
        val type: String = "",
        val delta: String? = null,
        val reply: String? = null,
        @Json(name = "scheme_name") val schemeName: String? = null,
        @Json(name = "portal_url") val portalUrl: String? = null,
        @Json(name = "suggested_follow_ups") val suggestedFollowUps: List<String>? = null,
        val detail: String? = null,
    )

    private data class BackendErrorPayload(
        val detail: String? = null,
    )

    private companion object {
        val moshi: Moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val sseAdapter = moshi.adapter(SseEventPayload::class.java)
        val errorAdapter = moshi.adapter(BackendErrorPayload::class.java)
    }
}
