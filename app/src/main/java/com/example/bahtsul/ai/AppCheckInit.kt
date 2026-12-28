package com.example.bahtsul.ai

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

/**
 * Read-only runtime diagnostics for Firebase App Check status (no secrets stored).
 */
object AppCheckDiagnostics {
    @Volatile var mode: String = "UNINITIALIZED"
        internal set
    @Volatile var isInstalled: Boolean = false
        internal set
    @Volatile var detail: String = "Belum diinisialisasi"
        internal set
    @Volatile var packageName: String = ""
        internal set

    fun summaryLine(): String =
        "Mode: $mode | Terpasang: ${if (isInstalled) "Ya" else "Tidak"} | Pkg: ${packageName.ifBlank { "-" }} | $detail"
}

/**
 * Configures Firebase App Check before Compose UI, ViewModels, or Firebase AI calls.
 * Safe against APKs built without google-services.json (returns cleanly without crashing).
 */
fun configureAppCheck(context: Context, intent: Intent?) {
    AppCheckDiagnostics.packageName = context.packageName
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            val app = FirebaseApp.initializeApp(context)
            if (app == null) {
                AppCheckDiagnostics.mode = "SKIPPED"
                AppCheckDiagnostics.isInstalled = false
                AppCheckDiagnostics.detail = "FirebaseApp tidak tersedia (google-services.json hilang)."
                Log.w(TAG, "FirebaseApp unavailable; skipping App Check initialization.")
                return
            }
        }

        if (BuildConfig.DEBUG) {
            AppCheckDiagnostics.mode = "DEBUG"
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            val hasToken = !debugToken.isNullOrEmpty()
            if (hasToken) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // MUST use synchronous commit() so DebugAppCheckProviderFactory reads the secret immediately.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            AppCheckDiagnostics.isInstalled = true
            AppCheckDiagnostics.detail = if (hasToken) {
                "DebugAppCheckProviderFactory aktif dengan token Intent."
            } else {
                "DebugAppCheckProviderFactory aktif TANPA token Intent (tambahkan debug token ke Firebase Console jika dipakai di HP)."
            }
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            AppCheckDiagnostics.mode = "RECAPTCHA_RELEASE"
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank() && siteKey != "recaptcha-site-key-pending-publish") {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    val masked = if (siteKey.length > 10) "${siteKey.take(6)}...${siteKey.takeLast(4)}" else "set"
                    AppCheckDiagnostics.isInstalled = true
                    AppCheckDiagnostics.detail = "RecaptchaAppCheckProviderFactory aktif (key=$masked)."
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    AppCheckDiagnostics.isInstalled = false
                    AppCheckDiagnostics.detail = "recaptcha_site_key kosong atau masih placeholder."
                    Log.e(TAG, "recaptcha_site_key resource is blank or pending publish.")
                }
            } else {
                AppCheckDiagnostics.isInstalled = false
                AppCheckDiagnostics.detail = "Resource recaptcha_site_key tidak ditemukan."
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (e: Exception) {
        AppCheckDiagnostics.mode = "ERROR"
        AppCheckDiagnostics.isInstalled = false
        AppCheckDiagnostics.detail = e.localizedMessage ?: e.javaClass.simpleName
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
