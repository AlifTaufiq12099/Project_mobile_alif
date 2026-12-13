package com.example.aliftaufiq_3tib.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Long = 0,
    val nama: String,
    val email: String,
    val password: String,
    @SerializedName("no_hp")
    val noHp: String? = null,
    val alamat: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    @SerializedName("no_hp")
    val noHp: String? = null,
    val alamat: String? = null
)

data class UpdateProfileRequest(
    val nama: String,
    val email: String,
    @SerializedName("no_hp")
    val noHp: String,
    val alamat: String
)
