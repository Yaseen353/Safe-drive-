package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "safety_media",
    indices = [
        Index("invoiceNumber"),
        Index("captainCode"),
        Index("mediaType"),
        Index("createdAt")
    ]
)
data class SafetyMediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,           // e.g. "FG-2026-8841"
    val inquiryId: Long = 0L,
    val captainCode: String = "",        // e.g. "FG-CAP-402"
    val passengerCode: String = "",      // e.g. "PAX-509"
    val mediaType: String,               // "VIDEO_10S", "VOICE_NOTE", "SILENT_SOS", "AUDIO_SHIELD"
    val filePath: String = "",
    val durationSec: Int = 10,
    val status: String = "UPLOADED",     // "UPLOADED", "PARENT_APPROVED", "RECHECK_REQUESTED", "SOS_ACTIVE"
    val expiresAt: Long = System.currentTimeMillis() + 24L * 60L * 60L * 1000L,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
