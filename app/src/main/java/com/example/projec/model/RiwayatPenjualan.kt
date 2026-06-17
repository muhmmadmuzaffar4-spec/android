package com.example.projec.model

data class RiwayatPenjualan(
    val tanggal_transaksi: String = "",
    val nama_barang: String = "",
    val gambar_barang: String = "",
    val jumlah_titip: Int = 0,
    val jumlah_terjual: Int = 0,
    val harga_jual: Int = 0,
    val potongan_kantin: Int = 0,
    val total_tagihan: Int = 0,
    val status_barang: String = ""
)
