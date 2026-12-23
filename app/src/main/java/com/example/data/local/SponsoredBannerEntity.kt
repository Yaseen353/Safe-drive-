package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sponsored_banners",
    indices = [Index("placement"), Index("isActive"), Index("approvalStatus")]
)
data class SponsoredBannerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String = "",
    val imageUrl: String = "",
    val targetType: String = "RESTAURANT", // "RESTAURANT", "LINK", "OFFER"
    val targetValue: String = "", // Restaurant ID or URL
    val placement: String = "PASSENGER_HOME", // "PASSENGER_HOME", "DRIVER_DASHBOARD", "RESTAURANT_TAB"
    val ownerEmail: String = "",
    val feePaidPkr: Int = 0,
    val isActive: Boolean = true,
    val approvalStatus: String = "APPROVED", // "PENDING", "APPROVED", "REJECTED"
    val viewsCount: Int = 0,
    val clicksCount: Int = 0,
    val expiresAt: Long = System.currentTimeMillis() + 30L * 24L * 60L * 60L * 1000L,
    val createdAt: Long = System.currentTimeMillis()
)
