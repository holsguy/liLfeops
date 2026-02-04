package com.hustlebook.app.billing

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo

object ProAccess {

    private const val PREFS = "hustlebook_pro"
    private const val KEY_IS_PRO = "is_pro"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    fun hasPro(context: Context): Boolean {
        // In debug builds, treat as Pro so you can test voice + receipt scan without billing
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebuggable) return true
        init(context)
        return prefs?.getBoolean(KEY_IS_PRO, false) ?: false
    }

    fun setPro(value: Boolean) {
        prefs?.edit()?.putBoolean(KEY_IS_PRO, value)?.apply()
    }
}
