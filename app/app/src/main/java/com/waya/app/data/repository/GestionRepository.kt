package com.waya.app.data.repository

import com.waya.app.data.model.DatosNuevaPassword
import com.waya.app.data.model.DatosPassword
import com.waya.app.data.model.DatosRol
import com.waya.app.data.model.EstadoResena
import com.waya.app.data.model.Lugar
import com.waya.app.data.model.Negocio
import com.waya.app.data.model.UsuarioAdmin
import com.waya.app.data.remote.WayaApi
import javax.inject.Inject

// Acciones del responsable de negocio y del administrador (RF-13, RF-14)
// y el cambio de contraseña (RF-01).
// Ojo: la app solo muestra los botones; quien decide si se puede es el backend (403).
class GestionRepository @Inject constructor(private val api: WayaApi) {

    // ---- Responsable de negocio / administrador ----
    suspend fun misNegocios(): List<Negocio> = api.misNegocios()

    // Solo se envían los campos que cambiaron, por ejemplo {"horario": "..."}
    suspend fun actualizarLugar(id: Int, cambios: Map<String, String>): Lugar =
        api.actualizarLugar(id, cambios)

    // ---- Administrador ----
    suspend fun usuarios(): List<UsuarioAdmin> = api.listarUsuarios()

    suspend fun cambiarRol(usuarioId: String, rol: String) = api.cambiarRol(usuarioId, DatosRol(rol))

    suspend fun restablecerPassword(usuarioId: String, nueva: String) =
        api.restablecerPassword(usuarioId, DatosNuevaPassword(nueva))

    suspend fun moderarResena(resenaId: Int, ocultar: Boolean) =
        api.moderarResena(resenaId, EstadoResena(if (ocultar) "oculta" else "publicada"))

    // ---- Cualquier usuario con sesión ----
    suspend fun cambiarPassword(actual: String, nueva: String) =
        api.cambiarPassword(DatosPassword(actual, nueva))
}
