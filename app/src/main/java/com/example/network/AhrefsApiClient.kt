package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Real Ahrefs API v3 Client for Site Explorer AI Responses & LLM Citation Tracking.
 * Endpoint: https://api.ahrefs.com/v3/site-explorer/ai-responses-count
 */
object AhrefsApiClient {
    private const val TAG = "AhrefsApiClient"
    const val AI_RESPONSES_COUNT_BASE_URL = "https://api.ahrefs.com/v3/site-explorer/ai-responses-count"
    const val DEFAULT_TARGET = "globalvisajobs.website/"
    const val AI_RESPONSES_SELECT_FIELDS =
        "all_platforms,chatgpt,google_ai_overviews,google_ai_overviews_keywords," +
            "google_ai_mode,google_ai_mode_keywords,gemini,perplexity,copilot,grok"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val mapAdapter = moshi.adapter<Map<String, Any?>>(
        Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    )

    data class AhrefsAiResponsesCount(
        val allPlatforms: Int = 0,
        val chatgpt: Int = 0,
        val googleAiOverviews: Int = 0,
        val googleAiOverviewsKeywords: Int = 0,
        val googleAiMode: Int = 0,
        val googleAiModeKeywords: Int = 0,
        val gemini: Int = 0,
        val perplexity: Int = 0,
        val copilot: Int = 0,
        val grok: Int = 0
    )

    sealed class AiResponsesFetchState {
        data object Idle : AiResponsesFetchState()
        data object Loading : AiResponsesFetchState()
        data class MissingApiKey(
            val target: String,
            val endpointUrl: String
        ) : AiResponsesFetchState()
        data class Success(
            val target: String,
            val endpointUrl: String,
            val counts: AhrefsAiResponsesCount,
            val fetchedAt: String
        ) : AiResponsesFetchState()
        data class Error(
            val target: String,
            val endpointUrl: String,
            val httpCode: Int?,
            val message: String
        ) : AiResponsesFetchState()
    }

    private fun safeLogInfo(msg: String) {
        runCatching { Log.i(TAG, msg) }
    }

    private fun safeLogError(msg: String, tr: Throwable? = null) {
        runCatching { Log.e(TAG, msg, tr) }
    }

    fun buildAiResponsesEndpointUrl(target: String = DEFAULT_TARGET): String {
        val cleanTarget = target.trim().ifEmpty { DEFAULT_TARGET }
        val encodedSelect = URLEncoder.encode(AI_RESPONSES_SELECT_FIELDS, StandardCharsets.UTF_8.name())
        val encodedTarget = URLEncoder.encode(cleanTarget, StandardCharsets.UTF_8.name())
        return "$AI_RESPONSES_COUNT_BASE_URL?select=$encodedSelect&target=$encodedTarget"
    }

    fun isApiKeyConfigured(apiKey: String = BuildConfig.AHREFS_API_KEY): Boolean {
        val trimmed = apiKey.trim()
        return trimmed.isNotEmpty() && trimmed != "MY_AHREFS_API_KEY"
    }

    /**
     * Parses Ahrefs v3 /site-explorer/ai-responses-count JSON payload cleanly.
     * Supports direct root fields or nested `metrics` / `ai_responses_count` / `data` wrapper objects.
     */
    @Suppress("UNCHECKED_CAST")
    fun parseAiResponsesJson(rawJson: String): AhrefsAiResponsesCount {
        val root = mapAdapter.fromJson(rawJson).orEmpty()
        val payload = (root["metrics"] as? Map<String, Any?>)
            ?: (root["ai_responses_count"] as? Map<String, Any?>)
            ?: (root["data"] as? Map<String, Any?>)
            ?: root

        fun intOf(key: String): Int = (payload[key] as? Number)?.toInt() ?: 0

        return AhrefsAiResponsesCount(
            allPlatforms = intOf("all_platforms"),
            chatgpt = intOf("chatgpt"),
            googleAiOverviews = intOf("google_ai_overviews"),
            googleAiOverviewsKeywords = intOf("google_ai_overviews_keywords"),
            googleAiMode = intOf("google_ai_mode"),
            googleAiModeKeywords = intOf("google_ai_mode_keywords"),
            gemini = intOf("gemini"),
            perplexity = intOf("perplexity"),
            copilot = intOf("copilot"),
            grok = intOf("grok")
        )
    }

    suspend fun fetchAiResponsesCount(
        target: String = DEFAULT_TARGET,
        apiKeyOverride: String? = null
    ): AiResponsesFetchState = withContext(Dispatchers.IO) {
        val cleanTarget = target.trim().ifEmpty { DEFAULT_TARGET }
        val endpointUrl = buildAiResponsesEndpointUrl(cleanTarget)
        val apiKey = (apiKeyOverride ?: BuildConfig.AHREFS_API_KEY).trim()

        if (!isApiKeyConfigured(apiKey)) {
            safeLogInfo("AHREFS_API_KEY is not configured in Secrets.")
            return@withContext AiResponsesFetchState.MissingApiKey(
                target = cleanTarget,
                endpointUrl = endpointUrl
            )
        }

        val request = Request.Builder()
            .url(endpointUrl)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Accept", "application/json")
            .get()
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val parsedError = runCatching {
                        val map = mapAdapter.fromJson(body).orEmpty()
                        (map["error"] as? String).orEmpty().ifEmpty {
                            (map["message"] as? String).orEmpty()
                        }
                    }.getOrNull().orEmpty()
                    val detail = when (response.code) {
                        401 -> "Unauthorized (401). Verify your Ahrefs API v3 token in the Secrets panel."
                        403 -> "Forbidden (403). Your Ahrefs plan or token scope may not include Site Explorer API v3 AI Responses."
                        429 -> "Rate limit exceeded (429). Wait briefly before retrying Ahrefs API v3."
                        else -> "HTTP ${response.code}: ${parsedError.ifEmpty { response.message }}"
                    }
                    return@withContext AiResponsesFetchState.Error(
                        target = cleanTarget,
                        endpointUrl = endpointUrl,
                        httpCode = response.code,
                        message = detail
                    )
                }

                if (body.isBlank()) {
                    return@withContext AiResponsesFetchState.Error(
                        target = cleanTarget,
                        endpointUrl = endpointUrl,
                        httpCode = response.code,
                        message = "Empty response returned from Ahrefs API v3."
                    )
                }

                val counts = parseAiResponsesJson(body)
                val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                return@withContext AiResponsesFetchState.Success(
                    target = cleanTarget,
                    endpointUrl = endpointUrl,
                    counts = counts,
                    fetchedAt = timestamp
                )
            }
        } catch (e: Exception) {
            safeLogError("Failed calling Ahrefs API v3", e)
            return@withContext AiResponsesFetchState.Error(
                target = cleanTarget,
                endpointUrl = endpointUrl,
                httpCode = null,
                message = e.localizedMessage ?: "Network error contacting api.ahrefs.com"
            )
        }
    }
}
