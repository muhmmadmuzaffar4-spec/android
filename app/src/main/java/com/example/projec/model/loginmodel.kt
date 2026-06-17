package com.example.projec.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class loginmodel(
    val response_code: Int = 0,
    val message: String? = null,
    val id_user: Int = 0,
    val nama: String? = null,
    val role: String? = null,
    val photo: String? = null,
    val token: String? = null,
    val token_type: String? = null
) : Parcelable
