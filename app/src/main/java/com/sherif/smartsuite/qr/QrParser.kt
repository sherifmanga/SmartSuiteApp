package com.sherif.smartsuite.qr

import com.sherif.smartsuite.ui.QrPayload

/**
 * Turns a raw barcode payload into the shape the bottom sheet knows how to guide.
 * Pure Kotlin so it runs in plain JVM unit tests.
 */
object QrParser {

    fun parse(raw: String): QrPayload {
        val value = raw.trim()
        return when {
            value.startsWith("otpauth://", ignoreCase = true) -> parseOtp(value)
            value.startsWith("WIFI:", ignoreCase = true) -> parseWifi(value)
            value.startsWith("http://", ignoreCase = true) ||
                value.startsWith("https://", ignoreCase = true) -> QrPayload.Link(value)
            else -> QrPayload.Text(value)
        }
    }

    private fun parseWifi(value: String): QrPayload.Wifi {
        val body = value.substringAfter("WIFI:")
        val fields = body.split(';').mapNotNull { part ->
            val index = part.indexOf(':')
            if (index <= 0) null else part.substring(0, index).uppercase() to part.substring(index + 1)
        }.toMap()
        return QrPayload.Wifi(
            ssid = fields["S"].orEmpty(),
            security = fields["T"].takeUnless { it.isNullOrBlank() } ?: "nopass"
        )
    }

    private fun parseOtp(value: String): QrPayload.Otp {
        val withoutScheme = value.substringAfter("://")
        val path = withoutScheme.substringBefore('?').substringAfter('/', "")
        val query = withoutScheme.substringAfter('?', "")
        val issuerParam = query.split('&')
            .map { it.split('=') }
            .firstOrNull { it.size == 2 && it[0] == "issuer" }
            ?.get(1)
            ?.replace("+", " ")
        val label = path.replace("+", " ")
        val issuer = issuerParam ?: label.substringBefore(':', label)
        val account = if (label.contains(':')) label.substringAfter(':') else label
        return QrPayload.Otp(issuer = issuer, account = account)
    }
}
