package com.hustlebook.app.utils

import android.content.Context
import android.content.Intent

/**
 * Share HustleBook with a store link. Replace STORE_URL with your Play Store listing when published.
 */
object InviteHelper {

    // Replace with your Play Store URL when app is published, e.g. https://play.google.com/store/apps/details?id=com.hustlebook.app
    private const val STORE_URL = "https://play.google.com/store/apps/details?id=com.hustlebook.app"

    fun shareApp(context: Context) {
        val message = """
            Track your hustle in seconds — voice, scan, or type. Your data stays on your phone.
            $STORE_URL
        """.trimIndent()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            putExtra(Intent.EXTRA_TITLE, "HustleBook")
        }
        context.startActivity(Intent.createChooser(intent, null))
    }
}
