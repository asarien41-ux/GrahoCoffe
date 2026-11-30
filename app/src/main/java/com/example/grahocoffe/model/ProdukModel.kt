package com.example.grahocoffe.model

data class ProdukModel(
    val id: String? = "",
    val kode: String? = "",
    val nama: String? = "",
    val kategori: String? = "",
    val harga: String? = ""
)

data class ProdukResponse(
    val success: Boolean,
    val message: String,
    val data: List<ProdukModel>? = null
)
