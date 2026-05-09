package com.grace.renthive.model

import kotlinx.serialization.Serializable

@Serializable
data class Property(
    val id: String? = null,
    val landlord_id: String? = null,
    val title: String,
    val description: String,
    val price: Double,
    val location_name: String,
    val latitude: Double,
    val longitude: Double,
    val image_url: String,
    val category: String,
    val landlord_name: String = "Landlord", // Optional: could be joined from profiles
    val landlord_phone: String = ""         // Optional: could be joined from profiles
)

@Serializable
data class Profile(
    val id: String,
    val full_name: String,
    val phone_number: String,
    val role: String // "LANDLORD" or "TENANT"
)
