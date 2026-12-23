package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phoneNumber: String,
    val vehicleType: String,       // "School Van", "Car", "Hiace"
    val vehicleModel: String,      // e.g. "Suzuki Bolan", "Toyota Corolla"
    val registrationNumber: String,// e.g. "HYD-4821"
    val primaryArea: String,       // e.g. "Qasimabad", "Latifabad", "Auto Bhan", "Saddar", "Jamshoro Road"
    val routeDescription: String,  // e.g. "Qasimabad, Naseem Nagar → Saddar & St. Bonaventure's"
    val morningTime: String,       // e.g. "7:15 AM"
    val afternoonTime: String,     // e.g. "2:00 PM"
    val availableSeats: Int,
    val totalSeats: Int,
    val monthlyFeePkr: Int,
    val isAc: Boolean,
    val isVerified: Boolean = true,
    val serviceFocus: String = "School & Office",
    val serviceMode: String = "Monthly Pick & Drop", // "Monthly Pick & Drop", "Point-to-Point", "Family Booking", "For Rent"
    val pricingUnit: String = "month",               // "month", "trip", "day"
    val fromCity: String = "",
    val toCity: String = "",
    val cnicNumber: String = "",
    val homeAddress: String = "",
    val licenseNumber: String = "",
    val driverPhotoPath: String = "",
    val cnicPhotoPath: String = "",
    val licensePhotoPath: String = "",
    val email: String = "",
    val isOwnerSubmittingForDriver: Boolean = false,
    val ownerName: String = "",
    val ownerPhone: String = "",
    val livenessPhotoPath: String = "",
    val livenessVideoPath: String = "",
    val aiVerificationStatus: String = "",
    val aiVerificationSummary: String = "",
    val aiConfidenceScore: Int = 0,
    val aiAuthenticityStatus: String = "", // "LIKELY_REAL", "SUSPICIOUS", "LIKELY_FAKE"
    val aiRecommendation: String = "",     // "APPROVE", "MANUAL_REVIEW", "REJECT"
    val aiReportText: String = "",
    val aiCheckedAt: Long = 0L,
    val aiReportSentToAdmin: Boolean = false,
    val hasRouteAssigned: Boolean = true,
    val gpsStatus: String = "OFF",          // "OFF", "PICK_ACTIVE", "DROP_ACTIVE", "OFF_AFTER_DROP"
    val gpsLat: Double = 0.0,
    val gpsLng: Double = 0.0,
    val gpsSpeedKmh: Float = 0f,
    val gpsAccuracyM: Float = 0f,
    val gpsLastUpdatedAt: Long = 0L,
    val gpsLastOffAt: Long = 0L,
    val gpsAutoOffNote: String = "",
    val approvalStatus: String = "APPROVED", // "PENDING" or "APPROVED"
    val subscriptionStatus: String = "FREE_TRIAL", // "FREE_TRIAL", "PAYMENT_PENDING", "ACTIVE_PAID", "EXPIRED"
    val trialStartAt: Long = 0L,
    val trialEndsAt: Long = 0L,
    val paidUntilAt: Long = 0L,
    val paymentScreenshotPath: String = "",
    val paymentTxId: String = "",
    val paymentAmountPkr: Int = 0,
    val paymentSubmittedAt: Long = 0L,
    val paymentAiStatus: String = "", // "CHECKING", "LIKELY_REAL", "SUSPICIOUS", "LIKELY_FAKE", "ERROR"
    val paymentAiConfidence: Int = 0,
    val paymentAiSummary: String = "",
    val paymentAiReportText: String = "",
    val paymentCheckedAt: Long = 0L,
    val licenseStatus: String = "PERMANENT",        // "PERMANENT", "LEARNER", "NONE"
    val vehicleRegCardPhotoPath: String = "",       // Required when licenseStatus == "NONE"
    val licenseGraceEndsAt: Long = 0L,              // 30-day temporary approval / grace expiry
    val verificationTier: String = "MANUAL_APPROVED", // "AI_PRE_VERIFIED", "MANUAL_REVIEW", "MANUAL_APPROVED"
    val reviewFlagReason: String = "",
    val lastSelfieCheckAt: Long = 0L,
    val ridesSinceSelfieCheck: Int = 0,
    val isOnline: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
