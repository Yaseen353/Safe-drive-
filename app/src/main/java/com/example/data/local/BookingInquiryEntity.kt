package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class InquiryStatus(val label: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    DECLINED("Declined")
}

@Entity(
    tableName = "booking_inquiries",
    foreignKeys = [
        ForeignKey(
            entity = DriverEntity::class,
            parentColumns = ["id"],
            childColumns = ["driverId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("driverId")]
)
data class BookingInquiryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val driverId: Long,
    val driverName: String,
    val vehicleLabel: String,
    val parentName: String,
    val contactNumber: String,
    val childName: String,
    val pickupLocation: String,
    val schoolName: String,
    val seatsRequested: Int,
    val preferredShift: String,    // "Morning & Afternoon", "Morning Only", "Afternoon Only"
    val notes: String,
    val parentEmail: String = "",
    val status: String = InquiryStatus.PENDING.name,
    val rideOtpCode: String = "",
    val isOtpVerified: Boolean = false,
    val sosTriggered: Boolean = false,
    val sosTriggeredAt: Long = 0L,
    val completedFarePkr: Int = 0,
    val commissionPkr: Int = 0,
    val rideLedgerHash: String = "",
    val invoiceNumber: String = "",
    val captainCode: String = "",
    val passengerCode: String = "",
    val completedAt: Long = 0L,
    val guardianToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
