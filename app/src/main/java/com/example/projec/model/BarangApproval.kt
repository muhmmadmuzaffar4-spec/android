package com.example.projec.model

data class BarangApproval(
    val id_barang: Int,
    val nama_barang: String?,
    val nama_guru: String?,
    val harga_jual: Int?,
    val stok_barang: Int?,
    val komposisi_barang: String?,
    val kategori_barang: String?,
    val created_at: String?,
    val gambar_barang: String?
)
