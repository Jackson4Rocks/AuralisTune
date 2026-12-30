package com.jackson4rocks.auralismusic.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class AccountRepository(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "auralis_account",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    fun getCookie(): String? = prefs.getString("cookie", null)

    fun setCookie(cookie: String?) {
        prefs.edit().apply {
            if (cookie.isNullOrBlank()) remove("cookie") else putString("cookie", cookie)
        }.apply()
    }

    fun clear() = setCookie(null)
}