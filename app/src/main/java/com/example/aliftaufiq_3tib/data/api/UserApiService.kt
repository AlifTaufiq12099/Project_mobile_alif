package com.example.aliftaufiq_3tib.data.api

import com.example.aliftaufiq_3tib.data.model.RegisterRequest
import com.example.aliftaufiq_3tib.data.model.UpdateProfileRequest
import com.example.aliftaufiq_3tib.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface UserApiService {

    @Headers("Accept-Profile: public")
    @GET("users")
    suspend fun getUserByEmail(
        @Header("apikey") apiKey: String,
        @Query("email") emailFilter: String,
        @Query("select") columns: String = "*"
    ): List<User>

    @Headers("Content-Profile: public")
    @POST("users")
    suspend fun registerUser(
        @Header("apikey") apiKey: String,
        @Body body: RegisterRequest
    ): Response<Unit>

    @Headers("Content-Profile: public")
    @PATCH("users")
    suspend fun updateUser(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: UpdateProfileRequest
    ): Response<Unit>
}
