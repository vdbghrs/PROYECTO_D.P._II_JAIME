package com.waya.app

import android.app.Application
import com.waya.app.data.repository.SesionRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

// Clase que Android crea UNA vez, antes que cualquier pantalla (ver AndroidManifest: android:name).
// @HiltAndroidApp enciende Hilt: desde aquí Hilt crea y reparte los repositorios
// a los ViewModel (inyección de dependencias, PDF §9). Ver di/ModuloDatos.kt.
@HiltAndroidApp
class WayaAplicacion : Application() {

    // Hilt pone aquí la sesión (la misma que reciben todos los ViewModel)
    @Inject
    lateinit var sesion: SesionRepository

    override fun onCreate() {
        super.onCreate()   // aquí Hilt llena "sesion"
        // Recupera la sesión guardada antes de abrir la primera pantalla.
        // Es una lectura muy corta de un archivo local.
        runBlocking { sesion.restaurar() }
    }
}
