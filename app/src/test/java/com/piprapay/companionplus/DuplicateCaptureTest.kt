package com.piprapay.companionplus

import com.piprapay.companionplus.data.contentHash
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Duplicate-capture scenarios.
 *
 * Production bug: the two capture paths (SMS broadcast + inbox observer/backfill)
 * see the SAME SMS with DIFFERENT timestamps (broadcast `timestampMillis` vs the
 * inbox provider's stored date). The old dedupe key included the timestamp, so
 * the UNIQUE contentHash index never fired and one payment landed twice — then
 * "Retry" uploaded both copies. Fixes:
 *  - contentHash(sender, message): no timestamp in the key -> exact copies collapse
 *  - SmsIngest.store TrxID check (DAO-level, one row per payment)
 *  - server Code-103 Duplicate mapping stays as the last safety net
 */
class DuplicateCaptureTest {

    private val body = "You have received Tk 500.00 from 01712345678. Fee Tk 0.00. " +
        "Balance Tk 1,234.00. TrxID 9AB12CD3EF at 01 Jan 2027 10:30am"

    @Test
    fun `same SMS from both capture paths hashes identically`() {
        // Path A (broadcast) and path B (inbox provider) deliver the same
        // content; contentHash has no timestamp input, so both collapse to one
        // key and the UNIQUE index keeps exactly one row.
        assertEquals(contentHash("16247", body), contentHash("16247", body))
        assertEquals(64, contentHash("16247", body).length) // SHA-256 hex
    }

    @Test
    fun `different sender or body hashes differently`() {
        assertNotEquals(contentHash("16247", body), contentHash("16167", body))
        assertNotEquals(contentHash("16247", body), contentHash("16247", body + " "))
    }

    @Test
    fun `distinct payments (different TrxIDs) are not duplicates`() {
        // Two real 500 Tk cashouts have different TrxIDs -> different bodies ->
        // both must queue (dedupe must not eat legitimate payments).
        val first = body.replace("9AB12CD3EF", "9AB12CD3E0")
        val second = body.replace("9AB12CD3EF", "9AB12CD3E1")
        assertNotEquals(contentHash("16247", first), contentHash("16247", second))
    }

    @Test
    fun `simulated payments with fresh TrxIDs queue every time`() {
        // SimulateScreen randomizes the TrxID per visit ("SIM"+UUID), so repeat
        // simulations are never mistaken for duplicates by the content key.
        val a = body.replace("9AB12CD3EF", "SIMA1B2C3D4")
        val b = body.replace("9AB12CD3EF", "SIM9F8E7D6C")
        assertNotEquals(contentHash("bkash", a), contentHash("bkash", b))
    }
}