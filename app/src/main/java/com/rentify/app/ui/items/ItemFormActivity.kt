package com.rentify.app.ui.items

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.rentify.app.R
import com.rentify.app.data.ItemRepository
import com.rentify.app.databinding.ActivityItemFormBinding
import com.rentify.app.util.ImageUtil
import java.io.File
import java.util.Locale

/** Satu form untuk Tambah dan Edit. Mode edit aktif jika ada EXTRA_ID. */
class ItemFormActivity : AppCompatActivity() {
    private lateinit var b: ActivityItemFormBinding
    private val vm: ItemFormViewModel by viewModels()
    private var itemId: String? = null

    private val photoFile by lazy { File(File(cacheDir, "images").apply { mkdirs() }, "photo.jpg") }
    private val photoUri: Uri by lazy { FileProvider.getUriForFile(this, "$packageName.fileprovider", photoFile) }

    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let { processImage(it) } }
    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { ok -> if (ok) processImage(photoUri) }
    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) takePicture.launch(photoUri) else snack(R.string.err_camera_denied)
    }
    private val locationPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        if (r.values.any { it }) fetchLocation() else snack(R.string.err_location_denied)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityItemFormBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.toolbar.setNavigationOnClickListener { finish() }
        itemId = intent.getStringExtra(EXTRA_ID)
        b.toolbar.setTitle(if (itemId == null) R.string.add_item else R.string.edit_item)

        b.actvCategory.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, resources.getStringArray(R.array.categories)))
        showPhoto()

        itemId?.let { id ->
            if (savedInstanceState == null) {
                ItemRepository.get(id, { item ->
                    b.etName.setText(item.name)
                    b.actvCategory.setText(item.category, false)
                    b.etPrice.setText(item.pricePerDay.toString())
                    b.etStock.setText(item.stock.toString())
                    if (item.discountPercent > 0) b.etDiscount.setText(item.discountPercent.toString())
                    b.etLocation.setText(item.location)
                    b.etDesc.setText(item.description)
                    vm.imageBase64 = item.imageBase64
                    vm.lat = item.latitude
                    vm.lng = item.longitude
                    showPhoto()
                }, { Toast.makeText(this, R.string.err_load, Toast.LENGTH_SHORT).show(); finish() })
            }
        }
        b.btnGallery.setOnClickListener { pickImage.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        b.btnCamera.setOnClickListener {
            if (has(Manifest.permission.CAMERA)) takePicture.launch(photoUri) else cameraPermission.launch(Manifest.permission.CAMERA)
        }
        b.btnLocation.setOnClickListener {
            if (has(Manifest.permission.ACCESS_FINE_LOCATION) || has(Manifest.permission.ACCESS_COARSE_LOCATION)) fetchLocation()
            else locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
        b.btnSave.setOnClickListener { save() }
        // Barang baru: lokasi diisi otomatis saat form dibuka
        if (itemId == null && savedInstanceState == null) b.btnLocation.performClick()
    }

    private fun has(p: String) = ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED
    private fun snack(res: Int) = Snackbar.make(b.root, res, Snackbar.LENGTH_LONG).show()

    private fun processImage(uri: Uri) {
        setLoading(true)
        Thread {
            val s = ImageUtil.uriToBase64(this, uri)
            runOnUiThread {
                setLoading(false)
                if (s == null) snack(R.string.err_image) else { vm.imageBase64 = s; showPhoto() }
            }
        }.start()
    }

    private fun showPhoto() {
        val bmp = ImageUtil.decode(vm.imageBase64) ?: return
        b.ivPhoto.setPadding(0, 0, 0, 0)
        b.ivPhoto.imageTintList = null
        b.ivPhoto.scaleType = ImageView.ScaleType.CENTER_CROP
        b.ivPhoto.setImageBitmap(bmp)
        b.tvPhotoHint.visibility = View.GONE
    }

    @SuppressLint("MissingPermission")
    private fun fetchLocation() {
        b.btnLocation.isEnabled = false
        LocationServices.getFusedLocationProviderClient(this)
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc == null) { b.btnLocation.isEnabled = true; snack(R.string.err_location_fail); return@addOnSuccessListener }
                vm.lat = loc.latitude; vm.lng = loc.longitude
                reverseGeocode(loc.latitude, loc.longitude)
            }
            .addOnFailureListener { b.btnLocation.isEnabled = true; snack(R.string.err_location_fail) }
    }

    @Suppress("DEPRECATION")
    private fun reverseGeocode(lat: Double, lng: Double) {
        Thread {
            val name = try {
                if (Geocoder.isPresent()) Geocoder(this, Locale("id", "ID")).getFromLocation(lat, lng, 1)?.firstOrNull()?.let {
                    listOfNotNull(it.subLocality ?: it.locality, it.subAdminArea ?: it.adminArea).distinct().joinToString(", ")
                } else null
            } catch (e: Exception) { null }
            runOnUiThread {
                b.etLocation.setText(name?.takeIf { it.isNotBlank() } ?: "%.5f, %.5f".format(lat, lng))
                b.btnLocation.isEnabled = true
            }
        }.start()
    }

    private fun save() {
        val name = b.etName.text.toString().trim()
        val category = b.actvCategory.text.toString().trim()
        val price = b.etPrice.text.toString().trim().toLongOrNull() ?: 0L
        val stock = b.etStock.text.toString().trim().toIntOrNull() ?: 0

        b.tilName.error = if (name.isEmpty()) getString(R.string.err_item_name) else null
        b.tilCategory.error = if (category.isEmpty()) getString(R.string.err_category) else null
        b.tilPrice.error = if (price <= 0) getString(R.string.err_price) else null
        b.tilStock.error = if (stock < 1) getString(R.string.err_stock) else null
        if (listOf(b.tilName, b.tilCategory, b.tilPrice, b.tilStock).any { it.error != null }) return

        val discount = b.etDiscount.text.toString().trim().toIntOrNull() ?: 0
        b.tilDiscount.error = if (discount !in 0..90) getString(R.string.err_discount) else null
        if (b.tilDiscount.error != null) return

        val common = mapOf(
            "discountPercent" to discount,
            "name" to name, "category" to category, "pricePerDay" to price, "stock" to stock,
            "description" to b.etDesc.text.toString().trim(), "location" to b.etLocation.text.toString().trim(),
            "latitude" to vm.lat, "longitude" to vm.lng, "imageBase64" to vm.imageBase64
        )
        setLoading(true)
        val done = { ok: Boolean ->
            setLoading(false)
            if (ok) { Toast.makeText(this, R.string.item_saved, Toast.LENGTH_SHORT).show(); finish() }
            else Toast.makeText(this, R.string.err_save, Toast.LENGTH_SHORT).show()
        }
        val id = itemId
        if (id == null) {
            val user = FirebaseAuth.getInstance().currentUser!!
            ItemRepository.add(common + mapOf(
                "ownerId" to user.uid, "ownerName" to user.displayName.orEmpty(), "createdAt" to System.currentTimeMillis()
            ), done)
        } else ItemRepository.update(id, common, done)
    }

    private fun setLoading(on: Boolean) {
        b.progress.visibility = if (on) View.VISIBLE else View.INVISIBLE
        b.btnSave.isEnabled = !on
    }

    companion object { const val EXTRA_ID = "item_id" }
}
