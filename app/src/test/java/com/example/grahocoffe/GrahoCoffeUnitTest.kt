package com.example.grahocoffe

import com.example.grahocoffe.model.KategoriModel
import com.example.grahocoffe.model.KategoriResponse
import com.example.grahocoffe.model.LoginModel
import com.example.grahocoffe.model.PesananResponse
import com.example.grahocoffe.model.ProdukModel
import com.example.grahocoffe.view.formatRupiah
import com.example.grahocoffe.view.isAdminRole
import com.example.grahocoffe.viewmodel.ViewModelKategori
import com.example.grahocoffe.viewmodel.ViewModelLogin
import com.example.grahocoffe.viewmodel.ViewModelPemesanan
import com.example.grahocoffe.viewmodel.ViewModelProduk
import com.example.grahocoffe.viewmodel.gambarUntukProduk
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GrahoCoffeUnitTest {

    @Test
    fun formatRupiah_formatsIntAndStringCorrectly() {
        assertEquals("Rp 10.000", formatRupiah(10000))
        assertEquals("Rp 13.000", formatRupiah(" 13000 "))
        assertEquals("Rp 0", formatRupiah(""))
    }

    @Test
    fun gambarUntukProduk_mapsNamesToMatchingDrawables() {
        assertEquals(R.drawable.americano, gambarUntukProduk("Americano"))
        assertEquals(R.drawable.coffe_latte, gambarUntukProduk("Coffe Latte"))
        assertEquals(R.drawable.matcha_latte, gambarUntukProduk("Matcha Latte"))
        assertEquals(R.drawable.palm_sugar_latte, gambarUntukProduk("Palm Sugar Latte"))
        assertEquals(R.drawable.logo_graho, gambarUntukProduk("Teh Tarik"))
    }

    @Test
    fun gson_parsesLoginKategoriAndPesananResponses() {
        val gson = Gson()
        val login = gson.fromJson(
            """{"success":true,"message":"OK","nama_lengkap":"Admin Graho","role":"admin"}""",
            LoginModel::class.java
        )
        assertEquals("admin", login.role)

        val kategori = gson.fromJson(
            """{"success":true,"message":"OK","data":[{"id":"1","kode_kategori":"KAT01","nama_kategori":"Coffee","keterangan":"Espresso"}]}""",
            KategoriResponse::class.java
        )
        assertEquals(1, kategori.data?.size)
        assertEquals("Coffee", kategori.data?.first()?.nama_kategori)

        val pesanan = gson.fromJson(
            """{"success":true,"message":"OK","data":[{"id":"1","kode_pesanan":"ORD-001","username_pemesan":"pelanggan","nama_produk":"Americano","harga_satuan":"10000","jumlah":"2","total_harga":"20000","status":"Diproses","tanggal_pesan":"2026-11-30 17:00"}]}""",
            PesananResponse::class.java
        )
        assertEquals(1, pesanan.data?.size)
        assertEquals("Diproses", pesanan.data?.first()?.status)
    }

    @Test
    fun login_registerValidationChecksEmptyLengthAndMismatch() {
        val vm = ViewModelLogin()
        var valid = false
        vm.cekValidasiRegister { valid = true }
        assertFalse(valid)
        assertEquals("Semua field register harus diisi", vm.registerError)

        vm.regNamaLengkap = "Budi"
        vm.regUsername = "budi"
        vm.regPassword = "123"
        vm.regKonfirmasiPassword = "123"
        vm.cekValidasiRegister { valid = true }
        assertFalse(valid)
        assertEquals("Password minimal 4 karakter", vm.registerError)

        vm.regPassword = "1234"
        vm.regKonfirmasiPassword = "1235"
        vm.cekValidasiRegister { valid = true }
        assertFalse(valid)
        assertEquals("Konfirmasi password tidak cocok", vm.registerError)

        vm.regKonfirmasiPassword = "1234"
        vm.cekValidasiRegister { valid = true }
        assertTrue(valid)
        assertNull(vm.registerError)
    }

    @Test
    fun login_resolveRoleAndIsAdminRoleHandlesVariants() {
        val vm = ViewModelLogin()
        assertEquals("admin", vm.resolveRole("ADMIN", "budi"))
        assertEquals("admin", vm.resolveRole("Administrator", "budi"))
        assertEquals("pelanggan", vm.resolveRole("Pelanggan", "admin"))
        assertEquals("admin", vm.resolveRole(null, "admin"))
        assertEquals("pelanggan", vm.resolveRole("", "pelanggan1"))

        assertTrue(isAdminRole("admin"))
        assertTrue(isAdminRole("Administrator"))
        assertFalse(isAdminRole("pelanggan"))
    }

    @Test
    fun kategori_formValidationEditResetAndDeleteGuard() {
        val vm = ViewModelKategori()
        var valid = false
        vm.cekValidasiForm { valid = true }
        assertFalse(valid)
        assertEquals("Kode dan nama kategori harus diisi", vm.errorMessage)

        vm.editKategori(
            KategoriModel(
                id = "1",
                kode_kategori = "KAT01",
                nama_kategori = "Coffee",
                keterangan = "Minuman kopi"
            )
        )
        assertNull(vm.errorMessage)
        vm.cekValidasiForm { valid = true }
        assertTrue(valid)

        vm.bersihKategori("")
        assertEquals("ID kategori tidak valid", vm.errorMessage)
    }

    @Test
    fun pemesanan_validatesPositiveQuantityCalculatesTotalAndGuardsAdminActions() {
        val vm = ViewModelPemesanan()
        assertFalse(vm.hitungPesanan())
        assertNotNull(vm.errorMessage)

        val latte = vm.daftarKopi[1] // Coffe Latte, 12000
        vm.onJenisKopiChanged(latte)
        vm.onJumlahBeliChanged("3")
        assertTrue(vm.hitungPesanan())

        assertTrue(vm.isSubmitted)
        assertNull(vm.errorMessage)
        assertEquals("Coffe Latte", vm.jnsKopiHasil)
        assertEquals(12000, vm.hrgKopiHasil)
        assertEquals(3, vm.jumlahBeliHasil)
        assertEquals(36000, vm.totalHasil)

        vm.ubahStatusPesanan("", "Selesai", "admin", "admin")
        assertEquals("ID pesanan tidak valid", vm.pesananError)

        vm.hapusPesanan("", "admin", "admin")
        assertEquals("ID pesanan tidak valid", vm.pesananError)
    }

    @Test
    fun produk_formValidationEditResetAndDeleteGuard() {
        val vm = ViewModelProduk()
        var valid = false
        vm.cekValidasiForm { valid = true }
        assertFalse(valid)
        assertEquals("Semua field harus diisi", vm.errorMessage)

        vm.editProduk(
            ProdukModel(
                id = "1",
                kode = "KP01",
                nama = "Americano",
                kategori = "Coffee",
                harga = "0"
            )
        )
        assertNull(vm.errorMessage)

        vm.cekValidasiForm { valid = true }
        assertFalse(valid)
        assertEquals("Harga harus berupa angka lebih dari 0", vm.errorMessage)

        vm.hargaProduk = " 15000 "
        vm.cekValidasiForm { valid = true }
        assertTrue(valid)
        assertNull(vm.errorMessage)

        vm.bersihProduk("")
        assertEquals("ID produk tidak valid", vm.errorMessage)
    }

    @Test
    fun produk_urutkanProdukTermurahSortsAscendingNumerically() {
        val vm = ViewModelProduk()
        val unsorted = listOf(
            ProdukModel(id = "4", kode = "GC004", nama = "Palm Sugar Latte", kategori = "Kopi", harga = "13000"),
            ProdukModel(id = "1", kode = "GC001", nama = "Americano", kategori = "Kopi", harga = "10000"),
            ProdukModel(id = "5", kode = "GC005", nama = "Espresso Shot", kategori = "Kopi", harga = "8000"),
            ProdukModel(id = "2", kode = "GC002", nama = "Coffe Latte", kategori = "Kopi", harga = "12000")
        )
        val sorted = vm.urutkanProdukTermurah(unsorted)
        assertEquals(listOf("8000", "10000", "12000", "13000"), sorted.map { it.harga })
    }
}
