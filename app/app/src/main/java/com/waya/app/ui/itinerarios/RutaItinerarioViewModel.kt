package com.waya.app.ui.itinerarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.Itinerario
import com.waya.app.data.model.Lugar
import com.waya.app.data.remote.mensajeDeError
import com.waya.app.data.repository.ItinerarioRepository
import com.waya.app.data.repository.RutaOptima
import com.waya.app.data.repository.RutaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

// Estado de la pantalla de la ruta (RF-08 y módulo 4: mapa y rutas)
data class RutaUiState(
    val itinerario: Itinerario? = null,
    val ruta: RutaOptima? = null,
    val cargando: Boolean = true,
    val calculando: Boolean = false,
    val error: String? = null,
    val aviso: String? = null
) {
    // ¿Google propone un orden distinto al que tiene el itinerario?
    val ordenCambia: Boolean
        get() = ruta != null && itinerario != null &&
            ruta.lugaresEnOrden.map(Lugar::id) != itinerario.lugares.map(Lugar::id)
}

@HiltViewModel
class RutaItinerarioViewModel @Inject constructor(
    private val itinerarios: ItinerarioRepository,
    private val rutas: RutaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RutaUiState())
    val uiState: StateFlow<RutaUiState> = _uiState.asStateFlow()

    fun cargar(id: Int) {
        _uiState.value = RutaUiState()
        viewModelScope.launch {
            try {
                val itinerario = itinerarios.obtenerItinerario(id)
                _uiState.update { it.copy(itinerario = itinerario, cargando = false) }
                calcular()   // calcula apenas abre la pantalla
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = mensajeDeError(e, "No se pudo cargar el itinerario")) }
            }
        }
    }

    fun calcular() {
        val lugares = _uiState.value.itinerario?.lugares ?: return
        if (!rutas.tieneKey) {
            _uiState.update {
                it.copy(error = "Falta la key de Google Maps (MAPS_API_KEY en local.properties). " +
                    "Mientras tanto usa \"Ver en Google Maps\".")
            }
            return
        }
        if (lugares.size < 2) {
            _uiState.update { it.copy(error = "Agrega al menos 2 lugares para calcular la ruta.") }
            return
        }
        _uiState.update { it.copy(calculando = true, error = null) }
        viewModelScope.launch {
            try {
                val ruta = rutas.rutaOptima(lugares)
                _uiState.update { it.copy(ruta = ruta, calculando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(calculando = false, error = errorDeGoogle(e)) }
            }
        }
    }

    // Guarda en el itinerario el orden que propuso Google (RF-08)
    fun aplicarOrden() {
        val estado = _uiState.value
        val itinerario = estado.itinerario ?: return
        val ruta = estado.ruta ?: return
        viewModelScope.launch {
            try {
                val nuevo = itinerarios.reordenar(itinerario.id, ruta.lugaresEnOrden.map(Lugar::id))
                _uiState.update { it.copy(itinerario = nuevo, aviso = "Orden del itinerario actualizado") }
            } catch (e: Exception) {
                _uiState.update { it.copy(aviso = mensajeDeError(e, "No se pudo guardar el orden")) }
            }
        }
    }

    fun avisoMostrado() = _uiState.update { it.copy(aviso = null) }

    private fun errorDeGoogle(e: Exception): String = when {
        e is HttpException && (e.code() == 400 || e.code() == 403) ->
            "Google rechazó la key. Revisa que tenga habilitada \"Routes API\" y la facturación activa."
        e is IllegalStateException || e is IllegalArgumentException -> e.message ?: "No se encontró una ruta"
        else -> mensajeDeError(e, "No se pudo calcular la ruta")
    }
}
