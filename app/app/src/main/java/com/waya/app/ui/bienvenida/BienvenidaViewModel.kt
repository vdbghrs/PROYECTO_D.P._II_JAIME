package com.waya.app.ui.bienvenida

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.repository.LugarRepository
import com.waya.app.data.repository.LugarRepositoryPrueba
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Los estados posibles de la pantalla (RF-15 del PDF: cargando, vacío, error y éxito)
sealed interface BienvenidaUiState {
    data object Cargando : BienvenidaUiState
    data object Vacio : BienvenidaUiState
    data class Exito(val cantidadLugares: Int) : BienvenidaUiState
    data class Error(val mensaje: String) : BienvenidaUiState
}

// El ViewModel pide los datos al repositorio y guarda el estado de la pantalla.
// La pantalla solo lee "uiState" y lo dibuja.
class BienvenidaViewModel(
    private val repositorio: LugarRepository = LugarRepositoryPrueba()
) : ViewModel() {

    private val _uiState = MutableStateFlow<BienvenidaUiState>(BienvenidaUiState.Cargando)
    val uiState: StateFlow<BienvenidaUiState> = _uiState.asStateFlow()

    init {
        cargarLugares()
    }

    fun cargarLugares() {
        _uiState.value = BienvenidaUiState.Cargando
        viewModelScope.launch {
            _uiState.value = try {
                val lugares = repositorio.obtenerLugares()
                if (lugares.isEmpty()) BienvenidaUiState.Vacio
                else BienvenidaUiState.Exito(lugares.size)
            } catch (e: Exception) {
                BienvenidaUiState.Error("No se pudieron cargar los lugares")
            }
        }
    }
}
