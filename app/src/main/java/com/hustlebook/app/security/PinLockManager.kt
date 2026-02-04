package com.hustlebook.app.security

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest

/**
 * Stores and verifies 4-digit PIN. PIN is hashed (SHA-256) before storage.
 */
object PinLockManager {

    private const val PREFS = "hustlebook_pin"
    private const val KEY_PIN_HASH = "pin_hash"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    fun isPinSet(context: Context): Boolean {
        init(context)
        return !prefs?.getString(KEY_PIN_HASH, null).isNullOrBlank()
    }

    fun setPin(context: Context, pin: String) {
        init(context)
        val hash = hashPin(pin)
        prefs?.edit()?.putString(KEY_PIN_HASH, hash)?.apply()
    }

    fun clearPin(context: Context) {
        init(context)
        prefs?.edit()?.remove(KEY_PIN_HASH)?.apply()
    }

    fun verifyPin(context: Context, pin: String): Boolean {
        init(context)
        val stored = prefs?.getString(KEY_PIN_HASH, null) ?: return false
        return hashPin(pin) == stored
    }

    private fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
