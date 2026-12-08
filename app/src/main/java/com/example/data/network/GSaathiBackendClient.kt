package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Streaming
import java.util.concurrent.TimeUnit

data class BackendHealthResponse(
    val status: String = "unknown",
    val service: String = "",
    val version: String = "",
    val environment: String = "",
)

data class BackendReadinessResponse(
    val status: String = "unknown",
    @Json(name = "database_ready") val databaseReady: Boolean = false,
    @Json(name = "database_error") val databaseError: String? = null,
    @Json(name = "gemini_configured") val geminiConfigured: Boolean = false,
    @Json(name = "gemini_model") val geminiModel: String = "",
)

data class BackendHistoryTurnDto(
    val role: String,
    val content: String,
)

data class BackendCitizenProfileDto(
    @Json(name = "citizen_id") val citizenId: String = "android-local-citizen",
    @Json(name = "full_name") val fullName: String = "Citizen",
    val location: String = "Maharashtra",
    val occupation: String = "Citizen",
    @Json(name = "annual_income") val annualIncome: String = "",
    val category: String = "General",
)

data class BackendChatRequest(
    @Json(name = "conversation_key") val conversationKey: String,
    val message: String,
    @Json(name = "preferred_language") val preferredLanguage: String = "auto",
    @Json(name = "attachment_name") val attachmentName: String? = null,
    val profile: BackendCitizenProfileDto = BackendCitizenProfileDto(),
    val history: List<BackendHistoryTurnDto> = emptyList(),
)

data class BackendChatResponse(
    @Json(name = "conversation_id") val conversationId: String = "",
    val reply: String,
    @Json(name = "detected_language") val detectedLanguage: String = "english",
    @Json(name = "scheme_name") val schemeName: String? = null,
    @Json(name = "portal_url") val portalUrl: String? = null,
    @Json(name = "suggested_follow_ups") val suggestedFollowUps: List<String> = emptyList(),
    @Json(name = "model_name") val modelName: String = "",
)

interface GSaathiApiService {
    @GET("health")
    suspend fun checkHealth(): BackendHealthResponse

    @GET("ready")
    suspend fun checkReadiness(): Response<BackendReadinessResponse>

    @POST("api/v1/chat")
    suspend fun sendChat(@Body request: BackendChatRequest): Response<BackendChatResponse>

    @Streaming
    @POST("api/v1/chat/stream")
    suspend fun streamChat(@Body request: BackendChatRequest): Response<ResponseBody>
}

object GSaathiBackendClient {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    fun buildDefaultOkHttpClient(
        connectTimeoutSeconds: Long = 10L,
        readTimeoutSeconds: Long = 35L,
        writeTimeoutSeconds: Long = 20L,
    ): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .connectTimeout(connectTimeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(writeTimeoutSeconds, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(logging)
            .build()
    }

    fun createService(
        rawBaseUrl: String,
        clientOverride: OkHttpClient? = null,
    ): Result<GSaathiApiService> {
        val normalized = normalizeUrl(rawBaseUrl)
            ?: return Result.failure(
                IllegalArgumentException("Enter a valid http/https backend URL (e.g. http://10.0.2.2:8000).")
            )

        return runCatching {
            Retrofit.Builder()
                .baseUrl(normalized)
                .client(clientOverride ?: buildDefaultOkHttpClient())
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(GSaathiApiService::class.java)
        }
    }

    fun parseReadinessError(errorJson: String?): BackendReadinessResponse? {
        if (errorJson.isNullOrBlank()) return null
        return runCatching {
            moshi.adapter(BackendReadinessResponse::class.java).fromJson(errorJson)
        }.getOrNull()
    }

    fun normalizeUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return null
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }
}
