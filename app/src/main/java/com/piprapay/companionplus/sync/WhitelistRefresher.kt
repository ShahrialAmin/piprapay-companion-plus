package com.piprapay.companionplus.sync

import com.piprapay.companionplus.data.AppGraph

/**
 * Pure merge rule — unit tested in OfflineAwarenessTest.
 *
 * - Senders removed server-side drop out of the enabled set.
 * - The user's on/off choice for senders that still exist is preserved.
 * - Newly added senders (in [fresh] but not in the previously cached
 *   [previousWhitelist]) default to ON — a sender the user explicitly turned off
 *   was already in [previousWhitelist], so it stays off.
 */
fun mergeEnabledSenders(
    previousEnabled: Set<String>?,
    previousWhitelist: List<String>?,
    fresh: List<String>,
): Set<String> {
    val result = LinkedHashSet<String>()
    for (sender in fresh) {
        val known = previousWhitelist == null || sender in previousWhitelist
        if (previousEnabled == null || sender in previousEnabled || !known) result += sender
    }
    return result
}

/**
 * Re-fetches the sender whitelist from the server and applies it while preserving
 * the user's toggles (new senders default on). Throws on failure — callers decide
 * whether to surface the error (UI) or log it (background sync).
 */
object WhitelistRefresher {

    suspend fun refresh(): List<String> {
        val store = AppGraph.store
        val url = store.serverUrl() ?: error("Not paired")
        val token = store.token() ?: error("Not paired")
        val fresh = AppGraph.api.senders(url, token)
        apply(fresh)
        return fresh
    }

    suspend fun apply(fresh: List<String>) {
        val store = AppGraph.store
        val previous = store.enabledSenders()
        val known = store.whitelist()
        store.saveWhitelist(fresh)
        store.setEnabledSenders(mergeEnabledSenders(previous, known, fresh))
    }
}