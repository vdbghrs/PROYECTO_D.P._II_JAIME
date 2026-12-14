package com.waya.app.data.model

// Modelos para lo que hacen el responsable de negocio y el administrador (RF-13, RF-14)
// y para cambiar la contraseña (RF-01).

// Un negocio que el usuario puede editar (GET auth/negocios)
data class Negocio(val id: Int, val nombre: String)

// Un usuario visto por el administrador (GET admin/usuarios)
data class UsuarioAdmin(
    val id: String,
    val email: String,
    val nombre: String,
    val activo: Boolean,
    val roles: String          // por ejemplo "registered_user"
)

// Lo que la app envía al backend
data class DatosRol(val rol: String)
data class DatosPassword(val actual: String, val nueva: String)
data class DatosNuevaPassword(val nueva: String)
data class EstadoResena(val estado: String)   // "publicada" u "oculta"

// Texto en español de un código de rol
fun rolEnEspanol(codigo: String): String = when (codigo) {
    "administrator" -> "Administrador"
    "business_manager" -> "Responsable de negocio"
    else -> "Usuario registrado"
}
