package com.example.aliftaufiq_3tib.data.api

import com.example.aliftaufiq_3tib.data.model.Pesanan
import com.example.aliftaufiq_3tib.data.model.PesananRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface PesananApiService {

    @Headers("Accept-Profile: public")
    @GET("pesanan")
    suspend fun getPesanan(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Pesanan>

    @Headers("Content-Profile: public")
    @POST("pesanan")
    suspend fun addPesanan(
        @Header("apikey") apiKey: String,
        @Body body: PesananRequest
    ): Response<Unit>
}
