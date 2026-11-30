package com.example.grahocoffe.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grahocoffe.data.RetrofitClient
import com.example.grahocoffe.model.KategoriModel
import kotlinx.coroutines.launch

class ViewModelKategori : ViewModel() {
    var listKategori by mutableStateOf<List<KategoriModel>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    var idKategori by mutableStateOf("")
    var kodeKategori by mutableStateOf("")
    var namaKategori by mutableStateOf("")
    var keteranganKategori by mutableStateOf("")

    fun ambilKategori() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.instance.tampilKategori()
                if (response.success) {
                    listKategori = response.data ?: emptyList()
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

    fun cekValidasiForm(onSuccess: () -> Unit) {
        if (kodeKategori.trim().isEmpty() || namaKategori.trim().isEmpty()) {
            errorMessage = "Kode dan nama kategori harus diisi"
        } else {
            errorMessage = null
            onSuccess()
        }
    }

    fun simpanKategori(onSuccess: () -> Unit) {
        cekValidasiForm {
            val kode = kodeKategori.trim()
            val nama = namaKategori.trim()
            val ket = keteranganKategori.trim()

            viewModelScope.launch {
                isLoading = true
                errorMessage = null
                try {
                    val response = if (idKategori.isEmpty()) {
                        RetrofitClient.instance.tambahKategori(kode, nama, ket)
                    } else {
                        RetrofitClient.instance.ubahKategori(idKategori, kode, nama, ket)
                    }

                    if (response.success) {
                        clearForm()
                        ambilKategori()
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

    fun editKategori(km: KategoriModel) {
        idKategori = km.id.orEmpty()
        kodeKategori = km.kode_kategori.orEmpty()
        namaKategori = km.nama_kategori.orEmpty()
        keteranganKategori = km.keterangan.orEmpty()
        errorMessage = null
    }

    fun bersihKategori(id: String) {
        if (id.isBlank()) {
            errorMessage = "ID kategori tidak valid"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.instance.hapusKategori(id)
                if (response.success) {
                    ambilKategori()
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
        idKategori = ""
        kodeKategori = ""
        namaKategori = ""
        keteranganKategori = ""
        errorMessage = null
    }
}
