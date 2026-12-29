package com.arnavhavoc.bella.brain

import com.arnavhavoc.bella.core.BellaConfig
import com.arnavhavoc.bella.core.LatencyRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class ProviderTestResult(
    val provider: String,
    val model: String,
    val success: Boolean,
    val httpCode: Int?,
    val latencyMs: Long,
    val message: String
)

interface AiProviderTester {
    suspend fun testGeminiInteractions(apiKey: String, model: String): ProviderTestResult
    suspend fun testGroqChat(apiKey: String, model: String): ProviderTestResult
}

/**
 * Verifies Gemini (Interactions API) and Groq (OpenAI-compatible Chat Completions) connectivity.
 * Model IDs are passed from Settings, never hardcoded in logic.
 */
class OkHttpProviderTester(
    private val client: OkHttpClient,
    private val latencyRecorder: LatencyRecorder,
    private val geminiBaseUrl: String = BellaConfig.GEMINI_BASE_URL,
    private val groqBaseUrl: String = BellaConfig.GROQ_BASE_URL
) : AiProviderTester {

    override suspend fun testGeminiInteractions(apiKey: String, model: String): ProviderTestResult =
        withContext(Dispatchers.IO) {
            val cleanKey = apiKey.trim()
            if (cleanKey.isEmpty()) {
                return@withContext ProviderTestResult(
                    provider = "Gemini Interactions",
                    model = model,
                    success = false,
                    httpCode = null,
                    latencyMs = 0L,
                    message = "Enter a Gemini API key first."
                )
            }

            val payload = JSONObject()
                .put("model", model)
                .put("input", "Reply with OK in one word.")

            val request = Request.Builder()
                .url("${geminiBaseUrl.trimEnd('/')}/v1beta/interactions")
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", cleanKey)
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            executeAndMeasure(provider = "Gemini Interactions", stage = "test_gemini_interactions", model = model, request = request) { body ->
                extractGeminiOutput(body)
            }
        }

    override suspend fun testGroqChat(apiKey: String, model: String): ProviderTestResult =
        withContext(Dispatchers.IO) {
            val cleanKey = apiKey.trim()
            if (cleanKey.isEmpty()) {
                return@withContext ProviderTestResult(
                    provider = "Groq",
                    model = model,
                    success = false,
                    httpCode = null,
                    latencyMs = 0L,
                    message = "Enter a Groq API key first."
                )
            }

            val payload = JSONObject()
                .put("model", model)
                .put(
                    "messages",
                    JSONArray().put(
                        JSONObject()
                            .put("role", "user")
                            .put("content", "Reply with OK in one word.")
                    )
                )

            val request = Request.Builder()
                .url("${groqBaseUrl.trimEnd('/')}/openai/v1/chat/completions")
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer $cleanKey")
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            executeAndMeasure(provider = "Groq", stage = "test_groq_chat", model = model, request = request) { body ->
                extractGroqOutput(body)
            }
        }

    private inline fun executeAndMeasure(
        provider: String,
        stage: String,
        model: String,
        request: Request,
        extractSnippet: (String) -> String
    ): ProviderTestResult {
        val startNs = System.nanoTime()
        return try {
            client.newCall(request).execute().use { response ->
                val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
                val rawBody = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val snippet = extractSnippet(rawBody).ifBlank { "Connected" }
                    latencyRecorder.record(stage, elapsedMs, true, "$model: $snippet")
                    ProviderTestResult(
                        provider = provider,
                        model = model,
                        success = true,
                        httpCode = response.code,
                        latencyMs = elapsedMs,
                        message = "Connected (${elapsedMs} ms): $snippet"
                    )
                } else {
                    val err = extractError(rawBody).ifBlank { "HTTP ${response.code}" }
                    latencyRecorder.record(stage, elapsedMs, false, err)
                    ProviderTestResult(
                        provider = provider,
                        model = model,
                        success = false,
                        httpCode = response.code,
                        latencyMs = elapsedMs,
                        message = "HTTP ${response.code}: $err"
                    )
                }
            }
        } catch (e: Exception) {
            val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
            val msg = e.message ?: e.javaClass.simpleName
            latencyRecorder.record(stage, elapsedMs, false, msg)
            ProviderTestResult(
                provider = provider,
                model = model,
                success = false,
                httpCode = null,
                latencyMs = elapsedMs,
                message = "Connection failed: $msg"
            )
        }
    }

    private fun extractGeminiOutput(rawBody: String): String = runCatching {
        val root = JSONObject(rawBody)
        val outputs = root.optJSONArray("outputs")
        if (outputs != null && outputs.length() > 0) {
            for (i in outputs.length() - 1 downTo 0) {
                val item = outputs.optJSONObject(i) ?: continue
                val text = item.optString("text").trim()
                if (text.isNotEmpty()) return@runCatching text.take(80)
            }
        }
        root.optString("status").ifBlank { "HTTP 200 OK" }
    }.getOrDefault("HTTP 200 OK")

    private fun extractGroqOutput(rawBody: String): String = runCatching {
        val choices = JSONObject(rawBody).optJSONArray("choices") ?: return@runCatching "HTTP 200 OK"
        choices.optJSONObject(0)
            ?.optJSONObject("message")
            ?.optString("content")
            ?.trim()
            ?.take(80)
            .orEmpty()
            .ifBlank { "HTTP 200 OK" }
    }.getOrDefault("HTTP 200 OK")

    private fun extractError(rawBody: String): String = runCatching {
        val root = JSONObject(rawBody)
        root.optJSONObject("error")?.optString("message")
            ?.takeIf { it.isNotBlank() }
            ?: rawBody.take(120)
    }.getOrDefault(rawBody.take(120))

    companion object {
        private val JSON_MEDIA_TYPE = "application/json".toMediaType()
    }
}
