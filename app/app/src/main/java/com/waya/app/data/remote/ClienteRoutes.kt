package com.waya.app.data.remote

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.MessageDigest

// Retrofit aparte para Google (otro servidor: routes.googleapis.com).
object ClienteRoutes {

    fun crear(context: Context): RoutesApi {
        val paquete = context.packageName
        val huella = huellaSha1(context)
        // Si la key está restringida a "Apps para Android", Google pide saber
        // qué app la usa: el nombre del paquete y la huella SHA-1 de su firma.
        val identificarApp = Interceptor { cadena ->
            val peticion = cadena.request().newBuilder()
                .header("X-Android-Package", paquete)
                .apply { huella?.let { header("X-Android-Cert", it) } }
                .build()
            cadena.proceed(peticion)
        }
        return Retrofit.Builder()
            .baseUrl("https://routes.googleapis.com/")
            .client(OkHttpClient.Builder().addInterceptor(identificarApp).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RoutesApi::class.java)
    }

    // Huella SHA-1 del certificado con el que se firmó la app (sin ":" y en mayúsculas)
    private fun huellaSha1(context: Context): String? = try {
        val pm = context.packageManager
        val firma = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                .signingInfo?.apkContentsSigners?.firstOrNull()
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures?.firstOrNull()
        }
        firma?.let { f ->
            MessageDigest.getInstance("SHA-1").digest(f.toByteArray()).joinToString("") { "%02X".format(it) }
        }
    } catch (_: Exception) {
        null
    }
}
