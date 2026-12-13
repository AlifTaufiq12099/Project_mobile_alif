package com.example.aliftaufiq_3tib.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Jangan pakai secret key / service_role key di aplikasi Android.
    const val BASE_URL = "https://bmpbozbtphmmhdlfdisb.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_DiiXQGpMuN-zSDy76udHgQ_F-XRXHUI"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val service: ProdukApiService by lazy {
        retrofit.create(ProdukApiService::class.java)
    }

    val pesananService: PesananApiService by lazy {
        retrofit.create(PesananApiService::class.java)
    }

    val userService: UserApiService by lazy {
        retrofit.create(UserApiService::class.java)
    }
}
