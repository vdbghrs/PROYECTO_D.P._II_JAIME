package com.waya.app.data.remote

import com.waya.app.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Crea un solo Retrofit para toda la app.
// La dirección del backend está en app/build.gradle.kts (API_URL).
// Apunta a localhost:3000; "adb reverse tcp:3000 tcp:3000" la conecta con la computadora.
object ClienteApi {
    val api: WayaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WayaApi::class.java)
    }
}
