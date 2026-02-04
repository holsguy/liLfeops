package com.hustlebook.app

import android.app.Application
import com.hustlebook.app.api.ApiModule
import com.hustlebook.app.data.AppPreferences

class HustleBookApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AppPreferences.init(this)
        ApiModule.setAuthTokenProvider { AppPreferences.getAccessToken() }
    }
}
