package com.hustlebook.app.data

import android.content.Context
import android.content.SharedPreferences

/**
 * App-wide settings: currency, country (for tax), etc.
 */
object AppPreferences {

    private const val PREFS = "hustlebook_prefs"
    private const val KEY_CURRENCY_CODE = "currency_code"
    private const val KEY_CURRENCY_SYMBOL = "currency_symbol"
    private const val KEY_COUNTRY_CODE = "country_code"
    private const val KEY_THEME = "theme" // "light" | "dark" | "system"
    private const val KEY_ONBOARDING_DONE = "onboarding_done"
    private const val KEY_LANGUAGE = "language" // "en" | "fr" | "sw" | "zu"
    private const val KEY_ACCESS_TOKEN = "lifeops_access_token"
    private const val KEY_USER_EMAIL = "lifeops_user_email"

    val CURRENCIES = listOf(
        "R" to "ZAR",
        "₦" to "NGN",
        "K" to "KES",
        "GH₵" to "GHS",
        "$" to "USD"
    )

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    fun getCurrencySymbol(context: Context): String {
        init(context)
        return prefs?.getString(KEY_CURRENCY_SYMBOL, "R") ?: "R"
    }

    fun setCurrency(symbol: String, code: String) {
        prefs?.edit()?.apply {
            putString(KEY_CURRENCY_SYMBOL, symbol)
            putString(KEY_CURRENCY_CODE, code)
            apply()
        }
    }

    fun getCountryCode(context: Context): String {
        init(context)
        return prefs?.getString(KEY_COUNTRY_CODE, "ZA") ?: "ZA"
    }

    fun setCountryCode(code: String) {
        prefs?.edit()?.putString(KEY_COUNTRY_CODE, code)?.apply()
    }

    fun getTheme(context: Context): String {
        init(context)
        return prefs?.getString(KEY_THEME, "system") ?: "system"
    }

    fun setTheme(value: String) {
        prefs?.edit()?.putString(KEY_THEME, value)?.apply()
    }

    fun isOnboardingDone(context: Context): Boolean {
        init(context)
        return prefs?.getBoolean(KEY_ONBOARDING_DONE, false) ?: false
    }

    fun setOnboardingDone() {
        prefs?.edit()?.putBoolean(KEY_ONBOARDING_DONE, true)?.apply()
    }

    fun getLanguage(context: Context): String {
        init(context)
        return prefs?.getString(KEY_LANGUAGE, "en") ?: "en"
    }

    fun setLanguage(code: String) {
        prefs?.edit()?.putString(KEY_LANGUAGE, code)?.apply()
    }

    // LifeOps backend auth
    fun getAccessToken(): String? = prefs?.getString(KEY_ACCESS_TOKEN, null)
    fun setAccessToken(token: String?) {
        prefs?.edit()?.apply {
            if (token != null) putString(KEY_ACCESS_TOKEN, token)
            else remove(KEY_ACCESS_TOKEN)
            apply()
        }
    }
    fun getUserEmail(): String? = prefs?.getString(KEY_USER_EMAIL, null)
    fun setUserEmail(email: String?) {
        prefs?.edit()?.apply {
            if (email != null) putString(KEY_USER_EMAIL, email)
            else remove(KEY_USER_EMAIL)
            apply()
        }
    }
    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank()
}
