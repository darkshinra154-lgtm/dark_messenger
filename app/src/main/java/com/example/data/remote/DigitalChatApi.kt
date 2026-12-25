package com.example.data.remote

import com.example.data.local.OutboxActionEntity
import com.example.data.prefs.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class HealthResponse(
    val ok: Boolean,
    val latestSeq: Long = 0L,
    val googleOAuthConfigured: Boolean = false,
    val onlineUsersCount: Int = 0,
    val storageType: String = "json-files"
)

data class AuthResponse(
    val ok: Boolean,
    val token: String = "",
    val user: UserProfile? = null,
    val error: String = ""
)

data class SyncPushResult(
    val ok: Boolean,
    val latestSeq: Long = 0L,
    val ackedActionIds: List<String> = emptyList(),
    val syncedClientIds: Map<String, Long> = emptyMap(),
    val error: String = ""
)

data class SyncPullResult(
    val ok: Boolean,
    val latestSeq: Long = 0L,
    val json: JSONObject? = null,
    val error: String = ""
)

class DigitalChatApi {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .writeTimeout(6, TimeUnit.SECONDS)
        .build()

    suspend fun healthCheck(baseUrl: String): HealthResponse = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/health")
                .get()
                .build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@withContext HealthResponse(ok = false)
                val obj = JSONObject(res.body?.string().orEmpty())
                val authObj = obj.optJSONObject("auth")
                HealthResponse(
                    ok = obj.optBoolean("ok", false),
                    latestSeq = obj.optLong("latestSeq", 0L),
                    googleOAuthConfigured = authObj?.optBoolean("googleOAuthConfigured", false) ?: false,
                    onlineUsersCount = obj.optInt("onlineUsersCount", 0),
                    storageType = obj.optString("storage", "json-files")
                )
            }
        }.getOrElse { HealthResponse(ok = false) }
    }

    suspend fun register(
        baseUrl: String,
        displayName: String,
        email: String,
        password: String,
        username: String,
        phoneOptional: String
    ): AuthResponse = withContext(Dispatchers.IO) {
        runCatching {
            val bodyJson = JSONObject().apply {
                put("displayName", displayName)
                put("email", email)
                put("password", password)
                if (username.isNotBlank()) put("username", username)
                if (phoneOptional.isNotBlank()) put("phone", phoneOptional) else put("phone", JSONObject.NULL)
            }
            val req = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/auth/register")
                .post(bodyJson.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val text = res.body?.string().orEmpty()
                val obj = JSONObject(text.ifBlank { "{}" })
                if (!res.isSuccessful) {
                    return@withContext AuthResponse(ok = false, error = obj.optString("error", "Registration failed"))
                }
                val u = obj.optJSONObject("user")
                AuthResponse(
                    ok = true,
                    token = obj.optString("token"),
                    user = u?.let(::parseUser)
                )
            }
        }.getOrElse { AuthResponse(ok = false, error = it.localizedMessage ?: "Server unreachable") }
    }

    suspend fun login(baseUrl: String, email: String, password: String): AuthResponse = withContext(Dispatchers.IO) {
        runCatching {
            val bodyJson = JSONObject().apply {
                put("email", email)
                put("password", password)
            }
            val req = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/auth/login")
                .post(bodyJson.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val text = res.body?.string().orEmpty()
                val obj = JSONObject(text.ifBlank { "{}" })
                if (!res.isSuccessful) {
                    return@withContext AuthResponse(ok = false, error = obj.optString("error", "Invalid credentials"))
                }
                val u = obj.optJSONObject("user")
                AuthResponse(
                    ok = true,
                    token = obj.optString("token"),
                    user = u?.let(::parseUser)
                )
            }
        }.getOrElse { AuthResponse(ok = false, error = it.localizedMessage ?: "Server unreachable") }
    }

    suspend fun pushOutbox(baseUrl: String, token: String, actions: List<OutboxActionEntity>): SyncPushResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val arr = JSONArray()
                actions.forEach { act ->
                    arr.put(JSONObject().apply {
                        put("id", act.id)
                        put("type", act.actionType)
                        put("payload", JSONObject(act.payloadJson.ifBlank { "{}" }))
                    })
                }
                val req = Request.Builder()
                    .url("${baseUrl.trimEnd('/')}/api/sync/push")
                    .addHeader("Authorization", "Bearer $token")
                    .post(JSONObject().put("actions", arr).toString().toRequestBody(jsonMedia))
                    .build()
                client.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) {
                        return@withContext SyncPushResult(ok = false, error = "HTTP ${res.code}")
                    }
                    val obj = JSONObject(res.body?.string().orEmpty())
                    val acks = obj.optJSONArray("acks") ?: JSONArray()
                    val ackedIds = mutableListOf<String>()
                    val clientSeqs = mutableMapOf<String, Long>()
                    for (i in 0 until acks.length()) {
                        val a = acks.getJSONObject(i)
                        val actionId = a.optString("actionId")
                        val status = a.optString("status")
                        if (status == "sent" || status == "ok" || status == "skipped") {
                            if (actionId.isNotBlank()) ackedIds.add(actionId)
                            val cid = a.optString("clientId")
                            val seq = a.optLong("seq", 0L)
                            if (cid.isNotBlank()) clientSeqs[cid] = seq
                        }
                    }
                    SyncPushResult(
                        ok = true,
                        latestSeq = obj.optLong("latestSeq", 0L),
                        ackedActionIds = ackedIds,
                        syncedClientIds = clientSeqs
                    )
                }
            }.getOrElse { SyncPushResult(ok = false, error = it.localizedMessage ?: "Offline") }
        }

    suspend fun pullDelta(baseUrl: String, token: String, sinceSeq: Long): SyncPullResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val req = Request.Builder()
                    .url("${baseUrl.trimEnd('/')}/api/sync/pull?sinceSeq=$sinceSeq")
                    .addHeader("Authorization", "Bearer $token")
                    .get()
                    .build()
                client.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) {
                        return@withContext SyncPullResult(ok = false, error = "HTTP ${res.code}")
                    }
                    val obj = JSONObject(res.body?.string().orEmpty())
                    SyncPullResult(
                        ok = true,
                        latestSeq = obj.optLong("latestSeq", sinceSeq),
                        json = obj
                    )
                }
            }.getOrElse { SyncPullResult(ok = false, error = it.localizedMessage ?: "Offline") }
        }

    private fun parseUser(u: JSONObject): UserProfile = UserProfile(
        id = u.optString("id", "local_user"),
        displayName = u.optString("displayName", "User"),
        username = u.optString("username", "user"),
        email = u.optString("email", ""),
        phone = if (u.isNull("phone")) "" else u.optString("phone", ""),
        about = u.optString("about", ""),
        provider = u.optString("provider", "local")
    )
}
