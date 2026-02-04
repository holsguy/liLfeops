package com.hustlebook.app.api.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val email: String,
    val password: String,
    @Json(name = "full_name") val fullName: String? = null
)

@JsonClass(generateAdapter = true)
data class TokenRequest(
    val username: String, // email
    val password: String
)

@JsonClass(generateAdapter = true)
data class TokenResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "token_type") val tokenType: String = "bearer"
)

@JsonClass(generateAdapter = true)
data class UserMeResponse(
    val id: Int,
    val email: String,
    @Json(name = "full_name") val fullName: String? = null,
    val timezone: String = "UTC",
    val preferences: String? = null
)
