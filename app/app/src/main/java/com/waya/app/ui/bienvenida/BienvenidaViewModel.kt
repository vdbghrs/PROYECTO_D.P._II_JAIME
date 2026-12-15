package com.waya.app.ui.bienvenida

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.Lugar
import com.waya.app.data.repository.LugarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// Los estados posibles de la pantalla (RF-15 del PDF: cargando, vacío, error y éxito)
sealed interface BienvenidaUiState {
    data object Cargando : BienvenidaUiState
    data object Vacio : BienvenidaUiState
    data class Exito(
        val cantidadLugares: Int,
        val recomendados: List<Lugar> = emptyList()   // RF-12
    ) : BienvenidaUiState
    data class Error(val mensaje: String) : BienvenidaUiState
}

// El ViewModel pide los datos al repositorio y guarda el estado de la pantalla.
// La pantalla solo lee "uiState" y lo dibuja.
@HiltViewModel
class BienvenidaViewModel @Inject constructor(
    private val repositorio: LugarRepository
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
                BienvenidaUiState.Error("Sin conexión con el servidor. Intenta de nuevo")
            }
            cargarRecomendaciones()
        }
    }

    // RF-12: con sesión dependen de los favoritos, por eso se recargan al volver a Inicio.
    // Si fallan, simplemente no se muestran: no impiden usar la app.
    fun cargarRecomendaciones() {
        viewModelScope.launch {
            try {
                val recomendados = repositorio.obtenerRecomendaciones()
                _uiState.update { estado ->
                    if (estado is BienvenidaUiState.Exito) estado.copy(recomendados = recomendados)
                    else estado
                }
            } catch (_: Exception) {
            }
        }
    }
}
