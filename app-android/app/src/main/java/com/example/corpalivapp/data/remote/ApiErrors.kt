package com.example.corpalivapp.data.remote

import com.google.gson.JsonParser

/**
 * Extrae el mensaje legible de las respuestas de error del backend.
 * El backend responde {"status":403,"error":"Forbidden","message":"...","path":"..."}.
 */
object ApiErrors {

    fun mensaje(body: String?, code: Int, fallback: String): String {
        val texto = body?.trim().orEmpty()
        if (texto.isNotEmpty()) {
            runCatching {
                val json = JsonParser.parseString(texto)
                if (json.isJsonObject) {
                    val msg = json.asJsonObject.get("message")
                    if (msg != null && msg.isJsonPrimitive && msg.asString.isNotBlank()) {
                        return msg.asString
                    }
                }
            }
        }
        return when (code) {
            401 -> "Tu sesión expiró. Inicia sesión nuevamente."
            403 -> "No tienes permisos para realizar esta acción."
            404 -> "El recurso solicitado no existe."
            else -> "$fallback (HTTP $code)"
        }
    }
}
