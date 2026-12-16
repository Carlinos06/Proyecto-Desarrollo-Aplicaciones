package com.example.corpalivapp.data.remote

import android.content.Context

class TokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("corpaliv_auth", Context.MODE_PRIVATE)

    fun saveAccessToken(token: String?) {
        prefs.edit().putString("access_token", token).apply()
    }

    fun getAccessToken(): String? = prefs.getString("access_token", null)

    fun saveRefreshToken(token: String?) {
        prefs.edit().putString("refresh_token", token).apply()
    }

    fun getRefreshToken(): String? = prefs.getString("refresh_token", null)

    /** Guarda el rol del usuario para adaptar la interfaz sin decodificar el JWT. */
    fun saveRol(rol: String?) {
        prefs.edit().putString("rol", rol ?: "USER").apply()
    }

    fun getRol(): String = prefs.getString("rol", "USER") ?: "USER"

    fun saveTokens(accessToken: String?, refreshToken: String?) {
        prefs.edit()
            .putString("access_token", accessToken)
            .putString("refresh_token", refreshToken)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
