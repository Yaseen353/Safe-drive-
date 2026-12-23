package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "gps_points",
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
data class GpsPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val driverId: Long,
    val phase: String, // "PICK_ACTIVE" or "DROP_ACTIVE"
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Float = 0f,
    val accuracyM: Float = 0f,
    val recordedAt: Long = System.currentTimeMillis()
)
