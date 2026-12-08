package com.rentify.app.ui.items

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.rentify.app.R
import com.rentify.app.data.ItemRepository
import com.rentify.app.databinding.ActivityMyItemsBinding
import com.rentify.app.model.Item
import com.rentify.app.util.UiState

/** Halaman khusus pemilik: hanya menampilkan barang milik user yang login. */
class MyItemsActivity : AppCompatActivity() {
    private lateinit var b: ActivityMyItemsBinding
    private val vm: ItemsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMyItemsBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.toolbar.setNavigationOnClickListener { finish() }
        val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

        val adapter = ItemAdapter(
            ownerMode = true,
            onClick = { openDetail(it) },
            onEdit = { startActivity(Intent(this, ItemFormActivity::class.java).putExtra(ItemFormActivity.EXTRA_ID, it.id)) },
            onDelete = { confirmDelete(it) }
        )
        b.recycler.layoutManager = LinearLayoutManager(this)
        b.recycler.adapter = adapter
        b.fabAdd.setOnClickListener { startActivity(Intent(this, ItemFormActivity::class.java)) }

        vm.state.observe(this) { state ->
            val mine: UiState<List<Item>> =
                if (state is UiState.Success) UiState.Success(state.data.filter { it.ownerId == uid }) else state
            renderList(b.states, b.recycler, mine, R.string.empty_my_items) { vm.load() }
            if (mine is UiState.Success) adapter.submitList(mine.data)
        }
    }

    private fun openDetail(item: Item) =
        startActivity(Intent(this, ItemDetailActivity::class.java).putExtra(ItemDetailActivity.EXTRA_ID, item.id))

    private fun confirmDelete(item: Item) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, item.name))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                ItemRepository.delete(item.id) { ok ->
                    Snackbar.make(b.root, if (ok) R.string.item_deleted else R.string.err_delete, Snackbar.LENGTH_SHORT).show()
                }
            }.show()
    }
}
