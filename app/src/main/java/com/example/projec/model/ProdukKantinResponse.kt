package com.example.projec.model

data class ProdukKantinResponse(
    val response_code: Int,
    val message: String,
    val data: List<ProdukKantin>
)
