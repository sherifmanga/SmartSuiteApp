package com.sherif.smartsuite

import com.sherif.smartsuite.qr.QrParser
import com.sherif.smartsuite.ui.QrPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QrParserTest {

    @Test
    fun `https link is a link payload`() {
        val payload = QrParser.parse("https://example.com/path?a=1")
        assertTrue(payload is QrPayload.Link)
        assertEquals("https://example.com/path?a=1", (payload as QrPayload.Link).url)
    }

    @Test
    fun `wifi payload exposes ssid and security`() {
        val payload = QrParser.parse("WIFI:T:WPA;S:MyNet;P:secret;;")
        assertTrue(payload is QrPayload.Wifi)
        payload as QrPayload.Wifi
        assertEquals("MyNet", payload.ssid)
        assertEquals("WPA", payload.security)
    }

    @Test
    fun `wifi payload without security falls back to nopass`() {
        val payload = QrParser.parse("WIFI:S:OpenNet;;")
        payload as QrPayload.Wifi
        assertEquals("nopass", payload.security)
    }

    @Test
    fun `otpauth payload reads issuer and account`() {
        val payload = QrParser.parse("otpauth://totp/GitHub:sherif@example.com?secret=ABC&issuer=GitHub")
        assertTrue(payload is QrPayload.Otp)
        payload as QrPayload.Otp
        assertEquals("GitHub", payload.issuer)
        assertEquals("sherif@example.com", payload.account)
    }

    @Test
    fun `plain text stays text`() {
        val payload = QrParser.parse("  hello world  ")
        assertTrue(payload is QrPayload.Text)
        assertEquals("hello world", (payload as QrPayload.Text).value)
    }

    @Test
    fun `parser is case insensitive about the scheme`() {
        assertTrue(QrParser.parse("wifi:S:Home;;") is QrPayload.Wifi)
        assertTrue(QrParser.parse("OTPAUTH://totp/A:b?secret=1") is QrPayload.Otp)
    }
}
