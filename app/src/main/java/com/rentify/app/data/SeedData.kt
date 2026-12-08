package com.rentify.app.data

import android.content.Context
import android.util.Base64
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Data contoh supaya aplikasi terlihat terisi (barang, foto, diskon, rating, lokasi).
 * Dijalankan otomatis satu kali: hanya jika dokumen "seed_01" belum ada di Firestore.
 */
object SeedData {
    /** Naikkan angka ini agar data contoh ditulis ulang (mis. setelah foto diganti). */
    private const val VERSION = 2L

    private class S(
        val owner: String, val ownerName: String, val name: String, val category: String,
        val price: Long, val stock: Int, val discount: Int, val rating: Double, val reviews: Int, val rents: Int,
        val location: String, val lat: Double, val lng: Double, val desc: String
    )

    private val list = listOf(
        S("seed_dimas", "Dimas Pratama", "Kamera Mirrorless Sony A6400", "Kamera", 150000, 3, 20, 4.9, 128, 342, "Lhokseumawe", 5.1801, 97.1507, "Mirrorless 24MP lengkap dengan lensa kit 16-50mm, 2 baterai, charger, dan tas. Cocok untuk liburan, vlog, dan acara keluarga."),
        S("seed_sari", "Sari Wulandari", "Kamera DSLR Canon 700D", "Kamera", 120000, 2, 10, 4.7, 86, 210, "Banda Aceh", 5.5483, 95.3238, "DSLR Canon 700D dengan lensa 18-55mm dan memory card 32GB. Bagus untuk belajar fotografi dan dokumentasi acara."),
        S("seed_budi", "Budi Santoso", "Action Cam GoPro Hero 11", "Kamera", 90000, 4, 15, 4.8, 64, 180, "Lhokseumawe", 5.1790, 97.1400, "Tahan air hingga 10 meter, stabilisasi halus, termasuk casing, mount dada, dan tongsis. Pas untuk snorkeling dan touring."),
        S("seed_nadia", "Nadia Putri", "Tenda Dome Kapasitas 4 Orang", "Outdoor", 80000, 5, 25, 4.6, 97, 265, "Lhoksukon", 5.0560, 97.3070, "Tenda dome double layer anti hujan, mudah dipasang, lengkap dengan frame dan pasak. Muat 4 orang dewasa."),
        S("seed_rizki", "Rizki Maulana", "Tenda Family 6 Orang", "Outdoor", 130000, 2, 0, 4.8, 41, 120, "Langsa", 4.4683, 97.9683, "Tenda besar dengan 2 ruang tidur dan ruang tengah. Cocok untuk camping keluarga dan kegiatan komunitas."),
        S("seed_dimas", "Dimas Pratama", "Carrier 60L Consina", "Outdoor", 50000, 6, 30, 4.7, 73, 198, "Lhokseumawe", 5.1801, 97.1507, "Carrier 60 liter dengan rain cover dan back system yang nyaman. Kondisi bersih dan terawat."),
        S("seed_sari", "Sari Wulandari", "Sepeda Lipat Polygon", "Alat", 70000, 3, 0, 4.5, 52, 140, "Banda Aceh", 5.5483, 95.3238, "Sepeda lipat 16 inci ringan dan praktis dibawa. Cocok untuk keliling kota atau akhir pekan."),
        S("seed_budi", "Budi Santoso", "Proyektor Mini 4K", "Elektronik", 120000, 3, 35, 4.8, 59, 175, "Lhokseumawe", 5.1553, 97.1286, "Proyektor portabel terang dengan HDMI dan Bluetooth. Pas untuk nonton bareng, presentasi, dan acara kampus."),
        S("seed_nadia", "Nadia Putri", "Speaker Bluetooth Portable", "Pesta", 60000, 4, 20, 4.6, 112, 300, "Bireuen", 5.2030, 96.7000, "Speaker bass kuat, baterai tahan 12 jam, tahan cipratan air. Cocok untuk acara outdoor dan kumpul bareng."),
        S("seed_rizki", "Rizki Maulana", "Paket Sound System Pesta", "Pesta", 350000, 1, 15, 4.9, 33, 90, "Langsa", 4.4683, 97.9683, "Paket 2 speaker aktif, mixer, dan 2 mikrofon wireless. Termasuk kabel dan stand. Untuk acara sampai 100 orang."),
        S("seed_dimas", "Dimas Pratama", "Drone Mini Lipat 4K", "Elektronik", 200000, 2, 10, 4.9, 45, 130, "Lhokseumawe", 5.1790, 97.1400, "Drone lipat dengan kamera 4K, bobot di bawah 250 gram, waktu terbang sekitar 30 menit. Termasuk 2 baterai."),
        S("seed_sari", "Sari Wulandari", "Laptop Gaming 16GB RAM", "Elektronik", 180000, 2, 0, 4.7, 38, 95, "Banda Aceh", 5.5483, 95.3238, "Laptop gaming dengan GPU dedicated dan layar 144Hz. Cocok untuk gaming, render video, dan desain."),
        S("seed_budi", "Budi Santoso", "Laptop Editing Layar Retina", "Elektronik", 160000, 2, 20, 4.8, 29, 78, "Lhokseumawe", 5.1553, 97.1286, "Laptop ringan dengan layar akurat warna dan baterai awet. Ideal untuk editing foto dan video."),
        S("seed_nadia", "Nadia Putri", "Proyektor + Layar Tripod", "Pesta", 150000, 2, 30, 4.5, 22, 60, "Bireuen", 5.2030, 96.7000, "Paket proyektor dan layar tripod 100 inci. Praktis untuk nobar, seminar kecil, dan acara komunitas."),
        S("seed_rizki", "Rizki Maulana", "Bor Listrik Bosch", "Alat", 40000, 5, 0, 4.6, 61, 160, "Langsa", 4.4683, 97.9683, "Bor listrik dengan satu set mata bor kayu, besi, dan beton. Termasuk kabel ekstensi 10 meter."),
        S("seed_dimas", "Dimas Pratama", "Gerinda Tangan", "Alat", 45000, 3, 10, 4.5, 27, 70, "Lhokseumawe", 5.1801, 97.1507, "Gerinda tangan 4 inci dengan cakram potong dan gosok. Cocok untuk pekerjaan rumah dan bengkel."),
        S("seed_sari", "Sari Wulandari", "Kursi Lipat (20 Buah)", "Pesta", 100000, 3, 25, 4.6, 35, 110, "Banda Aceh", 5.5483, 95.3238, "Satu paket 20 kursi lipat kokoh, mudah ditumpuk dan dibawa. Untuk pengajian, rapat, dan syukuran."),
        S("seed_budi", "Budi Santoso", "Tenda Pesta 4x6 Meter", "Pesta", 250000, 2, 20, 4.7, 18, 45, "Lhokseumawe", 5.1790, 97.1400, "Tenda pesta ukuran 4x6 meter dengan rangka besi dan terpal tebal. Pemasangan bisa dibantu pemilik.")
    )

    fun seedIfNeeded(ctx: Context) {
        val col = FirebaseFirestore.getInstance().collection("items")
        col.document("seed_01").get().addOnSuccessListener { snap ->
            if (snap.exists() && (snap.getLong("seedVersion") ?: 1L) >= VERSION) return@addOnSuccessListener
            Thread {
                val now = System.currentTimeMillis()
                list.forEachIndexed { i, s ->
                    val id = "seed_%02d".format(i + 1)
                    try {
                        val img = Base64.encodeToString(ctx.assets.open("seed/$id.jpg").readBytes(), Base64.NO_WRAP)
                        col.document(id).set(mapOf(
                            "ownerId" to s.owner, "ownerName" to s.ownerName, "name" to s.name, "category" to s.category,
                            "pricePerDay" to s.price, "discountPercent" to s.discount, "stock" to s.stock,
                            "description" to s.desc, "location" to s.location, "latitude" to s.lat, "longitude" to s.lng,
                            "imageBase64" to img, "rating" to s.rating, "reviewCount" to s.reviews, "rentCount" to s.rents,
                            "createdAt" to now - i * 6L * 3_600_000L, "seedVersion" to VERSION
                        ))
                    } catch (e: Exception) { /* abaikan: dicoba lagi saat aplikasi dibuka berikutnya */ }
                }
            }.start()
        }
    }
}
