package com.rentify.app.ui.rental

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.rentify.app.R
import com.rentify.app.data.RentalRepository
import com.rentify.app.model.Rental
import com.rentify.app.util.UiState

/** Dipakai bersama oleh MainActivity, Beranda, dan Sewaku (activity-scoped) agar hanya ada satu listener. */
class RentalsViewModel : ViewModel() {
    private val _asRenter = MutableLiveData<UiState<List<Rental>>>(UiState.Loading)
    private val _asOwner = MutableLiveData<UiState<List<Rental>>>(UiState.Loading)
    val asRenter: LiveData<UiState<List<Rental>>> = _asRenter
    val asOwner: LiveData<UiState<List<Rental>>> = _asOwner
    var tab = 0
    private var regs: List<ListenerRegistration> = emptyList()

    init { load() }

    fun load() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        regs.forEach { it.remove() }
        _asRenter.value = UiState.Loading
        _asOwner.value = UiState.Loading
        regs = listOf(
            RentalRepository.listen("renterId", uid, { _asRenter.value = UiState.Success(it) }, { _asRenter.value = UiState.Error(R.string.err_load) }),
            RentalRepository.listen("ownerId", uid, { _asOwner.value = UiState.Success(it) }, { _asOwner.value = UiState.Error(R.string.err_load) })
        )
    }

    override fun onCleared() { regs.forEach { it.remove() } }
}
