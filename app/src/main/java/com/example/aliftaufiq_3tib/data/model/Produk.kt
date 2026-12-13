package com.example.aliftaufiq_3tib.data.model

import com.google.gson.annotations.SerializedName

data class Produk(
    val id: Long,
    val nama: String,
    val harga: Long,
    val kategori: String? = null,
    val deskripsi: String? = null,
    @SerializedName("gambar_url")
    val gambarUrl: String? = null,
    val pengrajin: String? = null,
    val terjual: Int? = null,
    @SerializedName("is_populer")
    val isPopuler: Boolean? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)
