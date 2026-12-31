package com.piprapay.companionplus.data

import android.os.Build
import com.piprapay.companionplus.BuildConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/** Server rejected or answered unexpectedly; message is safe to show in the UI. */
class PairException(message: String) : Exception(message)

sealed interface BulkOutcome {
    data object Accepted : BulkOutcome
    data object Duplicate : BulkOutcome
    data class Rejected(val message: String, val authFailure: Boolean) : BulkOutcome
}

data class AdminInfo(val fullname: String, val email: String)

/**
 * Speaks the PipraPay companion protocol: form POSTs to the server ROOT
 * (pp-adapter.php reads $_POST['action-companion'] before any admin path).
 */
class PipraPayApi {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    /** action-companion=login -> {status:"true", token} (pp-adapter.php:9154) */
    suspend fun login(baseUrl: String, otp: String, deviceName: String): String =
        withContext(Dispatchers.IO) {
            val form = FormBody.Builder()
                .add("action-companion", "login")
                .add("onetimepassword", otp)
                .add("name", deviceName)
                .add("model", Build.MODEL ?: "unknown")
                .add("android_level", Build.VERSION.SDK_INT.toString())
                .add("app_version", BuildConfig.VERSION_NAME)
                .build()
            execute(baseUrl, form) { parseLoginResponse(it) }
        }

    /** action-companion=sms-transmit-sender -> {status:"true", senders:[...]} */
    suspend fun senders(baseUrl: String, token: String): List<String> =
        withContext(Dispatchers.IO) {
            val form = FormBody.Builder()
                .add("action-companion", "sms-transmit-sender")
                .add("token", token)
                .build()
            execute(baseUrl, form) { parseSendersResponse(it) }
        }

    /**
     * action-companion=sms-transmit-bulk with EXACTLY one sms_list item — the server
     * echoes one JSON object per list item inside its loop, so multi-item batches
     * produce concatenated, unparsable JSON.
     */
    suspend fun smsTransmitBulk(baseUrl: String, token: String, sms: QueuedSms): BulkOutcome =
        withContext(Dispatchers.IO) {
            val smsList = buildJsonObject {
                put("id", sms.id.toString())
                put("sender", sms.sender)
                put("message", sms.message)
                put("simSlot", sms.simSlot)
                put("timestamp", sms.timestamp.toString())
            }.toString()
            val form = FormBody.Builder()
                .add("action-companion", "sms-transmit-bulk")
                .add("token", token)
                .add("sms_list", "[$smsList]")
                .build()
            execute(baseUrl, form) { parseBulkResponse(it) }
        }

    /** action-companion=account-information — heartbeat + admin identity. */
    suspend fun accountInformation(baseUrl: String, token: String): AdminInfo =
        withContext(Dispatchers.IO) {
            val form = FormBody.Builder()
                .add("action-companion", "account-information")
                .add("token", token)
                .build()
            execute(baseUrl, form) { parseAccountInfo(it) }
        }

    private fun <T> execute(baseUrl: String, form: FormBody, parse: (String) -> T): T {
        val response = client.newCall(
            Request.Builder()
                .url(baseUrl)
                .post(form)
                .header("User-Agent", USER_AGENT)
                .build()
        ).execute()
        response.use {
            val body = it.body?.string().orEmpty()
            if (!it.isSuccessful) throw PairException("HTTP ${it.code}: ${body.take(160)}")
            return parse(body)
        }
    }

    companion object {
        const val USER_AGENT = "PipraPayCompanionPlus/"

        fun normalizeUrl(raw: String): String {
            val url = raw.trim().trimEnd('/')
            if (url.isEmpty()) throw PairException("Server URL is empty")
            if (!url.startsWith("http://") && !url.startsWith("https://"))
                throw PairException("URL must start with http:// or https://")
            // Token + SMS travel in the request body, so plain http is limited to
            // local/private hosts (LAN, Termux, emulator). Public servers need https.
            if (url.startsWith("http://") && !isLocalHost(url))
                throw PairException("Use https:// for public servers. http:// works only on your local network.")
            return url
        }

        /** True for localhost, private LAN ranges and local-only domains. */
        fun isLocalHost(url: String): Boolean {
            val host = runCatching { java.net.URI(url).host }
                .getOrNull()
                ?.lowercase()
                ?.removePrefix("[")
                ?.removeSuffix("]")
                ?: return false
            if (host == "localhost" || host == "::1" || host == "10.0.2.2") return true
            if (host.endsWith(".local") || host.endsWith(".lan") || host.endsWith(".internal")) return true
            val parts = host.split(".")
            if (parts.size == 4 && parts.all { (it.toIntOrNull() ?: -1) in 0..255 }) {
                val a = parts[0].toInt()
                val b = parts[1].toInt()
                return a == 10 || a == 127 || (a == 192 && b == 168) || (a == 172 && b in 16..31)
            }
            return false
        }

        fun parseLoginResponse(body: String): String {
            val obj = asObject(body)
            if (obj.primitive("status") != "true") throw PairException(serverMessage(obj))
            val token = obj.primitive("token").orEmpty()
            if (token.isEmpty()) throw PairException("Server accepted pairing but returned an empty token")
            return token
        }

        fun parseSendersResponse(body: String): List<String> {
            val obj = asObject(body)
            if (obj.primitive("status") != "true") throw PairException(serverMessage(obj))
            val senders = try { obj["senders"]?.jsonArray?.map { it.jsonPrimitive.content } } catch (_: Exception) { null }
            return senders ?: throw PairException("Sender whitelist missing from server response")
        }

        fun parseBulkResponse(body: String): BulkOutcome {
            val obj = try { asObject(body) } catch (_: PairException) {
                return BulkOutcome.Rejected("Server returned invalid JSON: ${body.take(120)}", authFailure = false)
            }
            if (obj.primitive("status") == "true") return BulkOutcome.Accepted
            val title = obj.primitive("title").orEmpty()
            val message = serverMessage(obj)
            // Duplicate Transaction = the payment already exists on the server (Code 103).
            // Treat as synced: format matched, server has the payment.
            if (title.contains("Duplicate", ignoreCase = true)) return BulkOutcome.Duplicate
            return BulkOutcome.Rejected(
                message = message,
                authFailure = title.contains("Authentication", ignoreCase = true),
            )
        }

        fun parseAccountInfo(body: String): AdminInfo {
            val obj = asObject(body)
            if (obj.primitive("status") != "true") throw PairException(serverMessage(obj))
            return AdminInfo(
                fullname = obj.primitive("fullname").orEmpty(),
                email = obj.primitive("email").orEmpty(),
            )
        }

        private fun asObject(body: String): JsonObject = try {
            Json.parseToJsonElement(body).jsonObject
        } catch (_: Exception) {
            throw PairException("Server returned invalid JSON: ${body.take(120)}")
        }

        private fun JsonObject.primitive(key: String): String? = try {
            this[key]?.jsonPrimitive?.contentOrNull
        } catch (_: Exception) { null }

        private fun serverMessage(obj: JsonObject): String =
            listOf("title", "message")
                .mapNotNull { obj.primitive(it) }
                .filter { it.isNotBlank() }
                .joinToString(" — ")
                .ifEmpty { "Server rejected the request" }
    }
}
