package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "complaints",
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
data class ComplaintEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val driverId: Long,
    val driverName: String,
    val reporterName: String,
    val reporterEmail: String,
    val category: String,       // "Rude Behavior", "Reckless Driving", "Late Pick / Drop", "Wrong Drop-Off Spot", "Fare Issue", "Child Safety Concern", "Other"
    val severity: String,       // "Low", "Medium", "Urgent"
    val description: String,
    val status: String = "OPEN",// "OPEN", "IN_REVIEW", "RESOLVED"
    val adminNote: String = "",
    val audioBlackboxPath: String = "",
    val audioDurationSec: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null
)
