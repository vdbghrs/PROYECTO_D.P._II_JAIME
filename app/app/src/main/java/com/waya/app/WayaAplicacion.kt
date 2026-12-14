package com.waya.app

import android.app.Application
import com.waya.app.data.local.SesionLocal
import com.waya.app.data.repository.SesionRepository
import kotlinx.coroutines.runBlocking

// Clase que Android crea UNA vez, antes que cualquier pantalla (ver AndroidManifest: android:name).
// Aquí se crea la sesión que comparten todas las pantallas.
class WayaAplicacion : Application() {
    override fun onCreate() {
        super.onCreate()
        Contenedor.sesion = SesionRepository(SesionLocal(this))
        // Recupera la sesión guardada antes de abrir la primera pantalla.
        // Es una lectura muy corta de un archivo local.
        runBlocking { Contenedor.sesion.restaurar() }
    }
}

// Objetos que se comparten en toda la app (inyección de dependencias manual).
// Los ViewModel los reciben como parámetro con valor por defecto, así en las
// pruebas se les puede pasar otro. Con Hilt, este objeto se reemplazaría por un @Module.
object Contenedor {
    lateinit var sesion: SesionRepository
}
