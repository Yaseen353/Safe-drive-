package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ride_otps",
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
data class RideOtpEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val driverId: Long,
    val driverName: String,
    val passengerName: String,
    val phase: String,          // "BOARDING" or "DROP_OFF"
    val otpCode: String,        // 4-digit in-app-only OTP
    val status: String,         // "ACTIVE", "VERIFIED", "EXPIRED"
    val attempts: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 30 * 60_000L,
    val verifiedAt: Long? = null
)
