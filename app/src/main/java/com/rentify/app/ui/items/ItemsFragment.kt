package com.rentify.app.ui.items

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.rentify.app.R
import com.rentify.app.databinding.FragmentItemsBinding
import com.rentify.app.model.Item
import com.rentify.app.util.UiState

class ItemsFragment : Fragment() {
    private var _b: FragmentItemsBinding? = null
    private val b get() = _b!!
    private val vm: ItemsViewModel by viewModels()
    private val favVm: FavoritesViewModel by activityViewModels()
    private var all: List<Item> = emptyList()
    private lateinit var adapter: ItemAdapter

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentItemsBinding.inflate(i, c, false)
        adapter = ItemAdapter(ownerMode = false, onFavorite = { favVm.toggle(it.id) }, onClick = { item ->
            startActivity(Intent(requireContext(), ItemDetailActivity::class.java).putExtra(ItemDetailActivity.EXTRA_ID, item.id))
        })
        b.recycler.layoutManager = LinearLayoutManager(requireContext())
        b.recycler.adapter = adapter
        favVm.ids.observe(viewLifecycleOwner) { adapter.favorites = it }
        if (s == null) arguments?.getString("cat")?.let { vm.category = it }

        b.etSearch.setText(vm.query)
        b.etSearch.doAfterTextChanged { vm.query = it?.toString().orEmpty(); applyFilter() }
        setupChips()
        b.btnSort.setOnClickListener { showSortDialog() }

        vm.state.observe(viewLifecycleOwner) { state ->
            if (state is UiState.Success) { all = state.data; applyFilter() }
            else renderList(b.states, b.recycler, state, R.string.empty_items) { vm.load() }
        }
        return b.root
    }

    private fun applyFilter() {
        val list = vm.filter(all)
        adapter.submitList(list)
        b.tvCount.text = getString(R.string.items_count, list.size)
        renderList(b.states, b.recycler, UiState.Success(list), if (all.isEmpty()) R.string.empty_items else R.string.no_results) { vm.load() }
    }

    private fun setupChips() {
        val navy = requireContext().getColor(R.color.navy)
        fun add(label: String, cat: String?) {
            val chip = Chip(requireContext()).apply {
                id = View.generateViewId()
                text = label
                tag = cat
                isCheckable = true
                isCheckedIconVisible = false
                chipBackgroundColor = ColorStateList.valueOf(0).let { requireContext().getColorStateList(R.color.chip_bg) }
                setTextColor(navy)
                isChecked = vm.category == cat
            }
            b.chipGroup.addView(chip)
        }
        add(getString(R.string.filter_all), null)
        resources.getStringArray(R.array.categories).forEach { add(it, it) }
        b.chipGroup.setOnCheckedStateChangeListener { group, ids ->
            val chip = ids.firstOrNull()?.let { group.findViewById<Chip>(it) }
            vm.category = chip?.tag as String?
            applyFilter()
        }
    }

    private fun showSortDialog() {
        val options = arrayOf(getString(R.string.sort_newest), getString(R.string.sort_low), getString(R.string.sort_high), getString(R.string.sort_popular), getString(R.string.sort_rating))
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.sort)
            .setSingleChoiceItems(options, vm.sort) { d, which -> vm.sort = which; applyFilter(); d.dismiss() }
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }

    companion object {
        fun newInstance(category: String?) = ItemsFragment().apply { arguments = Bundle().apply { putString("cat", category) } }
    }
}
