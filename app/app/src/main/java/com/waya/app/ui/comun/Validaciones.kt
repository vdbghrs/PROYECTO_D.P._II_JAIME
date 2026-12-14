package com.waya.app.ui.comun

// Validaciones de los formularios (RNF-01 y RNF-09: validar también en la app).
// Devuelven el mensaje de error, o null si todo está bien.
// Son funciones simples, sin Android, para poder probarlas con JUnit (ValidacionesTest).

private val FORMATO_EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
private val FORMATO_FECHA = Regex("^\\d{4}-\\d{2}-\\d{2}$")

fun validarLogin(email: String, password: String): String? = when {
    !FORMATO_EMAIL.matches(email.trim()) -> "Escribe un correo válido"
    password.isEmpty() -> "Escribe tu contraseña"
    else -> null
}

fun validarRegistro(nombre: String, email: String, password: String, confirmacion: String): String? =
    when {
        nombre.trim().length < 2 -> "El nombre debe tener al menos 2 letras"
        !FORMATO_EMAIL.matches(email.trim()) -> "Escribe un correo válido"
        password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
        password != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }

fun validarResena(puntuacion: Int, comentario: String): String? = when {
    puntuacion !in 1..5 -> "Elige de 1 a 5 estrellas"
    comentario.trim().length < 3 -> "El comentario debe tener al menos 3 letras"
    comentario.trim().length > 500 -> "El comentario puede tener hasta 500 letras"
    else -> null
}

// La fecha es opcional; si se escribe, debe ser AAAA-MM-DD (por ejemplo 2026-12-20)
fun validarItinerario(titulo: String, fecha: String): String? = when {
    titulo.isBlank() -> "Escribe un título"
    titulo.trim().length > 80 -> "El título puede tener hasta 80 letras"
    fecha.isNotBlank() && !esFechaValida(fecha.trim()) -> "La fecha debe ser AAAA-MM-DD, por ejemplo 2026-12-20"
    else -> null
}

// Cambio de contraseña (RF-01) y contraseña temporal del administrador
fun validarCambioPassword(actual: String, nueva: String, confirmacion: String): String? = when {
    actual.isEmpty() -> "Escribe tu contraseña actual"
    nueva.length < 6 -> "La nueva contraseña debe tener al menos 6 caracteres"
    nueva != confirmacion -> "Las contraseñas no coinciden"
    nueva == actual -> "La nueva contraseña debe ser distinta de la actual"
    else -> null
}

// Datos que edita el responsable de un negocio: ninguno puede quedar vacío
fun validarDatosLugar(datos: Map<String, String>): String? {
    val vacio = datos.entries.firstOrNull { it.value.isBlank() }
    return when {
        vacio != null -> "El campo \"${vacio.key}\" no puede quedar vacío"
        datos.values.any { it.length > 1000 } -> "Cada campo puede tener hasta 1000 letras"
        else -> null
    }
}

private fun esFechaValida(fecha: String): Boolean {
    if (!FORMATO_FECHA.matches(fecha)) return false
    val (anio, mes, dia) = fecha.split("-").map { it.toInt() }
    return anio in 2000..2100 && mes in 1..12 && dia in 1..31
}
