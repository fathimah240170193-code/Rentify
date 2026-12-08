package com.rentify.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.rentify.app.R
import com.rentify.app.databinding.FragmentHomeBinding
import com.rentify.app.model.RentalStatus
import com.rentify.app.ui.items.FavoritesActivity
import com.rentify.app.ui.items.ItemDetailActivity
import com.rentify.app.ui.items.ItemFormActivity
import com.rentify.app.ui.items.ItemsViewModel
import com.rentify.app.ui.items.SmallItemAdapter
import com.rentify.app.ui.rental.RentalsViewModel
import com.rentify.app.util.DateUtil
import com.rentify.app.util.UiState

/** Dashboard: hanya informasi penting (promo, pengingat sewa aktif, kategori, barang terbaru). */
class HomeFragment : Fragment() {
    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!
    private val itemsVm: ItemsViewModel by viewModels()
    private val rentalsVm: RentalsViewModel by activityViewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentHomeBinding.inflate(i, c, false)
        b.tvName.text = FirebaseAuth.getInstance().currentUser?.displayName.orEmpty()
        b.cardSearch.setOnClickListener { (activity as? MainActivity)?.openItems(null) }

        val dp = resources.displayMetrics.density
        resources.getStringArray(R.array.categories).forEach { cat ->
            b.catContainer.addView(TextView(requireContext()).apply {
                text = cat
                setTextColor(requireContext().getColor(R.color.white))
                textSize = 13f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setBackgroundResource(R.drawable.bg_cat)
                setPadding((18 * dp).toInt(), (12 * dp).toInt(), (18 * dp).toInt(), (12 * dp).toInt())
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    .apply { marginEnd = (10 * dp).toInt() }
                setOnClickListener { (activity as? MainActivity)?.openItems(cat) }
            })
        }

        fun click(item: com.rentify.app.model.Item) =
            startActivity(Intent(requireContext(), ItemDetailActivity::class.java).putExtra(ItemDetailActivity.EXTRA_ID, item.id))
        val deals = SmallItemAdapter(::click)
        val popular = SmallItemAdapter(::click)
        val recent = SmallItemAdapter(::click)
        listOf(b.recyclerDeals to deals, b.recyclerPopular to popular, b.recyclerRecs to recent).forEach { (rv, ad) ->
            rv.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            rv.adapter = ad
        }
        itemsVm.state.observe(viewLifecycleOwner) { st ->
            if (st is UiState.Success) {
                val all = st.data
                val d = all.filter { it.discountPercent > 0 }.sortedByDescending { it.discountPercent }.take(8)
                val p = all.sortedByDescending { it.rentCount }.take(8)
                deals.submitList(d); popular.submitList(p); recent.submitList(all.take(8))
                b.tvDealsTitle.visibility = if (d.isEmpty()) View.GONE else View.VISIBLE
                b.tvPopularTitle.visibility = if (p.isEmpty()) View.GONE else View.VISIBLE
                b.tvRecTitle.visibility = if (all.isEmpty()) View.GONE else View.VISIBLE
            }
        }
        b.promo1.setOnClickListener { (activity as? MainActivity)?.openItems("Kamera") }
        b.promo2.setOnClickListener { (activity as? MainActivity)?.openItems("Outdoor") }
        b.promo3.setOnClickListener { (activity as? MainActivity)?.openItems("Elektronik") }

        b.qaAdd.setOnClickListener { startActivity(Intent(requireContext(), ItemFormActivity::class.java)) }
        b.qaFav.setOnClickListener { startActivity(Intent(requireContext(), FavoritesActivity::class.java)) }
        b.qaOrders.setOnClickListener { (activity as? MainActivity)?.openRentals(1) }
        b.qaHistory.setOnClickListener { (activity as? MainActivity)?.openRentals(0) }
        rentalsVm.asOwner.observe(viewLifecycleOwner) { st ->
            val pending = (st as? UiState.Success)?.data?.count { it.status == RentalStatus.PENDING } ?: 0
            b.tvOrdersBadge.visibility = if (pending > 0) View.VISIBLE else View.GONE
            b.tvOrdersBadge.text = pending.toString()
        }
        rentalsVm.asRenter.observe(viewLifecycleOwner) { st ->
            val next = (st as? UiState.Success)?.data?.filter { it.status == RentalStatus.ACTIVE }?.minByOrNull { it.endDate }
            if (next == null) { b.cardReminder.visibility = View.GONE; return@observe }
            val left = DateUtil.daysLeft(next.endDate)
            b.tvReminderTitle.text = getString(R.string.reminder_title) + " · " + next.itemName
            b.tvReminderSub.text = when {
                left < 0 -> getString(R.string.overdue, -left)
                left == 0 -> getString(R.string.due_today)
                left == 1 -> getString(R.string.due_tomorrow)
                else -> getString(R.string.due_in, left)
            }
            b.cardReminder.visibility = View.VISIBLE
        }
        return b.root
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
