package com.example.ui.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.example.data.AdminPaymentAccount
import com.example.data.local.DriverEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "AiSecurityPayment"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_DIM = 1024

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiPaymentCheckResult(
    val authenticityStatus: String, // "LIKELY_REAL", "SUSPICIOUS", "LIKELY_FAKE"
    val confidenceScore: Int,
    val detectedTxId: String,
    val detectedAmountPkr: Int,
    val detectedReceiver: String,
    val amountMatchesFee: Boolean,
    val receiverMatchesAccount: Boolean,
    val tamperingDetected: Boolean,
    val duplicateTxDetected: Boolean,
    val summary: String,
    val redFlags: List<String>,
    val reportText: String,
    val checkedAt: Long = System.currentTimeMillis()
)

data class AiFaceMatchResult(
    val matched: Boolean,
    val isLivePerson: Boolean,
    val confidenceScore: Int,
    val reason: String
)

class AiSecurityAndPaymentVerifier {

    private val paymentSchema = Schema.obj(
        properties = mapOf(
            "authenticityStatus" to Schema.enumeration(
                values = listOf("LIKELY_REAL", "SUSPICIOUS", "LIKELY_FAKE"),
                description = "Whether the payment screenshot appears genuine, suspicious, or edited/fake."
            ),
            "confidenceScore" to Schema.integer(
                description = "Confidence score from 0 to 100."
            ),
            "detectedTxId" to Schema.string(
                description = "Transaction ID / TID / Reference Number visible in the screenshot, or empty string."
            ),
            "detectedAmountPkr" to Schema.integer(
                description = "Numeric amount in PKR visible in the screenshot, or 0 if unreadable."
            ),
            "detectedReceiver" to Schema.string(
                description = "Receiver name or wallet/bank account number visible in the screenshot."
            ),
            "amountMatchesFee" to Schema.boolean(
                description = "True if the visible amount covers the expected monthly fee."
            ),
            "receiverMatchesAccount" to Schema.boolean(
                description = "True if the receiver matches the Admin's configured account details (or true if Admin has not configured account details yet)."
            ),
            "tamperingDetected" to Schema.boolean(
                description = "True if font mismatches, editing overlays, cropped/missing status headers, or fake receipt cues appear."
            ),
            "duplicateTxDetected" to Schema.boolean(
                description = "True if the screenshot or TID looks reused/duplicated."
            ),
            "summary" to Schema.string(
                description = "Concise 2-sentence summary for Admin approval decision."
            ),
            "redFlags" to Schema.array(
                items = Schema.string(description = "Specific fraud cue, mismatch, or unreadable field."),
                description = "List of red flags. Empty if clean."
            )
        )
    )

    private val faceMatchSchema = Schema.obj(
        properties = mapOf(
            "matched" to Schema.boolean(
                description = "True ONLY if the live selfie clearly shows the SAME person as the saved Admin reference photo."
            ),
            "isLivePerson" to Schema.boolean(
                description = "True if the live selfie appears to be a real live person (not a photo of a screen or printed photo)."
            ),
            "confidenceScore" to Schema.integer(
                description = "Face match confidence score from 0 to 100."
            ),
            "reason" to Schema.string(
                description = "Short explanation of why face match passed or failed."
            )
        )
    )

    private fun createPaymentModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
                responseMimeType = "application/json"
                responseSchema = paymentSchema
                maxOutputTokens = 4096
            },
            systemInstruction = content {
                text(
                    "You are a strict financial anti-fraud AI checking Pakistani bank/wallet payment screenshots " +
                        "(EasyPaisa, JazzCash, SadaPay, NayaPay, Meezan, HBL, UBL, etc.) for SafeRide Pakistan Admin approval. " +
                        "Check carefully for Photoshop/Canva/edited text, font/alignment mismatches, fake status bars, wrong/insufficient amount, " +
                        "mismatched receiver account, missing transaction ID, or reused/duplicate TIDs. Never invent numbers you cannot see."
                )
            }
        )

    private fun createFaceModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
                responseMimeType = "application/json"
                responseSchema = faceMatchSchema
                maxOutputTokens = 2048
            },
            systemInstruction = content {
                text(
                    "You are a strict biometric identity verification AI protecting the SafeRide Admin password reset. " +
                        "Compare IMAGE 1 (saved Admin reference face photo) with IMAGE 2 (live verification selfie). " +
                        "Return matched=true ONLY if both images clearly depict the exact same human adult face AND IMAGE 2 looks live (not a screen replay or printed photo)."
                )
            }
        )

    private val primaryPaymentModel by lazy { createPaymentModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackPaymentModel by lazy { createPaymentModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private val primaryFaceModel by lazy { createFaceModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackFaceModel by lazy { createFaceModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary AI model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun verifyPaymentScreenshot(
        driver: DriverEntity,
        screenshotPath: String,
        declaredTxId: String,
        account: AdminPaymentAccount,
        existingDrivers: List<DriverEntity>
    ): AiPaymentCheckResult {
        val bitmap = loadScaledBitmap(screenshotPath)
            ?: throw IllegalStateException("Payment screenshot file could not be read.")

        val cleanDeclaredTx = declaredTxId.trim().uppercase()
        val duplicateTxWarning = if (cleanDeclaredTx.length >= 4) {
            existingDrivers.firstOrNull {
                it.id != driver.id &&
                    it.paymentTxId.trim().equals(cleanDeclaredTx, ignoreCase = true)
            }?.let { "Declared TID '$cleanDeclaredTx' was already used by ${it.fullName} (ID #${it.id})." }
        } else {
            null
        }

        val prompt = content {
            text(
                buildString {
                    appendLine("Inspect this payment screenshot submitted by a SafeRide Pakistan driver for Admin approval.")
                    appendLine("Driver: ${driver.fullName} | Plate: ${driver.registrationNumber} | Phone: ${driver.phoneNumber}")
                    appendLine("Declared Transaction ID: ${declaredTxId.ifBlank { "Not entered" }}")
                    appendLine("Expected Monthly Fee: Rs. ${account.monthlyFeePkr}")
                    appendLine("Admin Receiving Account: ${account.bankOrWalletName} | Title: ${account.accountTitle.ifBlank { "Not set" }} | Number: ${account.accountNumber.ifBlank { "Not set" }}")
                    if (duplicateTxWarning != null) {
                        appendLine("DUPLICATE WARNING: $duplicateTxWarning")
                    }
                    appendLine("Verify if the screenshot is REAL or FAKE/EDITED, extract TID, Amount (PKR), Receiver, and list any red flags.")
                }
            )
            image(bitmap)
        }

        val rawJson = runWithFallback(primaryPaymentModel, fallbackPaymentModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) buf.append(d)
            }
            buf.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI returned an empty payment check report.")
        }

        val obj = JSONObject(rawJson)
        val authRaw = obj.optString("authenticityStatus", "SUSPICIOUS").uppercase()
        val authenticity = if (authRaw in setOf("LIKELY_REAL", "SUSPICIOUS", "LIKELY_FAKE")) authRaw else "SUSPICIOUS"
        val confidence = obj.optInt("confidenceScore", 0).coerceIn(0, 100)
        val detectedTx = obj.optString("detectedTxId", "").trim()
        val detectedAmount = obj.optInt("detectedAmountPkr", 0).coerceAtLeast(0)
        val detectedReceiver = obj.optString("detectedReceiver", "").trim()
        val amountOk = obj.optBoolean("amountMatchesFee", false)
        val receiverOk = obj.optBoolean("receiverMatchesAccount", false)
        val tampering = obj.optBoolean("tamperingDetected", false)
        val dupFlag = obj.optBoolean("duplicateTxDetected", false) || duplicateTxWarning != null
        val summary = obj.optString("summary", "")
        val flagsArr = obj.optJSONArray("redFlags")
        val redFlags = buildList {
            if (duplicateTxWarning != null) add(duplicateTxWarning)
            if (flagsArr != null) {
                for (i in 0 until flagsArr.length()) {
                    val item = flagsArr.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        }

        val finalAuth = if (dupFlag && authenticity == "LIKELY_REAL") "SUSPICIOUS" else authenticity
        val checkedAt = System.currentTimeMillis()
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(checkedAt))
        val reportText = buildString {
            appendLine("SAFERIDE AI PAYMENT VERIFICATION REPORT")
            appendLine("Checked: $dateStr")
            appendLine("Driver: ${driver.fullName} (${driver.registrationNumber})")
            appendLine("Phone: ${driver.phoneNumber}")
            appendLine("--------------------------------")
            appendLine("STATUS: ${finalAuth.replace("_", " ")} ($confidence% confidence)")
            appendLine("Detected TID: ${detectedTx.ifBlank { declaredTxId.ifBlank { "Not readable" } }}")
            appendLine("Detected Amount: Rs. $detectedAmount (Expected: Rs. ${account.monthlyFeePkr})")
            appendLine("Receiver Seen: ${detectedReceiver.ifBlank { "Not clearly visible" }}")
            appendLine("Amount Matches: ${if (amountOk) "YES" else "NO"}")
            appendLine("Account Matches: ${if (receiverOk) "YES" else "CHECK"}")
            appendLine("Tampering Cues: ${if (tampering) "DETECTED" else "NONE SEEN"}")
            appendLine("Duplicate TID Risk: ${if (dupFlag) "YES" else "NO"}")
            appendLine()
            appendLine("SUMMARY: $summary")
            if (redFlags.isNotEmpty()) {
                appendLine()
                appendLine("RED FLAGS:")
                redFlags.forEach { appendLine("• $it") }
            }
        }

        return AiPaymentCheckResult(
            authenticityStatus = finalAuth,
            confidenceScore = confidence,
            detectedTxId = detectedTx.ifBlank { declaredTxId.trim() },
            detectedAmountPkr = detectedAmount,
            detectedReceiver = detectedReceiver,
            amountMatchesFee = amountOk,
            receiverMatchesAccount = receiverOk,
            tamperingDetected = tampering,
            duplicateTxDetected = dupFlag,
            summary = summary,
            redFlags = redFlags,
            reportText = reportText,
            checkedAt = checkedAt
        )
    }

    suspend fun verifyAdminFaceMatch(
        referencePhotoPath: String,
        liveSelfiePath: String
    ): AiFaceMatchResult {
        val refBitmap = loadScaledBitmap(referencePhotoPath)
            ?: throw IllegalStateException("Saved Admin reference face photo is missing.")
        val liveBitmap = loadScaledBitmap(liveSelfiePath)
            ?: throw IllegalStateException("Live selfie capture could not be read.")

        val prompt = content {
            text("Compare these two face photos for Admin password reset authorization.")
            text("IMAGE 1: Saved Admin Reference Face Photo")
            image(refBitmap)
            text("IMAGE 2: Live Verification Selfie Taken Just Now")
            image(liveBitmap)
        }

        val rawJson = runWithFallback(primaryFaceModel, fallbackFaceModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val d = chunk.text
                if (!d.isNullOrEmpty()) buf.append(d)
            }
            buf.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Face verification returned an empty response.")
        }

        val obj = JSONObject(rawJson)
        return AiFaceMatchResult(
            matched = obj.optBoolean("matched", false),
            isLivePerson = obj.optBoolean("isLivePerson", false),
            confidenceScore = obj.optInt("confidenceScore", 0).coerceIn(0, 100),
            reason = obj.optString("reason", "Face check completed.")
        )
    }

    private suspend fun loadScaledBitmap(path: String): Bitmap? = withContext(Dispatchers.IO) {
        if (path.isBlank()) return@withContext null
        val file = File(path)
        if (!file.exists()) return@withContext null
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
            var sampleSize = 1
            val longest = max(bounds.outWidth, bounds.outHeight)
            while (longest / sampleSize > MAX_IMAGE_DIM * 2) sampleSize *= 2
            val decoded = BitmapFactory.decodeFile(
                file.absolutePath,
                BitmapFactory.Options().apply { inSampleSize = sampleSize }
            ) ?: return@withContext null
            val maxSide = max(decoded.width, decoded.height)
            if (maxSide > MAX_IMAGE_DIM) {
                val scale = MAX_IMAGE_DIM.toFloat() / maxSide.toFloat()
                val w = (decoded.width * scale).roundToInt().coerceAtLeast(1)
                val h = (decoded.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, w, h, true).also {
                    if (it != decoded) decoded.recycle()
                }
            } else decoded
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode bitmap at $path", e)
            null
        }
    }
}
