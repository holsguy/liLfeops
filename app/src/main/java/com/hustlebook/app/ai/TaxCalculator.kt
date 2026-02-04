package com.hustlebook.app.ai

/**
 * Estimated tax only. Not official or legal advice.
 */
class TaxCalculator {

    fun estimate(countryCode: String, profit: Double): Double {
        if (profit <= 0) return 0.0
        val rate = when (countryCode.uppercase()) {
            "ZA" -> 0.15  // South Africa
            "NG" -> 0.15  // Nigeria
            "KE" -> 0.10  // Kenya
            "GH" -> 0.12  // Ghana
            else -> 0.10
        }
        return profit * rate
    }
}
