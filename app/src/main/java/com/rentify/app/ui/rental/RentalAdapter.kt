package com.rentify.app.ui.rental

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.rentify.app.R
import com.rentify.app.databinding.RowRentalBinding
import com.rentify.app.model.Rental
import com.rentify.app.model.RentalStatus
import com.rentify.app.util.DateUtil
import com.rentify.app.util.toRupiah

enum class RentalAction { CANCEL, ACCEPT, REJECT, COMPLETE }

class RentalAdapter(
    private val ownerView: Boolean,
    private val onAction: (Rental, RentalAction) -> Unit
) : ListAdapter<Rental, RentalAdapter.VH>(Diff) {

    class VH(val b: RowRentalBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(RowRentalBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, position: Int) {
        val r = getItem(position)
        val c = h.b.root.context
        h.b.tvItem.text = "${r.itemName} ×${r.quantity}"
        h.b.tvDates.text = "${DateUtil.format(r.startDate)} – ${DateUtil.format(r.endDate)} · " + c.getString(R.string.days_fmt, r.days)
        h.b.tvWho.text = if (ownerView) c.getString(R.string.renter_fmt, r.renterName) else c.getString(R.string.owner_fmt, r.ownerName)
        h.b.tvTotal.text = r.total.toRupiah()

        val (label, bg, fg) = when (r.status) {
            RentalStatus.PENDING -> Triple(R.string.status_pending, R.color.gold, R.color.navy)
            RentalStatus.ACTIVE -> Triple(R.string.status_active, R.color.navy, R.color.white)
            RentalStatus.DONE -> Triple(R.string.status_done, R.color.text_secondary, R.color.white)
            RentalStatus.REJECTED -> Triple(R.string.status_rejected, R.color.error, R.color.white)
            else -> Triple(R.string.status_canceled, R.color.error, R.color.white)
        }
        h.b.tvStatus.setText(label)
        h.b.tvStatus.setTextColor(c.getColor(fg))
        h.b.tvStatus.backgroundTintList = ColorStateList.valueOf(c.getColor(bg))

        // Tombol aksi bergantung pada peran dan status
        h.b.actions.visibility = View.GONE
        h.b.btnAction1.visibility = View.GONE
        h.b.btnAction2.visibility = View.GONE
        fun btn(b: com.google.android.material.button.MaterialButton, text: Int, a: RentalAction) {
            h.b.actions.visibility = View.VISIBLE
            b.visibility = View.VISIBLE; b.setText(text); b.setOnClickListener { onAction(r, a) }
        }
        if (!ownerView && r.status == RentalStatus.PENDING) btn(h.b.btnAction2, R.string.cancel_rental, RentalAction.CANCEL)
        if (ownerView && r.status == RentalStatus.PENDING) {
            btn(h.b.btnAction1, R.string.accept, RentalAction.ACCEPT)
            btn(h.b.btnAction2, R.string.reject, RentalAction.REJECT)
        }
        if (ownerView && r.status == RentalStatus.ACTIVE) btn(h.b.btnAction1, R.string.complete, RentalAction.COMPLETE)
    }

    private object Diff : DiffUtil.ItemCallback<Rental>() {
        override fun areItemsTheSame(a: Rental, b: Rental) = a.id == b.id
        override fun areContentsTheSame(a: Rental, b: Rental) = a == b
    }
}
