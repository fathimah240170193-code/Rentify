package com.rentify.app.ui.items

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions

/** Daftar id barang favorit, disimpan di dokumen users/{uid} (field "favorites") dan realtime. */
class FavoritesViewModel : ViewModel() {
    private val _ids = MutableLiveData<Set<String>>(emptySet())
    val ids: LiveData<Set<String>> = _ids
    private var reg: ListenerRegistration? = null
    private val uid = FirebaseAuth.getInstance().currentUser?.uid

    init {
        uid?.let {
            reg = FirebaseFirestore.getInstance().collection("users").document(it).addSnapshotListener { snap, _ ->
                _ids.value = (snap?.get("favorites") as? List<*>)?.filterIsInstance<String>().orEmpty().toSet()
            }
        }
    }

    fun toggle(itemId: String) {
        val u = uid ?: return
        val op = if (itemId in _ids.value.orEmpty()) FieldValue.arrayRemove(itemId) else FieldValue.arrayUnion(itemId)
        FirebaseFirestore.getInstance().collection("users").document(u).set(mapOf("favorites" to op), SetOptions.merge())
    }

    override fun onCleared() { reg?.remove() }
}
