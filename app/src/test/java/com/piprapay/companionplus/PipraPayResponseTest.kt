package com.piprapay.companionplus

import com.piprapay.companionplus.data.PairException
import com.piprapay.companionplus.data.PipraPayApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Pins the exact JSON contract from pp-adapter.php (login + sms-transmit-sender). */
class PipraPayResponseTest {

    @Test
    fun `login success returns token`() {
        val body = """{"status": "true", "token": "NEWTOKEN123"}"""
        assertEquals("NEWTOKEN123", PipraPayApi.parseLoginResponse(body))
    }

    @Test
    fun `login failure surfaces server title and message`() {
        val body = """{"status": "false", "title": "Invalid Credentials", "message": "Please enter the correct credentials"}"""
        try {
            PipraPayApi.parseLoginResponse(body)
            fail("Expected PairException")
        } catch (e: PairException) {
            assertTrue(e.message!!.contains("Invalid Credentials"))
            assertTrue(e.message!!.contains("Please enter the correct credentials"))
        }
    }

    @Test
    fun `demo restriction is surfaced`() {
        val body = """{"status":"false","title":"Demo Restriction","message":"This feature is disabled in the demo version."}"""
        try {
            PipraPayApi.parseLoginResponse(body)
            fail("Expected PairException")
        } catch (e: PairException) {
            assertTrue(e.message!!.contains("Demo Restriction"))
        }
    }

    @Test
    fun `invalid json surfaces a snippet not a crash`() {
        try {
            PipraPayApi.parseLoginResponse("<html>gateway error</html>")
            fail("Expected PairException")
        } catch (e: PairException) {
            assertTrue(e.message!!.contains("invalid JSON"))
            assertTrue(e.message!!.contains("gateway error"))
        }
    }

    @Test
    fun `empty token is rejected`() {
        try {
            PipraPayApi.parseLoginResponse("""{"status":"true","token":""}""")
            fail("Expected PairException")
        } catch (e: PairException) {
            assertTrue(e.message!!.contains("empty token"))
        }
    }

    @Test
    fun `senders whitelist parses`() {
        val body = """{"status": "true", "senders": ["bkash", "nagad", "16216", "upay"]}"""
        assertEquals(listOf("bkash", "nagad", "16216", "upay"), PipraPayApi.parseSendersResponse(body))
    }

    @Test
    fun `senders missing field is rejected`() {
        try {
            PipraPayApi.parseSendersResponse("""{"status":"true"}""")
            fail("Expected PairException")
        } catch (e: PairException) {
            assertTrue(e.message!!.contains("whitelist missing"))
        }
    }
}
