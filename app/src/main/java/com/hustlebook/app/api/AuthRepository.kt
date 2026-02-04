package com.hustlebook.app.api

import android.content.Context
import com.hustlebook.app.data.AppPreferences
import com.hustlebook.app.api.dto.RegisterRequest
import com.hustlebook.app.api.dto.TokenRequest
import com.hustlebook.app.api.dto.UserMeResponse

/**
 * Handles register, login, and JWT storage for the LifeOps backend.
 */
class AuthRepository(private val context: Context) {

    private val api get() = ApiModule.authApi
    private val usersApi get() = ApiModule.usersApi

    init {
        AppPreferences.init(context)
        ApiModule.setAuthTokenProvider { AppPreferences.getAccessToken() }
    }

    val isLoggedIn: Boolean
        get() = AppPreferences.isLoggedIn()

    val userEmail: String?
        get() = AppPreferences.getUserEmail()

    suspend fun register(email: String, password: String, fullName: String? = null): Result<UserMeResponse> {
        return runCatching {
            api.register(RegisterRequest(email = email, password = password, fullName = fullName))
            login(email, password).getOrThrow()
        }
    }

    suspend fun login(email: String, password: String): Result<UserMeResponse> {
        return runCatching {
            val tokenResp = api.token(TokenRequest(username = email, password = password))
            AppPreferences.setAccessToken(tokenResp.accessToken)
            AppPreferences.setUserEmail(email)
            usersApi.getMe()
        }
    }

    suspend fun getMe(): Result<UserMeResponse> {
        return runCatching { usersApi.getMe() }
    }

    fun logout() {
        AppPreferences.setAccessToken(null)
        AppPreferences.setUserEmail(null)
    }
}
