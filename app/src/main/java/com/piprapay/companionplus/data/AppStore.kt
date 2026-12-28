package com.piprapay.companionplus.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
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

    suspend fun clear() = store.edit { it.clear() }

    companion object {
        private val SERVER_URL = stringPreferencesKey("server_url")
        private val TOKEN_ENC = stringPreferencesKey("token_enc")
        private val WHITELIST = stringSetPreferencesKey("sender_whitelist")
        private val DEVICE_NAME = stringPreferencesKey("device_name")
    }
}
