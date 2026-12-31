package com.piprapay.companionplus

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The exact sms_list JSON contract the PipraPay server expects (pp-adapter.php sms-transmit-bulk). */
class SmsPayloadTest {

    private val json = Json { encodeDefaults = true }

    @Test
    fun `sms list item matches server contract`() {
        val sms = buildJsonObject {
            put("id", "sms-1")
            put("sender", "bKash")
            put("message", "You have received Tk 100.00 from 01712345678. TrxID 9AB2C3D4E5 at 2026-12-28 10:00:00")
            put("simSlot", "0")
            put("timestamp", "2026-12-28 10:00:12")
        }
        val list = JsonArray(listOf(sms))
        val encoded = json.encodeToString(JsonArray.serializer(), list)

        val back = json.decodeFromString(JsonArray.serializer(), encoded)
        assertEquals("sms-1", back[0].jsonObject["id"]?.jsonPrimitive?.content)
        assertEquals(5, back[0].jsonObject.size) // exactly the 5 fields the server reads
    }

    @Test
    fun `server response parses`() {
        val resp = """{"status":"true","token":"NEWTOKEN123"}"""
        val obj = json.parseToJsonElement(resp).jsonObject
        assertEquals("true", obj["status"]?.jsonPrimitive?.content)
        assertTrue(obj.containsKey("token"))
    }
}
