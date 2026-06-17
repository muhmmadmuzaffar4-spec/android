package com.example.projec.model

data class PortalWaliLoginResponse(
    val response_code: Int,
    val message: String,
    val nama: String? = null,
    val nisn: String? = null
)
