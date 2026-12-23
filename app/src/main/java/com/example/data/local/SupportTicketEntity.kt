package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "support_tickets",
    indices = [Index("status"), Index("createdAt")]
)
data class SupportTicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String = "",
    val userName: String = "",
    val userRole: String = "PARENT",
    val issueType: String, // "App Bug / Error", "Ride / Driver Issue", "Payment / Wallet Issue", "Suggestion"
    val message: String,
    val status: String = "OPEN", // "OPEN", "RESOLVED"
    val adminNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null
)
