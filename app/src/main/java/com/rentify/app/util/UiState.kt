package com.rentify.app.util

import androidx.annotation.StringRes
import java.text.NumberFormat
import java.util.Locale

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(@StringRes val message: Int) : UiState<Nothing>()
}

fun Long.toRupiah(): String = "Rp" + NumberFormat.getInstance(Locale("id", "ID")).format(this)

/** Harga per hari setelah diskon. */
fun com.rentify.app.model.Item.finalPrice(): Long = pricePerDay * (100 - discountPercent) / 100
