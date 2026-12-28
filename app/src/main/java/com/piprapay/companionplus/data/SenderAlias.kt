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

    /** Raw sender if the whitelist already contains it; else the matched canonical key; else lowercased raw. */
    fun normalize(rawSender: String, serverWhitelist: List<String>): String {
        val lower = rawSender.trim().lowercase()
        if (lower.isEmpty()) return rawSender
        if (serverWhitelist.any { it.lowercase() == lower }) return lower
        aliases.forEach { (needles, canonical) ->
            if (needles.any { lower.contains(it) }) return canonical
        }
        return lower
    }
}
