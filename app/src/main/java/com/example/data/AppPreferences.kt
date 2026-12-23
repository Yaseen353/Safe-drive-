package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.util.AdminCryptoVault
import com.example.ui.util.DecryptedFaceResult
import com.example.ui.util.EncryptedFaceResult
import java.io.File
import java.security.MessageDigest
import org.json.JSONArray
import org.json.JSONObject

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    URDU("ur", "اردو")
}

enum class GateStatus(val key: String) {
    NONE("NONE"),
    GUEST("GUEST"),
    VERIFIED("VERIFIED")
}

data class UserPrefsState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val gateStatus: GateStatus = GateStatus.NONE,
    val userName: String = "",
    val userRole: String = "PARENT", // "PARENT", "DRIVER", or "OWNER"
    val userPhone: String = "",
    val userEmail: String = "",
    val userCnic: String = "",
    val userAddress: String = "",
    val userPhotoPath: String = "",
    val ownerVehicleLabel: String = "",
    val reminderEnabled: Boolean = false,
    val pickHour: Int = 7,
    val pickMinute: Int = 15,
    val dropHour: Int = 14,
    val dropMinute: Int = 0,
    val parentArchiveEmail: String = "",
    val driverArchiveEmail: String = "",
    val lastArchiveAt: Long = 0L,
    val lastArchiveSummary: String = "",
    val passengerVerificationStatus: String = "", // "", "PENDING", "APPROVED", "REJECTED"
    val isEmailOtpVerified: Boolean = false,
    val lastLoginAt: Long = 0L,
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val sessionToken: String = "",
    val sessionExpiresAt: Long = 0L,
    val roleIntegritySeal: String = "",
    val isSubAdminMode: Boolean = false,
    val shareLocationConsent: Boolean = true,
    val shareAnalyticsConsent: Boolean = true,
    val savedHomeAddress: String = "Qasimabad, Hyderabad",
    val savedWorkAddress: String = "Auto Bhan Road, Latifabad",
    val savedRecentAddress: String = "Saddar Bazaar, Hyderabad",
    val smsGatewayUrl: String = "",
    val smsGatewayDeviceId: String = "",
    val smsGatewayApiKey: String = "",
    val whatsappWebhookUrl: String = "",
    val parentGuardianToken: String = "",
    val linkedChildPassengerId: String = "",
    val guardian2Name: String = "",
    val guardian2Phone: String = "",
    val womenAutoShareEnabled: Boolean = true,
    val womenAudioShieldEnabled: Boolean = false
)

data class AdminPaymentAccount(
    val bankOrWalletName: String = "EasyPaisa / JazzCash",
    val accountTitle: String = "",
    val accountNumber: String = "",
    val monthlyFeePkr: Int = 1000,
    val instructions: String = "First 30 days are FREE for every new driver. After the free trial, send the monthly fee to this account and upload the payment screenshot."
)

data class ManagedPaymentAccount(
    val id: String,
    val type: String, // "JAZZCASH", "EASYPAISA", "BANK", "CASH"
    val providerName: String, // e.g. "JazzCash", "EasyPaisa", "Meezan Bank", "HBL", "Cash on Delivery / Ride"
    val accountTitle: String = "",
    val accountNumber: String = "",
    val iban: String = "",
    val qrNote: String = "",
    val isEnabled: Boolean = true
)

data class PendingPaymentProof(
    val id: String,
    val invoiceNumber: String,
    val userEmail: String,
    val userName: String,
    val userRole: String,
    val amountPkr: Int,
    val methodLabel: String,
    val tid: String,
    val screenshotPath: String = "",
    val note: String = "",
    val status: String = "PENDING", // "PENDING", "APPROVED", "REJECTED"
    val createdAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long = 0L
)

data class CachedRestaurantSummary(
    val id: Long,
    val name: String,
    val city: String,
    val area: String,
    val category: String,
    val deliveryTime: String
)

data class AdminSecurityVaultInfo(
    val isConfigured: Boolean = false,
    val hasFaceReference: Boolean = false,
    val faceReferencePath: String = "",
    val securityNoteHint: String = "",
    val isFaceEncrypted: Boolean = false,
    val chainVerified: Boolean = false,
    val chainBlockCount: Int = 0,
    val chainTipHashShort: String = "none",
    val chainStatusNote: String = "Not sealed yet",
    val failedAttempts: Int = 0,
    val lockoutRemainingMs: Long = 0L
)

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences("saferide_prefs", Context.MODE_PRIVATE)

    fun read(): UserPrefsState {
        val langCode = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code)
        val lang = if (langCode == AppLanguage.URDU.code) AppLanguage.URDU else AppLanguage.ENGLISH
        val gateKey = prefs.getString(KEY_GATE_STATUS, GateStatus.NONE.key)
        val gate = GateStatus.entries.firstOrNull { it.key == gateKey } ?: GateStatus.NONE

        return UserPrefsState(
            language = lang,
            gateStatus = gate,
            userName = prefs.getString(KEY_USER_NAME, "") ?: "",
            userRole = prefs.getString(KEY_USER_ROLE, "PARENT") ?: "PARENT",
            userPhone = prefs.getString(KEY_USER_PHONE, "") ?: "",
            userEmail = prefs.getString(KEY_USER_EMAIL, "") ?: "",
            userCnic = prefs.getString(KEY_USER_CNIC, "") ?: "",
            userAddress = prefs.getString(KEY_USER_ADDRESS, "") ?: "",
            userPhotoPath = prefs.getString(KEY_USER_PHOTO_PATH, "") ?: "",
            ownerVehicleLabel = prefs.getString(KEY_OWNER_VEHICLE_LABEL, "") ?: "",
            reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, false),
            pickHour = prefs.getInt(KEY_PICK_HOUR, 7),
            pickMinute = prefs.getInt(KEY_PICK_MINUTE, 15),
            dropHour = prefs.getInt(KEY_DROP_HOUR, 14),
            dropMinute = prefs.getInt(KEY_DROP_MINUTE, 0),
            parentArchiveEmail = prefs.getString(KEY_PARENT_ARCHIVE_EMAIL, "") ?: "",
            isSubAdminMode = prefs.getBoolean(KEY_IS_SUB_ADMIN_MODE, false),
            shareLocationConsent = prefs.getBoolean(KEY_SHARE_LOCATION_CONSENT, true),
            shareAnalyticsConsent = prefs.getBoolean(KEY_SHARE_ANALYTICS_CONSENT, true),
            savedHomeAddress = prefs.getString(KEY_SAVED_HOME_ADDRESS, "Qasimabad, Hyderabad") ?: "Qasimabad, Hyderabad",
            savedWorkAddress = prefs.getString(KEY_SAVED_WORK_ADDRESS, "Auto Bhan Road, Latifabad") ?: "Auto Bhan Road, Latifabad",
            savedRecentAddress = prefs.getString(KEY_SAVED_RECENT_ADDRESS, "Saddar Bazaar, Hyderabad") ?: "Saddar Bazaar, Hyderabad",
            driverArchiveEmail = prefs.getString(KEY_DRIVER_ARCHIVE_EMAIL, "") ?: "",
            lastArchiveAt = prefs.getLong(KEY_LAST_ARCHIVE_AT, 0L),
            lastArchiveSummary = prefs.getString(KEY_LAST_ARCHIVE_SUMMARY, "") ?: "",
            passengerVerificationStatus = prefs.getString(KEY_PASSENGER_VERIFICATION_STATUS, "") ?: "",
            isEmailOtpVerified = prefs.getBoolean(KEY_EMAIL_OTP_VERIFIED, false),
            lastLoginAt = prefs.getLong(KEY_LAST_LOGIN_AT, 0L),
            emergencyContactName = prefs.getString(KEY_EMERGENCY_NAME, "") ?: "",
            emergencyContactPhone = prefs.getString(KEY_EMERGENCY_PHONE, "") ?: "",
            sessionToken = prefs.getString(KEY_SESSION_TOKEN, "") ?: "",
            sessionExpiresAt = prefs.getLong(KEY_SESSION_EXPIRES_AT, 0L),
            roleIntegritySeal = prefs.getString(KEY_ROLE_SEAL, "") ?: "",
            smsGatewayUrl = prefs.getString(KEY_SMS_GATEWAY_URL, "") ?: "",
            smsGatewayDeviceId = prefs.getString(KEY_SMS_GATEWAY_DEVICE_ID, "") ?: "",
            smsGatewayApiKey = prefs.getString(KEY_SMS_GATEWAY_API_KEY, "") ?: "",
            whatsappWebhookUrl = prefs.getString(KEY_WHATSAPP_WEBHOOK_URL, "") ?: "",
            parentGuardianToken = prefs.getString(KEY_PARENT_GUARDIAN_TOKEN, "") ?: "",
            linkedChildPassengerId = prefs.getString(KEY_LINKED_CHILD_PAX_ID, "") ?: "",
            guardian2Name = prefs.getString(KEY_GUARDIAN2_NAME, "") ?: "",
            guardian2Phone = prefs.getString(KEY_GUARDIAN2_PHONE, "") ?: "",
            womenAutoShareEnabled = prefs.getBoolean(KEY_WOMEN_AUTO_SHARE, true),
            womenAudioShieldEnabled = prefs.getBoolean(KEY_WOMEN_AUDIO_SHIELD, false)
        )
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun setGuestMode() {
        prefs.edit()
            .putString(KEY_GATE_STATUS, GateStatus.GUEST.key)
            .apply()
    }

    fun setVerifiedUser(
        name: String,
        role: String,
        phone: String,
        email: String,
        cnic: String,
        passengerVerificationStatus: String = if (role == "PARENT") "PENDING" else "",
        isEmailOtpVerified: Boolean = true,
        lastLoginAt: Long = System.currentTimeMillis()
    ) {
        val cleanEmail = email.trim().lowercase()
        val (token, expiresAt) = com.example.ui.util.WalletLedgerCrypto.generateSessionToken(cleanEmail, role)
        val roleSeal = com.example.ui.util.WalletLedgerCrypto.computeRoleSeal(cleanEmail, role, token)
        prefs.edit()
            .putString(KEY_GATE_STATUS, GateStatus.VERIFIED.key)
            .putString(KEY_USER_NAME, name.trim())
            .putString(KEY_USER_ROLE, role)
            .putString(KEY_USER_PHONE, phone.trim())
            .putString(KEY_USER_EMAIL, cleanEmail)
            .putString(KEY_USER_CNIC, cnic.trim())
            .putString(KEY_PASSENGER_VERIFICATION_STATUS, passengerVerificationStatus)
            .putBoolean(KEY_EMAIL_OTP_VERIFIED, isEmailOtpVerified)
            .putLong(KEY_LAST_LOGIN_AT, lastLoginAt)
            .putString(KEY_SESSION_TOKEN, token)
            .putLong(KEY_SESSION_EXPIRES_AT, expiresAt)
            .putString(KEY_ROLE_SEAL, roleSeal)
            .apply()
        if (email.isNotBlank()) {
            if (role == "DRIVER" || role == "OWNER") {
                setDriverArchiveEmail(email.trim().lowercase())
            } else {
                setParentArchiveEmail(email.trim().lowercase())
            }
        }
    }

    fun updateProfileDetails(
        role: String,
        name: String,
        phone: String,
        email: String,
        cnic: String,
        address: String,
        photoPath: String,
        ownerVehicleLabel: String,
        passengerVerificationStatus: String
    ) {
        prefs.edit()
            .putString(KEY_GATE_STATUS, GateStatus.VERIFIED.key)
            .putString(KEY_USER_ROLE, role)
            .putString(KEY_USER_NAME, name.trim())
            .putString(KEY_USER_PHONE, phone.trim())
            .putString(KEY_USER_EMAIL, email.trim().lowercase())
            .putString(KEY_USER_CNIC, cnic.trim())
            .putString(KEY_USER_ADDRESS, address.trim())
            .putString(KEY_USER_PHOTO_PATH, photoPath)
            .putString(KEY_OWNER_VEHICLE_LABEL, ownerVehicleLabel.trim())
            .putString(KEY_PASSENGER_VERIFICATION_STATUS, passengerVerificationStatus)
            .apply()
        if (email.isNotBlank()) {
            if (role == "DRIVER" || role == "OWNER") {
                setDriverArchiveEmail(email.trim().lowercase())
            } else {
                setParentArchiveEmail(email.trim().lowercase())
            }
        }
    }

    fun setPassengerVerificationStatus(status: String) {
        prefs.edit().putString(KEY_PASSENGER_VERIFICATION_STATUS, status).apply()
    }

    fun resetGate() {
        prefs.edit()
            .putString(KEY_GATE_STATUS, GateStatus.NONE.key)
            .putBoolean(KEY_EMAIL_OTP_VERIFIED, false)
            .apply()
    }

    fun signOutAndLockSession() {
        prefs.edit()
            .putString(KEY_GATE_STATUS, GateStatus.NONE.key)
            .putString(KEY_USER_NAME, "")
            .putString(KEY_USER_PHONE, "")
            .putString(KEY_USER_EMAIL, "")
            .putString(KEY_USER_CNIC, "")
            .putString(KEY_USER_ADDRESS, "")
            .putString(KEY_USER_PHOTO_PATH, "")
            .putString(KEY_OWNER_VEHICLE_LABEL, "")
            .putString(KEY_PASSENGER_VERIFICATION_STATUS, "")
            .putBoolean(KEY_EMAIL_OTP_VERIFIED, false)
            .putLong(KEY_LAST_LOGIN_AT, 0L)
            .putString(KEY_SESSION_TOKEN, "")
            .putLong(KEY_SESSION_EXPIRES_AT, 0L)
            .putString(KEY_ROLE_SEAL, "")
            .apply()
    }

    fun saveEmergencyContact(name: String, phone: String) {
        prefs.edit()
            .putString(KEY_EMERGENCY_NAME, name.trim())
            .putString(KEY_EMERGENCY_PHONE, phone.trim())
            .apply()
    }

    fun verifyActiveSessionIntegrity(expectedRole: String? = null): Boolean {
        val state = read()
        if (state.gateStatus != GateStatus.VERIFIED) return false
        if (state.sessionToken.isBlank() || state.sessionExpiresAt <= System.currentTimeMillis()) return false
        val expectedSeal = com.example.ui.util.WalletLedgerCrypto.computeRoleSeal(
            state.userEmail,
            state.userRole,
            state.sessionToken
        )
        if (state.roleIntegritySeal != expectedSeal) return false
        if (expectedRole != null && !state.userRole.equals(expectedRole, ignoreCase = true)) return false
        return true
    }

    fun saveReminderSettings(
        enabled: Boolean,
        pickHour: Int,
        pickMinute: Int,
        dropHour: Int,
        dropMinute: Int
    ) {
        prefs.edit()
            .putBoolean(KEY_REMINDER_ENABLED, enabled)
            .putInt(KEY_PICK_HOUR, pickHour)
            .putInt(KEY_PICK_MINUTE, pickMinute)
            .putInt(KEY_DROP_HOUR, dropHour)
            .putInt(KEY_DROP_MINUTE, dropMinute)
            .apply()
    }

    fun setParentArchiveEmail(email: String) {
        prefs.edit().putString(KEY_PARENT_ARCHIVE_EMAIL, email.trim()).apply()
    }

    fun setDriverArchiveEmail(email: String) {
        prefs.edit().putString(KEY_DRIVER_ARCHIVE_EMAIL, email.trim()).apply()
    }

    fun recordArchive(timestampMs: Long, summary: String) {
        prefs.edit()
            .putLong(KEY_LAST_ARCHIVE_AT, timestampMs)
            .putString(KEY_LAST_ARCHIVE_SUMMARY, summary)
            .apply()
    }

    private fun sha256(value: String): String {
        val normalized = value.trim().lowercase().replace(Regex("\\s+"), " ")
        val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun readEncryptedSecretHash(encKey: String, legacyKey: String): String {
        val enc = prefs.getString(encKey, null)
        if (!enc.isNullOrBlank()) {
            val decrypted = AdminCryptoVault.decryptString(enc)
            if (!decrypted.isNullOrBlank()) return decrypted
        }
        return prefs.getString(legacyKey, "") ?: ""
    }

    private fun appendVaultBlock(event: String, payloadDigest: String) {
        val existingEnc = prefs.getString(KEY_ADMIN_CHAIN_ENC, null)
        val existingPlain = existingEnc?.let { AdminCryptoVault.decryptString(it) }
        val (updatedJson, _) = AdminCryptoVault.appendBlock(existingPlain, event, payloadDigest)
        val updatedEnc = AdminCryptoVault.encryptString(updatedJson)
        prefs.edit().putString(KEY_ADMIN_CHAIN_ENC, updatedEnc).apply()
    }

    fun getAdminLockoutRemainingMs(): Long {
        val until = prefs.getLong(KEY_ADMIN_LOCKOUT_UNTIL_MS, 0L)
        return (until - System.currentTimeMillis()).coerceAtLeast(0L)
    }

    fun getAdminFailedAttempts(): Int = prefs.getInt(KEY_ADMIN_FAILED_ATTEMPTS, 0)

    fun getAdminPinHash(): String {
        val stored = readEncryptedSecretHash(KEY_ADMIN_PIN_ENC, KEY_ADMIN_PIN_HASH)
        if (stored.isNotBlank()) return stored
        return sha256(prefs.getString(KEY_ADMIN_PIN, DEFAULT_ADMIN_PIN) ?: DEFAULT_ADMIN_PIN)
    }

    fun verifyAdminPin(pin: String): Boolean {
        val clean = pin.trim()
        if (clean.isEmpty()) return false
        if (getAdminLockoutRemainingMs() > 0L) return false

        val storedHash = getAdminPinHash()
        val (matched, needsMigration) = AdminCryptoVault.verifySecret(
            rawSecret = clean,
            storedHash = storedHash,
            normalize = false
        )
        if (matched) {
            prefs.edit()
                .putInt(KEY_ADMIN_FAILED_ATTEMPTS, 0)
                .putLong(KEY_ADMIN_LOCKOUT_UNTIL_MS, 0L)
                .apply()
            if (needsMigration) {
                // Seamlessly upgrade legacy SHA-256 PIN into Keystore AES-256-GCM + PBKDF2-SHA256
                val pbkdf2Hash = AdminCryptoVault.hashSecretPbkdf2(clean, normalize = false)
                val enc = AdminCryptoVault.encryptString(pbkdf2Hash)
                prefs.edit()
                    .putString(KEY_ADMIN_PIN_ENC, enc)
                    .remove(KEY_ADMIN_PIN_HASH)
                    .remove(KEY_ADMIN_PIN)
                    .apply()
                appendVaultBlock("PIN_MIGRATED_PBKDF2", AdminCryptoVault.sha256Hex(pbkdf2Hash))
            } else {
                appendVaultBlock("LOGIN_UNLOCKED", AdminCryptoVault.sha256Hex("ok:${System.currentTimeMillis() / 1000L}"))
            }
            return true
        }

        val nextFails = prefs.getInt(KEY_ADMIN_FAILED_ATTEMPTS, 0) + 1
        if (nextFails >= MAX_ADMIN_FAILED_ATTEMPTS) {
            val lockUntil = System.currentTimeMillis() + ADMIN_LOCKOUT_MS
            prefs.edit()
                .putInt(KEY_ADMIN_FAILED_ATTEMPTS, 0)
                .putLong(KEY_ADMIN_LOCKOUT_UNTIL_MS, lockUntil)
                .apply()
            appendVaultBlock("LOGIN_LOCKED_OUT", AdminCryptoVault.sha256Hex("lock:$lockUntil"))
        } else {
            prefs.edit().putInt(KEY_ADMIN_FAILED_ATTEMPTS, nextFails).apply()
        }
        return false
    }

    fun setAdminPin(newPin: String) {
        val clean = newPin.trim()
        if (clean.length >= 4) {
            val pbkdf2Hash = AdminCryptoVault.hashSecretPbkdf2(clean, normalize = false)
            val enc = AdminCryptoVault.encryptString(pbkdf2Hash)
            prefs.edit()
                .putString(KEY_ADMIN_PIN_ENC, enc)
                .remove(KEY_ADMIN_PIN_HASH)
                .remove(KEY_ADMIN_PIN)
                .putInt(KEY_ADMIN_FAILED_ATTEMPTS, 0)
                .putLong(KEY_ADMIN_LOCKOUT_UNTIL_MS, 0L)
                .apply()
            appendVaultBlock("PIN_ROTATED", AdminCryptoVault.sha256Hex(pbkdf2Hash))
        }
    }

    fun getAdminSecurityVaultInfo(): AdminSecurityVaultInfo {
        val configured = prefs.getBoolean(KEY_ADMIN_VAULT_CONFIGURED, false)
        val facePath = prefs.getString(KEY_ADMIN_FACE_PATH, "") ?: ""
        val hint = prefs.getString(KEY_ADMIN_EXTRA_QUESTION_HINT, "") ?: ""
        val hasFace = facePath.isNotBlank() && File(facePath).exists()
        val isFaceEncrypted = facePath.endsWith(".enc", ignoreCase = true)

        val chainEnc = prefs.getString(KEY_ADMIN_CHAIN_ENC, null)
        val chainPlain = chainEnc?.let { AdminCryptoVault.decryptString(it) }
        val pinHash = readEncryptedSecretHash(KEY_ADMIN_PIN_ENC, KEY_ADMIN_PIN_HASH)
        val pinDigest = if (pinHash.startsWith("pbkdf2:")) AdminCryptoVault.sha256Hex(pinHash) else null
        val faceSha = prefs.getString(KEY_ADMIN_FACE_SHA256, null)

        val chainCheck = if (!chainPlain.isNullOrBlank()) {
            AdminCryptoVault.verifyChain(chainPlain, pinDigest, faceSha)
        } else if (!chainEnc.isNullOrBlank()) {
            // Encrypted ledger existed but decryption failed -> possible tamper!
            com.example.ui.util.VaultChainCheck(
                isValid = false,
                blockCount = 0,
                tipHashShort = "err",
                statusNote = "Encrypted ledger failed Keystore verification"
            )
        } else {
            com.example.ui.util.VaultChainCheck(
                isValid = false,
                blockCount = 0,
                tipHashShort = "none",
                statusNote = if (configured) "Legacy vault — re-save to seal chain" else "AES-256 Keystore ready"
            )
        }

        return AdminSecurityVaultInfo(
            isConfigured = configured,
            hasFaceReference = hasFace,
            faceReferencePath = facePath,
            securityNoteHint = hint,
            isFaceEncrypted = isFaceEncrypted,
            chainVerified = chainCheck.isValid,
            chainBlockCount = chainCheck.blockCount,
            chainTipHashShort = chainCheck.tipHashShort,
            chainStatusNote = chainCheck.statusNote,
            failedAttempts = getAdminFailedAttempts(),
            lockoutRemainingMs = getAdminLockoutRemainingMs()
        )
    }

    fun saveAdminSecurityVault(
        context: Context,
        dob: String,
        grandfatherDeathDate: String,
        motherDeathMonth: String,
        motherDeathDate: String,
        motherDeathYear: String,
        extraHint: String,
        extraAnswer: String,
        faceReferencePath: String
    ): Result<Unit> {
        val faceResult = AdminCryptoVault.encryptFacePhotoToVault(context, faceReferencePath)
        val (encryptedFacePath, faceSha256) = when (faceResult) {
            is EncryptedFaceResult.Success -> faceResult.encryptedPath to faceResult.sha256Hex
            is EncryptedFaceResult.Error -> return Result.failure(IllegalStateException(faceResult.message))
        }

        val dobEnc = AdminCryptoVault.encryptString(AdminCryptoVault.hashSecretPbkdf2(dob, normalize = true))
        val gfEnc = AdminCryptoVault.encryptString(AdminCryptoVault.hashSecretPbkdf2(grandfatherDeathDate, normalize = true))
        val mmEnc = AdminCryptoVault.encryptString(AdminCryptoVault.hashSecretPbkdf2(motherDeathMonth, normalize = true))
        val mdEnc = AdminCryptoVault.encryptString(AdminCryptoVault.hashSecretPbkdf2(motherDeathDate, normalize = true))
        val myEnc = AdminCryptoVault.encryptString(AdminCryptoVault.hashSecretPbkdf2(motherDeathYear, normalize = true))
        val extraEnc = if (extraAnswer.isNotBlank()) {
            AdminCryptoVault.encryptString(AdminCryptoVault.hashSecretPbkdf2(extraAnswer, normalize = true))
        } else {
            ""
        }

        val wasConfigured = prefs.getBoolean(KEY_ADMIN_VAULT_CONFIGURED, false)
        prefs.edit()
            .putBoolean(KEY_ADMIN_VAULT_CONFIGURED, true)
            .putString(KEY_ADMIN_DOB_ENC, dobEnc)
            .putString(KEY_ADMIN_GRANDFATHER_DEATH_ENC, gfEnc)
            .putString(KEY_ADMIN_MOTHER_DEATH_MONTH_ENC, mmEnc)
            .putString(KEY_ADMIN_MOTHER_DEATH_DATE_ENC, mdEnc)
            .putString(KEY_ADMIN_MOTHER_DEATH_YEAR_ENC, myEnc)
            .putString(KEY_ADMIN_EXTRA_QUESTION_HINT, extraHint.trim())
            .putString(KEY_ADMIN_EXTRA_ANSWER_ENC, extraEnc)
            .remove(KEY_ADMIN_DOB_HASH)
            .remove(KEY_ADMIN_GRANDFATHER_DEATH_HASH)
            .remove(KEY_ADMIN_MOTHER_DEATH_MONTH_HASH)
            .remove(KEY_ADMIN_MOTHER_DEATH_DATE_HASH)
            .remove(KEY_ADMIN_MOTHER_DEATH_YEAR_HASH)
            .remove(KEY_ADMIN_EXTRA_ANSWER_HASH)
            .putString(KEY_ADMIN_FACE_PATH, encryptedFacePath)
            .putString(KEY_ADMIN_FACE_SHA256, faceSha256)
            .apply()

        val sealedDigest = AdminCryptoVault.sha256Hex("$dobEnc|$gfEnc|$mmEnc|$mdEnc|$myEnc|$extraEnc") + "|$faceSha256"
        appendVaultBlock(if (wasConfigured) "VAULT_UPDATED" else "VAULT_SEALED", sealedDigest)
        return Result.success(Unit)
    }

    fun decryptAdminFaceForVerification(context: Context): DecryptedFaceResult {
        val facePath = prefs.getString(KEY_ADMIN_FACE_PATH, "") ?: ""
        val expectedSha = prefs.getString(KEY_ADMIN_FACE_SHA256, "") ?: ""
        return AdminCryptoVault.decryptFacePhotoForVerification(context, facePath, expectedSha)
    }

    fun recordAdminFaceVerificationBlock(confidenceScore: Int) {
        appendVaultBlock("FACE_VERIFIED", AdminCryptoVault.sha256Hex("score:$confidenceScore:${System.currentTimeMillis()}"))
    }

    fun verifyAdminSecurityAnswers(
        dob: String,
        grandfatherDeathDate: String,
        motherDeathMonth: String,
        motherDeathDate: String,
        motherDeathYear: String,
        extraAnswer: String
    ): Boolean {
        if (!prefs.getBoolean(KEY_ADMIN_VAULT_CONFIGURED, false)) return false
        val dobHash = readEncryptedSecretHash(KEY_ADMIN_DOB_ENC, KEY_ADMIN_DOB_HASH)
        val gfHash = readEncryptedSecretHash(KEY_ADMIN_GRANDFATHER_DEATH_ENC, KEY_ADMIN_GRANDFATHER_DEATH_HASH)
        val mmHash = readEncryptedSecretHash(KEY_ADMIN_MOTHER_DEATH_MONTH_ENC, KEY_ADMIN_MOTHER_DEATH_MONTH_HASH)
        val mdHash = readEncryptedSecretHash(KEY_ADMIN_MOTHER_DEATH_DATE_ENC, KEY_ADMIN_MOTHER_DEATH_DATE_HASH)
        val myHash = readEncryptedSecretHash(KEY_ADMIN_MOTHER_DEATH_YEAR_ENC, KEY_ADMIN_MOTHER_DEATH_YEAR_HASH)
        val extraHash = readEncryptedSecretHash(KEY_ADMIN_EXTRA_ANSWER_ENC, KEY_ADMIN_EXTRA_ANSWER_HASH)

        val dobOk = AdminCryptoVault.verifySecret(dob, dobHash, normalize = true).first
        val gfOk = AdminCryptoVault.verifySecret(grandfatherDeathDate, gfHash, normalize = true).first
        val mmOk = AdminCryptoVault.verifySecret(motherDeathMonth, mmHash, normalize = true).first
        val mdOk = AdminCryptoVault.verifySecret(motherDeathDate, mdHash, normalize = true).first
        val myOk = AdminCryptoVault.verifySecret(motherDeathYear, myHash, normalize = true).first
        val extraOk = extraHash.isBlank() || AdminCryptoVault.verifySecret(extraAnswer, extraHash, normalize = true).first
        return dobOk && gfOk && mmOk && mdOk && myOk && extraOk
    }

    fun getAdminPaymentAccount(): AdminPaymentAccount {
        return AdminPaymentAccount(
            bankOrWalletName = prefs.getString(KEY_PAY_BANK_NAME, "EasyPaisa / JazzCash") ?: "EasyPaisa / JazzCash",
            accountTitle = prefs.getString(KEY_PAY_ACCOUNT_TITLE, "") ?: "",
            accountNumber = prefs.getString(KEY_PAY_ACCOUNT_NUMBER, "") ?: "",
            monthlyFeePkr = prefs.getInt(KEY_PAY_MONTHLY_FEE, 1000).coerceAtLeast(0),
            instructions = prefs.getString(
                KEY_PAY_INSTRUCTIONS,
                "First 30 days are FREE for every new driver. After the free trial, send the monthly fee to this account and upload the payment screenshot."
            ) ?: ""
        )
    }

    fun saveAdminPaymentAccount(account: AdminPaymentAccount) {
        prefs.edit()
            .putString(KEY_PAY_BANK_NAME, account.bankOrWalletName.trim())
            .putString(KEY_PAY_ACCOUNT_TITLE, account.accountTitle.trim())
            .putString(KEY_PAY_ACCOUNT_NUMBER, account.accountNumber.trim())
            .putInt(KEY_PAY_MONTHLY_FEE, account.monthlyFeePkr.coerceAtLeast(0))
            .putString(KEY_PAY_INSTRUCTIONS, account.instructions.trim())
            .apply()
    }

    fun getAdminReportEmail(): String {
        return prefs.getString(KEY_ADMIN_REPORT_EMAIL, "") ?: ""
    }

    fun setAdminReportEmail(email: String) {
        prefs.edit().putString(KEY_ADMIN_REPORT_EMAIL, email.trim()).apply()
    }

    // Sub-Admin / Moderator role helpers (Owner Admin can delegate doc review only)
    fun setSubAdminMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IS_SUB_ADMIN_MODE, enabled).apply()
    }

    fun isSubAdminMode(): Boolean = prefs.getBoolean(KEY_IS_SUB_ADMIN_MODE, false)

    fun hasSubAdminPin(): Boolean = !prefs.getString(KEY_SUB_ADMIN_PIN_HASH, null).isNullOrBlank()

    fun setSubAdminPin(pin: String) {
        val clean = pin.trim()
        if (clean.length >= 4) {
            prefs.edit().putString(KEY_SUB_ADMIN_PIN_HASH, sha256(clean)).apply()
        }
    }

    fun verifySubAdminPin(pin: String): Boolean {
        val saved = prefs.getString(KEY_SUB_ADMIN_PIN_HASH, null).orEmpty()
        if (saved.isBlank()) return false
        return saved == sha256(pin.trim())
    }

    // Data & Privacy Permissions toggles
    fun savePrivacyConsents(shareLocation: Boolean, shareAnalytics: Boolean) {
        prefs.edit()
            .putBoolean(KEY_SHARE_LOCATION_CONSENT, shareLocation)
            .putBoolean(KEY_SHARE_ANALYTICS_CONSENT, shareAnalytics)
            .apply()
    }

    // FairGo Saved Places pills (Home, Work, Recent)
    fun saveFairGoPlaces(home: String, work: String, recent: String) {
        prefs.edit()
            .putString(KEY_SAVED_HOME_ADDRESS, home.trim())
            .putString(KEY_SAVED_WORK_ADDRESS, work.trim())
            .putString(KEY_SAVED_RECENT_ADDRESS, recent.trim())
            .apply()
    }

    fun saveGatewayConfig(
        smsUrl: String,
        deviceId: String,
        apiKey: String,
        whatsappUrl: String
    ) {
        prefs.edit()
            .putString(KEY_SMS_GATEWAY_URL, smsUrl.trim())
            .putString(KEY_SMS_GATEWAY_DEVICE_ID, deviceId.trim())
            .putString(KEY_SMS_GATEWAY_API_KEY, apiKey.trim())
            .putString(KEY_WHATSAPP_WEBHOOK_URL, whatsappUrl.trim())
            .apply()
    }

    fun saveParentGuardianLink(token: String, childPassengerId: String) {
        prefs.edit()
            .putString(KEY_PARENT_GUARDIAN_TOKEN, token.trim().uppercase())
            .putString(KEY_LINKED_CHILD_PAX_ID, childPassengerId.trim().uppercase())
            .apply()
    }

    fun saveWomenSafetySettings(
        guardian2Name: String,
        guardian2Phone: String,
        autoShare: Boolean,
        audioShield: Boolean
    ) {
        prefs.edit()
            .putString(KEY_GUARDIAN2_NAME, guardian2Name.trim())
            .putString(KEY_GUARDIAN2_PHONE, guardian2Phone.trim())
            .putBoolean(KEY_WOMEN_AUTO_SHARE, autoShare)
            .putBoolean(KEY_WOMEN_AUDIO_SHIELD, audioShield)
            .apply()
    }

    fun getManagedPaymentAccounts(): List<ManagedPaymentAccount> {
        val raw = prefs.getString(KEY_MANAGED_PAYMENT_ACCOUNTS, null)
        if (raw.isNullOrBlank()) {
            return defaultManagedPaymentAccounts()
        }
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        ManagedPaymentAccount(
                            id = obj.optString("id", "acc_$i"),
                            type = obj.optString("type", "BANK"),
                            providerName = obj.optString("providerName", "Bank Account"),
                            accountTitle = obj.optString("accountTitle", ""),
                            accountNumber = obj.optString("accountNumber", ""),
                            iban = obj.optString("iban", ""),
                            qrNote = obj.optString("qrNote", ""),
                            isEnabled = obj.optBoolean("isEnabled", true)
                        )
                    )
                }
            }.ifEmpty { defaultManagedPaymentAccounts() }
        }.getOrElse { defaultManagedPaymentAccounts() }
    }

    fun saveManagedPaymentAccounts(accounts: List<ManagedPaymentAccount>) {
        val arr = JSONArray()
        accounts.forEach { acc ->
            arr.put(
                JSONObject().apply {
                    put("id", acc.id)
                    put("type", acc.type)
                    put("providerName", acc.providerName.trim())
                    put("accountTitle", acc.accountTitle.trim())
                    put("accountNumber", acc.accountNumber.trim())
                    put("iban", acc.iban.trim())
                    put("qrNote", acc.qrNote.trim())
                    put("isEnabled", acc.isEnabled)
                }
            )
        }
        prefs.edit().putString(KEY_MANAGED_PAYMENT_ACCOUNTS, arr.toString()).apply()
    }

    private fun defaultManagedPaymentAccounts(): List<ManagedPaymentAccount> {
        val legacy = getAdminPaymentAccount()
        return listOf(
            ManagedPaymentAccount(
                id = "jazzcash_default",
                type = "JAZZCASH",
                providerName = "JazzCash",
                accountTitle = legacy.accountTitle.ifBlank { "FairGo Official (Edit in Admin)" },
                accountNumber = legacy.accountNumber.ifBlank { "03XX-XXXXXXX" },
                qrNote = "Tap Copy # and attach payment screenshot with TID",
                isEnabled = true
            ),
            ManagedPaymentAccount(
                id = "easypaisa_default",
                type = "EASYPAISA",
                providerName = "EasyPaisa",
                accountTitle = legacy.accountTitle.ifBlank { "FairGo Official (Edit in Admin)" },
                accountNumber = legacy.accountNumber.ifBlank { "03XX-XXXXXXX" },
                qrNote = "Instant EasyPaisa mobile wallet transfer",
                isEnabled = true
            ),
            ManagedPaymentAccount(
                id = "bank_meezan_default",
                type = "BANK",
                providerName = "Meezan Bank",
                accountTitle = legacy.accountTitle.ifBlank { "FairGo Technologies (Set in Admin)" },
                accountNumber = "0000-0000000000",
                iban = "PK00MEZN0000000000000000",
                qrNote = "Online / IBFT transfer — enter TID after sending",
                isEnabled = true
            ),
            ManagedPaymentAccount(
                id = "cash_default",
                type = "CASH",
                providerName = "Cash Payment",
                accountTitle = "Pay Directly on Ride / Delivery",
                qrNote = "Toggle OFF in Admin if you want digital-only payments",
                isEnabled = true
            )
        )
    }

    fun getPaymentProofs(): List<PendingPaymentProof> {
        val raw = prefs.getString(KEY_PAYMENT_PROOFS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        PendingPaymentProof(
                            id = obj.optString("id", "prf_$i"),
                            invoiceNumber = obj.optString("invoiceNumber", ""),
                            userEmail = obj.optString("userEmail", ""),
                            userName = obj.optString("userName", ""),
                            userRole = obj.optString("userRole", "PARENT"),
                            amountPkr = obj.optInt("amountPkr", 0),
                            methodLabel = obj.optString("methodLabel", ""),
                            tid = obj.optString("tid", ""),
                            screenshotPath = obj.optString("screenshotPath", ""),
                            note = obj.optString("note", ""),
                            status = obj.optString("status", "PENDING"),
                            createdAt = obj.optLong("createdAt", 0L),
                            reviewedAt = obj.optLong("reviewedAt", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.createdAt }
        }.getOrDefault(emptyList())
    }

    private fun savePaymentProofs(list: List<PendingPaymentProof>) {
        val arr = JSONArray()
        list.take(120).forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("invoiceNumber", p.invoiceNumber)
                    put("userEmail", p.userEmail)
                    put("userName", p.userName)
                    put("userRole", p.userRole)
                    put("amountPkr", p.amountPkr)
                    put("methodLabel", p.methodLabel)
                    put("tid", p.tid)
                    put("screenshotPath", p.screenshotPath)
                    put("note", p.note)
                    put("status", p.status)
                    put("createdAt", p.createdAt)
                    put("reviewedAt", p.reviewedAt)
                }
            )
        }
        prefs.edit().putString(KEY_PAYMENT_PROOFS, arr.toString()).apply()
    }

    fun addPaymentProof(proof: PendingPaymentProof) {
        val current = getPaymentProofs().toMutableList()
        current.add(0, proof)
        savePaymentProofs(current)
    }

    fun updatePaymentProofStatus(proofId: String, status: String) {
        val updated = getPaymentProofs().map { p ->
            if (p.id == proofId) p.copy(status = status, reviewedAt = System.currentTimeMillis()) else p
        }
        savePaymentProofs(updated)
    }

    // Instant local cache (Android SharedPreferences equivalent of localStorage)
    // so menus, saved places, and masked tokens appear immediately before network/DB settles.
    fun saveCachedUserToken(maskedToken: String) {
        prefs.edit().putString(KEY_CACHED_USER_TOKEN, maskedToken.trim()).apply()
    }

    fun getCachedUserToken(): String {
        return prefs.getString(KEY_CACHED_USER_TOKEN, "") ?: ""
    }

    fun saveCachedRestaurants(items: List<CachedRestaurantSummary>) {
        val arr = JSONArray()
        items.take(40).forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("name", r.name)
                    put("city", r.city)
                    put("area", r.area)
                    put("category", r.category)
                    put("deliveryTime", r.deliveryTime)
                }
            )
        }
        prefs.edit().putString(KEY_CACHED_RESTAURANTS_JSON, arr.toString()).apply()
    }

    fun getCachedRestaurants(): List<CachedRestaurantSummary> {
        val raw = prefs.getString(KEY_CACHED_RESTAURANTS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        CachedRestaurantSummary(
                            id = obj.optLong("id", 0L),
                            name = obj.optString("name", ""),
                            city = obj.optString("city", ""),
                            area = obj.optString("area", ""),
                            category = obj.optString("category", ""),
                            deliveryTime = obj.optString("deliveryTime", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        const val DEFAULT_ADMIN_PIN = "1234"
        const val MAX_ADMIN_FAILED_ATTEMPTS = 5
        private const val ADMIN_LOCKOUT_MS = 5L * 60L * 1000L // 5 minutes
        private const val KEY_ADMIN_PIN = "admin_pin"
        private const val KEY_ADMIN_PIN_HASH = "admin_pin_hash"
        private const val KEY_ADMIN_PIN_ENC = "admin_pin_enc_v2"
        private const val KEY_ADMIN_VAULT_CONFIGURED = "admin_vault_configured"
        private const val KEY_ADMIN_DOB_HASH = "admin_dob_hash"
        private const val KEY_ADMIN_GRANDFATHER_DEATH_HASH = "admin_gf_death_hash"
        private const val KEY_ADMIN_MOTHER_DEATH_MONTH_HASH = "admin_mom_death_month_hash"
        private const val KEY_ADMIN_MOTHER_DEATH_DATE_HASH = "admin_mom_death_date_hash"
        private const val KEY_ADMIN_MOTHER_DEATH_YEAR_HASH = "admin_mom_death_year_hash"
        private const val KEY_ADMIN_EXTRA_QUESTION_HINT = "admin_extra_q_hint"
        private const val KEY_ADMIN_EXTRA_ANSWER_HASH = "admin_extra_a_hash"
        private const val KEY_ADMIN_DOB_ENC = "admin_dob_enc_v2"
        private const val KEY_ADMIN_GRANDFATHER_DEATH_ENC = "admin_gf_death_enc_v2"
        private const val KEY_ADMIN_MOTHER_DEATH_MONTH_ENC = "admin_mom_death_month_enc_v2"
        private const val KEY_ADMIN_MOTHER_DEATH_DATE_ENC = "admin_mom_death_date_enc_v2"
        private const val KEY_ADMIN_MOTHER_DEATH_YEAR_ENC = "admin_mom_death_year_enc_v2"
        private const val KEY_ADMIN_EXTRA_ANSWER_ENC = "admin_extra_a_enc_v2"
        private const val KEY_ADMIN_FACE_PATH = "admin_face_ref_path"
        private const val KEY_ADMIN_FACE_SHA256 = "admin_face_sha256_v2"
        private const val KEY_ADMIN_CHAIN_ENC = "admin_vault_chain_enc_v2"
        private const val KEY_ADMIN_FAILED_ATTEMPTS = "admin_failed_attempts_v2"
        private const val KEY_ADMIN_LOCKOUT_UNTIL_MS = "admin_lockout_until_ms_v2"
        private const val KEY_PAY_BANK_NAME = "pay_bank_name"
        private const val KEY_PAY_ACCOUNT_TITLE = "pay_account_title"
        private const val KEY_PAY_ACCOUNT_NUMBER = "pay_account_number"
        private const val KEY_PAY_MONTHLY_FEE = "pay_monthly_fee"
        private const val KEY_PAY_INSTRUCTIONS = "pay_instructions"
        private const val KEY_ADMIN_REPORT_EMAIL = "admin_report_email"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_GATE_STATUS = "gate_status"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_CNIC = "user_cnic"
        private const val KEY_USER_ADDRESS = "user_address"
        private const val KEY_USER_PHOTO_PATH = "user_photo_path"
        private const val KEY_OWNER_VEHICLE_LABEL = "owner_vehicle_label"
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_PICK_HOUR = "pick_hour"
        private const val KEY_PICK_MINUTE = "pick_minute"
        private const val KEY_DROP_HOUR = "drop_hour"
        private const val KEY_DROP_MINUTE = "drop_minute"
        private const val KEY_PARENT_ARCHIVE_EMAIL = "parent_archive_email"
        private const val KEY_DRIVER_ARCHIVE_EMAIL = "driver_archive_email"
        private const val KEY_LAST_ARCHIVE_AT = "last_archive_at"
        private const val KEY_LAST_ARCHIVE_SUMMARY = "last_archive_summary"
        private const val KEY_PASSENGER_VERIFICATION_STATUS = "passenger_verification_status"
        private const val KEY_EMAIL_OTP_VERIFIED = "email_otp_verified"
        private const val KEY_LAST_LOGIN_AT = "last_login_at"
        private const val KEY_EMERGENCY_NAME = "emergency_contact_name"
        private const val KEY_EMERGENCY_PHONE = "emergency_contact_phone"
        private const val KEY_SESSION_TOKEN = "session_token_v1"
        private const val KEY_SESSION_EXPIRES_AT = "session_expires_at_v1"
        private const val KEY_ROLE_SEAL = "role_integrity_seal_v1"
        private const val KEY_IS_SUB_ADMIN_MODE = "is_sub_admin_mode_v1"
        private const val KEY_SUB_ADMIN_PIN_HASH = "sub_admin_pin_hash_v1"
        private const val KEY_SHARE_LOCATION_CONSENT = "share_location_consent_v1"
        private const val KEY_SHARE_ANALYTICS_CONSENT = "share_analytics_consent_v1"
        private const val KEY_SAVED_HOME_ADDRESS = "saved_home_address_v1"
        private const val KEY_SAVED_WORK_ADDRESS = "saved_work_address_v1"
        private const val KEY_SAVED_RECENT_ADDRESS = "saved_recent_address_v1"
        private const val KEY_SMS_GATEWAY_URL = "sms_gateway_url_v1"
        private const val KEY_SMS_GATEWAY_DEVICE_ID = "sms_gateway_device_id_v1"
        private const val KEY_SMS_GATEWAY_API_KEY = "sms_gateway_api_key_v1"
        private const val KEY_WHATSAPP_WEBHOOK_URL = "whatsapp_webhook_url_v1"
        private const val KEY_PARENT_GUARDIAN_TOKEN = "parent_guardian_token_v1"
        private const val KEY_LINKED_CHILD_PAX_ID = "linked_child_pax_id_v1"
        private const val KEY_GUARDIAN2_NAME = "guardian2_name_v1"
        private const val KEY_GUARDIAN2_PHONE = "guardian2_phone_v1"
        private const val KEY_WOMEN_AUTO_SHARE = "women_auto_share_v1"
        private const val KEY_WOMEN_AUDIO_SHIELD = "women_audio_shield_v1"
        private const val KEY_MANAGED_PAYMENT_ACCOUNTS = "managed_payment_accounts_json_v1"
        private const val KEY_PAYMENT_PROOFS = "payment_proofs_json_v1"
        private const val KEY_CACHED_USER_TOKEN = "cached_user_token_v1"
        private const val KEY_CACHED_RESTAURANTS_JSON = "cached_restaurants_json_v1"
    }
}
