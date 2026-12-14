package com.waya.app.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.Lugar
import com.waya.app.data.model.Negocio
import com.waya.app.data.model.Usuario
import com.waya.app.data.remote.mensajeDeError
import com.waya.app.data.repository.FavoritoRepository
import com.waya.app.data.repository.GestionRepository
import com.waya.app.data.repository.SesionRepository
import com.waya.app.ui.comun.validarLogin
import com.waya.app.ui.comun.validarRegistro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// Lo que el usuario escribe en el formulario de inicio de sesión / registro.
data class FormularioSesion(
    val esRegistro: Boolean = false,      // false = Iniciar sesión, true = Crear cuenta
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val enviando: Boolean = false,
    val error: String? = null
)

// Estados de la lista de favoritos (RF-15)
sealed interface FavoritosUiState {
    data object Cargando : FavoritosUiState
    data object Vacio : FavoritosUiState
    data class Exito(val lugares: List<Lugar>) : FavoritosUiState
    data class Error(val mensaje: String) : FavoritosUiState
}

// Pestaña Perfil: sesión (RF-01) y favoritos (RF-09).
@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val sesion: SesionRepository,
    private val favoritos: FavoritoRepository,
    private val gestion: GestionRepository
) : ViewModel() {

    val usuario: StateFlow<Usuario?> = sesion.usuario

    private val _formulario = MutableStateFlow(FormularioSesion())
    val formulario: StateFlow<FormularioSesion> = _formulario.asStateFlow()

    private val _favoritos = MutableStateFlow<FavoritosUiState>(FavoritosUiState.Cargando)
    val favoritosUiState: StateFlow<FavoritosUiState> = _favoritos.asStateFlow()

    // ---- Formulario ----
    fun cambiarModo(esRegistro: Boolean) =
        _formulario.update { FormularioSesion(esRegistro = esRegistro, email = it.email) }

    fun cambiarNombre(valor: String) = _formulario.update { it.copy(nombre = valor, error = null) }
    fun cambiarEmail(valor: String) = _formulario.update { it.copy(email = valor, error = null) }
    fun cambiarPassword(valor: String) = _formulario.update { it.copy(password = valor, error = null) }
    fun cambiarConfirmacion(valor: String) = _formulario.update { it.copy(confirmacion = valor, error = null) }

    fun enviar() {
        val f = _formulario.value
        // Primero se valida en la app; el backend vuelve a validar (RNF-09)
        val error = if (f.esRegistro) validarRegistro(f.nombre, f.email, f.password, f.confirmacion)
        else validarLogin(f.email, f.password)
        if (error != null) {
            _formulario.update { it.copy(error = error) }
            return
        }

        _formulario.update { it.copy(enviando = true, error = null) }
        viewModelScope.launch {
            try {
                if (f.esRegistro) sesion.registrarse(f.nombre, f.email, f.password)
                else sesion.iniciarSesion(f.email, f.password)
                _formulario.value = FormularioSesion()   // limpia el formulario
                cargarFavoritos()
            } catch (e: Exception) {
                _formulario.update {
                    it.copy(enviando = false, error = mensajeDeError(e, "No se pudo iniciar sesión"))
                }
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch { sesion.cerrarSesion() }
    }

    // ---- Mis negocios (RF-13): solo para el responsable de negocio ----
    private val _negocios = MutableStateFlow<List<Negocio>>(emptyList())
    val negocios: StateFlow<List<Negocio>> = _negocios.asStateFlow()

    fun cargarNegocios() {
        if (usuario.value?.rol != "business_manager") {
            _negocios.value = emptyList()
            return
        }
        viewModelScope.launch {
            _negocios.value = try { gestion.misNegocios() } catch (_: Exception) { emptyList() }
        }
    }

    // ---- Cambiar contraseña (RF-01) ----
    // null = diálogo cerrado; "" = abierto sin error; otro texto = error del servidor
    private val _dialogoPassword = MutableStateFlow<String?>(null)
    val dialogoPassword: StateFlow<String?> = _dialogoPassword.asStateFlow()

    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    fun abrirCambioPassword() { _dialogoPassword.value = "" }
    fun cerrarCambioPassword() { _dialogoPassword.value = null }
    fun avisoMostrado() { _aviso.value = null }

    fun cambiarPassword(actual: String, nueva: String) {
        viewModelScope.launch {
            try {
                gestion.cambiarPassword(actual, nueva)
                _dialogoPassword.value = null
                _aviso.value = "Contraseña actualizada"
            } catch (e: Exception) {
                _dialogoPassword.value = mensajeDeError(e, "No se pudo cambiar la contraseña")
            }
        }
    }

    // ---- Favoritos ----
    fun cargarFavoritos() {
        if (usuario.value == null) return
        _favoritos.value = FavoritosUiState.Cargando
        viewModelScope.launch {
            _favoritos.value = try {
                val lista = favoritos.obtenerFavoritos()
                if (lista.isEmpty()) FavoritosUiState.Vacio else FavoritosUiState.Exito(lista)
            } catch (e: Exception) {
                FavoritosUiState.Error(mensajeDeError(e, "No se pudieron cargar tus favoritos"))
            }
        }
    }
}
