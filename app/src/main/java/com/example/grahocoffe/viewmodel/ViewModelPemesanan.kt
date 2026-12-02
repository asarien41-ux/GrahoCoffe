package com.example.grahocoffe.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grahocoffe.R
import com.example.grahocoffe.data.RetrofitClient
import com.example.grahocoffe.model.Kopi
import com.example.grahocoffe.model.PesananModel
import kotlinx.coroutines.launch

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

class ViewModelPemesanan : ViewModel() {
    private val defaultDaftarKopi = listOf(
        Kopi("Americano", 10000, R.drawable.americano),
        Kopi("Coffe Latte", 12000, R.drawable.coffe_latte),
        Kopi("Matcha Latte", 12000, R.drawable.matcha_latte),
        Kopi("Palm Sugar Latte", 13000, R.drawable.palm_sugar_latte)
    )

    var daftarKopi by mutableStateOf(defaultDaftarKopi)
        private set

    // State Form Input Pemesanan
    var jnsKopi by mutableStateOf(defaultDaftarKopi[0])
        private set
    var jumlahBeli by mutableStateOf("")
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var serverStatusMessage by mutableStateOf<String?>(null)
        private set
    var isSavingOrder by mutableStateOf(false)
        private set

    // State Form Output (Kwitansi Pesanan)
    var jnsKopiHasil by mutableStateOf("")
        private set
    var hrgKopiHasil by mutableStateOf(0)
        private set
    var jumlahBeliHasil by mutableStateOf(0)
        private set
    var totalHasil by mutableStateOf(0)
        private set
    var isSubmitted by mutableStateOf(false)
        private set

    // State Daftar / Riwayat Pesanan (Tabel utama ke-3: pesanan)
    var listPesanan by mutableStateOf<List<PesananModel>>(emptyList())
        private set
    var isLoadingPesanan by mutableStateOf(false)
        private set
    var pesananError by mutableStateOf<String?>(null)
        private set

    fun muatMenuDariServer() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.tampilProduk()
                if (response.success) {
                    val serverMenu = response.data.orEmpty().mapNotNull { produk ->
                        val nama = produk.nama?.trim().orEmpty()
                        val harga = produk.harga?.trim()?.toIntOrNull()
                        if (nama.isNotEmpty() && harga != null && harga > 0) {
                            Kopi(
                                jenis = nama,
                                harga = harga,
                                gambar = gambarUntukProduk(nama)
                            )
                        } else {
                            null
                        }
                    }.sortedBy { it.harga }
                    if (serverMenu.isNotEmpty()) {
                        daftarKopi = serverMenu
                        jnsKopi = serverMenu.find { it.jenis.equals(jnsKopi.jenis, ignoreCase = true) }
                            ?: serverMenu.first()
                    }
                }
            } catch (_: Exception) {
                // Tetap gunakan menu bawaan jika server tidak terjangkau
            }
        }
    }

    fun onJenisKopiChanged(kopi: Kopi) {
        jnsKopi = kopi
        if (errorMessage != null) errorMessage = null
    }

    fun onJumlahBeliChanged(input: String) {
        if (input.all { c -> c.isDigit() }) {
            jumlahBeli = input
            if (errorMessage != null) errorMessage = null
        }
    }

    fun hitungPesanan(): Boolean {
        val jumlahInt = jumlahBeli.toIntOrNull() ?: 0
        if (jumlahInt <= 0) {
            errorMessage = "Masukkan jumlah beli minimal 1 cup"
            isSubmitted = false
            return false
        }
        errorMessage = null
        jnsKopiHasil = jnsKopi.jenis
        hrgKopiHasil = jnsKopi.harga
        jumlahBeliHasil = jumlahInt
        totalHasil = jnsKopi.harga * jumlahInt
        isSubmitted = true
        return true
    }

    fun simpanPesanan(usernamePemesan: String) {
        if (!hitungPesanan()) return

        val pemesan = usernamePemesan.trim().ifEmpty { "pelanggan" }
        viewModelScope.launch {
            isSavingOrder = true
            serverStatusMessage = null
            try {
                val response = RetrofitClient.instance.tambahPesanan(
                    usernamePemesan = pemesan,
                    namaProduk = jnsKopiHasil,
                    hargaSatuan = hrgKopiHasil.toString(),
                    jumlah = jumlahBeliHasil.toString(),
                    totalHarga = totalHasil.toString()
                )
                serverStatusMessage = response.message
            } catch (e: Exception) {
                serverStatusMessage = "Kwitansi tampil lokal (server belum terhubung: ${e.localizedMessage})"
            } finally {
                isSavingOrder = false
            }
        }
    }

    fun ambilPesanan(username: String, role: String) {
        viewModelScope.launch {
            isLoadingPesanan = true
            pesananError = null
            try {
                val response = RetrofitClient.instance.tampilPesanan(username.trim(), role.trim())
                if (response.success) {
                    listPesanan = response.data ?: emptyList()
                } else {
                    pesananError = response.message
                }
            } catch (e: Exception) {
                pesananError = "Error : ${e.localizedMessage}"
            } finally {
                isLoadingPesanan = false
            }
        }
    }

    fun ubahStatusPesanan(id: String, statusBaru: String, username: String, role: String) {
        if (id.isBlank()) {
            pesananError = "ID pesanan tidak valid"
            return
        }
        viewModelScope.launch {
            isLoadingPesanan = true
            pesananError = null
            try {
                val response = RetrofitClient.instance.ubahStatusPesanan(id, statusBaru)
                if (response.success) {
                    ambilPesanan(username, role)
                } else {
                    pesananError = response.message
                }
            } catch (e: Exception) {
                pesananError = "Gagal memperbarui status: ${e.localizedMessage}"
            } finally {
                isLoadingPesanan = false
            }
        }
    }

    fun hapusPesanan(id: String, username: String, role: String) {
        if (id.isBlank()) {
            pesananError = "ID pesanan tidak valid"
            return
        }
        viewModelScope.launch {
            isLoadingPesanan = true
            pesananError = null
            try {
                val response = RetrofitClient.instance.hapusPesanan(id)
                if (response.success) {
                    ambilPesanan(username, role)
                } else {
                    pesananError = response.message
                }
            } catch (e: Exception) {
                pesananError = "Gagal menghapus pesanan: ${e.localizedMessage}"
            } finally {
                isLoadingPesanan = false
            }
        }
    }
}
