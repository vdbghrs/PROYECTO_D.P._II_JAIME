package com.waya.app.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.Lugar
import com.waya.app.data.repository.LugarRepository
import com.waya.app.data.repository.LugarRepositoryPrueba
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Estados de la pantalla de detalle (RF-15)
sealed interface DetalleUiState {
    data object Cargando : DetalleUiState
    data object NoEncontrado : DetalleUiState
    data class Exito(val lugar: Lugar) : DetalleUiState
    data class Error(val mensaje: String) : DetalleUiState
}

// Pide al repositorio un lugar por su id y lo expone como estado (RF-02, RF-03).
class DetalleViewModel(
    private val repositorio: LugarRepository = LugarRepositoryPrueba()
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Cargando)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    fun cargarLugar(id: Int) {
        _uiState.value = DetalleUiState.Cargando
        viewModelScope.launch {
            _uiState.value = try {
                val lugar = repositorio.obtenerLugar(id)
                if (lugar == null) DetalleUiState.NoEncontrado
                else DetalleUiState.Exito(lugar)
            } catch (e: Exception) {
                DetalleUiState.Error("No se pudo cargar el lugar")
            }
        }
    }
}
