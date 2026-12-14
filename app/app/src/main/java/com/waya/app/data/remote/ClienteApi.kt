package com.waya.app.data.remote

import com.waya.app.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Crea un solo Retrofit para toda la app.
// La dirección del backend está en app/build.gradle.kts (API_URL).
// Apunta a localhost:3000; "adb reverse tcp:3000 tcp:3000" la conecta con la computadora.
object ClienteApi {

    // Token de la sesión actual. Lo pone SesionRepository al iniciar sesión
    // y lo borra al cerrarla. null = visitante sin sesión.
    @Volatile
    var token: String? = null

    // Agrega "Authorization: Bearer <token>" a cada petición si hay sesión.
    // Así ninguna pantalla tiene que acordarse de enviar el token.
    private val agregarToken = Interceptor { cadena ->
        val peticion = cadena.request()
        val actual = token
        val conToken = if (actual == null) peticion
        else peticion.newBuilder().header("Authorization", "Bearer $actual").build()
        cadena.proceed(conToken)
    }

    val api: WayaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(OkHttpClient.Builder().addInterceptor(agregarToken).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WayaApi::class.java)
    }
}
