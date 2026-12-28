package com.piprapay.companionplus.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Base64

/** Singleton DataStore — the delegate must live at top level (DataStore rule: one instance per file). */
val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "companionplus")

data class StoredState(
    val serverUrl: String?,
    val hasToken: Boolean,
    val whitelist: List<String>,
    val deviceName: String,
    val adminName: String,
    val adminEmail: String,
    val enabledSenders: Set<String>?,  // null = all enabled (first run)
    val captureEnabled: Boolean,       // SMS reading master switch
    val uploadEnabled: Boolean,        // server upload switch
)

class AppStore(
    private val store: DataStore<Preferences>,
    private val cipher: AesGcmCipher,
) {
    val state: Flow<StoredState> = store.data.map { p ->
        StoredState(
            serverUrl = p[SERVER_URL],
            hasToken = p[TOKEN_ENC] != null,
            whitelist = (p[WHITELIST] ?: emptySet()).sorted(),
            deviceName = p[DEVICE_NAME].orEmpty(),
            adminName = p[ADMIN_NAME].orEmpty(),
            adminEmail = p[ADMIN_EMAIL].orEmpty(),
            enabledSenders = p[ENABLED_SENDERS],
            captureEnabled = p[CAPTURE_ENABLED] ?: true,
            uploadEnabled = p[UPLOAD_ENABLED] ?: true,
        )
    }

    suspend fun save(serverUrl: String, token: String, whitelist: List<String>, deviceName: String) {
        val enc = Base64.getEncoder().encodeToString(cipher.encrypt(token.encodeToByteArray()))
        store.edit { p ->
            p[SERVER_URL] = serverUrl
            p[TOKEN_ENC] = enc
            p[WHITELIST] = whitelist.toSet()
            p[DEVICE_NAME] = deviceName
        }
    }

    suspend fun token(): String? = store.data.first()[TOKEN_ENC]
        ?.let { cipher.decrypt(Base64.getDecoder().decode(it)).decodeToString() }

    suspend fun serverUrl(): String? = store.data.first()[SERVER_URL]

    suspend fun whitelist(): List<String>? = store.data.first()[WHITELIST]?.toList()

    suspend fun saveAdmin(name: String, email: String) {
        store.edit { p ->
            p[ADMIN_NAME] = name
            p[ADMIN_EMAIL] = email
        }
    }

    suspend fun saveWhitelist(senders: List<String>) {
        store.edit { it[WHITELIST] = senders.toSet() }
    }

    suspend fun setCaptureEnabled(enabled: Boolean) {
        store.edit { it[CAPTURE_ENABLED] = enabled }
    }

    suspend fun setUploadEnabled(enabled: Boolean) {
        store.edit { it[UPLOAD_ENABLED] = enabled }
    }

    suspend fun uploadEnabled(): Boolean = store.data.first()[UPLOAD_ENABLED] ?: true

    suspend fun captureEnabled(): Boolean = store.data.first()[CAPTURE_ENABLED] ?: true

    /** null means "all senders enabled" (first run). */
    suspend fun enabledSenders(): Set<String>? = store.data.first()[ENABLED_SENDERS]

    suspend fun setEnabledSenders(enabled: Set<String>) {
        store.edit { it[ENABLED_SENDERS] = enabled }
    }

    suspend fun clear() = store.edit { it.clear() }

    companion object {
        private val SERVER_URL = stringPreferencesKey("server_url")
        private val TOKEN_ENC = stringPreferencesKey("token_enc")
        private val WHITELIST = stringSetPreferencesKey("sender_whitelist")
        private val DEVICE_NAME = stringPreferencesKey("device_name")
        private val ADMIN_NAME = stringPreferencesKey("admin_name")
        private val ADMIN_EMAIL = stringPreferencesKey("admin_email")
        private val ENABLED_SENDERS = stringSetPreferencesKey("enabled_senders")
        private val CAPTURE_ENABLED = booleanPreferencesKey("capture_enabled")
        private val UPLOAD_ENABLED = booleanPreferencesKey("upload_enabled")
    }
}
