package com.rentify.app.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.rentify.app.model.Rental
import com.rentify.app.model.RentalStatus

object RentalRepository {
    private val db get() = FirebaseFirestore.getInstance()
    private val col get() = db.collection("rentals")

    /** field = "renterId" (sewa saya) atau "ownerId" (pesanan masuk). */
    fun listen(field: String, uid: String, onResult: (List<Rental>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration =
        col.whereEqualTo(field, uid).addSnapshotListener { snap, e ->
            if (e != null || snap == null) { onError(e ?: Exception("null snapshot")); return@addSnapshotListener }
            onResult(snap.toObjects(Rental::class.java).sortedByDescending { it.createdAt })
        }

    fun create(data: Map<String, Any>, done: (Boolean) -> Unit) {
        col.add(data).addOnCompleteListener { done(it.isSuccessful) }
    }

    fun setStatus(id: String, status: String, done: (Boolean) -> Unit) {
        col.document(id).update("status", status).addOnCompleteListener { done(it.isSuccessful) }
    }

    /** Pemilik menerima pesanan: status jadi ACTIVE dan stok barang dikurangi, dalam satu transaksi. */
    fun accept(r: Rental, done: (Boolean) -> Unit) {
        db.runTransaction { tx ->
            val itemRef = db.collection("items").document(r.itemId)
            val stock = tx.get(itemRef).getLong("stock") ?: 0L
            if (stock < r.quantity) throw FirebaseFirestoreException("stok tidak cukup", FirebaseFirestoreException.Code.ABORTED)
            tx.update(itemRef, "stock", stock - r.quantity)
            tx.update(col.document(r.id), "status", RentalStatus.ACTIVE)
            null
        }.addOnCompleteListener { done(it.isSuccessful) }
    }

    /** Barang dikembalikan: status DONE dan stok dikembalikan. */
    fun complete(r: Rental, done: (Boolean) -> Unit) {
        db.runTransaction { tx ->
            val itemRef = db.collection("items").document(r.itemId)
            val stock = tx.get(itemRef).getLong("stock") ?: 0L
            tx.update(itemRef, "stock", stock + r.quantity)
            tx.update(col.document(r.id), "status", RentalStatus.DONE)
            null
        }.addOnCompleteListener { done(it.isSuccessful) }
    }
}
