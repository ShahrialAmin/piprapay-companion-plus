package com.piprapay.companionplus

import com.piprapay.companionplus.data.ServerReachability
import com.piprapay.companionplus.data.formatAgo
import com.piprapay.companionplus.data.serverReachability
import com.piprapay.companionplus.data.urlNeedsDeviceNetwork
import com.piprapay.companionplus.sync.mergeEnabledSenders
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Offline-awareness logic: server reachability derivation, "last check" formatting
 * and the whitelist merge rule used by manual + auto refresh. All pure functions.
 */
class ServerStatusTest {

    @Test
    fun `never contacted is unknown`() {
        assertEquals(ServerReachability.UNKNOWN, serverReachability(0, 0))
    }

    @Test
    fun `last attempt succeeded is online`() {
        assertEquals(ServerReachability.ONLINE, serverReachability(100, 100))
        // A later success than the last failed attempt is also online.
        assertEquals(ServerReachability.ONLINE, serverReachability(300, 200))
    }

    @Test
    fun `last attempt failed is offline`() {
        assertEquals(ServerReachability.OFFLINE, serverReachability(100, 200))
        // Fresh install that never succeeded but already failed once.
        assertEquals(ServerReachability.OFFLINE, serverReachability(0, 50))
    }

    @Test
    fun `formatAgo buckets`() {
        val now = 1_000_000_000_000L
        assertEquals("never", formatAgo(0, now))
        assertEquals("just now", formatAgo(now - 30_000, now))
        assertEquals("just now", formatAgo(now, now))
        assertEquals("5 min ago", formatAgo(now - 5 * 60_000, now))
        assertEquals("59 min ago", formatAgo(now - 59 * 60_000, now))
        assertEquals("2 h ago", formatAgo(now - 2 * 3_600_000, now))
        assertEquals("23 h ago", formatAgo(now - 23 * 3_600_000, now))
        assertEquals("3 d ago", formatAgo(now - 3 * 86_400_000, now))
    }
}

class UrlNeedsDeviceNetworkTest {

    @Test
    fun `loopback urls stay reachable without any network`() {
        assertFalse(urlNeedsDeviceNetwork("http://localhost/pp"))
        assertFalse(urlNeedsDeviceNetwork("http://127.0.0.1:8080/pp"))
        assertFalse(urlNeedsDeviceNetwork("http://10.0.2.2/pp"))
        assertFalse(urlNeedsDeviceNetwork("http://[::1]:8080/pp"))
    }

    @Test
    fun `remote and lan urls need a device network`() {
        assertTrue(urlNeedsDeviceNetwork("https://example.com/pp"))
        assertTrue(urlNeedsDeviceNetwork("http://192.168.0.5/pp")) // LAN needs Wi-Fi
        assertTrue(urlNeedsDeviceNetwork("http://10.0.0.5/pp"))
        assertTrue(urlNeedsDeviceNetwork("not a url"))             // unparseable -> conservative
    }
}

class WhitelistMergeTest {

    @Test
    fun `first run enables everything`() {
        assertEquals(
            setOf("bkash", "nagad"),
            mergeEnabledSenders(null, null, listOf("bkash", "nagad")),
        )
    }

    @Test
    fun `removed senders drop and user toggles persist`() {
        // User had turned nagad OFF; server removed upay from the whitelist.
        val result = mergeEnabledSenders(
            previousEnabled = setOf("bkash", "rocket"),
            previousWhitelist = listOf("bkash", "nagad", "rocket", "upay"),
            fresh = listOf("bkash", "nagad", "rocket"),
        )
        assertEquals(setOf("bkash", "rocket"), result)
    }

    @Test
    fun `newly added senders default on`() {
        // "tap" was not in the previously cached whitelist — admin just added it.
        val result = mergeEnabledSenders(
            previousEnabled = setOf("bkash"),
            previousWhitelist = listOf("bkash"),
            fresh = listOf("bkash", "tap"),
        )
        assertEquals(setOf("bkash", "tap"), result)
    }

    @Test
    fun `explicitly disabled sender stays off while whitelisted`() {
        // nagad is known (was in the cached whitelist) and not enabled -> user turned it off.
        val result = mergeEnabledSenders(
            previousEnabled = setOf("bkash"),
            previousWhitelist = listOf("bkash", "nagad"),
            fresh = listOf("bkash", "nagad"),
        )
        assertEquals(setOf("bkash"), result)
    }

    @Test
    fun `empty fresh whitelist yields empty enabled set`() {
        assertEquals(
            emptySet<String>(),
            mergeEnabledSenders(setOf("bkash"), listOf("bkash"), emptyList()),
        )
    }
}