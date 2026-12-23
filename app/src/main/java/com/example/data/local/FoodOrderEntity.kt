package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "food_orders",
    indices = [Index("hotelId"), Index("ownerEmail"), Index("customerEmail"), Index("status")]
)
data class FoodOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hotelId: Long,
    val hotelName: String,
    val ownerEmail: String,
    val customerEmail: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val itemsSummary: String,
    val totalAmountPkr: Int,
    val commissionPkr: Int = 0,
    val status: String = "PENDING", // "PENDING", "ACCEPTED", "COMPLETED", "REJECTED"
    val notes: String = "",
    val invoiceNumber: String = "",
    val pickupToken: String = "",
    val restaurantCode: String = "",
    val captainId: Long = 0L,
    val captainCode: String = "",
    val captainFirstName: String = "",
    val captainPlate: String = "",
    val captainPhotoPath: String = "",
    val handoverPin: String = "",
    val handoverVerified: Boolean = false,
    val etaMinutes: Int = 8,
    val prepMinutes: Int = 20,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
