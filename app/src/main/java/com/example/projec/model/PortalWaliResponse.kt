package com.example.projec.model

data class PortalWaliResponse(
    val response_code: Int,
    val message: String,
    val santri: SantriProfile?,
    val history_jajanan: List<HistoryJajanan>?,
    val history_saldo: List<HistorySaldo>?
)

data class SantriProfile(
    val nama_lengkap: String,
    val nisn: String,
    val kelas: String,
    val wali_santri: String,
    val no_hp_wali: String,
    val foto_santri: String? = null,
    val foto_url: String?,
    val sisa_saldo: Long
)

data class HistoryJajanan(
    val id: Int?,
    val tanggal: String,
    val nama_barang: String,
    val kategori: String,
    val qty: Int,
    val total: Long,
    val gambar: String? = null,
    val gambar_url: String? = null
)

data class HistorySaldo(
    val id: Int?,
    val tanggal: String,
    val jenis: String,
    val jumlah: Long,
    val keterangan: String?
)
