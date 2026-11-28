package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Owner-only client for triggering Render static site deployments via Deploy Hook.
 * Reads RENDER_DEPLOY_HOOK_URL from Secrets / BuildConfig and never logs or exposes the hook key.
 */
object RenderDeployClient {
    private const val TAG = "RenderDeployClient"
    private const val PLACEHOLDER_HOOK = "MY_RENDER_DEPLOY_HOOK_URL"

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

    sealed class DeployTriggerState {
        data object Idle : DeployTriggerState()
        data object Triggering : DeployTriggerState()
        data object MissingHookUrl : DeployTriggerState()
        data class InvalidHookUrl(val reason: String) : DeployTriggerState()
        data class Success(
            val serviceId: String,
            val deployId: String?,
            val triggeredAt: String
        ) : DeployTriggerState()
        data class Error(
            val httpCode: Int?,
            val message: String
        ) : DeployTriggerState()
    }

    private fun safeLogInfo(msg: String) {
        runCatching { Log.i(TAG, msg) }
    }

    private fun safeLogError(msg: String, tr: Throwable? = null) {
        runCatching { Log.e(TAG, msg, tr) }
    }

    fun isDeployHookConfigured(hookUrl: String = BuildConfig.RENDER_DEPLOY_HOOK_URL): Boolean {
        val trimmed = hookUrl.trim()
        return trimmed.isNotEmpty() && trimmed != PLACEHOLDER_HOOK
    }

    fun isValidRenderDeployHookUrl(hookUrl: String): Boolean {
        val trimmed = hookUrl.trim()
        if (!isDeployHookConfigured(trimmed)) return false
        return runCatching {
            val uri = URI(trimmed)
            val isHttps = uri.scheme.equals("https", ignoreCase = true)
            val isRenderHost = uri.host.equals("api.render.com", ignoreCase = true)
            val path = uri.path.orEmpty()
            val hasServicePath = path.startsWith("/deploy/srv-") && path.length > "/deploy/srv-".length
            val query = uri.rawQuery.orEmpty()
            val hasKey = query.split("&").any { part ->
                val kv = part.split("=", limit = 2)
                kv.size == 2 && kv[0] == "key" && kv[1].isNotBlank()
            }
            isHttps && isRenderHost && hasServicePath && hasKey
        }.getOrDefault(false)
    }

    fun extractServiceId(hookUrl: String): String? {
        return runCatching {
            val path = URI(hookUrl.trim()).path.orEmpty()
            if (path.startsWith("/deploy/")) {
                path.removePrefix("/deploy/").trim('/').takeIf { it.startsWith("srv-") }
            } else {
                null
            }
        }.getOrNull()
    }

    @Suppress("UNCHECKED_CAST")
    fun parseDeployIdFromJson(rawBody: String): String? {
        if (rawBody.isBlank()) return null
        return runCatching {
            val root = mapAdapter.fromJson(rawBody).orEmpty()
            val nestedDeploy = root["deploy"] as? Map<String, Any?>
            (nestedDeploy?.get("id") as? String)?.takeIf { it.isNotBlank() }
                ?: (root["id"] as? String)?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    suspend fun triggerDeploy(
        hookUrlOverride: String? = null
    ): DeployTriggerState = withContext(Dispatchers.IO) {
        val hookUrl = (hookUrlOverride ?: BuildConfig.RENDER_DEPLOY_HOOK_URL).trim()

        if (!isDeployHookConfigured(hookUrl)) {
            safeLogInfo("RENDER_DEPLOY_HOOK_URL is not configured in Secrets.")
            return@withContext DeployTriggerState.MissingHookUrl
        }

        if (!isValidRenderDeployHookUrl(hookUrl)) {
            return@withContext DeployTriggerState.InvalidHookUrl(
                "Expected https://api.render.com/deploy/srv-... with a valid key parameter."
            )
        }

        val serviceId = extractServiceId(hookUrl) ?: "render-service"
        val emptyBody = ByteArray(0).toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(hookUrl)
            .addHeader("Accept", "application/json")
            .post(emptyBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val detail = when (response.code) {
                        401, 403 -> "Unauthorized (${response.code}). Verify RENDER_DEPLOY_HOOK_URL in the Secrets panel."
                        404 -> "Render service or deploy hook not found (404)."
                        429 -> "Rate limit reached (429). Wait briefly before triggering another deploy."
                        else -> "HTTP ${response.code}: ${response.message}"
                    }
                    return@withContext DeployTriggerState.Error(
                        httpCode = response.code,
                        message = detail
                    )
                }

                val deployId = parseDeployIdFromJson(body)
                val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                safeLogInfo("Render deploy queued for $serviceId")
                return@withContext DeployTriggerState.Success(
                    serviceId = serviceId,
                    deployId = deployId,
                    triggeredAt = timestamp
                )
            }
        } catch (e: Exception) {
            safeLogError("Failed triggering Render deploy for $serviceId", e)
            return@withContext DeployTriggerState.Error(
                httpCode = null,
                message = e.localizedMessage ?: "Network error contacting api.render.com"
            )
        }
    }
}
