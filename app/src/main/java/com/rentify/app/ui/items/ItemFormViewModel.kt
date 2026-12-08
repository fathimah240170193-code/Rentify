package com.rentify.app.ui.items

import androidx.lifecycle.ViewModel

/** Menyimpan foto dan koordinat sementara supaya tidak hilang saat layar diputar. */
class ItemFormViewModel : ViewModel() {
    var imageBase64 = ""
    var lat = 0.0
    var lng = 0.0
}
