package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "restaurant_reviews",
    foreignKeys = [
        ForeignKey(
            entity = HotelRestaurantEntity::class,
            parentColumns = ["id"],
            childColumns = ["hotelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("hotelId")]
)
data class RestaurantReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hotelId: Long,
    val hotelName: String,
    val reviewerName: String,
    val reviewerEmail: String = "",
    val starRating: Int, // 1..5
    val sentiment: String = "GOOD", // "GOOD" or "BAD"
    val tags: String = "", // Comma-separated e.g. "Good Food,Fast Delivery"
    val comment: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
