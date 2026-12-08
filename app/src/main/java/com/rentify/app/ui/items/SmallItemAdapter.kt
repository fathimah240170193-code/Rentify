package com.rentify.app.ui.items

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.rentify.app.R
import com.rentify.app.databinding.RowItemSmallBinding
import com.rentify.app.model.Item
import com.rentify.app.util.ImageUtil
import com.rentify.app.util.finalPrice
import com.rentify.app.util.toRupiah

/** Kartu kecil untuk daftar horizontal di Beranda. */
class SmallItemAdapter(private val onClick: (Item) -> Unit) : ListAdapter<Item, SmallItemAdapter.VH>(Diff) {
    class VH(val b: RowItemSmallBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(RowItemSmallBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, position: Int) {
        val item = getItem(position)
        val ctx = h.b.root.context
        val disc = item.discountPercent > 0
        h.b.tvName.text = item.name
        h.b.tvPrice.text = item.finalPrice().toRupiah()
        h.b.tvOldPrice.visibility = if (disc) View.VISIBLE else View.GONE
        h.b.tvOldPrice.text = item.pricePerDay.toRupiah()
        h.b.tvOldPrice.paintFlags = h.b.tvOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        h.b.tvDiscount.visibility = if (disc) View.VISIBLE else View.GONE
        h.b.tvDiscount.text = ctx.getString(R.string.discount_fmt, item.discountPercent)
        h.b.tvRating.visibility = if (item.reviewCount > 0) View.VISIBLE else View.GONE
        h.b.tvRating.text = "★ %.1f (%d)".format(item.rating, item.reviewCount)
        ImageUtil.bindThumb(h.b.ivThumb, item.imageBase64)
        h.b.root.setOnClickListener { onClick(item) }
    }

    private object Diff : DiffUtil.ItemCallback<Item>() {
        override fun areItemsTheSame(a: Item, b: Item) = a.id == b.id
        override fun areContentsTheSame(a: Item, b: Item) = a == b
    }
}
