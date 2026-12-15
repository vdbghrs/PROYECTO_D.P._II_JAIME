package com.waya.app.ui.mapa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.Lugar
import com.waya.app.data.repository.LugarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// Estados de la pantalla del mapa (RF-15: cargando, vacío, éxito y error).
sealed interface MapaUiState {
    data object Cargando : MapaUiState
    data object Vacio : MapaUiState
    data class Exito(val lugares: List<Lugar>) : MapaUiState
    data class Error(val mensaje: String) : MapaUiState
}

// Pide los lugares al repositorio para dibujar un marcador por cada uno (RF-05).
@HiltViewModel
class MapaViewModel @Inject constructor(
    private val repositorio: LugarRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MapaUiState>(MapaUiState.Cargando)
    val uiState: StateFlow<MapaUiState> = _uiState.asStateFlow()

    init {
        cargarLugares()
    }

    fun cargarLugares() {
        _uiState.value = MapaUiState.Cargando
        viewModelScope.launch {
            _uiState.value = try {
                val lugares = repositorio.obtenerLugares()
                if (lugares.isEmpty()) MapaUiState.Vacio
                else MapaUiState.Exito(lugares)
            } catch (e: Exception) {
                MapaUiState.Error("Sin conexión con el servidor. Intenta de nuevo")
            }
        }
    }
}
