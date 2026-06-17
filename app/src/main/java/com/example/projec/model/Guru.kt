package com.example.projec.model

data class Guru(
    val id_user: Int,
    val nama: String
) {
    override fun toString(): String {
        return nama // Untuk spinner adapter default
    }
}
