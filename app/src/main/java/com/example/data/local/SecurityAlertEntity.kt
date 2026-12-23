package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "security_alerts",
    indices = [Index("alertType"), Index("isResolved"), Index("createdAt")]
)
data class SecurityAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val alertType: String,   // "FAILED_LOGIN", "ACCOUNT_LOCKED", "PROFILE_CHANGED", "TAMPERED_WALLET", "DUPLICATE_BLOCKED", "UNUSUAL_LOGIN", "ACCOUNT_FROZEN", "DRIVER_SELFIE_CHECK", "SAFE_ARRIVAL_SOS"
    val severity: String,    // "HIGH", "MEDIUM", "INFO"
    val targetEmail: String = "",
    val targetName: String = "",
    val message: String,
    val isResolved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
