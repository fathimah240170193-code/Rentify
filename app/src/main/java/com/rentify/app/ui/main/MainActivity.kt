package com.rentify.app.ui.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.rentify.app.R
import com.rentify.app.databinding.ActivityMainBinding
import com.rentify.app.model.RentalStatus
import com.rentify.app.ui.auth.LoginActivity
import com.rentify.app.ui.items.ItemsFragment
import com.rentify.app.ui.rental.RentalsFragment
import com.rentify.app.ui.rental.RentalsViewModel
import com.rentify.app.util.UiState
import com.rentify.app.worker.ReturnReminderWorker

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val rentals: RentalsViewModel by viewModels()
    private var pendingCategory: String? = null

    // Izin notifikasi (Android 13+). Jika ditolak, aplikasi tetap berjalan, hanya tanpa pengingat.
    private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java)); finish(); return
        }
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNav.setOnItemSelectedListener { item ->
            show(when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_items -> ItemsFragment.newInstance(pendingCategory.also { pendingCategory = null })
                R.id.nav_rentals -> RentalsFragment()
                else -> ProfileFragment()
            })
            true
        }
        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_home
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (savedInstanceState == null) com.rentify.app.data.SeedData.seedIfNeeded(applicationContext)

        // Jadwalkan pengingat untuk sewa aktif, batalkan untuk yang sudah selesai
        rentals.asRenter.observe(this) { st ->
            if (st is UiState.Success) st.data.forEach {
                if (it.status == RentalStatus.ACTIVE) ReturnReminderWorker.schedule(this, it)
                else ReturnReminderWorker.cancel(this, it.id)
            }
        }
    }

    /** Dipanggil dari Beranda untuk membuka tab Barang dengan kategori terpilih. */
    fun openItems(category: String?) {
        pendingCategory = category
        if (binding.bottomNav.selectedItemId == R.id.nav_items) show(ItemsFragment.newInstance(category))
        else binding.bottomNav.selectedItemId = R.id.nav_items
    }

    /** Membuka tab Sewaku pada tab tertentu (0 = Sewa Saya, 1 = Pesanan Masuk). */
    fun openRentals(tab: Int) {
        rentals.tab = tab
        if (binding.bottomNav.selectedItemId == R.id.nav_rentals) show(RentalsFragment())
        else binding.bottomNav.selectedItemId = R.id.nav_rentals
    }

    private fun show(f: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.container, f).commit()
    }
}
