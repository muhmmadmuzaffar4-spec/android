package com.example.projec.model

data class PenjualanPegawai(
    val id_transaksi: Int,
    val nama_barang: String?,
    val harga_jual: Int?,
    val stok_awal: Int?, // Dari jumlah_titip
    val jumlah_titip: Int?,
    val jumlah_terjual: Int?,
    val sisa_barang: Int?,
    val total_tagihan: Int?, // Bersih
    val potongan_kantin: Int?,
    val nama_guru: String?,
    val tanggal_transaksi: String?
)
