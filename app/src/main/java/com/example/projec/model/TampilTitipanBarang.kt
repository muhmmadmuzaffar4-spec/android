package com.example.projec.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class TampilTitipanBarang(
    val id_barang: Int = 0,
    val nama_barang: String,
    val kategori_barang: String,
    val komposisi_barang: String,
    val stok_barang: Int,
    val harga_jual: Int,
    val status_barang: String,
    val gambar_barang: String
) : Parcelable

