package com.example.projec.model

data class TransaksiRequest(
    val uid_kartu: String,
    val password_kartu: String,
    val items: List<ItemTransaksi>
)

data class ItemTransaksi(
    val id: Int,
    val kategori: String,
    val qty: Int
)
