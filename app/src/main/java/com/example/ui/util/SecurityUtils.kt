package com.example.ui.util

import com.example.data.local.WalletTransactionEntity
import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Core platform commission & automatic 30-day Free Trial policy.
 */
object TrialPolicy {
    const val FREE_TRIAL_DAYS = 30
    const val FREE_TRIAL_MS = 30L * 24L * 60L * 60L * 1000L
    const val LOW_COMMISSION_RATE = 0.02 // 2% community-first rate
    const val MIN_ACTIVE_WALLET_PKR = 50
    const val PROMOTION_FEE_PKR = 1000
    const val PROMOTION_DAYS = 7
    const val SESSION_TTL_MS = 24L * 60L * 60L * 1000L // 24 hours

    const val LAUNCH_BANNER_TEXT =
        "Launch Offer: First 1 Month (30 Days) 100% FREE (0% Commission) for All New Drivers & Restaurants!"
    const val LOW_COMMISSION_BADGE =
        "Low 2% Commission — Built to Support Local FairGo Captains & Restaurants"
    const val UNUSUAL_LOGIN_GAP_MS = 7L * 24L * 60L * 60L * 1000L // 7 days
    const val OVER_SPEED_LIMIT_KMH = 70
    const val UNUSUAL_STOP_MS = 3L * 60L * 1000L // 3 minutes
    const val SAFE_ARRIVAL_DELAY_MS = 60_000L // 1 minute after trip completion
    const val LICENSE_GRACE_MS = 30L * 24L * 60L * 60L * 1000L // 30-day license grace period
    const val SELFIE_RECHECK_EVERY_RIDES = 5

    fun isTrialActive(trialEndsAt: Long, trialEnabled: Boolean, now: Long = System.currentTimeMillis()): Boolean {
        return trialEnabled && trialEndsAt > now
    }

    fun daysRemaining(trialEndsAt: Long, trialEnabled: Boolean, now: Long = System.currentTimeMillis()): Int {
        if (!trialEnabled || trialEndsAt <= now) return 0
        val diff = (trialEndsAt - now).toDouble()
        return ceil(diff / (24.0 * 60.0 * 60.0 * 1000.0)).toInt().coerceAtLeast(1)
    }

    /**
     * Returns 0 PKR during active 30-day Free Trial, otherwise 2% rounded to nearest PKR (min 1 if amount > 0).
     */
    fun commissionForAmount(amountPkr: Int, trialActive: Boolean): Int {
        if (trialActive || amountPkr <= 0) return 0
        return (amountPkr * LOW_COMMISSION_RATE).roundToInt().coerceAtLeast(1)
    }

    /**
     * Checks whether a Driver or Restaurant Owner can accept a new ride/food order.
     * During the active 30-day Free Trial, PKR 0 balance is allowed.
     */
    fun canAcceptWork(walletBalancePkr: Int, trialActive: Boolean): Boolean {
        return trialActive || walletBalancePkr >= MIN_ACTIVE_WALLET_PKR
    }
}

/**
 * Input sanitization helpers to strip script/HTML injection vectors and control chars.
 */
object InputSanitizer {
    private val scriptTagRegex = Regex("(?is)<script[^>]*>.*?</script>")
    private val styleTagRegex = Regex("(?is)<style[^>]*>.*?</style>")
    private val htmlTagRegex = Regex("<[^>]*>")
    private val jsSchemeRegex = Regex("(?i)javascript\\s*:")
    private val vbSchemeRegex = Regex("(?i)vbscript\\s*:")
    private val eventAttrRegex = Regex("(?i)on[a-z]+\\s*=")
    private val controlCharRegex = Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F\\u007F]")

    fun sanitizeText(raw: String, maxLen: Int = 500): String {
        val cleaned = raw
            .replace(scriptTagRegex, "")
            .replace(styleTagRegex, "")
            .replace(htmlTagRegex, "")
            .replace(jsSchemeRegex, "")
            .replace(vbSchemeRegex, "")
            .replace(eventAttrRegex, "")
            .replace(controlCharRegex, "")
            .trim()
        return if (cleaned.length > maxLen) cleaned.take(maxLen) else cleaned
    }

    fun sanitizeSearchQuery(raw: String): String {
        return sanitizeText(raw, maxLen = 100)
    }

    fun sanitizePhone(raw: String): String {
        return raw.filter { it.isDigit() || it == '+' || it == '-' }.take(20)
    }

    fun sanitizeTxId(raw: String): String {
        return raw.replace(Regex("[^A-Za-z0-9\\-_]"), "").uppercase().take(40)
    }
}

/**
 * Blockchain-inspired SHA-256 hash chain ledger for wallet top-ups,
 * 2% commission deductions, ad boost payments, and completed ride receipts.
 */
data class WalletLedgerCheck(
    val isValid: Boolean,
    val checkedCount: Int,
    val brokenTxId: Long? = null,
    val tipHashShort: String = "genesis",
    val message: String = "Ledger verified"
)

object WalletLedgerCrypto {
    const val GENESIS_HASH = "0000000000000000000000000000000000000000000000000000000000000000"

    fun computeTxHash(
        userEmail: String,
        txType: String,
        amountPkr: Int,
        balanceAfterPkr: Int,
        referenceCode: String,
        paymentMethod: String,
        status: String,
        createdAt: Long,
        previousHash: String
    ): String {
        val payload = buildString {
            append(userEmail.trim().lowercase()).append('|')
            append(txType).append('|')
            append(amountPkr).append('|')
            append(balanceAfterPkr).append('|')
            append(referenceCode.trim()).append('|')
            append(paymentMethod.trim()).append('|')
            append(status.trim()).append('|')
            append(createdAt).append('|')
            append(previousHash.trim())
        }
        return AdminCryptoVault.sha256Hex(payload)
    }

    fun computeRideHash(
        inquiryId: Long,
        driverId: Long,
        parentEmail: String,
        farePkr: Int,
        commissionPkr: Int,
        otpCode: String,
        completedAt: Long,
        previousHash: String
    ): String {
        val payload = "RIDE|$inquiryId|$driverId|${parentEmail.trim().lowercase()}|$farePkr|$commissionPkr|$otpCode|$completedAt|$previousHash"
        return AdminCryptoVault.sha256Hex(payload)
    }

    /**
     * Verifies cryptographic chain integrity for a user's wallet ledger ordered oldest -> newest.
     * Detects any unauthorized balance edit, dropped record, or hash tampering.
     */
    fun verifyLedgerIntegrity(transactions: List<WalletTransactionEntity>): WalletLedgerCheck {
        if (transactions.isEmpty()) {
            return WalletLedgerCheck(
                isValid = true,
                checkedCount = 0,
                tipHashShort = "genesis",
                message = "Ledger initialized • Ready for SHA-256 chained entries"
            )
        }
        val ordered = transactions.sortedWith(compareBy<WalletTransactionEntity> { it.createdAt }.thenBy { it.id })
        var expectedPrev = GENESIS_HASH
        for (tx in ordered) {
            val recomputed = computeTxHash(
                userEmail = tx.userEmail,
                txType = tx.txType,
                amountPkr = tx.amountPkr,
                balanceAfterPkr = tx.balanceAfterPkr,
                referenceCode = tx.referenceCode,
                paymentMethod = tx.paymentMethod,
                status = tx.status,
                createdAt = tx.createdAt,
                previousHash = tx.previousHash
            )
            if (tx.previousHash != expectedPrev || !MessageDigest.isEqual(
                    recomputed.toByteArray(Charsets.UTF_8),
                    tx.txHash.toByteArray(Charsets.UTF_8)
                )
            ) {
                return WalletLedgerCheck(
                    isValid = false,
                    checkedCount = ordered.size,
                    brokenTxId = tx.id,
                    tipHashShort = AdminCryptoVault.formatShortHash(tx.txHash),
                    message = "SECURITY ALERT: Tampered wallet record detected (#${tx.id}). Action blocked."
                )
            }
            expectedPrev = tx.txHash
        }
        val tip = ordered.last()
        return WalletLedgerCheck(
            isValid = true,
            checkedCount = ordered.size,
            tipHashShort = AdminCryptoVault.formatShortHash(tip.txHash),
            message = "Hash Chain Verified • ${ordered.size} tamper-proof records"
        )
    }

    fun encryptSensitiveField(plain: String): String {
        val clean = plain.trim()
        if (clean.isEmpty()) return ""
        return runCatching { AdminCryptoVault.encryptString(clean) }.getOrElse { "" }
    }

    fun decryptSensitiveField(encrypted: String): String? {
        if (encrypted.isBlank()) return null
        return AdminCryptoVault.decryptString(encrypted)
    }

    fun generateSessionToken(email: String, role: String): Pair<String, Long> {
        val nonce = ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
        val issuedAt = System.currentTimeMillis()
        val expiresAt = issuedAt + TrialPolicy.SESSION_TTL_MS
        val raw = "${email.trim().lowercase()}|$role|$issuedAt|$expiresAt|$nonce"
        val sig = AdminCryptoVault.sha256Hex(raw)
        return "$sig.$nonce" to expiresAt
    }

    fun computeRoleSeal(email: String, role: String, token: String): String {
        return AdminCryptoVault.sha256Hex("ROLE_SEAL|${email.trim().lowercase()}|${role.trim().uppercase()}|$token")
    }
}

/**
 * Privacy masking helpers so sensitive CNIC & personal phone numbers are protected from non-admins.
 */
object DataPrivacyMasker {
    private val pakCnicRegex = Regex("^\\d{5}-\\d{7}-\\d$")

    fun isValidPakCnic13(raw: String): Boolean {
        val clean = raw.trim()
        if (pakCnicRegex.matches(clean)) return true
        val digits = clean.filter { it.isDigit() }
        return digits.length == 13
    }

    fun normalizePakCnic(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        if (digits.length != 13) return raw.trim()
        return "${digits.substring(0, 5)}-${digits.substring(5, 12)}-${digits.substring(12, 13)}"
    }

    /** Masks CNIC to `XXXXX-****123-X` for non-admins. */
    fun maskCnic(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        if (digits.length < 13) return if (raw.isBlank()) "Not provided" else "*****-*******-*"
        return "XXXXX-****${digits.substring(9, 12)}-${digits.substring(12, 13)}"
    }

    /** Masks phone number to `03XX-****567` for non-admins during rides. */
    fun maskPhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        if (digits.length < 7) return if (raw.isBlank()) "Hidden" else "***-****"
        val prefix = digits.take(4)
        val suffix = digits.takeLast(3)
        return "$prefix-****$suffix"
    }
}

object LicensePolicy {
    const val STATUS_PERMANENT = "PERMANENT"
    const val STATUS_LEARNER = "LEARNER"
    const val STATUS_NONE = "NONE"

    const val TIER_AI_PRE_VERIFIED = "AI_PRE_VERIFIED"
    const val TIER_MANUAL_REVIEW = "MANUAL_REVIEW"
    const val TIER_MANUAL_APPROVED = "MANUAL_APPROVED"

    fun graceDaysRemaining(graceEndsAt: Long, now: Long = System.currentTimeMillis()): Int {
        if (graceEndsAt <= now) return 0
        val diff = (graceEndsAt - now).toDouble()
        return ceil(diff / (24.0 * 60.0 * 60.0 * 1000.0)).toInt().coerceAtLeast(1)
    }

    fun shortBadgeText(licenseStatus: String, graceEndsAt: Long): String {
        val days = graceDaysRemaining(graceEndsAt)
        return when (licenseStatus.uppercase()) {
            STATUS_PERMANENT -> "100% License & CNIC Verified"
            STATUS_LEARNER -> if (days > 0) "Learner Permit • ${days}d Left" else "Learner Permit • Renewal Due"
            STATUS_NONE -> if (days > 0) "CNIC & Vehicle Verified • License Pending (${days}d)" else "License Pending • Grace Expired"
            else -> "100% License & CNIC Verified"
        }
    }

    fun isSchoolService(serviceFocus: String, vehicleType: String, serviceMode: String): Boolean {
        return serviceFocus.contains("School", ignoreCase = true) ||
            vehicleType.contains("School", ignoreCase = true) ||
            serviceMode.contains("School", ignoreCase = true)
    }
}

