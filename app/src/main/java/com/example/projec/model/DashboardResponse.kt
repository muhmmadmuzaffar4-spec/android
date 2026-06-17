package com.example.projec.model

data class DashboardResponse(
    val response_code: Int,
    val message: String,
    val total: Int,
    val menunggu: Int,
    val diterima: Int,
    val ditolak: Int
)
