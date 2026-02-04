package com.hustlebook.app.api

import com.hustlebook.app.api.dto.UserMeResponse
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Body

interface UsersApi {
    @GET("users/me")
    suspend fun getMe(): UserMeResponse

    @PATCH("users/me")
    suspend fun updateMe(@Body body: Map<String, String?>): UserMeResponse
}
