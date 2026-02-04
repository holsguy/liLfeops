# HustleBook

**Simple money tracking for hustlers.**  
Africa-first business assistant: track income and expenses by voice, scan WhatsApp receipts, and see monthly summaries — even offline.

## V1 Features

- **Manual entry** — Add income/expense with amount, description, category
- **Voice input** (Pro) — Say "Sold shoes for 1,200 rand" → creates record
- **Receipt / WhatsApp screenshot scan** (Pro) — Share image → OCR extracts amount and category
- **Monthly summary** — Income, expenses, profit at a glance
- **Estimated tax** (not official) — Rough estimate by country (ZA, NG, KE, GH)
- **Offline-first** — Room database; no backend in V1
- **Share summary** — Share monthly summary via WhatsApp etc.

## Tech Stack

- Kotlin, Jetpack Compose, Material 3
- Room (local DB)
- Android Speech API (voice)
- ML Kit Text Recognition (OCR)
- Google Play Billing (subscriptions)

## Setup

1. **Open in Android Studio**  
   File → Open → select the `HustleBook` folder.

2. **SDK**  
   Ensure `local.properties` has a valid `sdk.dir` (or set `ANDROID_HOME`).  
   Example: `sdk.dir=C\:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk`

3. **Build & run**  
   - Build → Make Project  
   - Run on device or emulator (API 23+)

## Pro / Paywall

- **Free:** Manual add, last 30 days summary, limited history
- **Pro (subscription):** Voice input, receipt scan, unlimited history, tax estimate, share summary  

Product IDs (configure in Play Console):  
`bizassist_pro_monthly`, `bizassist_pro_annual`

## Legal

This app helps users record business income and expenses. It does not provide financial or tax advice.  
"Estimated tax" is not official and must be clearly labeled.

## Brand

- **Name:** HustleBook  
- **Tagline:** Simple money tracking for hustlers.  
- **Colors:** Deep green (#1B5E20), warm gold (#F9A825)
