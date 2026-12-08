package com.rentify.app.util

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import android.widget.ImageView
import com.rentify.app.R
import java.io.ByteArrayOutputStream

object ImageUtil {
    private const val MAX_SIDE = 640
    private val cache = LruCache<Int, Bitmap>(30)

    /** Foto dikecilkan lalu di-encode Base64 supaya muat di dokumen Firestore (batas 1 MB). */
    fun uriToBase64(ctx: Context, uri: Uri): String? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > MAX_SIDE * 2 || bounds.outHeight / sample > MAX_SIDE * 2) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        var bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }!!
        val degrees = ctx.contentResolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
        val scale = MAX_SIDE.toFloat() / maxOf(bmp.width, bmp.height)
        val m = Matrix().apply { if (scale < 1f) postScale(scale, scale); if (degrees != 0f) postRotate(degrees) }
        bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 70, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    } catch (e: Exception) { null }

    fun decode(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        val key = base64.hashCode()
        cache.get(key)?.let { return it }
        return try {
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.also { cache.put(key, it) }
        } catch (e: Exception) { null }
    }

    /** Tampilkan foto jika ada; jika tidak, tampilkan ikon placeholder. */
    fun bindThumb(iv: ImageView, base64: String) {
        val bmp = decode(base64)
        if (bmp != null) {
            iv.setPadding(0, 0, 0, 0)
            iv.imageTintList = null
            iv.scaleType = ImageView.ScaleType.CENTER_CROP
            iv.setImageBitmap(bmp)
        } else {
            val p = (20 * iv.resources.displayMetrics.density).toInt()
            iv.setPadding(p, p, p, p)
            iv.imageTintList = ColorStateList.valueOf(iv.context.getColor(R.color.gold))
            iv.scaleType = ImageView.ScaleType.FIT_CENTER
            iv.setImageResource(R.drawable.ic_box)
        }
    }
}
