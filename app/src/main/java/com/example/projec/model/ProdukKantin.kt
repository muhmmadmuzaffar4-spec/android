package com.example.projec.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProdukKantin(
    val id: Int,
    val nama: String,
    val harga: Int,
    val stok: Int,
    val gambar: String?,
    val gambar_url: String?,
    val kategori: String,
    val penitip: String?
) : Parcelable
