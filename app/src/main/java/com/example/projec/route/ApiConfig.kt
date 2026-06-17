package com.example.projec.route

import com.example.projec.BuildConfig

object ApiConfig {
    val apiBaseUrl: String = BuildConfig.API_BASE_URL
    val publicBaseUrl: String = BuildConfig.PUBLIC_BASE_URL

    fun barangImageUrl(fileName: String?): String? {
        val cleanName = fileName?.trim().orEmpty()
        return if (cleanName.isEmpty()) null else "${publicBaseUrl}uploads/barang/$cleanName"
    }
}
