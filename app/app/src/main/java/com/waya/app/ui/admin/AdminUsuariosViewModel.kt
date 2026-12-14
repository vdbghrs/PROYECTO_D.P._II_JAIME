package com.waya.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.UsuarioAdmin
import com.waya.app.data.remote.mensajeDeError
import com.waya.app.data.repository.GestionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estados de la lista de usuarios (RF-15)
sealed interface AdminUiState {
    data object Cargando : AdminUiState
    data class Exito(val usuarios: List<UsuarioAdmin>) : AdminUiState
    data class Error(val mensaje: String) : AdminUiState
}

// RF-14: el administrador gestiona usuarios y roles, y restablece contraseñas.
// Si alguien que no es administrador llegara aquí, el backend responde 403 y se ve el error.
@HiltViewModel
class AdminUsuariosViewModel @Inject constructor(
    private val gestion: GestionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AdminUiState>(AdminUiState.Cargando)
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init { cargar() }

    fun cargar() {
        _uiState.value = AdminUiState.Cargando
        viewModelScope.launch {
            _uiState.value = try {
                AdminUiState.Exito(gestion.usuarios())
            } catch (e: Exception) {
                AdminUiState.Error(mensajeDeError(e, "No se pudieron cargar los usuarios"))
            }
        }
    }

    fun cambiarRol(usuario: UsuarioAdmin, rol: String) {
        viewModelScope.launch {
            try {
                gestion.cambiarRol(usuario.id, rol)
                _mensaje.value = "Rol de ${usuario.nombre} actualizado"
                cargar()
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e, "No se pudo cambiar el rol")
            }
        }
    }

    // Recuperación de contraseña: el administrador asigna una temporal
    fun restablecerPassword(usuario: UsuarioAdmin, nueva: String) {
        viewModelScope.launch {
            _mensaje.value = try {
                gestion.restablecerPassword(usuario.id, nueva)
                "Contraseña temporal asignada a ${usuario.nombre}"
            } catch (e: Exception) {
                mensajeDeError(e, "No se pudo restablecer la contraseña")
            }
        }
    }

    fun mensajeMostrado() { _mensaje.value = null }
}
