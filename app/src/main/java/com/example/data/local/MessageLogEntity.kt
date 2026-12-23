package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "message_logs",
    indices = [
        Index("invoiceNumber"),
        Index("maskedTargetId"),
        Index("channel"),
        Index("direction"),
        Index("createdAt")
    ]
)
data class MessageLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val direction: String,             // "INBOUND", "OUTBOUND"
    val channel: String,               // "SMS_TEXTBEE", "WHATSAPP", "IN_APP_RELAY"
    val invoiceNumber: String = "",    // e.g. "FG-2026-8841"
    val recipientRole: String,         // "PASSENGER", "CAPTAIN", "RESTAURANT", "PARENT", "ADMIN"
    val maskedTargetId: String,        // e.g. "PAX-509", "FG-CAP-402", "RES-22", "GRD-4829"
    val eventType: String,             // "BOOKING_CONFIRM", "TRIP_START_OTP", "TRIP_COMPLETE", "FOOD_ORDER_NEW", "HANDOVER_OTP", "GUARDIAN_ALERT", "SMS_COMMAND", "STOP_ALERT", "SOS_ALERT", "ROUTE_DEVIATION"
    val messageBody: String,           // Privacy-shielded message (zero raw phone/CNIC)
    val otpStatus: String = "N/A",     // "PENDING", "VERIFIED", "N/A"
    val deliveryStatus: String = "DELIVERED", // "QUEUED", "SENT", "DELIVERED", "PROCESSED", "FAILED"
    val createdAt: Long = System.currentTimeMillis()
)
