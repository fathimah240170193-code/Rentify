package com.rentify.app.ui.items

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.rentify.app.R
import com.rentify.app.databinding.RowItemBinding
import com.rentify.app.model.Item
import com.rentify.app.util.ImageUtil
import com.rentify.app.util.finalPrice
import com.rentify.app.util.toRupiah

class ItemAdapter(
    private val ownerMode: Boolean,
    private val onClick: (Item) -> Unit,
    private val onEdit: (Item) -> Unit = {},
    private val onDelete: (Item) -> Unit = {},
    private val onFavorite: ((Item) -> Unit)? = null
) : ListAdapter<Item, ItemAdapter.VH>(Diff) {

    class VH(val b: RowItemBinding) : RecyclerView.ViewHolder(b.root)

    var favorites: Set<String> = emptySet()
        set(value) { field = value; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(RowItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, position: Int) {
        val item = getItem(position)
        val ctx = h.b.root.context
        h.b.tvName.text = item.name
        h.b.tvMeta.text = listOf(item.category, item.location).filter { it.isNotBlank() }.joinToString(" · ")
        h.b.tvPrice.text = item.finalPrice().toRupiah() + ctx.getString(R.string.per_day)
        val hasDisc = item.discountPercent > 0
        h.b.tvOldPrice.visibility = if (hasDisc) View.VISIBLE else View.GONE
        h.b.tvDiscount.visibility = if (hasDisc) View.VISIBLE else View.GONE
        h.b.tvOldPrice.text = item.pricePerDay.toRupiah()
        h.b.tvOldPrice.paintFlags = h.b.tvOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        h.b.tvDiscount.text = ctx.getString(R.string.discount_fmt, item.discountPercent)
        h.b.tvRating.visibility = if (item.reviewCount > 0) View.VISIBLE else View.GONE
        h.b.tvRating.text = ctx.getString(R.string.rating_fmt, item.rating, item.reviewCount, item.rentCount)
        h.b.tvStock.text = ctx.getString(R.string.stock_fmt, item.stock)
        ImageUtil.bindThumb(h.b.ivThumb, item.imageBase64)
        val fav = item.id in favorites
        h.b.ivFav.visibility = if (ownerMode || onFavorite == null) View.GONE else View.VISIBLE
        h.b.ivFav.setImageResource(if (fav) R.drawable.ic_heart_filled else R.drawable.ic_heart)
        h.b.ivFav.imageTintList = android.content.res.ColorStateList.valueOf(ctx.getColor(if (fav) R.color.gold else R.color.navy))
        h.b.ivFav.setOnClickListener { onFavorite?.invoke(item) }
        h.b.actions.visibility = if (ownerMode) View.VISIBLE else View.GONE
        h.b.root.setOnClickListener { onClick(item) }
        h.b.btnEdit.setOnClickListener { onEdit(item) }
        h.b.btnDelete.setOnClickListener { onDelete(item) }
    }

    private object Diff : DiffUtil.ItemCallback<Item>() {
        override fun areItemsTheSame(a: Item, b: Item) = a.id == b.id
        override fun areContentsTheSame(a: Item, b: Item) = a == b
    }
}
