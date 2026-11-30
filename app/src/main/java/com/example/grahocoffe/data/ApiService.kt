package com.example.grahocoffe.data

import com.example.grahocoffe.model.BasicResponse
import com.example.grahocoffe.model.KategoriResponse
import com.example.grahocoffe.model.LoginModel
import com.example.grahocoffe.model.PesananResponse
import com.example.grahocoffe.model.ProdukResponse
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface ApiService {
    // Endpoint Auth (Tabel users)
    @FormUrlEncoded
    @POST("login.php")
    suspend fun loginUser(
        @Field("username") username: String,
        @Field("password") pass: String
    ): LoginModel

    @FormUrlEncoded
    @POST("register.php")
    suspend fun registerUser(
        @Field("nama_lengkap") namaLengkap: String,
        @Field("username") username: String,
        @Field("password") pass: String
    ): BasicResponse

    // Endpoint CRUD Kategori (Tabel utama 1)
    @POST("tampil_kategori.php")
    suspend fun tampilKategori(): KategoriResponse

    @FormUrlEncoded
    @POST("tambah_kategori.php")
    suspend fun tambahKategori(
        @Field("kode_kategori") kodeKategori: String,
        @Field("nama_kategori") namaKategori: String,
        @Field("keterangan") keterangan: String
    ): BasicResponse

    @FormUrlEncoded
    @POST("ubah_kategori.php")
    suspend fun ubahKategori(
        @Field("id") id: String,
        @Field("kode_kategori") kodeKategori: String,
        @Field("nama_kategori") namaKategori: String,
        @Field("keterangan") keterangan: String
    ): BasicResponse

    @FormUrlEncoded
    @POST("hapus_kategori.php")
    suspend fun hapusKategori(
        @Field("id") id: String
    ): BasicResponse

    // Endpoint CRUD Produk (Tabel utama 2)
    @POST("tampil_produk.php")
    suspend fun tampilProduk(): ProdukResponse

    @FormUrlEncoded
    @POST("tambah_produk.php")
    suspend fun tambahProduk(
        @Field("kode") kode: String,
        @Field("nama") nama: String,
        @Field("kategori") kategori: String,
        @Field("harga") harga: String
    ): ProdukResponse

    @FormUrlEncoded
    @POST("ubah_produk.php")
    suspend fun ubahProduk(
        @Field("id") id: String,
        @Field("kode") kode: String,
        @Field("nama") nama: String,
        @Field("kategori") kategori: String,
        @Field("harga") harga: String
    ): ProdukResponse

    @FormUrlEncoded
    @POST("hapus_produk.php")
    suspend fun hapusProduk(
        @Field("id") id: String
    ): ProdukResponse

    // Endpoint CRUD Pesanan (Tabel utama 3)
    @FormUrlEncoded
    @POST("tampil_pesanan.php")
    suspend fun tampilPesanan(
        @Field("username") username: String,
        @Field("role") role: String
    ): PesananResponse

    @FormUrlEncoded
    @POST("tambah_pesanan.php")
    suspend fun tambahPesanan(
        @Field("username_pemesan") usernamePemesan: String,
        @Field("nama_produk") namaProduk: String,
        @Field("harga_satuan") hargaSatuan: String,
        @Field("jumlah") jumlah: String,
        @Field("total_harga") totalHarga: String
    ): BasicResponse

    @FormUrlEncoded
    @POST("ubah_status_pesanan.php")
    suspend fun ubahStatusPesanan(
        @Field("id") id: String,
        @Field("status") status: String
    ): BasicResponse

    @FormUrlEncoded
    @POST("hapus_pesanan.php")
    suspend fun hapusPesanan(
        @Field("id") id: String
    ): BasicResponse
}
