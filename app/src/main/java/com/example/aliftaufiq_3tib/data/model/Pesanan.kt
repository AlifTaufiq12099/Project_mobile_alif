package com.example.aliftaufiq_3tib.data.model

import com.google.gson.annotations.SerializedName

data class Pesanan(
    val id: Long,
    @SerializedName("nama_pembeli")
    val namaPembeli: String,
    @SerializedName("no_hp")
    val noHp: String? = null,
    val alamat: String? = null,
    val catatan: String? = null,
    val produk: String? = null,
    val total: Long = 0,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class PesananRequest(
    @SerializedName("nama_pembeli")
    val namaPembeli: String,
    @SerializedName("no_hp")
    val noHp: String,
    val alamat: String,
    val catatan: String,
    val produk: String,
    val total: Long
)

