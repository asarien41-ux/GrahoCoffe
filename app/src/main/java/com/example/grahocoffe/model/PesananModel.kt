package com.example.grahocoffe.model

data class PesananModel(
    val id: String? = "",
    val kode_pesanan: String? = "",
    val username_pemesan: String? = "",
    val nama_produk: String? = "",
    val harga_satuan: String? = "",
    val jumlah: String? = "",
    val total_harga: String? = "",
    val status: String? = "",
    val tanggal_pesan: String? = ""
)

data class PesananResponse(
    val success: Boolean,
    val message: String,
    val data: List<PesananModel>? = null
)
