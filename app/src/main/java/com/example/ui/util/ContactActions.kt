package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.DriverEntity
import java.io.File
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale

object ContactActions {
    fun formatPkr(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return "Rs. ${formatter.format(amount)}"
    }

    fun buildGoogleMapsDirectionsUrl(origin: String, destination: String): String {
        val cleanOrigin = origin.ifBlank { "Kotri, Pakistan" }
        val cleanDest = if (destination.isBlank() || destination.equals("Anywhere", ignoreCase = true)) {
            "Hyderabad, Pakistan"
        } else {
            destination
        }
        val encodedOrigin = URLEncoder.encode(
            if (cleanOrigin.contains("Pakistan", ignoreCase = true)) cleanOrigin else "$cleanOrigin, Pakistan",
            "UTF-8"
        )
        val encodedDest = URLEncoder.encode(
            if (cleanDest.contains("Pakistan", ignoreCase = true)) cleanDest else "$cleanDest, Pakistan",
            "UTF-8"
        )
        return "https://www.google.com/maps/dir/?api=1&origin=$encodedOrigin&destination=$encodedDest&travelmode=driving"
    }

    fun openGoogleMapsDirections(context: Context, origin: String, destination: String) {
        val url = buildGoogleMapsDirectionsUrl(origin, destination)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "No maps or browser app available to open directions.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun sendEmail(
        context: Context,
        recipients: List<String>,
        subject: String,
        body: String
    ) {
        val validRecipients = recipients.map { it.trim() }.filter { it.isNotBlank() }.toTypedArray()
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            if (validRecipients.isNotEmpty()) {
                putExtra(Intent.EXTRA_EMAIL, validRecipients)
            }
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Send Email"))
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "No email app found on this device.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun sendEmailForDriver(context: Context, driver: DriverEntity) {
        val maskedFirst = FairGoPrivacyUtils.firstNameOnly(driver.fullName)
        val capCode = FairGoPrivacyUtils.captainId(driver.id)
        val routeText = if (driver.fromCity.isNotBlank() || driver.toCity.isNotBlank()) {
            "${driver.fromCity.ifBlank { driver.primaryArea }} → ${driver.toCity.ifBlank { "Anywhere" }}"
        } else {
            driver.routeDescription
        }
        val subject = "FairGo Inquiry: ${driver.vehicleModel} (${driver.registrationNumber}) • $capCode"
        val body = """
            Assalam-o-Alaikum $maskedFirst ($capCode),

            I saw your ${driver.vehicleModel} (${driver.registrationNumber}) on FairGo for:
            • Route: $routeText
            • Fare: ${formatPkr(driver.monthlyFeePkr)}/${driver.pricingUnit.ifBlank { "month" }}
            • Timings: ${driver.morningTime} – ${driver.afternoonTime}

            Please reply in FairGo Encrypted Chat regarding availability. (Personal phone numbers stay masked.)
        """.trimIndent()
        sendEmail(
            context = context,
            recipients = listOf(driver.email.ifBlank { "" }),
            subject = subject,
            body = body
        )
    }

    fun sendEmailForInquiry(
        context: Context,
        driverEmail: String,
        inquiry: BookingInquiryEntity
    ) {
        val capCode = inquiry.captainCode.ifBlank { FairGoPrivacyUtils.captainId(inquiry.driverId) }
        val invNo = inquiry.invoiceNumber.ifBlank { FairGoPrivacyUtils.invoiceNumber(inquiry.id, inquiry.createdAt) }
        val capFirst = FairGoPrivacyUtils.firstNameOnly(inquiry.driverName)
        val mapsLink = buildGoogleMapsDirectionsUrl(inquiry.pickupLocation, inquiry.schoolName)
        val subject = "FairGo Booking [$invNo]: ${inquiry.preferredShift} ($capCode)"
        val body = """
            Assalam-o-Alaikum $capFirst ($capCode),

            Booking request submitted on FairGo:
            • Invoice: $invNo
            • Passenger: ${inquiry.parentName} (${DataPrivacyMasker.maskPhone(inquiry.contactNumber)})
            • Trip Type: ${inquiry.preferredShift}
            • Pickup: ${inquiry.pickupLocation}
            • Exact Drop-Off: ${inquiry.schoolName}
            • Seats: ${inquiry.seatsRequested}
            • Google Maps Route: $mapsLink

            Please confirm via FairGo Encrypted Chat (personal phone & CNIC remain strictly private).
        """.trimIndent()
        sendEmail(context, listOf(driverEmail, inquiry.parentEmail), subject, body)
    }

    fun sendEmailForRouteGuideline(
        context: Context,
        driverEmail: String,
        driverName: String,
        origin: String,
        destination: String,
        tripType: String,
        fareLabel: String,
        landmarkNote: String
    ) {
        val mapsLink = buildGoogleMapsDirectionsUrl(origin, destination)
        val noteLine = if (landmarkNote.isNotBlank()) "\n• Exact Spot Note: $landmarkNote" else ""
        val subject = "SafeRide Route Guideline: $origin → $destination"
        val body = """
            Assalam-o-Alaikum $driverName,

            Agreed SafeRide Route Guideline (to avoid any drop-off confusion):
            • Trip Type: $tripType
            • Pickup: $origin
            • Exact Drop-Off: $destination
            • Agreed Fare: $fareLabel$noteLine
            • Google Maps Route: $mapsLink

            Please confirm you will drop at this exact spot. Thank you!
        """.trimIndent()
        sendEmail(context, listOf(driverEmail), subject, body)
    }

    fun sendEmailRequestingDriverDocs(
        context: Context,
        ownerName: String,
        ownerPhone: String,
        driverName: String,
        driverEmail: String,
        vehicleLabel: String
    ) {
        val subject = "SafeRide KYC Documents Needed: ${vehicleLabel.ifBlank { "Van / Car" }}"
        val body = """
            Assalam-o-Alaikum ${driverName.ifBlank { "Driver" }},

            I am registering our vehicle (${vehicleLabel.ifBlank { "School Van / Car" }}) on SafeRide Pakistan as the owner (${ownerName.ifBlank { "Van Owner" }}, ${ownerPhone.ifBlank { "contact me" }}).

            For SafeRide child-safety AI KYC verification, please reply with clear photos of:
            1. Your clear personal portrait photo
            2. A live selfie (liveness check, good lighting, no sunglasses/cap)
            3. Your original CNIC card photo (front)
            4. Your valid driving license photo (LTV/PSV/Car)
            5. Your current home address & CNIC number

            Thank you!
        """.trimIndent()
        sendEmail(context, listOf(driverEmail), subject, body)
    }

    fun sendEmailForComplaint(
        context: Context,
        driverName: String,
        vehiclePlate: String,
        reporterName: String,
        reporterEmail: String,
        category: String,
        severity: String,
        description: String
    ) {
        val subject = "SafeRide Safety Complaint [$severity]: $driverName ($vehiclePlate)"
        val body = """
            SafeRide Pakistan Safety & Behavior Complaint Report

            • Driver: $driverName ($vehiclePlate)
            • Category: $category
            • Severity: $severity
            • Reported By: $reporterName ${if (reporterEmail.isNotBlank()) "($reporterEmail)" else ""}

            Details:
            $description
        """.trimIndent()
        sendEmail(context, listOf(reporterEmail), subject, body)
    }

    fun sendEmailForAdminAiReport(
        context: Context,
        adminEmail: String,
        driver: DriverEntity,
        reportText: String
    ) {
        val authTag = when (driver.aiAuthenticityStatus.uppercase()) {
            "LIKELY_REAL" -> "LIKELY REAL"
            "LIKELY_FAKE" -> "LIKELY FAKE"
            "SUSPICIOUS" -> "SUSPICIOUS"
            else -> driver.aiVerificationStatus.ifBlank { "PENDING REVIEW" }
        }
        val subject = "SafeRide AI Report [$authTag]: ${driver.fullName} (${driver.registrationNumber})"
        val body = reportText.ifBlank {
            """
            SafeRide Pakistan AI Verification Report

            Driver: ${driver.fullName} (${driver.registrationNumber})
            Phone: ${driver.phoneNumber}
            Vehicle: ${driver.vehicleType} — ${driver.vehicleModel}
            AI Verdict: ${driver.aiVerificationStatus.ifBlank { "Not run yet" }}
            Confidence: ${driver.aiConfidenceScore}%
            Summary: ${driver.aiVerificationSummary.ifBlank { "Run AI Verification inside Admin Panel to generate the full check report." }}
            """.trimIndent()
        }
        sendEmail(
            context = context,
            recipients = listOf(adminEmail),
            subject = subject,
            body = body
        )
    }

    fun sharePdfReportViaEmail(
        context: Context,
        pdfFile: File,
        recipients: List<String>,
        subject: String,
        body: String
    ) {
        val validRecipients = recipients.map { it.trim() }.filter { it.isNotBlank() }.toTypedArray()
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            if (validRecipients.isNotEmpty()) {
                putExtra(Intent.EXTRA_EMAIL, validRecipients)
            }
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Email Monthly PDF Report"))
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "No email app found to share the PDF report.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun dialPhoneNumber(context: Context, rawPhone: String) {
        val cleaned = rawPhone.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Unable to open phone dialer on this device.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun formatRelativeTime(timestampMs: Long): String {
        val diff = System.currentTimeMillis() - timestampMs
        val minutes = diff / 60_000L
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            minutes < 24 * 60 -> "${minutes / 60}h ago"
            else -> "${minutes / (24 * 60)}d ago"
        }
    }
}
