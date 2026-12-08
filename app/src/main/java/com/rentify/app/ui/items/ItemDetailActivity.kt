package com.rentify.app.ui.items

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.rentify.app.R
import com.rentify.app.data.ItemRepository
import com.rentify.app.databinding.ActivityItemDetailBinding
import com.rentify.app.model.Item
import com.rentify.app.ui.rental.BookingActivity
import com.rentify.app.util.ImageUtil
import com.rentify.app.util.finalPrice
import com.rentify.app.util.toRupiah

class ItemDetailActivity : AppCompatActivity() {
    private lateinit var b: ActivityItemDetailBinding
    private val favVm: FavoritesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityItemDetailBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.toolbar.setNavigationOnClickListener { finish() }
        load()
    }

    private fun load() {
        val id = intent.getStringExtra(EXTRA_ID) ?: return finish()
        b.states.progress.visibility = View.VISIBLE
        b.states.groupMessage.visibility = View.GONE
        ItemRepository.get(id, { item ->
            b.states.progress.visibility = View.GONE
            bind(item)
            b.content.visibility = View.VISIBLE
        }, {
            b.states.progress.visibility = View.GONE
            b.states.groupMessage.visibility = View.VISIBLE
            b.states.tvMessage.setText(R.string.err_load)
            b.states.btnRetry.setOnClickListener { load() }
        })
    }

    private fun bind(item: Item) {
        val hasDisc = item.discountPercent > 0
        b.tvName.text = item.name
        b.tvPrice.text = item.finalPrice().toRupiah() + getString(R.string.per_day)
        b.tvOldPrice.visibility = if (hasDisc) View.VISIBLE else View.GONE
        b.tvOldPrice.text = item.pricePerDay.toRupiah()
        b.tvOldPrice.paintFlags = b.tvOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        b.tvDiscountBadge.visibility = if (hasDisc) View.VISIBLE else View.GONE
        b.tvDiscountBadge.text = getString(R.string.discount_fmt, item.discountPercent)
        b.tvRating.visibility = if (item.reviewCount > 0) View.VISIBLE else View.GONE
        b.tvRating.text = getString(R.string.rating_fmt, item.rating, item.reviewCount, item.rentCount)
        b.tvCategory.text = item.category
        b.tvStock.text = getString(R.string.stock_fmt, item.stock)
        b.tvDesc.text = item.description.ifBlank { "-" }
        b.tvOwnerName.text = item.ownerName
        b.tvOwnerInitial.text = item.ownerName.take(1).uppercase()
        val fp = item.finalPrice()
        b.tvDay1.text = fp.toRupiah(); b.tvDay3.text = (fp * 3).toRupiah(); b.tvDay7.text = (fp * 7).toRupiah()
        favVm.ids.observe(this) { ids ->
            val fav = item.id in ids
            b.ivFav.setImageResource(if (fav) R.drawable.ic_heart_filled else R.drawable.ic_heart)
            b.ivFav.imageTintList = android.content.res.ColorStateList.valueOf(getColor(if (fav) R.color.gold else R.color.navy))
        }
        b.ivFav.setOnClickListener { favVm.toggle(item.id) }

        if (item.imageBase64.isNotBlank()) ImageUtil.decode(item.imageBase64)?.let { bmp ->
            b.ivHero.layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            b.ivHero.scaleType = ImageView.ScaleType.CENTER_CROP
            b.ivHero.imageTintList = null
            b.ivHero.setImageBitmap(bmp)
        }

        // Kartu lokasi: jelas terlihat bisa diketuk (ikon pin, petunjuk, panah, efek sentuh)
        val hasMap = item.latitude != 0.0 || item.longitude != 0.0
        val hasLocation = hasMap || item.location.isNotBlank()
        b.cardMap.visibility = if (hasLocation) View.VISIBLE else View.GONE
        b.tvLocation.text = item.location.ifBlank { "%.5f, %.5f".format(item.latitude, item.longitude) }
        b.tvMapHint.visibility = if (hasMap) View.VISIBLE else View.GONE
        b.ivChevron.visibility = if (hasMap) View.VISIBLE else View.GONE
        b.cardMap.isClickable = hasMap
        if (hasMap) b.cardMap.setOnClickListener { openMap(item) }

        val isOwner = item.ownerId == FirebaseAuth.getInstance().currentUser?.uid
        when {
            isOwner -> { b.btnRent.isEnabled = false; b.btnRent.setText(R.string.own_item) }
            item.stock <= 0 -> { b.btnRent.isEnabled = false; b.btnRent.setText(R.string.out_of_stock) }
            else -> b.btnRent.setOnClickListener {
                startActivity(Intent(this, BookingActivity::class.java).putExtra(BookingActivity.EXTRA_ID, item.id))
            }
        }
    }

    private fun openMap(item: Item) {
        val geo = Uri.parse("geo:${item.latitude},${item.longitude}?q=${item.latitude},${item.longitude}(${Uri.encode(item.name)})")
        try { startActivity(Intent(Intent.ACTION_VIEW, geo)) }
        catch (e: ActivityNotFoundException) {
            // Tidak ada aplikasi peta: buka di browser
            val web = Uri.parse("https://www.google.com/maps/search/?api=1&query=${item.latitude},${item.longitude}")
            try { startActivity(Intent(Intent.ACTION_VIEW, web)) }
            catch (e2: ActivityNotFoundException) { Snackbar.make(b.root, R.string.err_no_map, Snackbar.LENGTH_SHORT).show() }
        }
    }

    companion object { const val EXTRA_ID = "item_id" }
}
