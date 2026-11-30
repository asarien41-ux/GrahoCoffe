package com.example.grahocoffe.model

import com.example.grahocoffe.R

// MODEL DATA untuk halaman Pesan Kopi
data class Kopi(
    val jenis: String,
    val harga: Int,
    val gambar: Int
)

fun gambarUntukProduk(nama: String?): Int {
    val lower = nama.orEmpty().lowercase()
    return when {
        "americano" in lower -> R.drawable.americano
        "matcha" in lower -> R.drawable.matcha_latte
        "palm" in lower || "aren" in lower -> R.drawable.palm_sugar_latte
        "latte" in lower || "coffee" in lower || "coffe" in lower -> R.drawable.coffe_latte
        else -> R.drawable.logo_graho
    }
}
