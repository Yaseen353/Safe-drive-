package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "driver_reviews",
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
data class DriverReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val driverId: Long,
    val driverName: String,
    val reviewerName: String,
    val overallRating: Int,     // 1..5
    val behaviorRating: Int,    // 1..5 (politeness & respect)
    val goodnessRating: Int,    // 1..5 (kindness, patience, care)
    val safetyRating: Int,      // 1..5 (safe driving & punctuality)
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)
