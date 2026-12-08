package com.rentify.app.model

import com.google.firebase.firestore.DocumentId

data class Item(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val name: String = "",
    val category: String = "",
    val pricePerDay: Long = 0,
    val discountPercent: Int = 0,
    val stock: Int = 1,
    val description: String = "",
    val location: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageBase64: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val rentCount: Int = 0,
    val createdAt: Long = 0
)
