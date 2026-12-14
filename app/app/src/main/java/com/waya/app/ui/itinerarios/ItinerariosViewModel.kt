package com.waya.app.ui.itinerarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.Itinerario
import com.waya.app.data.model.Usuario
import com.waya.app.data.remote.mensajeDeError
import com.waya.app.data.repository.ItinerarioRepository
import com.waya.app.data.repository.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// Estados de la lista de itinerarios (RF-15)
sealed interface ItinerariosUiState {
    data object Cargando : ItinerariosUiState
    data object Vacio : ItinerariosUiState
    data class Exito(val itinerarios: List<Itinerario>) : ItinerariosUiState
    data class Error(val mensaje: String) : ItinerariosUiState
}

// Pestaña Itinerarios: lista, crear y eliminar (RF-07).
@HiltViewModel
class ItinerariosViewModel @Inject constructor(
    sesion: SesionRepository,
    private val repositorio: ItinerarioRepository
) : ViewModel() {

    val usuario: StateFlow<Usuario?> = sesion.usuario

    private val _uiState = MutableStateFlow<ItinerariosUiState>(ItinerariosUiState.Cargando)
    val uiState: StateFlow<ItinerariosUiState> = _uiState.asStateFlow()

    // Mensaje corto para el usuario (por ejemplo, un error al crear)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun cargar() {
        if (usuario.value == null) return
        _uiState.value = ItinerariosUiState.Cargando
        viewModelScope.launch {
            _uiState.value = try {
                val lista = repositorio.obtenerItinerarios()
                if (lista.isEmpty()) ItinerariosUiState.Vacio else ItinerariosUiState.Exito(lista)
            } catch (e: Exception) {
                ItinerariosUiState.Error(mensajeDeError(e, "No se pudieron cargar tus itinerarios"))
            }
        }
    }

    // La validación del formulario se hace antes, en el diálogo (validarItinerario)
    fun crear(titulo: String, fecha: String) {
        viewModelScope.launch {
            try {
                repositorio.crear(titulo, fecha.trim().ifBlank { null })
                cargar()
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e, "No se pudo crear el itinerario")
            }
        }
    }

    fun eliminar(id: Int) {
        viewModelScope.launch {
            try {
                repositorio.eliminar(id)
                cargar()
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e, "No se pudo eliminar el itinerario")
            }
        }
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }
}
