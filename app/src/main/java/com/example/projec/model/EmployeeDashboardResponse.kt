package com.example.projec.model

data class EmployeeDashboardResponse(
    val response_code: Int,
    val data: DashboardData
)

data class DashboardData(
    val summary: SummaryStats,
    val rekap_kategori: List<RekapKategori>
)

data class SummaryStats(
    val total_pendapatan: Int,
    val total_item_terjual: Int,
    val total_transaksi: Int,
    val tanggal: String
)

data class RekapKategori(
    val kategori: String,
    val qty: Int,
    val pendapatan: Int
)
