package com.example.grahocoffe.model

data class KategoriModel(
    val id: String? = "",
    val kode_kategori: String? = "",
    val nama_kategori: String? = "",
    val keterangan: String? = ""
)

data class KategoriResponse(
    val success: Boolean,
    val message: String,
    val data: List<KategoriModel>? = null
)
