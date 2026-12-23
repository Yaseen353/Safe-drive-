package com.example.ui.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.util.Log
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

private const val TAG = "AiKycVerifier"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_DIM = 1024

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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

data class AiKycResult(
    val verdict: String,                // "PASS", "REVIEW", or "FAIL"
    val authenticityStatus: String,     // "LIKELY_REAL", "SUSPICIOUS", or "LIKELY_FAKE"
    val recommendation: String,         // "APPROVE", "MANUAL_REVIEW", or "REJECT"
    val confidenceScore: Int,           // 0..100
    val cnicValid: Boolean,
    val cnicNotes: String,
    val licenseValid: Boolean,
    val licenseNotes: String,
    val livenessPassed: Boolean,
    val livenessNotes: String,
    val vehicleDetailsValid: Boolean,
    val vehicleDetailsNotes: String,
    val duplicateRiskDetected: Boolean,
    val duplicateNotes: String,
    val ownerDriverNote: String,
    val summary: String,
    val redFlags: List<String>,
    val checklistPassed: List<String>,
    val reportText: String = "",
    val checkedAt: Long = System.currentTimeMillis()
)

sealed interface AiKycState {
    data object Idle : AiKycState
    data object Loading : AiKycState
    data class Success(val result: AiKycResult) : AiKycState
    data class Error(val message: String) : AiKycState
}

class AiKycVerifier {
    private val kycSchema = Schema.obj(
        properties = mapOf(
            "verdict" to Schema.enumeration(
                values = listOf("PASS", "REVIEW", "FAIL"),
                description = "Overall KYC decision for admin approval."
            ),
            "authenticityStatus" to Schema.enumeration(
                values = listOf("LIKELY_REAL", "SUSPICIOUS", "LIKELY_FAKE"),
                description = "Fraud/authenticity classification of the submission and attached proofs."
            ),
            "recommendation" to Schema.enumeration(
                values = listOf("APPROVE", "MANUAL_REVIEW", "REJECT"),
                description = "Recommended action for the human admin."
            ),
            "confidenceScore" to Schema.integer(
                description = "Confidence score from 0 to 100 based on evidence quality, consistency, and completeness."
            ),
            "cnicValid" to Schema.boolean(
                description = "True if Pakistani CNIC format (13 digits) and photo evidence appear real, readable, and consistent."
            ),
            "cnicNotes" to Schema.string(
                description = "Concise check finding for the CNIC number and CNIC card photo."
            ),
            "licenseValid" to Schema.boolean(
                description = "True if driving license details and photo evidence appear valid and readable."
            ),
            "licenseNotes" to Schema.string(
                description = "Concise check finding for the driving license."
            ),
            "livenessPassed" to Schema.boolean(
                description = "True if the live selfie/video frame appears to show a real live person without spoofing cues (screen replay, printed photo, mask)."
            ),
            "livenessNotes" to Schema.string(
                description = "Concise check finding for liveness selfie/video frame and face match."
            ),
            "vehicleDetailsValid" to Schema.boolean(
                description = "True if phone format, vehicle model, plate format, seat capacity, fare PKR, route, and address look realistic and consistent."
            ),
            "vehicleDetailsNotes" to Schema.string(
                description = "Concise check finding for vehicle, registration plate, phone, route, and fare realism."
            ),
            "duplicateRiskDetected" to Schema.boolean(
                description = "True if duplicate phone, CNIC, or vehicle plate was flagged or spam/placeholder data is visible."
            ),
            "duplicateNotes" to Schema.string(
                description = "Concise finding about duplicates, spam text, or test/fake entries."
            ),
            "ownerDriverNote" to Schema.string(
                description = "Guidance note regarding whether a Van Owner submitted on behalf of a hired driver."
            ),
            "summary" to Schema.string(
                description = "2-3 sentence admin report summary stating whether this listing looks real or fake, what passed, and what needs checking."
            ),
            "checklistPassed" to Schema.array(
                items = Schema.string(description = "A specific verification item that passed."),
                description = "List of checks that passed cleanly."
            ),
            "redFlags" to Schema.array(
                items = Schema.string(description = "A specific risk, fake/spoof cue, missing proof, or mismatch."),
                description = "List of red flags, fraud cues, or missing items. Empty only if everything passed cleanly."
            )
        )
    )

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                responseMimeType = "application/json"
                responseSchema = kycSchema
                maxOutputTokens = 4096
            },
            systemInstruction = content {
                text(
                    "You are a strict child-safety KYC & anti-fraud verification AI for SafeRide Pakistan. " +
                        "Your job is to inspect every new driver/vehicle listing and send a clear Real-vs-Fake report to the human Admin before approval. " +
                        "Check: (1) Driver portrait clarity & realism, (2) Pakistani CNIC format (13 digits) & photo authenticity/tampering cues, " +
                        "(3) Driving license format & photo authenticity, (4) Liveness selfie or video frame for spoofing (printed photo, screen glare, deepfake cues), " +
                        "(5) Vehicle model, plate number, phone number (03XX-XXXXXXX), route, home address, and fare PKR realism/spam text, " +
                        "(6) Duplicate phone/CNIC/plate risk, and (7) Van Owner vs Hired Driver submission check. " +
                        "Never invent details you cannot see. If key photos are missing, lower confidenceScore and return SUSPICIOUS / MANUAL_REVIEW (or LIKELY_FAKE / REJECT if clear spam/fake data is entered), " +
                        "listing exact missing proofs and risks in redFlags. Always write concise, practical findings for the Admin."
                )
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI KYC model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary AI KYC model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun verifyDriver(
        driver: DriverEntity,
        existingDrivers: List<DriverEntity> = emptyList()
    ): AiKycResult {
        val driverBitmap = loadDownsampledBitmap(driver.driverPhotoPath)
        val livenessBitmap = loadDownsampledBitmap(driver.livenessPhotoPath)
            ?: extractVideoFrame(driver.livenessVideoPath)
        val cnicBitmap = loadDownsampledBitmap(driver.cnicPhotoPath)
        val licenseBitmap = loadDownsampledBitmap(driver.licensePhotoPath)

        val duplicateMatches = detectDuplicates(driver, existingDrivers)

        val prompt = content {
            text(
                buildPromptText(
                    driver = driver,
                    hasDriverPhoto = driverBitmap != null,
                    hasLivenessVisual = livenessBitmap != null,
                    hasLivenessVideoFile = driver.livenessVideoPath.isNotBlank() && File(driver.livenessVideoPath).exists(),
                    hasCnicPhoto = cnicBitmap != null,
                    hasLicensePhoto = licenseBitmap != null,
                    duplicateMatches = duplicateMatches
                )
            )
            if (driverBitmap != null) {
                text("IMAGE 1: Driver Personal Portrait Photo")
                image(driverBitmap)
            }
            if (livenessBitmap != null) {
                text(
                    if (driver.isOwnerSubmittingForDriver) {
                        "IMAGE 2: Van Owner Liveness Video Frame / Selfie Check (verifies the Van Owner)"
                    } else {
                        "IMAGE 2: Driver Liveness Video Frame / Selfie Check"
                    }
                )
                image(livenessBitmap)
            }
            if (cnicBitmap != null) {
                text("IMAGE 3: Pakistani CNIC Card Photo")
                image(cnicBitmap)
            }
            if (licenseBitmap != null) {
                text("IMAGE 4: Driving License Photo")
                image(licenseBitmap)
            }
        }

        val jsonText = runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                }
            }
            accumulated.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI verification returned an empty response. Please try again.")
        }

        val parsed = parseResult(jsonText)
        return parsed.copy(reportText = buildAdminReportText(driver, parsed))
    }

    private fun detectDuplicates(
        driver: DriverEntity,
        existingDrivers: List<DriverEntity>
    ): List<String> {
        val others = existingDrivers.filter { it.id != driver.id }
        val normalizedPhone = driver.phoneNumber.filter { it.isDigit() }
        val normalizedCnic = driver.cnicNumber.filter { it.isDigit() }
        val normalizedPlate = driver.registrationNumber.uppercase().replace(Regex("[^A-Z0-9]"), "")

        val matches = mutableListOf<String>()
        if (normalizedPlate.isNotBlank()) {
            val plateDup = others.firstOrNull {
                it.registrationNumber.uppercase().replace(Regex("[^A-Z0-9]"), "") == normalizedPlate
            }
            if (plateDup != null) {
                matches.add("Duplicate vehicle plate '${driver.registrationNumber}' already used by ${plateDup.fullName} (ID #${plateDup.id}).")
            }
        }
        if (normalizedCnic.length >= 10) {
            val cnicDup = others.firstOrNull {
                it.cnicNumber.filter { ch -> ch.isDigit() } == normalizedCnic
            }
            if (cnicDup != null) {
                matches.add("Duplicate CNIC '${driver.cnicNumber}' already registered under ${cnicDup.fullName} (ID #${cnicDup.id}).")
            }
        }
        if (normalizedPhone.length >= 10) {
            val phoneDup = others.firstOrNull {
                it.phoneNumber.filter { ch -> ch.isDigit() } == normalizedPhone
            }
            if (phoneDup != null) {
                matches.add("Duplicate phone '${driver.phoneNumber}' already registered under ${phoneDup.fullName} (ID #${phoneDup.id}).")
            }
        }
        return matches
    }

    private fun buildPromptText(
        driver: DriverEntity,
        hasDriverPhoto: Boolean,
        hasLivenessVisual: Boolean,
        hasLivenessVideoFile: Boolean,
        hasCnicPhoto: Boolean,
        hasLicensePhoto: Boolean,
        duplicateMatches: List<String>
    ): String = buildString {
        appendLine("Perform a FULL Real-vs-Fake Anti-Fraud & KYC Approval Report for SafeRide Pakistan Admin.")
        appendLine("Declared Driver Name: ${driver.fullName}")
        appendLine("Driver Phone: ${driver.phoneNumber}")
        appendLine("Driver Email: ${driver.email.ifBlank { "Not provided" }}")
        appendLine("Declared CNIC Number: ${driver.cnicNumber.ifBlank { "Not provided" }}")
        appendLine("Declared Driving License: ${driver.licenseNumber.ifBlank { "Not provided" }}")
        appendLine("Home Address: ${driver.homeAddress.ifBlank { "Not provided" }}")
        appendLine("Vehicle Type & Model: ${driver.vehicleType} — ${driver.vehicleModel}")
        appendLine("Registration Plate: ${driver.registrationNumber}")
        appendLine("Seats: ${driver.totalSeats} total / ${driver.availableSeats} open | AC: ${if (driver.isAc) "Yes" else "No"}")
        appendLine("Fare: Rs. ${driver.monthlyFeePkr} per ${driver.pricingUnit.ifBlank { "month" }} | Service Mode: ${driver.serviceMode}")
        appendLine("Primary Area: ${driver.primaryArea} | Route: ${driver.fromCity} -> ${driver.toCity} | ${driver.routeDescription}")
        appendLine("Timings: Morning ${driver.morningTime} / Afternoon ${driver.afternoonTime}")
        appendLine("Submitted by Van Owner for Hired Driver: ${driver.isOwnerSubmittingForDriver}")
        if (driver.isOwnerSubmittingForDriver) {
            appendLine("Owner Name: ${driver.ownerName.ifBlank { "Not provided" }}")
            appendLine("Owner Phone: ${driver.ownerPhone.ifBlank { "Not provided" }}")
        }
        appendLine("Attached Proofs Status:")
        appendLine("- Driver Portrait Photo: ${if (hasDriverPhoto) "ATTACHED" else "MISSING"}")
        appendLine(
            "- ${if (driver.isOwnerSubmittingForDriver) "Van Owner" else "Driver"} Liveness Proof: " +
                when {
                    hasLivenessVisual && hasLivenessVideoFile -> "VIDEO ATTACHED (frame extracted)"
                    hasLivenessVisual -> "SELFIE PHOTO ATTACHED"
                    else -> "MISSING"
                }
        )
        appendLine("- CNIC Card Photo: ${if (hasCnicPhoto) "ATTACHED" else "MISSING"}")
        appendLine("- Driving License Photo: ${if (hasLicensePhoto) "ATTACHED" else "MISSING"}")
        appendLine("Database Duplicate Scan:")
        if (duplicateMatches.isEmpty()) {
            appendLine("- No duplicate plate, CNIC, or phone found in existing listings.")
        } else {
            duplicateMatches.forEach { appendLine("- WARNING: $it") }
        }
        appendLine()
        appendLine("Required Checks for Admin Approval:")
        appendLine("1. CNIC check: verify 13-digit Pakistani CNIC format (XXXXX-XXXXXXX-X) and compare with CNIC photo if attached for tampering/blur.")
        appendLine("2. License check: verify driving license format & readability against license photo if attached.")
        if (driver.isOwnerSubmittingForDriver) {
            appendLine("3. Van Owner Liveness check: verify the live video frame/selfie shows a real live Van Owner (no screen replay/photo spoofing). Clearly remind Admin that liveness checked the Van Owner, not the hired driver.")
        } else {
            appendLine("3. Driver Liveness & face match: verify the live video frame/selfie shows a real live person (no screen replay/printed photo cues) and matches portrait/CNIC if attached.")
        }
        appendLine("4. Vehicle, plate, phone, route & fare realism check: flag obvious gibberish, dummy/test text (e.g. 'asdf', 'test', '1234'), impossible seat count (e.g. 50 seats in a rickshaw), or unrealistic fare.")
        appendLine("5. Duplicate/spam check: set duplicateRiskDetected = true if any warning appeared above or dummy/repeated data is used.")
        appendLine("6. Set authenticityStatus (LIKELY_REAL / SUSPICIOUS / LIKELY_FAKE), recommendation (APPROVE / MANUAL_REVIEW / REJECT), and verdict (PASS / REVIEW / FAIL) strictly based on the evidence.")
        appendLine("7. Populate checklistPassed with every check that genuinely passed, and redFlags with every fake cue, mismatch, or missing proof.")
    }

    private fun parseResult(rawJson: String): AiKycResult {
        val obj = JSONObject(rawJson)

        fun readStringList(key: String): List<String> {
            val arr = obj.optJSONArray(key) ?: return emptyList()
            return buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        }

        val verdictRaw = obj.optString("verdict", "REVIEW").uppercase()
        val verdict = if (verdictRaw in setOf("PASS", "REVIEW", "FAIL")) verdictRaw else "REVIEW"

        val authRaw = obj.optString("authenticityStatus", "SUSPICIOUS").uppercase()
        val authenticityStatus = if (authRaw in setOf("LIKELY_REAL", "SUSPICIOUS", "LIKELY_FAKE")) {
            authRaw
        } else {
            when (verdict) {
                "PASS" -> "LIKELY_REAL"
                "FAIL" -> "LIKELY_FAKE"
                else -> "SUSPICIOUS"
            }
        }

        val recRaw = obj.optString("recommendation", "MANUAL_REVIEW").uppercase()
        val recommendation = if (recRaw in setOf("APPROVE", "MANUAL_REVIEW", "REJECT")) {
            recRaw
        } else {
            when (verdict) {
                "PASS" -> "APPROVE"
                "FAIL" -> "REJECT"
                else -> "MANUAL_REVIEW"
            }
        }

        return AiKycResult(
            verdict = verdict,
            authenticityStatus = authenticityStatus,
            recommendation = recommendation,
            confidenceScore = obj.optInt("confidenceScore", 0).coerceIn(0, 100),
            cnicValid = obj.optBoolean("cnicValid", false),
            cnicNotes = obj.optString("cnicNotes", ""),
            licenseValid = obj.optBoolean("licenseValid", false),
            licenseNotes = obj.optString("licenseNotes", ""),
            livenessPassed = obj.optBoolean("livenessPassed", false),
            livenessNotes = obj.optString("livenessNotes", ""),
            vehicleDetailsValid = obj.optBoolean("vehicleDetailsValid", false),
            vehicleDetailsNotes = obj.optString("vehicleDetailsNotes", ""),
            duplicateRiskDetected = obj.optBoolean("duplicateRiskDetected", false),
            duplicateNotes = obj.optString("duplicateNotes", ""),
            ownerDriverNote = obj.optString("ownerDriverNote", ""),
            summary = obj.optString("summary", ""),
            redFlags = readStringList("redFlags"),
            checklistPassed = readStringList("checklistPassed"),
            checkedAt = System.currentTimeMillis()
        )
    }

    private fun buildAdminReportText(driver: DriverEntity, result: AiKycResult): String = buildString {
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(result.checkedAt))
        val authLabel = when (result.authenticityStatus) {
            "LIKELY_REAL" -> "LIKELY REAL"
            "LIKELY_FAKE" -> "LIKELY FAKE"
            else -> "SUSPICIOUS / NEEDS REVIEW"
        }
        val recLabel = result.recommendation.replace("_", " ")
        appendLine("SAFERIDE AI APPROVAL REPORT")
        appendLine("Checked: $dateStr")
        appendLine("--------------------------------")
        appendLine("Driver: ${driver.fullName}")
        appendLine("Phone: ${driver.phoneNumber} | Email: ${driver.email.ifBlank { "—" }}")
        appendLine("Vehicle: ${driver.vehicleType} — ${driver.vehicleModel} (${driver.registrationNumber})")
        appendLine("Route: ${driver.primaryArea} | ${driver.fromCity} -> ${driver.toCity}")
        appendLine("CNIC: ${driver.cnicNumber.ifBlank { "—" }} | License: ${driver.licenseNumber.ifBlank { "—" }}")
        if (driver.isOwnerSubmittingForDriver) {
            appendLine("Submitted By: Van Owner (${driver.ownerName.ifBlank { "Unnamed" }} • ${driver.ownerPhone.ifBlank { "—" }})")
        }
        appendLine("--------------------------------")
        appendLine("REAL / FAKE STATUS: $authLabel (${result.confidenceScore}% confidence)")
        appendLine("AI VERDICT: ${result.verdict}")
        appendLine("RECOMMENDED ACTION: $recLabel")
        appendLine()
        appendLine("SUMMARY:")
        appendLine(result.summary.ifBlank { "No summary generated." })
        appendLine()
        appendLine("DETAILED CHECKS:")
        appendLine("${if (result.cnicValid) "[PASS]" else "[CHECK]"} CNIC Check: ${result.cnicNotes}")
        appendLine("${if (result.licenseValid) "[PASS]" else "[CHECK]"} License Check: ${result.licenseNotes}")
        appendLine("${if (result.livenessPassed) "[PASS]" else "[CHECK]"} Liveness & Face Match: ${result.livenessNotes}")
        appendLine("${if (result.vehicleDetailsValid) "[PASS]" else "[CHECK]"} Vehicle, Plate & Route: ${result.vehicleDetailsNotes}")
        appendLine("${if (!result.duplicateRiskDetected) "[PASS]" else "[RISK]"} Duplicate / Spam Scan: ${result.duplicateNotes}")
        if (result.ownerDriverNote.isNotBlank()) {
            appendLine("[INFO] Owner/Driver Note: ${result.ownerDriverNote}")
        }
        if (result.checklistPassed.isNotEmpty()) {
            appendLine()
            appendLine("PASSED ITEMS:")
            result.checklistPassed.forEach { appendLine("• $it") }
        }
        if (result.redFlags.isNotEmpty()) {
            appendLine()
            appendLine("RED FLAGS / MISSING ITEMS:")
            result.redFlags.forEach { appendLine("• $it") }
        }
    }

    private suspend fun loadDownsampledBitmap(path: String): Bitmap? = withContext(Dispatchers.IO) {
        if (path.isBlank()) return@withContext null
        val file = File(path)
        if (!file.exists()) return@withContext null
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            var sampleSize = 1
            val longest = max(bounds.outWidth, bounds.outHeight)
            while (longest / sampleSize > MAX_IMAGE_DIM * 2) {
                sampleSize *= 2
            }

            val decoded = BitmapFactory.decodeFile(
                file.absolutePath,
                BitmapFactory.Options().apply { inSampleSize = sampleSize }
            ) ?: return@withContext null

            scaleBitmapIfNeeded(decoded)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode KYC photo at $path", e)
            null
        }
    }

    private suspend fun extractVideoFrame(videoPath: String): Bitmap? = withContext(Dispatchers.IO) {
        if (videoPath.isBlank()) return@withContext null
        val file = File(videoPath)
        if (!file.exists()) return@withContext null
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(file.absolutePath)
            val rawFrame = retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: return@withContext null
            scaleBitmapIfNeeded(rawFrame)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to extract liveness video frame at $videoPath", e)
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap): Bitmap {
        val maxSide = max(bitmap.width, bitmap.height)
        return if (maxSide > MAX_IMAGE_DIM) {
            val scale = MAX_IMAGE_DIM.toFloat() / maxSide.toFloat()
            val scaledW = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
            val scaledH = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(bitmap, scaledW, scaledH, true)
            if (scaled != bitmap) bitmap.recycle()
            scaled
        } else {
            bitmap
        }
    }
}
