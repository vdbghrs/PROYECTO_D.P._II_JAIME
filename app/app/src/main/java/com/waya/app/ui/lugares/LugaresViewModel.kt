package com.waya.app.ui.lugares

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.Lugar
import com.waya.app.data.repository.LugarRepository
import com.waya.app.data.repository.LugarRepositoryPrueba
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Estados de la pantalla de lista (RF-15: cargando, vacío, error y éxito)
sealed interface LugaresUiState {
    data object Cargando : LugaresUiState
    data object Vacio : LugaresUiState
    data class Exito(val lugares: List<Lugar>) : LugaresUiState
    data class Error(val mensaje: String) : LugaresUiState
}

// Pide la lista de lugares al repositorio y la expone como estado (RF-02).
class LugaresViewModel(
    private val repositorio: LugarRepository = LugarRepositoryPrueba()
) : ViewModel() {

    private val _uiState = MutableStateFlow<LugaresUiState>(LugaresUiState.Cargando)
    val uiState: StateFlow<LugaresUiState> = _uiState.asStateFlow()

    init {
        cargarLugares()
    }

    fun cargarLugares() {
        _uiState.value = LugaresUiState.Cargando
        viewModelScope.launch {
            _uiState.value = try {
                val lugares = repositorio.obtenerLugares()
                if (lugares.isEmpty()) LugaresUiState.Vacio
                else LugaresUiState.Exito(lugares)
            } catch (e: Exception) {
                LugaresUiState.Error("No se pudieron cargar los lugares")
            }
        }
    }
}
