package com.waya.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.waya.app.data.model.RespuestaSesion
import com.waya.app.data.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// DataStore: un archivo pequeño dentro del teléfono donde se guarda la sesión.
// Así, al cerrar y volver a abrir la app, el usuario sigue con su sesión (PDF §9).
private val Context.dataStore by preferencesDataStore(name = "sesion")

class SesionLocal(private val context: Context) {

    private object Claves {
        val TOKEN = stringPreferencesKey("token")
        val ID = stringPreferencesKey("id")
        val NOMBRE = stringPreferencesKey("nombre")
        val EMAIL = stringPreferencesKey("email")
        val ROL = stringPreferencesKey("rol")
    }

    // La sesión guardada (o null si no hay). Avisa sola cada vez que cambia.
    val sesion: Flow<RespuestaSesion?> = context.dataStore.data.map { datos ->
        val token = datos[Claves.TOKEN] ?: return@map null
        RespuestaSesion(
            token = token,
            usuario = Usuario(
                id = datos[Claves.ID].orEmpty(),
                nombre = datos[Claves.NOMBRE].orEmpty(),
                email = datos[Claves.EMAIL].orEmpty(),
                rol = datos[Claves.ROL].orEmpty()
            )
        )
    }

    suspend fun guardar(sesion: RespuestaSesion) {
        context.dataStore.edit { datos ->
            datos[Claves.TOKEN] = sesion.token
            datos[Claves.ID] = sesion.usuario.id
            datos[Claves.NOMBRE] = sesion.usuario.nombre
            datos[Claves.EMAIL] = sesion.usuario.email
            datos[Claves.ROL] = sesion.usuario.rol
        }
    }

    suspend fun borrar() {
        context.dataStore.edit { it.clear() }
    }
}
