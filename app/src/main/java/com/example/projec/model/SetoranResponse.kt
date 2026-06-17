package com.example.projec.model

data class SetoranResponse(
    val response_code: Int,
    val data: List<SetoranItem>
)

data class SetoranItem(
    val id_setoran: Int,
    val total_pendapatan: Int,
    val status: String,
    val waktu_terima_pegawai: String?,
    val waktu_bayar: String?,
    val nama_bendahara: String?
)
