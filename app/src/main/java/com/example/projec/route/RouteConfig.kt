package com.example.projec.route

import com.example.projec.model.*
import okhttp3.RequestBody
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.*

interface RouteConfig {

    @FormUrlEncoded
    @POST("login")
    fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Call<loginmodel>

    @Multipart
    @POST("titipan")
    fun createTitipan(
        @Part("nama_barang") namaBarang: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("jumlah") jumlah: RequestBody,
        @Part("keterangan") keterangan: RequestBody,
        @Part gambar: MultipartBody.Part?
    ): Call<TitipanResponse>



    @GET("guru/barang")
    fun panggilTampilTitipanBarang(
        @Query("id_guru") idGuru: Int
    ): Call<List<TampilTitipanBarang>>

    @Multipart
    @POST("guru/barang/tambah")
    fun tambahBarang(
        @Part("nama_barang") namaBarang: RequestBody,
        @Part("kategori_barang") kategoriBarang: RequestBody,
        @Part("komposisi_barang") komposisiBarang: RequestBody,
        @Part("harga_jual") hargaJual: RequestBody,
        @Part("stok_barang") stokBarang: RequestBody,
        @Part("tanggal_titip") tanggalTitip: RequestBody,
        @Part("id_guru") idGuru: RequestBody,
        @Part gambar_barang: MultipartBody.Part
    ): Call<TitipanResponse>

    @GET("profile/{id_user}")
    fun getProfile(
        @Path("id_user") idUser: Int
    ): Call<profilemodel>

    @Multipart
    @POST("profile/photo/{id_user}")
    fun updatePhotoProfile(
        @Path("id_user") idUser: Int,
        @Part photo: MultipartBody.Part
    ): Call<updateprofilemodel>

    @GET("guru/dashboard")
    fun getDashboardStats(
        @Query("id_guru") idGuru: Int
    ): Call<DashboardResponse>

    @GET("guru/barang/hapus")
    fun deleteBarang(
        @Query("id_barang") idBarang: Int
    ): Call<TitipanResponse>

    @GET("guru/riwayat-penjualan")
    fun getRiwayatPenjualan(
        @Query("id_guru") idGuru: Int
    ): Call<List<RiwayatPenjualan>>

    @GET("pegawai/history-barang")
    fun getHistoryBarangPegawai(): Call<List<HistoryBarangPegawai>>

    @GET("pegawai/barang-menunggu")
    fun getBarangMenungguCek(): Call<List<BarangApproval>>

    @FormUrlEncoded
    @POST("pegawai/verifikasi-barang")
    fun verifikasiBarang(
        @Field("id_barang") idBarang: Int,
        @Field("status") status: String
    ): Call<loginmodel>

    @GET("pegawai/list-guru")
    fun getListGuru(): Call<List<Guru>>

    @GET("pegawai/penjualan")
    fun getPenjualanPegawai(
        @Query("id_guru") idGuru: Int?
    ): Call<List<PenjualanPegawai>>

    @FormUrlEncoded
    @POST("pegawai/update-penjualan")
    fun updatePenjualan(
        @Field("id_transaksi") idTransaksi: Int,
        @Field("jumlah_terjual") jumlahTerjual: Int
    ): Call<loginmodel>

    // KANTIN POS
    @GET("pegawai/kantin/produk")
    fun getProdukKantin(): Call<ProdukKantinResponse>

    @POST("pegawai/kantin/transaksi")
    fun transaksiKantin(
        @Body request: TransaksiRequest
    ): Call<loginmodel>

    @GET("pegawai/dashboard-stats")
    fun getEmployeeDashboardStats(
        @Query("tanggal") tanggal: String
    ): Call<EmployeeDashboardResponse>

    @GET("pegawai/list-setoran")
    fun getEmployeeListSetoran(
        @Query("tanggal") tanggal: String
    ): Call<SetoranResponse>

    @POST("pegawai/konfirmasi-setoran/{id}")
    fun konfirmasiSetoranPegawai(
        @Path("id") id: Int
    ): Call<loginmodel>

    @GET("pegawai/history-input-kantin")
    fun getHistoryInputKantin(
        @Query("search") search: String?,
        @Query("kategori") kategori: String?
    ): Call<com.google.gson.JsonObject>

    @GET("pegawai/history-pembelian-santri")
    fun getHistoryPembelianSantri(
        @Query("search") search: String?
    ): Call<com.google.gson.JsonObject>

    @GET("pegawai/rekap-penitipan")
    fun getRekapPenitipan(
        @Query("id_guru") idGuru: Int?,
        @Query("jenis_rekap") jenisRekap: String?,
        @Query("tanggal_transaksi") tanggal: String?
    ): Call<com.google.gson.JsonObject>

    @GET("pegawai/rekap-pdf-list")
    fun getRekapPdfList(): Call<com.google.gson.JsonObject>

    @FormUrlEncoded
    @POST("pegawai/kantin/struk-digital")
    fun storeStrukDigital(
        @Field("no_transaksi") noTransaksi: String,
        @Field("nama_pembeli") namaPembeli: String,
        @Field("nama_produk") namaProduk: String,
        @Field("qty") qty: Int,
        @Field("harga_satuan") hargaSatuan: Int,
        @Field("total_bayar") totalBayar: Int,
        @Field("sisa_saldo") sisaSaldo: Long
    ): Call<loginmodel>

    @FormUrlEncoded
    @POST("santri/kartu/cek")
    fun cekKartu(
        @Field("uid_kartu") uid: String
    ): Call<SantriCardResponse>

    @FormUrlEncoded
    @POST("portal-wali/login")
    fun loginWali(
        @Field("username") username: String,
        @Field("password") password: String
    ): Call<PortalWaliLoginResponse>

    @GET("portal-wali/{nisn}")
    fun getDashboardWali(
        @Path("nisn") nisn: String
    ): Call<PortalWaliResponse>

    companion object {
        fun create(): RouteConfig {
            return RetrofitClient.instance
        }
    }
}
