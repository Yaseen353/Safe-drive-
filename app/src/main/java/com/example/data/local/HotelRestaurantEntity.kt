package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "hotels_restaurants",
    indices = [Index(value = ["ownerEmail"], unique = true)]
)
data class HotelRestaurantEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ownerEmail: String,
    val name: String,
    val businessCategory: String = "Restaurant", // Restaurant, Hotel, Cafe & Bakery, Fast Food, Desi Dhaba, Sweets & Desserts
    val city: String,
    val area: String = "",
    val address: String = "",
    val phoneNumber: String,
    val descriptionIdea: String = "",
    val defaultDeliveryTime: String = "30-40 min",
    val coverPhotoPath: String = "",
    val isOpen: Boolean = true,
    val isVerified: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
