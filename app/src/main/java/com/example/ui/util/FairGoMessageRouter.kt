package com.example.ui.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Unified server-side compatible router for `/api/messages/webhook` (TextBee Android SMS Gateway
 * & WhatsApp Business Webhook). Parses offline SMS keywords and dispatches privacy-shielded
 * outbound notifications with an optional real HTTP webhook push when Admin configures gateway URLs.
 */
sealed class ParsedGatewayCommand {
    data class RideBook(val pickup: String, val drop: String) : ParsedGatewayCommand()
    data class FoodOrder(val restaurantCode: String, val itemName: String) : ParsedGatewayCommand()
    data class StatusCheck(val invoiceNumber: String) : ParsedGatewayCommand()
    data class ParentStop(val invoiceNumber: String) : ParsedGatewayCommand()
    data class ParentSos(val invoiceNumber: String) : ParsedGatewayCommand()
    data class Unknown(val rawText: String) : ParsedGatewayCommand()
}

object FairGoMessageRouter {
    const val WEBHOOK_ROUTE = "/api/messages/webhook"

    /**
     * Parses incoming offline SMS or WhatsApp keyword messages:
     * - `RIDE [Pickup] TO [Drop]`
     * - `FOOD [RestaurantCode] [Item]`
     * - `STATUS [InvoiceNo]`
     * - `STOP [InvoiceNo]`
     * - `SOS [InvoiceNo]`
     */
    fun parseWebhookCommand(rawMessage: String): ParsedGatewayCommand {
        val clean = InputSanitizer.sanitizeText(rawMessage, 240).trim()
        if (clean.isEmpty()) return ParsedGatewayCommand.Unknown(clean)

        val upper = clean.uppercase()
        return when {
            upper.startsWith("RIDE ") -> {
                val payload = clean.substring(5).trim()
                val splitIdx = payload.uppercase().indexOf(" TO ")
                if (splitIdx > 0) {
                    val pickup = payload.substring(0, splitIdx).trim()
                    val drop = payload.substring(splitIdx + 4).trim()
                    if (pickup.isNotBlank() && drop.isNotBlank()) {
                        ParsedGatewayCommand.RideBook(pickup, drop)
                    } else {
                        ParsedGatewayCommand.Unknown(clean)
                    }
                } else {
                    ParsedGatewayCommand.Unknown(clean)
                }
            }
            upper.startsWith("FOOD ") -> {
                val parts = clean.substring(5).trim().split(Regex("\\s+"), limit = 2)
                if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                    ParsedGatewayCommand.FoodOrder(parts[0].uppercase(), parts[1].trim())
                } else {
                    ParsedGatewayCommand.Unknown(clean)
                }
            }
            upper.startsWith("STATUS ") -> {
                val inv = clean.substring(7).trim().uppercase()
                if (inv.isNotBlank()) ParsedGatewayCommand.StatusCheck(inv)
                else ParsedGatewayCommand.Unknown(clean)
            }
            upper.startsWith("STOP ") -> {
                val inv = clean.substring(5).trim().uppercase()
                if (inv.isNotBlank()) ParsedGatewayCommand.ParentStop(inv)
                else ParsedGatewayCommand.Unknown(clean)
            }
            upper.startsWith("SOS ") -> {
                val inv = clean.substring(4).trim().uppercase()
                if (inv.isNotBlank()) ParsedGatewayCommand.ParentSos(inv)
                else ParsedGatewayCommand.Unknown(clean)
            }
            else -> ParsedGatewayCommand.Unknown(clean)
        }
    }

    /**
     * Best-effort real HTTP dispatch to a configured TextBee Android SMS Gateway
     * or WhatsApp Webhook URL. Returns `"SENT"` on HTTP 2xx, `"QUEUED"` if unconfigured
     * (local offline router mode), or `"FAILED"` on network/HTTP error.
     */
    suspend fun dispatchOutboundToGateway(
        gatewayUrl: String,
        apiKey: String,
        deviceId: String,
        channel: String,
        maskedTargetId: String,
        invoiceNumber: String,
        privacyShieldedBody: String
    ): String = withContext(Dispatchers.IO) {
        val cleanUrl = gatewayUrl.trim()
        if (cleanUrl.isEmpty() || (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://"))) {
            return@withContext "QUEUED"
        }
        val safeBody = FairGoPrivacyUtils.redactSensitivePii(privacyShieldedBody)
        var conn: HttpURLConnection? = null
        return@withContext try {
            conn = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 5000
                readTimeout = 5000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                if (apiKey.isNotBlank()) {
                    setRequestProperty("x-api-key", apiKey.trim())
                }
            }
            val payload = JSONObject().apply {
                put("route", WEBHOOK_ROUTE)
                put("channel", channel)
                put("deviceId", deviceId.trim())
                put("maskedTargetId", maskedTargetId)
                put("invoiceNumber", invoiceNumber)
                put("message", safeBody)
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }
            val code = conn.responseCode
            if (code in 200..299) "SENT" else "FAILED"
        } catch (_: Exception) {
            "FAILED"
        } finally {
            conn?.disconnect()
        }
    }
}
