package com.piprapay.companionplus.data

/**
 * Server reachability derived from contact timestamps recorded by the sync loop
 * and the upload worker. Pure logic — unit tested in OfflineAwarenessTest.
 */
enum class ServerReachability { UNKNOWN, ONLINE, OFFLINE }

/**
 * [lastOk]/[lastTry] are epoch millis of the last successful / last attempted server
 * contact (0 = never). ONLINE means the most recent attempt succeeded, OFFLINE means
 * the most recent attempt failed.
 */
fun serverReachability(lastOk: Long, lastTry: Long): ServerReachability = when {
    lastTry <= 0L -> ServerReachability.UNKNOWN
    lastOk >= lastTry -> ServerReachability.ONLINE
    else -> ServerReachability.OFFLINE
}

/**
 * True when reaching [url] requires a device network interface — i.e. the host is
 * NOT loopback. A localhost/emulator-host server stays reachable even with Wi-Fi
 * and mobile data off, so "device offline" must never be reported for it.
 * Pure — unit tested in OfflineAwarenessTest.
 */
fun urlNeedsDeviceNetwork(url: String): Boolean {
    val host = runCatching { java.net.URI(url).host }.getOrNull()?.lowercase()
        ?.removePrefix("[")?.removeSuffix("]") ?: return true
    return host != "localhost" && host != "::1" && host != "10.0.2.2" && !host.startsWith("127.")
}

/** Human-friendly age: "just now", "5 min ago", "2 h ago", "3 d ago", "never". */
fun formatAgo(timestamp: Long, now: Long = System.currentTimeMillis()): String {
    if (timestamp <= 0L) return "never"
    val secs = ((now - timestamp) / 1000).coerceAtLeast(0)
    return when {
        secs < 60 -> "just now"
        secs < 3600 -> "${secs / 60} min ago"
        secs < 86_400 -> "${secs / 3600} h ago"
        else -> "${secs / 86_400} d ago"
    }
}