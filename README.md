# Rentify

Aplikasi Android untuk menyewakan dan menyewa barang. Pengguna dapat menawarkan barang miliknya, menjelajahi barang milik orang lain, lalu mengajukan penyewaan dan memantau statusnya.

Dibuat sebagai proyek UAS Mobile Programming.

- Fathimah Az Zuhra
- 240170193

## Unduh Aplikasi

[Unduh APK (v1.0.0)](https://github.com/fathimah240170193-code/Rentify/releases/download/v1.0.0/app-release.apk)

Cara pasang: unduh APK di HP Android, ketuk file-nya, izinkan instalasi dari sumber tidak dikenal bila diminta, lalu pasang. Minimal Android 7.0 (API 24).

## Fitur

- **Autentikasi:** registrasi, login, dan logout dengan Firebase Authentication. Sesi login tersimpan sehingga tidak perlu login ulang.
- **CRUD barang:** tambah, lihat, ubah, dan hapus barang (dengan dialog konfirmasi). Hanya pemilik yang dapat mengubah atau menghapus barangnya.
- **Pencarian dan filter** barang, dengan pesan saat data tidak ditemukan.
- **Halaman detail** barang dan navigasi dengan Bottom Navigation.
- **Booking:** penyewa mengajukan sewa, pemilik dapat menerima atau menolak, dan penyewa dapat membatalkan selama masih menunggu. Status: `PENDING`, `ACTIVE`, `REJECTED`, `DONE`, `CANCELED`.
- **Favorit:** simpan barang yang diminati.
- **Notifikasi pengingat pengembalian** memakai WorkManager.
- **Lokasi:** memakai Google Play Services Location. [ISI: jelaskan satu kalimat lokasi dipakai untuk apa, atau hapus baris ini]
- **Kondisi tampilan:** loading, kosong, dan error.
- **Validasi input** pada semua form.

## Teknologi

| Komponen | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI | XML, Material Design, ViewBinding, ConstraintLayout |
| Arsitektur | MVVM (ViewModel, LiveData, Repository) |
| Backend | Firebase Authentication dan Cloud Firestore |
| Tugas latar belakang | WorkManager |
| Build | Gradle (Kotlin DSL), minSdk 24, targetSdk 34 |

## Struktur Data (Cloud Firestore)

| Koleksi | Isi | Akses |
|---|---|---|
| `users` | profil pengguna | hanya pemilik akun |
| `items` | barang: nama, harga per hari, stok, pemilik, foto, dan seterusnya | semua pengguna login dapat melihat; hanya pemilik yang dapat mengubah atau menghapus |
| `rentals` | penyewaan: penyewa, pemilik, barang, jumlah, total, status | hanya penyewa dan pemilik terkait |

Aturan keamanan lengkap ada di [`firestore.rules`](firestore.rules).

## Struktur Proyek

```
app/src/main/java/com/rentify/app/
├── data/      # Repository Firestore dan data contoh
├── model/     # Item, Rental
├── ui/
│   ├── auth/    # Login dan registrasi
│   ├── items/   # Daftar, detail, form, favorit
│   ├── main/    # Home, profil, navigasi
│   └── rental/  # Booking dan riwayat sewa
├── util/      # Helper tanggal, gambar, UiState
└── worker/    # Pengingat pengembalian
```

## Menjalankan dari Source Code

File `app/google-services.json` **tidak disertakan** di repository ini karena berisi konfigurasi Firebase pribadi. Untuk membangun sendiri:

1. Buat project di [Firebase Console](https://console.firebase.google.com), lalu daftarkan aplikasi Android dengan package `com.rentify.app`.
2. Aktifkan **Authentication** (Email/Password) dan **Cloud Firestore**.
3. Unduh `google-services.json` dan taruh di folder `app/`.
4. Terapkan `firestore.rules` di Firestore.
5. Jalankan `./gradlew assembleDebug` (butuh JDK 17 dan Android SDK 34).

Untuk sekadar mencoba aplikasi, cukup pakai APK di bagian **Unduh Aplikasi**.

## Screenshot

[ISI: tambahkan 3 sampai 5 screenshot, mis. login, daftar barang, detail, booking]