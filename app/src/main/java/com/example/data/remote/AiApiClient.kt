package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class AiApiResult(
    val ok: Boolean,
    val text: String = "",
    val suggestions: List<String> = emptyList(),
    val error: String = ""
)

/**
 * Calls the Node.js server Gemini API proxy (/api/ai/...).
 * No Gemini API key is ever stored inside the Android APK.
 */
class AiApiClient(private val client: OkHttpClient) {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun askGemini(baseUrl: String, token: String, prompt: String, isRestricted: Boolean = false): AiApiResult =
        postAi(
            baseUrl = baseUrl,
            token = token,
            path = "/api/ai/chat",
            body = JSONObject().put("prompt", prompt).put("isRestrictedChat", isRestricted),
            extractField = "reply"
        )

    suspend fun summarize(baseUrl: String, token: String, messages: List<Pair<String, String>>, isRestricted: Boolean = false): AiApiResult {
        val arr = JSONArray()
        messages.forEach { (sender, text) ->
            arr.put(JSONObject().put("sender", sender).put("text", text))
        }
        return postAi(
            baseUrl = baseUrl,
            token = token,
            path = "/api/ai/summarize",
            body = JSONObject().put("messages", arr).put("isRestrictedChat", isRestricted),
            extractField = "summary"
        )
    }

    suspend fun translate(baseUrl: String, token: String, text: String, targetLang: String): AiApiResult =
        postAi(
            baseUrl = baseUrl,
            token = token,
            path = "/api/ai/translate",
            body = JSONObject().put("text", text).put("targetLanguage", targetLang),
            extractField = "translation"
        )

    suspend fun rewrite(baseUrl: String, token: String, text: String, tone: String): AiApiResult =
        postAi(
            baseUrl = baseUrl,
            token = token,
            path = "/api/ai/rewrite",
            body = JSONObject().put("text", text).put("tone", tone),
            extractField = "rewritten"
        )

    suspend fun smartReplies(baseUrl: String, token: String, lastMessage: String): AiApiResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder()
                    .url("${baseUrl.trimEnd('/')}/api/ai/replies")
                    .apply { if (token.isNotBlank()) addHeader("Authorization", "Bearer $token") }
                    .post(JSONObject().put("lastMessage", lastMessage).toString().toRequestBody(jsonMedia))
                    .build()
                client.newCall(req).execute().use { res ->
                    val obj = JSONObject(res.body?.string().orEmpty().ifBlank { "{}" })
                    if (!res.isSuccessful) {
                        return@withContext AiApiResult(ok = false, error = obj.optString("error", "AI unavailable (${res.code})"))
                    }
                    val arr = obj.optJSONArray("suggestions") ?: JSONArray()
                    val list = buildList { for (i in 0 until arr.length()) add(arr.getString(i)) }
                    AiApiResult(ok = true, suggestions = list)
                }
            }.getOrElse {
                AiApiResult(ok = false, error = "Server unreachable. Start Node.js server and add GEMINI_API_KEY in server/.env.")
            }
        }

    private suspend fun postAi(
        baseUrl: String,
        token: String,
        path: String,
        body: JSONObject,
        extractField: String
    ): AiApiResult = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("${baseUrl.trimEnd('/')}$path")
                .apply { if (token.isNotBlank()) addHeader("Authorization", "Bearer $token") }
                .post(body.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val obj = JSONObject(res.body?.string().orEmpty().ifBlank { "{}" })
                if (!res.isSuccessful) {
                    return@withContext AiApiResult(ok = false, error = obj.optString("error", "AI unavailable (${res.code})"))
                }
                AiApiResult(ok = true, text = obj.optString(extractField, ""))
            }
        }.getOrElse {
            AiApiResult(
                ok = false,
                error = "Node.js server is offline. Start it and configure GEMINI_API_KEY inside server/.env to enable Gemini responses."
            )
        }
    }
}
