package com.rentify.app.ui.rental

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.auth.FirebaseAuth
import com.rentify.app.R
import com.rentify.app.data.ItemRepository
import com.rentify.app.data.RentalRepository
import com.rentify.app.databinding.ActivityBookingBinding
import com.rentify.app.model.Item
import com.rentify.app.model.RentalStatus
import com.rentify.app.util.DateUtil
import com.rentify.app.util.finalPrice
import com.rentify.app.util.toRupiah

class BookingActivity : AppCompatActivity() {
    private lateinit var b: ActivityBookingBinding
    private var item: Item? = null
    private var start = 0L
    private var end = 0L
    private var qty = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityBookingBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.toolbar.setNavigationOnClickListener { finish() }
        savedInstanceState?.let { start = it.getLong("s"); end = it.getLong("e"); qty = it.getInt("q", 1) }

        b.btnDates.setOnClickListener { pickDates() }
        b.btnMinus.setOnClickListener { if (qty > 1) { qty--; refresh() } }
        b.btnPlus.setOnClickListener { if (qty < (item?.stock ?: 1)) { qty++; refresh() } }
        b.btnConfirm.setOnClickListener { confirm() }
        refresh()

        val id = intent.getStringExtra(EXTRA_ID) ?: return finish()
        ItemRepository.get(id, { loaded ->
            item = loaded
            b.tvName.text = loaded.name
            b.tvPrice.text = loaded.finalPrice().toRupiah() + getString(R.string.per_day)
            b.tvStock.text = getString(R.string.stock_fmt, loaded.stock)
            refresh()
        }, { Toast.makeText(this, R.string.err_load, Toast.LENGTH_SHORT).show(); finish() })
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putLong("s", start); out.putLong("e", end); out.putInt("q", qty)
    }

    private fun pickDates() {
        val constraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointForward.from(MaterialDatePicker.todayInUtcMilliseconds())).build()
        val picker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText(R.string.select_dates).setCalendarConstraints(constraints).build()
        picker.addOnPositiveButtonClickListener { sel ->
            start = sel.first ?: 0L; end = sel.second ?: 0L; refresh()
        }
        picker.show(supportFragmentManager, "dates")
    }

    private fun days() = if (start > 0 && end >= start) DateUtil.daysBetween(start, end) else 0

    private fun refresh() {
        val d = days()
        b.btnDates.text = if (d > 0) "${DateUtil.format(start)} – ${DateUtil.format(end)}" else getString(R.string.pick_dates)
        b.tvQty.text = qty.toString()
        val price = item?.finalPrice() ?: 0L
        b.tvCalc.text = getString(R.string.calc_fmt, price.toRupiah(), d, qty)
        b.tvTotal.text = (price * d * qty).toRupiah()
        b.btnConfirm.isEnabled = item != null && d > 0 && qty in 1..(item?.stock ?: 0)
    }

    private fun confirm() {
        val it = item ?: return
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val d = days()
        b.progress.visibility = View.VISIBLE
        b.btnConfirm.isEnabled = false
        RentalRepository.create(mapOf(
            "itemId" to it.id, "itemName" to it.name, "ownerId" to it.ownerId, "ownerName" to it.ownerName,
            "renterId" to user.uid, "renterName" to user.displayName.orEmpty(),
            "pricePerDay" to it.finalPrice(), "quantity" to qty, "startDate" to start, "endDate" to end,
            "days" to d, "total" to it.finalPrice() * d * qty,
            "status" to RentalStatus.PENDING, "createdAt" to System.currentTimeMillis()
        )) { ok ->
            b.progress.visibility = View.INVISIBLE
            if (ok) { Toast.makeText(this, R.string.rental_created, Toast.LENGTH_SHORT).show(); finish() }
            else { Toast.makeText(this, R.string.err_rental, Toast.LENGTH_SHORT).show(); refresh() }
        }
    }

    companion object { const val EXTRA_ID = "item_id" }
}
