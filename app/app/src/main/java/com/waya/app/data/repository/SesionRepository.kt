package com.waya.app.data.repository

import com.waya.app.data.local.SesionLocal
import com.waya.app.data.model.DatosLogin
import com.waya.app.data.model.DatosRegistro
import com.waya.app.data.model.Usuario
import com.waya.app.data.remote.ClienteApi
import com.waya.app.data.remote.WayaApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

// RF-01: iniciar sesión, registrarse y cerrar sesión.
// Guarda la sesión en DataStore (SesionLocal) y pone el token en ClienteApi.
// @Singleton: una sola sesión para toda la app (Hilt la reparte a todos los ViewModel)
@Singleton
class SesionRepository @Inject constructor(
    private val local: SesionLocal,
    private val api: WayaApi
) {
    // Usuario con sesión, o null. Todas las pantallas lo observan.
    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    // Al abrir la app: recupera la sesión guardada (si la hay)
    suspend fun restaurar() {
        val guardada = local.sesion.first()
        ClienteApi.token = guardada?.token
        _usuario.value = guardada?.usuario
    }

    suspend fun iniciarSesion(email: String, password: String) {
        val respuesta = api.login(DatosLogin(email.trim(), password))
        local.guardar(respuesta)
        ClienteApi.token = respuesta.token
        _usuario.value = respuesta.usuario
    }

    suspend fun registrarse(nombre: String, email: String, password: String) {
        val respuesta = api.registro(DatosRegistro(nombre.trim(), email.trim(), password))
        local.guardar(respuesta)
        ClienteApi.token = respuesta.token
        _usuario.value = respuesta.usuario
    }

    suspend fun cerrarSesion() {
        local.borrar()
        ClienteApi.token = null
        _usuario.value = null
    }
}
