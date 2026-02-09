package com.skripsi.stocksaham.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Simpan URL backend ML. Default dipakai tanpa perlu atur IP (bisa pakai URL cloud
 * atau IP PC yang sudah di-set). User bisa ubah di Profile tanpa edit kode.
 */
class MlBackendPreferences(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getBaseUrl(): String = prefs.getString(KEY_BASE_URL, null).orEmpty()

    fun setBaseUrl(url: String) {
        prefs.edit().putString(KEY_BASE_URL, url.trim()).apply()
    }

    /**
     * URL yang dipakai untuk request. Jika user belum set, pakai default (bisa URL cloud
     * atau IP development). Ganti DEFAULT_BASE_URL di sini sekali saja kalau deploy ke cloud.
     */
    fun getEffectiveBaseUrl(): String {
        val saved = getBaseUrl().trim()
        return if (saved.isNotEmpty()) saved else DEFAULT_BASE_URL
    }

    companion object {
        private const val PREFS_NAME = "ml_backend_prefs"
        private const val KEY_BASE_URL = "base_url"

        /**
         * Default: dipakai kalau user belum atur URL di Profile.
         * - Untuk development: pakai IP PC Anda (satu WiFi dengan HP).
         * - Untuk production: deploy backend ke Render/Railway dll, ganti ke URL tersebut.
         */
        private const val DEFAULT_BASE_URL = "http://10.249.124.49:8000/"
    }
}
