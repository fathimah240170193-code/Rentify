package com.rentify.app.model

import com.google.firebase.firestore.DocumentId

object RentalStatus {
    const val PENDING = "PENDING"
    const val ACTIVE = "ACTIVE"
    const val DONE = "DONE"
    const val CANCELED = "CANCELED"
    const val REJECTED = "REJECTED"
}

data class Rental(
    @DocumentId val id: String = "",
    val itemId: String = "",
    val itemName: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val renterId: String = "",
    val renterName: String = "",
    val pricePerDay: Long = 0,
    val quantity: Int = 1,
    val startDate: Long = 0,
    val endDate: Long = 0,
    val days: Int = 0,
    val total: Long = 0,
    val status: String = RentalStatus.PENDING,
    val createdAt: Long = 0
)
