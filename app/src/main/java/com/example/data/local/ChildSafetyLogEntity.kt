package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "child_safety_logs",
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
data class ChildSafetyLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val driverId: Long,
    val driverName: String,
    val dateKey: String,           // e.g. "2026-12-21"
    val phase: String,             // "PICK" or "DROP"
    val timeLabel: String,         // e.g. "7:15 AM"
    val expectedCount: Int,
    val countedChildren: Int,
    val photoPath: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
