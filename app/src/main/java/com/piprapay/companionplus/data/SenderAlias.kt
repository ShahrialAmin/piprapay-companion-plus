package com.piprapay.companionplus.data

/**
 * Maps known MFS sender aliases to the canonical keys the PipraPay whitelist expects.
 * The server lowercases and exact-matches the sender (pp-functions.php senderWhitelist),
 * so short-code senders like 16247 must be translated to "bkash" before upload.
 */
object SenderAlias {

    private val aliases: List<Pair<List<String>, String>> = listOf(
        listOf("bkash", "16247") to "bkash",
        listOf("nagad", "16167") to "nagad",
        listOf("rocket", "16216", "dbbl") to "rocket",
        listOf("upay", "16268", "ucb") to "upay",
    )

    /**
     * Returns a sender value the server accepts (lowercase):
     *  1. exact whitelist entry
     *  2. known alias -> canonical key, or a whitelisted alias from the same group
     *     (the server lists Rocket as "16216", not "rocket")
     *  3. whitelist entry that matches after dropping spaces/punctuation
     *     ("IBBL" -> "ibbl .", "TAP" -> "tap.")
     *  4. lowercased raw sender (server will reject it; kept for logs/UI)
     */
    fun normalize(rawSender: String, serverWhitelist: List<String>): String {
        val lower = rawSender.trim().lowercase()
        if (lower.isEmpty()) return rawSender
        val listed = serverWhitelist.map { it.lowercase() }
        if (lower in listed) return lower
        aliases.forEach { (needles, canonical) ->
            if (needles.any { lower.contains(it) }) {
                if (canonical in listed) return canonical
                needles.firstOrNull { it in listed }?.let { return it }
                return canonical
            }
        }
        val rawKey = squash(lower)
        if (rawKey.length >= 3) {
            listed.firstOrNull { squash(it) == rawKey }?.let { return it }
        }
        return lower
    }

    private fun squash(value: String): String = value.filter { it.isLetterOrDigit() }
}
