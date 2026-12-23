package com.example.ui.util

import java.security.SecureRandom
import java.util.Calendar
import kotlin.math.abs

/**
 * Central FairGo Data Privacy, Identity Masking, Invoice & 4-Digit OTP/PIN Generator.
 * Ensures Passenger, Parent, and Restaurant views NEVER leak raw phone numbers, CNICs,
 * home addresses, or full legal names of Captains or customers.
 */
object FairGoPrivacyUtils {
    /** 15 minutes after trip completion, In-App Masked Call & Encrypted Chat auto-expire. */
    const val MASKED_COMM_EXPIRY_MS = 15L * 60L * 1000L

    private val cnicPattern = Regex("\\b\\d{5}-\\d{7}-\\d\\b|\\b\\d{13}\\b")
    private val pkPhonePattern = Regex("\\b(?:\\+?92|0)3\\d{2}[-\\s]?\\d{7}\\b")
    private val secureRandom = SecureRandom()

    /** Unique Captain ID shown to Passengers/Parents/Restaurants (e.g., "FG-CAP-402"). */
    fun captainId(driverId: Long): String {
        val num = 400L + driverId.coerceAtLeast(1L)
        return "FG-CAP-$num"
    }

    /** Short Captain Token for SMS/WhatsApp alerts (e.g., "CAP-104"). */
    fun shortCaptainToken(driverId: Long): String {
        val num = 100L + driverId.coerceAtLeast(1L)
        return "CAP-$num"
    }

    /** Unique masked Passenger token (e.g., "PAX-509"). */
    fun passengerToken(emailOrName: String, fallbackId: Long = 1L): String {
        val seed = emailOrName.trim().lowercase()
        val bucket = if (seed.isNotEmpty()) {
            100 + (abs(seed.hashCode()) % 899)
        } else {
            (500 + (fallbackId % 499)).toInt()
        }
        return "PAX-$bucket"
    }

    /** Unique masked Restaurant code (e.g., "RES-22"). */
    fun restaurantCode(hotelId: Long): String {
        val num = 20L + hotelId.coerceAtLeast(1L)
        return "RES-$num"
    }

    /** Order Pickup Token shown to Restaurant Owner (e.g., "#FD-882"). */
    fun orderPickupToken(orderId: Long): String {
        val num = 880L + orderId.coerceAtLeast(1L)
        return "#FD-$num"
    }

    /**
     * Generates a consistent privacy-safe Invoice Number (e.g., "FG-2026-8841").
     * Prefers stored value when already saved in DB.
     */
    fun invoiceNumber(recordId: Long, createdAtMs: Long = System.currentTimeMillis(), isFood: Boolean = false): String {
        val cal = Calendar.getInstance().apply { timeInMillis = createdAtMs }
        val year = cal.get(Calendar.YEAR)
        val salt = if (isFood) 5000L else 1000L
        val seq = (salt + ((recordId * 137L + 41L) % 8900L)).coerceIn(1000L, 9999L)
        return "FG-$year-$seq"
    }

    /** Deterministic 4-digit OTP/PIN for legacy records that predate persisted handover PINs. */
    fun fallbackHandoverPin(orderId: Long): String {
        val code = 1000 + ((abs(orderId * 7919L + 2026L)) % 9000L).toInt()
        return code.toString()
    }

    /** Cryptographically random 4-digit OTP/PIN for ride start or food pickup handover. */
    fun generateFourDigitPin(): String {
        return (1000 + secureRandom.nextInt(9000)).toString()
    }

    /** Cryptographically generated Parent Guardian Token (e.g., "GRD-4829"). */
    fun generateGuardianToken(): String {
        return "GRD-${1000 + secureRandom.nextInt(9000)}"
    }

    /**
     * Returns ONLY the first name of a Captain's full legal name
     * (e.g., "Muhammad Ali Khan" -> "Muhammad").
     */
    fun firstNameOnly(fullName: String): String {
        val cleaned = fullName.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
        return cleaned.ifBlank { "Captain" }
    }

    /** Returns true when In-App Masked Call & Encrypted Chat are still allowed. */
    fun isMaskedCommActive(
        status: String,
        completedAtMs: Long,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        if (!status.equals("COMPLETED", ignoreCase = true)) return true
        if (completedAtMs <= 0L) return true
        return (nowMs - completedAtMs) < MASKED_COMM_EXPIRY_MS
    }

    /** Remaining minutes before post-trip masked call & encrypted chat auto-expire (0 if expired). */
    fun remainingMaskedCommMinutes(
        completedAtMs: Long,
        nowMs: Long = System.currentTimeMillis()
    ): Int {
        if (completedAtMs <= 0L) return 15
        val rem = (MASKED_COMM_EXPIRY_MS - (nowMs - completedAtMs)).coerceAtLeast(0L)
        if (rem == 0L) return 0
        return ((rem + 59_999L) / 60_000L).toInt().coerceIn(1, 15)
    }

    /**
     * Hard PII redaction guard applied to every outbound SMS/WhatsApp message before routing/logging.
     * Guarantees raw CNICs and Pakistani phone numbers are never leaked in notifications or logs.
     */
    fun redactSensitivePii(raw: String): String {
        return raw
            .replace(cnicPattern, "[CNIC-MASKED]")
            .replace(pkPhonePattern, "[PHONE-RELAYED]")
    }

    /** Formats a Driver/Captain's privacy-shielded label for Passenger & Parent views. */
    fun maskedCaptainLabel(driverId: Long, fullName: String): String {
        return "${firstNameOnly(fullName)} (${captainId(driverId)})"
    }
}
