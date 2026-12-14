package com.waya.app.ui.itinerarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.Itinerario
import com.waya.app.data.model.Lugar
import com.waya.app.data.remote.mensajeDeError
import com.waya.app.data.repository.ItinerarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// Estados del detalle de un itinerario (RF-15)
sealed interface ItinerarioDetalleUiState {
    data object Cargando : ItinerarioDetalleUiState
    data class Exito(val itinerario: Itinerario) : ItinerarioDetalleUiState
    data class Error(val mensaje: String) : ItinerarioDetalleUiState
}

// Detalle de un itinerario: editar, quitar lugares y cambiar el orden (RF-07, RF-08).
@HiltViewModel
class ItinerarioDetalleViewModel @Inject constructor(
    private val repositorio: ItinerarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ItinerarioDetalleUiState>(ItinerarioDetalleUiState.Cargando)
    val uiState: StateFlow<ItinerarioDetalleUiState> = _uiState.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun cargar(id: Int) {
        _uiState.value = ItinerarioDetalleUiState.Cargando
        viewModelScope.launch {
            _uiState.value = try {
                ItinerarioDetalleUiState.Exito(repositorio.obtenerItinerario(id))
            } catch (e: Exception) {
                ItinerarioDetalleUiState.Error(mensajeDeError(e, "No se pudo cargar el itinerario"))
            }
        }
    }

    fun editar(titulo: String, fecha: String) = cambiar("No se pudo editar") { it ->
        repositorio.editar(it.id, titulo, fecha.trim().ifBlank { null })
    }

    fun quitar(lugarId: Int) = cambiar("No se pudo quitar el lugar") {
        repositorio.quitarLugar(it.id, lugarId)
    }

    // Sube (-1) o baja (+1) un lugar una posición
    fun mover(posicion: Int, direccion: Int) = cambiar("No se pudo cambiar el orden") {
        repositorio.reordenar(it.id, moverEnLista(it.lugares, posicion, direccion).map(Lugar::id))
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }

    // Hace el cambio en el backend y muestra el itinerario que devuelve.
    // Si falla, deja el que había y muestra el error.
    private fun cambiar(error: String, accion: suspend (Itinerario) -> Itinerario) {
        val actual = (_uiState.value as? ItinerarioDetalleUiState.Exito)?.itinerario ?: return
        viewModelScope.launch {
            try {
                _uiState.value = ItinerarioDetalleUiState.Exito(accion(actual))
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e, error)
            }
        }
    }
}

// Devuelve una lista nueva con el elemento movido. Si no se puede mover, la deja igual.
// Es una función simple para poder probarla con JUnit.
fun <T> moverEnLista(lista: List<T>, posicion: Int, direccion: Int): List<T> {
    val destino = posicion + direccion
    if (posicion !in lista.indices || destino !in lista.indices) return lista
    return lista.toMutableList().apply {
        val elemento = removeAt(posicion)
        add(destino, elemento)
    }
}

// Enlace de Google Maps con la ruta: sale de la ubicación actual, pasa por los lugares
// en orden y termina en el último. Google calcula el camino (ruta sugerida).
fun enlaceRuta(lugares: List<Lugar>): String? {
    if (lugares.isEmpty()) return null
    fun punto(l: Lugar) = "${l.latitud},${l.longitud}"
    val destino = punto(lugares.last())
    val paradas = lugares.dropLast(1).joinToString("|") { punto(it) }
    return buildString {
        append("https://www.google.com/maps/dir/?api=1&travelmode=driving&destination=$destino")
        if (paradas.isNotEmpty()) append("&waypoints=$paradas")
    }
}
