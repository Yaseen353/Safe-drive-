package com.example.ui.util

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

sealed class OtpDeliveryResult {
    data object SentToInbox : OtpDeliveryResult()
    data class PreviewMode(val previewCode: String, val notice: String) : OtpDeliveryResult()
    data class Failed(val errorMessage: String) : OtpDeliveryResult()
}

object EmailOtpAuthService {
    const val OTP_EXPIRY_MS = 5L * 60L * 1000L // 5 minutes
    const val RESEND_COOLDOWN_MS = 60L * 1000L // 60 seconds
    const val LOCKOUT_DURATION_MS = 15L * 60L * 1000L // 15 minute lockout after 5 wrong attempts
    const val MAX_FAILED_ATTEMPTS = 5
    const val MIN_PASSWORD_LENGTH = 6
    private const val PASSWORD_STRETCH_ROUNDS = 10_000

    private val secureRandom = SecureRandom()
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    fun normalizeEmail(email: String): String =
        email.replace(Regex("[\\s\\u200B\\u200C\\u200D\\uFEFF]"), "").lowercase()

    fun isValidEmail(email: String): Boolean {
        val clean = normalizeEmail(email)
        return clean.length >= 5 &&
            clean.contains("@") &&
            clean.contains(".") &&
            !clean.contains(" ") &&
            Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(clean)
    }

    fun generateSixDigitOtp(): String {
        val value = secureRandom.nextInt(1_000_000)
        return String.format("%06d", value)
    }

    fun generateSaltHex(bytesLength: Int = 16): String {
        val bytes = ByteArray(bytesLength)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Stretched salted SHA-256 hash stored as "saltHex:hashHex".
     * Never stores raw passwords or OTPs.
     */
    fun hashPassword(password: String): String {
        val salt = generateSaltHex()
        val hash = stretchedSha256(password, salt, PASSWORD_STRETCH_ROUNDS)
        return "$salt:$hash"
    }

    fun verifyPassword(password: String, storedSaltAndHash: String): Boolean {
        val parts = storedSaltAndHash.split(":")
        if (parts.size != 2) return false
        val salt = parts[0]
        val expected = parts[1].toByteArray(Charsets.UTF_8)
        val computed = stretchedSha256(password, salt, PASSWORD_STRETCH_ROUNDS).toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(expected, computed)
    }

    fun hashOtp(otpCode: String): String {
        val salt = generateSaltHex(12)
        val hash = stretchedSha256(otpCode.trim(), salt, 64)
        return "$salt:$hash"
    }

    fun verifyOtp(otpCode: String, storedSaltAndHash: String): Boolean {
        val clean = otpCode.trim()
        if (clean.length != 6 || !clean.all { it.isDigit() }) return false
        val parts = storedSaltAndHash.split(":")
        if (parts.size != 2) return false
        val salt = parts[0]
        val expected = parts[1].toByteArray(Charsets.UTF_8)
        val computed = stretchedSha256(clean, salt, 64).toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(expected, computed)
    }

    private fun stretchedSha256(secret: String, saltHex: String, rounds: Int): String {
        val md = MessageDigest.getInstance("SHA-256")
        var data = "$saltHex:$secret".toByteArray(Charsets.UTF_8)
        repeat(rounds) {
            md.reset()
            md.update(saltHex.toByteArray(Charsets.UTF_8))
            data = md.digest(data)
        }
        return data.joinToString("") { "%02x".format(it) }
    }

    fun isLiveEmailConfigured(): Boolean {
        val apiKey = BuildConfig.RESEND_API_KEY.trim().trim('"')
        val fromEmail = BuildConfig.RESEND_FROM_EMAIL.trim().trim('"')
        return apiKey.isNotBlank() &&
            apiKey != "RESEND_API_KEY_DEFAULT_VALUE" &&
            fromEmail.contains("@")
    }

    fun maskEmail(email: String): String {
        val clean = normalizeEmail(email)
        val parts = clean.split("@")
        if (parts.size != 2) return clean
        val local = parts[0]
        val domain = parts[1]
        val maskedLocal = when {
            local.length <= 2 -> "${local.first()}*"
            else -> "${local.take(2)}${"*".repeat((local.length - 3).coerceIn(2, 5))}${local.last()}"
        }
        return "$maskedLocal@$domain"
    }

    fun formatCountdown(remainingMs: Long): String {
        val totalSeconds = (remainingMs / 1000L).coerceAtLeast(0L)
        val mins = totalSeconds / 60L
        val secs = totalSeconds % 60L
        return String.format("%02d:%02d", mins, secs)
    }

    suspend fun sendLoginOtpEmail(
        toEmail: String,
        userName: String,
        otpCode: String,
        purpose: String
    ): OtpDeliveryResult = withContext(Dispatchers.IO) {
        if (!isLiveEmailConfigured()) {
            return@withContext OtpDeliveryResult.PreviewMode(
                previewCode = otpCode,
                notice = "Live email sending is not turned on yet (add RESEND_API_KEY in AI Studio Secrets to email real OTPs). Use the verification code above to finish creating your account."
            )
        }

        val apiKey = BuildConfig.RESEND_API_KEY.trim().trim('"')
        val fromEmail = BuildConfig.RESEND_FROM_EMAIL.trim().trim('"')
        val safeName = escapeHtml(userName.ifBlank { "FairGo User" })
        val purposeTitle = when (purpose) {
            "REGISTER" -> "Email Verification Code"
            "RESET" -> "Password Reset Code"
            "PROFILE_EDIT" -> "Profile Security Verification Code"
            else -> "Safe Login OTP"
        }

        val htmlBody = """
            <div style="font-family:sans-serif;max-width:480px;margin:auto;padding:20px;border:1px solid #e2e8f0;border-radius:12px;">
              <h2 style="color:#1E293B;margin-top:0;">FairGo Security — $purposeTitle</h2>
              <p>Assalam-o-Alaikum $safeName,</p>
              <p>Use this one-time 6-digit code to protect your FairGo profile:</p>
              <div style="font-size:32px;font-weight:bold;letter-spacing:8px;color:#00BFA6;background:#F0FDFA;padding:16px;text-align:center;border-radius:10px;margin:16px 0;">
                $otpCode
              </div>
              <p style="font-size:13px;color:#475569;">
                This code expires in <strong>5 minutes</strong>. Never share it with anyone — even if someone claims to be a captain or support agent.
              </p>
              <p style="font-size:12px;color:#94a3b8;">If you did not request this code, ignore this email and change your password immediately.</p>
            </div>
        """.trimIndent()

        val textBody = """
            FairGo Security — $purposeTitle

            Assalam-o-Alaikum ${userName.ifBlank { "FairGo User" }},
            Your 6-digit verification code is: $otpCode
            Valid for 5 minutes. Never share this code with anyone.
        """.trimIndent()

        val payload = JSONObject().apply {
            put("from", fromEmail)
            put("to", org.json.JSONArray().put(normalizeEmail(toEmail)))
            put("subject", "FairGo $purposeTitle")
            put("html", htmlBody)
            put("text", textBody)
        }.toString()

        val request = Request.Builder()
            .url("https://api.resend.com/emails")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        return@withContext try {
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    OtpDeliveryResult.SentToInbox
                } else {
                    val rawBody = response.body?.string().orEmpty()
                    val apiMessage = runCatching {
                        JSONObject(rawBody).optString("message").takeIf { it.isNotBlank() }
                    }.getOrNull()
                    if (response.code == 403 && fromEmail.equals("onboarding@resend.dev", ignoreCase = true)) {
                        OtpDeliveryResult.PreviewMode(
                            previewCode = otpCode,
                            notice = "Resend test sender (onboarding@resend.dev) can only email your own verified Resend address. Verify a custom domain and update RESEND_FROM_EMAIL in AI Studio Secrets to email other users. Use the code above to finish testing now."
                        )
                    } else {
                        val hint = when {
                            !apiMessage.isNullOrBlank() -> apiMessage
                            else -> "Email service returned HTTP ${response.code}. Please check your email settings and try again."
                        }
                        OtpDeliveryResult.Failed(hint)
                    }
                }
            }
        } catch (e: Exception) {
            OtpDeliveryResult.Failed("Could not send OTP email (${e.localizedMessage ?: "network error"}). Please check your connection.")
        }
    }

    suspend fun sendSecurityAlertEmail(
        toEmail: String,
        userName: String,
        subject: String,
        message: String
    ): Boolean = withContext(Dispatchers.IO) {
        if (!isLiveEmailConfigured() || !isValidEmail(toEmail)) return@withContext false
        val apiKey = BuildConfig.RESEND_API_KEY.trim().trim('"')
        val fromEmail = BuildConfig.RESEND_FROM_EMAIL.trim().trim('"')
        val safeName = escapeHtml(userName.ifBlank { "FairGo User" })
        val safeMsg = escapeHtml(message)
        val htmlBody = """
            <div style="font-family:sans-serif;max-width:480px;margin:auto;padding:20px;border:1px solid #fecaca;border-radius:12px;">
              <h2 style="color:#EF4444;margin-top:0;">FairGo Security Alert</h2>
              <p>Assalam-o-Alaikum $safeName,</p>
              <p style="color:#1E293B;font-size:14px;">$safeMsg</p>
              <p style="font-size:12px;color:#64748B;">If this was not you, freeze your account or contact FairGo Support immediately.</p>
            </div>
        """.trimIndent()
        val payload = JSONObject().apply {
            put("from", fromEmail)
            put("to", org.json.JSONArray().put(normalizeEmail(toEmail)))
            put("subject", "FairGo Alert: $subject")
            put("html", htmlBody)
            put("text", "FairGo Security Alert\n\n$message")
        }.toString()
        val request = Request.Builder()
            .url("https://api.resend.com/emails")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()
        return@withContext runCatching {
            httpClient.newCall(request).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    private fun escapeHtml(raw: String): String =
        raw.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
}
