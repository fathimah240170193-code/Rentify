package com.rentify.app.ui.items

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration
import com.rentify.app.R
import com.rentify.app.data.ItemRepository
import com.rentify.app.model.Item
import com.rentify.app.util.UiState

class ItemsViewModel : ViewModel() {
    private val _state = MutableLiveData<UiState<List<Item>>>(UiState.Loading)
    val state: LiveData<UiState<List<Item>>> = _state
    private var reg: ListenerRegistration? = null

    // Status filter disimpan di ViewModel supaya tidak hilang saat layar diputar
    var query = ""
    var category: String? = null
    var sort = 0 // 0 terbaru, 1 termurah, 2 termahal

    init { load() }

    fun load() {
        _state.value = UiState.Loading
        reg?.remove()
        reg = ItemRepository.listen(
            { _state.value = UiState.Success(it) },
            { _state.value = UiState.Error(R.string.err_load) }
        )
    }

    fun filter(all: List<Item>): List<Item> {
        var list = all.filter { item ->
            (category == null || item.category == category) &&
                (query.isBlank() || item.name.contains(query.trim(), ignoreCase = true))
        }
        list = when (sort) {
            1 -> list.sortedBy { it.pricePerDay }
            2 -> list.sortedByDescending { it.pricePerDay }
            3 -> list.sortedByDescending { it.rentCount }
            4 -> list.sortedByDescending { it.rating }
            else -> list
        }
        return list
    }

    override fun onCleared() { reg?.remove() }
}
