package com.example.projec.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SantriCardResponse(
    val status: Boolean,
    val message: String? = null,
    val data: SantriData? = null
) : Parcelable

@Parcelize
data class SantriData(
    val id_santri: Int,
    val nisn: String? = null,
    val nama_lengkap: String,
    val nama_panggilan: String,
    val alamat: String,
    val status_kartu: String,
    val nama_sekolah: String?,
    val wali_santri: String?,
    val no_hp_wali: String?,
    val saldo: Long
) : Parcelable
