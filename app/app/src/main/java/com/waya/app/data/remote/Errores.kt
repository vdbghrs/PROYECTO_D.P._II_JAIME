package com.waya.app.data.remote

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

// Convierte cualquier error de red en un mensaje claro para el usuario (RF-15, RNF-06).
// El backend siempre responde los errores como { "error": "mensaje" }.
fun mensajeDeError(e: Throwable, porDefecto: String = "Ocurrió un error inesperado"): String =
    when (e) {
        is HttpException -> {
            val cuerpo = e.response()?.errorBody()?.string()
            val delBackend = try {
                cuerpo?.let { JSONObject(it).optString("error") }
            } catch (_: Exception) {
                null
            }
            when {
                !delBackend.isNullOrBlank() -> delBackend
                e.code() == 401 -> "Tu sesión venció. Vuelve a iniciar sesión"
                else -> porDefecto
            }
        }
        is IOException -> "Sin conexión con el servidor. Revisa tu internet e inténtalo de nuevo"
        else -> porDefecto
    }
