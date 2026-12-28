package com.piprapay.companionplus

import com.piprapay.companionplus.data.BulkOutcome
import com.piprapay.companionplus.data.PipraPayApi
import com.piprapay.companionplus.data.SenderAlias
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SenderAliasTest {

    private val whitelist = listOf("bkash", "nagad", "16216", "upay", "tap.", "ibbl .", "01847-348685", "16259", "pathaopay", "telecash", "09638-900800")

    @Test
    fun `short code senders map to provider keys`() {
        assertEquals("bkash", SenderAlias.normalize("16247", whitelist))
        assertEquals("nagad", SenderAlias.normalize("16167", whitelist))
        assertEquals("upay", SenderAlias.normalize("16268", whitelist))
        // 16216 is itself whitelisted — passthrough beats alias mapping (documented order)
        assertEquals("16216", SenderAlias.normalize("16216", whitelist))
        assertEquals("rocket", SenderAlias.normalize("dbbl", whitelist))
    }

    @Test
    fun `alphanumeric sender already in whitelist passes through`() {
        assertEquals("bkash", SenderAlias.normalize("bKash", whitelist))
        assertEquals("pathaopay", SenderAlias.normalize("PathaoPay", whitelist))
    }

    @Test
    fun `whitelisted non-ascii-style senders survive`() {
        assertEquals("tap.", SenderAlias.normalize("TAP.", whitelist))
        assertEquals("01847-348685", SenderAlias.normalize("01847-348685", whitelist))
    }

    @Test
    fun `unknown sender is lowercased raw (server decides)`() {
        assertEquals("unknownbank", SenderAlias.normalize("UnknownBank", whitelist))
    }
}

class BulkResponseTest {

    @Test
    fun `accepted on success`() {
        val body = """{"status": "true", "title": "SMS Data Created", "message": "The sms data has been created successfully."}"""
        assertEquals(BulkOutcome.Accepted, PipraPayApi.parseBulkResponse(body))
    }

    @Test
    fun `duplicate transaction detected`() {
        val body = """{"status": "false", "title": "Duplicate Transaction", "message": "The provided Transaction ID already exists in our system."}"""
        val outcome = PipraPayApi.parseBulkResponse(body)
        assertTrue(outcome is BulkOutcome.Rejected)
        assertFalse((outcome as BulkOutcome.Rejected).authFailure)
    }

    @Test
    fun `authentication failure flagged for retry`() {
        val body = """{"status": "false", "title": "Authentication Failed", "message": "Please try again or scan the QR code again."}"""
        val outcome = PipraPayApi.parseBulkResponse(body)
        assertTrue((outcome as BulkOutcome.Rejected).authFailure)
    }

    @Test
    fun `invalid message code 101 is a non-auth rejection`() {
        val body = """{"status": "false", "title": "Invalid or unknown MFS message", "message": "Please fill in all required fields before proceeding."}"""
        val outcome = PipraPayApi.parseBulkResponse(body)
        assertFalse((outcome as BulkOutcome.Rejected).authFailure)
    }

    @Test
    fun `concatenated or garbage body does not crash`() {
        val body = """{"status":"true"}{"status":"false"}"""
        val outcome = PipraPayApi.parseBulkResponse(body)
        assertTrue(outcome is BulkOutcome.Rejected)
    }
}
