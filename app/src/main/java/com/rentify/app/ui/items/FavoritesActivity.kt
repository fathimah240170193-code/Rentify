package com.rentify.app.ui.items

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.rentify.app.R
import com.rentify.app.databinding.ActivityFavoritesBinding
import com.rentify.app.model.Item
import com.rentify.app.util.UiState

class FavoritesActivity : AppCompatActivity() {
    private lateinit var b: ActivityFavoritesBinding
    private val itemsVm: ItemsViewModel by viewModels()
    private val favVm: FavoritesViewModel by viewModels()
    private lateinit var adapter: ItemAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.toolbar.setNavigationOnClickListener { finish() }
        adapter = ItemAdapter(ownerMode = false, onFavorite = { favVm.toggle(it.id) }, onClick = {
            startActivity(Intent(this, ItemDetailActivity::class.java).putExtra(ItemDetailActivity.EXTRA_ID, it.id))
        })
        b.recycler.layoutManager = LinearLayoutManager(this)
        b.recycler.adapter = adapter
        itemsVm.state.observe(this) { update() }
        favVm.ids.observe(this) { update() }
    }

    private fun update() {
        val st = itemsVm.state.value ?: return
        val ids = favVm.ids.value.orEmpty()
        val mapped: UiState<List<Item>> = if (st is UiState.Success) UiState.Success(st.data.filter { it.id in ids }) else st
        renderList(b.states, b.recycler, mapped, R.string.empty_favorites) { itemsVm.load() }
        if (mapped is UiState.Success) adapter.submitList(mapped.data)
        adapter.favorites = ids
    }
}
