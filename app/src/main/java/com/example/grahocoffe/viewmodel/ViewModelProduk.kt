package com.example.grahocoffe.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grahocoffe.data.RetrofitClient
import com.example.grahocoffe.model.KategoriModel
import com.example.grahocoffe.model.ProdukModel
import kotlinx.coroutines.launch

class ViewModelProduk : ViewModel() {
    var listProduk by mutableStateOf<List<ProdukModel>>(emptyList())
        private set
    var listKategori by mutableStateOf<List<KategoriModel>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Form State untuk Tambah / Edit
    var idProduk by mutableStateOf("")
    var kodeProduk by mutableStateOf("")
    var namaProduk by mutableStateOf("")
    var kategoriProduk by mutableStateOf("")
    var hargaProduk by mutableStateOf("")

    fun urutkanProdukTermurah(data: List<ProdukModel>): List<ProdukModel> =
        data.sortedBy { it.harga?.trim()?.toLongOrNull() ?: Long.MAX_VALUE }

    fun ambilProduk() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.instance.tampilProduk()
                if (response.success) {
                    listProduk = urutkanProdukTermurah(response.data ?: emptyList())
                } else {
                    errorMessage = response.message
                }
            } catch (e: Exception) {
                errorMessage = "Error : ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun ambilKategoriPilihan() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.tampilKategori()
                if (response.success) {
                    listKategori = response.data ?: emptyList()
                }
            } catch (_: Exception) {
                // Abaikan jika server kategori belum tersedia
            }
        }
    }

    fun cekValidasiForm(onSuccess: () -> Unit) {
        val kode = kodeProduk.trim()
        val nama = namaProduk.trim()
        val kategori = kategoriProduk.trim()
        val harga = hargaProduk.trim()
        val hargaAngka = harga.toLongOrNull()

        if (kode.isEmpty() || nama.isEmpty() || kategori.isEmpty() || harga.isEmpty()) {
            errorMessage = "Semua field harus diisi"
        } else if (hargaAngka == null || hargaAngka <= 0L) {
            errorMessage = "Harga harus berupa angka lebih dari 0"
        } else {
            errorMessage = null
            onSuccess()
        }
    }

    fun simpanProduk(onSuccess: () -> Unit) {
        cekValidasiForm {
            val kode = kodeProduk.trim()
            val nama = namaProduk.trim()
            val kategori = kategoriProduk.trim()
            val harga = hargaProduk.trim()

            viewModelScope.launch {
                isLoading = true
                errorMessage = null
                try {
                    val response = if (idProduk.isEmpty()) {
                        RetrofitClient.instance.tambahProduk(kode, nama, kategori, harga)
                    } else {
                        RetrofitClient.instance.ubahProduk(idProduk, kode, nama, kategori, harga)
                    }

                    if (response.success) {
                        clearForm()
                        ambilProduk()
                        onSuccess()
                    } else {
                        errorMessage = response.message
                    }
                } catch (e: Exception) {
                    errorMessage = "Gagal: ${e.localizedMessage}"
                } finally {
                    isLoading = false
                }
            }
        }
    }

    fun editProduk(pm: ProdukModel) {
        idProduk = pm.id.orEmpty()
        kodeProduk = pm.kode.orEmpty()
        namaProduk = pm.nama.orEmpty()
        kategoriProduk = pm.kategori.orEmpty()
        hargaProduk = pm.harga.orEmpty()
        errorMessage = null
    }

    fun bersihProduk(id: String) {
        if (id.isBlank()) {
            errorMessage = "ID produk tidak valid"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.instance.hapusProduk(id)
                if (response.success) {
                    ambilProduk()
                } else {
                    errorMessage = response.message
                }
            } catch (e: Exception) {
                errorMessage = "Gagal menghapus: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun clearForm() {
        idProduk = ""
        kodeProduk = ""
        namaProduk = ""
        kategoriProduk = ""
        hargaProduk = ""
        errorMessage = null
    }
}
