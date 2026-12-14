package com.waya.app.data.model

// Usuario con sesión iniciada (RF-01).
// "rol" viene del backend: registered_user, business_manager o administrator.
data class Usuario(
    val id: String,
    val nombre: String,
    val email: String,
    val rol: String
) {
    // Texto del rol para mostrar en pantalla
    val rolEnEspanol: String
        get() = when (rol) {
            "administrator" -> "Administrador"
            "business_manager" -> "Responsable de negocio"
            else -> "Usuario registrado"
        }
}

// Lo que responde el backend al iniciar sesión o registrarse
data class RespuestaSesion(
    val token: String,
    val usuario: Usuario
)

// Lo que la app envía al backend
data class DatosLogin(val email: String, val password: String)
data class DatosRegistro(val nombre: String, val email: String, val password: String)
