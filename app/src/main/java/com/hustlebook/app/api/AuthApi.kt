package com.hustlebook.app.api

import com.hustlebook.app.api.dto.RegisterRequest
import com.hustlebook.app.api.dto.TokenRequest
import com.hustlebook.app.api.dto.TokenResponse
import com.hustlebook.app.api.dto.UserMeResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): UserMeResponse

    @POST("auth/token")
    suspend fun token(@Body body: TokenRequest): TokenResponse
}
