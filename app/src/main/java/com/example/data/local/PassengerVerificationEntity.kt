package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "passenger_verifications")
data class PassengerVerificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val cnicNumber: String,
    val homeAddress: String,
    val passengerPhotoPath: String = "",
    val cnicPhotoPath: String = "",
    val status: String = "PENDING", // "PENDING", "APPROVED", "REJECTED"
    val adminNote: String = "",
    val createdAt: Long,
    val reviewedAt: Long? = null
)
