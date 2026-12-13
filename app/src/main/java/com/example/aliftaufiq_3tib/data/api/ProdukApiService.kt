package com.example.aliftaufiq_3tib.data.api

import com.example.aliftaufiq_3tib.data.model.Produk
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Query

interface ProdukApiService {

    @Headers("Accept-Profile: public")
    @GET("produk")
    suspend fun getProduk(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Produk>
}
