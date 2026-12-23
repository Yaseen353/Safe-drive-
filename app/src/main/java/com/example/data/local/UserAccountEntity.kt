package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_accounts",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val email: String,
    val role: String, // "PARENT", "DRIVER", or "OWNER"
    val fullName: String,
    val phoneNumber: String,
    val cnicNumber: String = "",
    val homeAddress: String = "",
    val photoPath: String = "",
    val cnicPhotoPath: String = "",
    val passwordHash: String,
    val isEmailVerified: Boolean = false,
    val otpHash: String = "",
    val otpPurpose: String = "", // "LOGIN", "REGISTER", "RESET", "PROFILE_EDIT"
    val otpExpiresAt: Long = 0L,
    val otpLastSentAt: Long = 0L,
    val failedOtpAttempts: Int = 0,
    val failedPasswordAttempts: Int = 0,
    val lockedUntilAt: Long = 0L,
    val lastLoginAt: Long = 0L,
    val lastLoginSummary: String = "",
    val walletBalancePkr: Int = 0,
    val trialStartedAt: Long = System.currentTimeMillis(),
    val trialEndsAt: Long = System.currentTimeMillis() + 30L * 24L * 60L * 60L * 1000L,
    val trialEnabled: Boolean = true,
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val encryptedPhone: String = "",
    val encryptedCnic: String = "",
    val isFrozen: Boolean = false,
    val shareLocationConsent: Boolean = true,
    val shareAnalyticsConsent: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
