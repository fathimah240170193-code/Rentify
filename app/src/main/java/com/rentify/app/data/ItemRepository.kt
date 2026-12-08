package com.rentify.app.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.rentify.app.model.Item

object ItemRepository {
    private val col get() = FirebaseFirestore.getInstance().collection("items")

    /** Realtime: daftar berubah otomatis saat data di Firestore berubah. */
    fun listen(onResult: (List<Item>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration =
        col.orderBy("createdAt", Query.Direction.DESCENDING).addSnapshotListener { snap, e ->
            if (e != null || snap == null) { onError(e ?: Exception("null snapshot")); return@addSnapshotListener }
            onResult(snap.toObjects(Item::class.java))
        }

    fun get(id: String, onOk: (Item) -> Unit, onError: () -> Unit) {
        col.document(id).get()
            .addOnSuccessListener { d -> d.toObject(Item::class.java)?.let(onOk) ?: onError() }
            .addOnFailureListener { onError() }
    }

    fun add(data: Map<String, Any>, done: (Boolean) -> Unit) {
        col.add(data).addOnCompleteListener { done(it.isSuccessful) }
    }

    fun update(id: String, data: Map<String, Any>, done: (Boolean) -> Unit) {
        col.document(id).update(data).addOnCompleteListener { done(it.isSuccessful) }
    }

    fun delete(id: String, done: (Boolean) -> Unit) {
        col.document(id).delete().addOnCompleteListener { done(it.isSuccessful) }
    }
}
