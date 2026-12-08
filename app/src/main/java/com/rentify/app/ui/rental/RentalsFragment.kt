package com.rentify.app.ui.rental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import com.rentify.app.R
import com.rentify.app.data.RentalRepository
import com.rentify.app.databinding.FragmentRentalsBinding
import com.rentify.app.model.RentalStatus
import com.rentify.app.ui.items.renderList
import com.rentify.app.util.UiState

class RentalsFragment : Fragment() {
    private var _b: FragmentRentalsBinding? = null
    private val b get() = _b!!
    private val vm: RentalsViewModel by activityViewModels()
    private lateinit var renterAdapter: RentalAdapter
    private lateinit var ownerAdapter: RentalAdapter

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentRentalsBinding.inflate(i, c, false)
        renterAdapter = RentalAdapter(false, ::onAction)
        ownerAdapter = RentalAdapter(true, ::onAction)
        b.recycler.layoutManager = LinearLayoutManager(requireContext())

        b.tabs.addTab(b.tabs.newTab().setText(R.string.tab_my_rentals))
        b.tabs.addTab(b.tabs.newTab().setText(R.string.tab_orders))
        b.tabs.getTabAt(vm.tab)?.select()
        b.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(t: TabLayout.Tab) { vm.tab = t.position; render() }
            override fun onTabUnselected(t: TabLayout.Tab) {}
            override fun onTabReselected(t: TabLayout.Tab) {}
        })
        vm.asRenter.observe(viewLifecycleOwner) { if (it is UiState.Success) renterAdapter.submitList(it.data); render() }
        vm.asOwner.observe(viewLifecycleOwner) { if (it is UiState.Success) ownerAdapter.submitList(it.data); render() }
        return b.root
    }

    private fun render() {
        val owner = vm.tab == 1
        b.recycler.adapter = if (owner) ownerAdapter else renterAdapter
        val state = (if (owner) vm.asOwner.value else vm.asRenter.value) ?: return
        (state as? UiState.Success)?.data?.let { l ->
            b.tvStatPending.text = l.count { it.status == RentalStatus.PENDING }.toString()
            b.tvStatActive.text = l.count { it.status == RentalStatus.ACTIVE }.toString()
            b.tvStatDone.text = l.count { it.status == RentalStatus.DONE }.toString()
        }
        renderList(b.states, b.recycler, state, if (owner) R.string.empty_orders else R.string.empty_rentals) { vm.load() }
    }

    private fun onAction(r: com.rentify.app.model.Rental, a: RentalAction) {
        when (a) {
            RentalAction.CANCEL -> confirm(R.string.cancel_rental_title) { RentalRepository.setStatus(r.id, RentalStatus.CANCELED, ::result) }
            RentalAction.REJECT -> confirm(R.string.reject_title) { RentalRepository.setStatus(r.id, RentalStatus.REJECTED, ::result) }
            RentalAction.ACCEPT -> RentalRepository.accept(r, ::result)
            RentalAction.COMPLETE -> RentalRepository.complete(r, ::result)
        }
    }

    private fun result(ok: Boolean) {
        _b?.root?.let { Snackbar.make(it, if (ok) R.string.rental_updated else R.string.err_rental_update, Snackbar.LENGTH_SHORT).show() }
    }

    private fun confirm(title: Int, yes: () -> Unit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title).setMessage(R.string.confirm_msg)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ -> yes() }.show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
