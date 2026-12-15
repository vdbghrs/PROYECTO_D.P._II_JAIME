package com.waya.app.ui.lugares

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.Lugar
import com.waya.app.data.model.TipoLugar
import com.waya.app.data.repository.LugarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// Estados de la pantalla de lista (RF-15: cargando, vacío, error y éxito)
sealed interface LugaresUiState {
    data object Cargando : LugaresUiState
    data object Vacio : LugaresUiState
    // "lugares" ya viene filtrado: puede estar vacío si nada coincide con la búsqueda
    data class Exito(
        val lugares: List<Lugar>,
        val categorias: List<String> = emptyList(),
        val filtros: FiltrosLugares = FiltrosLugares()
    ) : LugaresUiState
    data class Error(val mensaje: String) : LugaresUiState
}

// Pide la lista de lugares al repositorio, aplica los filtros y la expone
// como estado (RF-02, RF-04).
@HiltViewModel
class LugaresViewModel @Inject constructor(
    private val repositorio: LugarRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LugaresUiState>(LugaresUiState.Cargando)
    val uiState: StateFlow<LugaresUiState> = _uiState.asStateFlow()

    // Lista completa y filtros elegidos. La pantalla solo recibe el resultado.
    private var todosLosLugares: List<Lugar> = emptyList()
    private var filtros = FiltrosLugares()

    init {
        cargarLugares()
    }

    fun cargarLugares() {
        _uiState.value = LugaresUiState.Cargando
        viewModelScope.launch {
            _uiState.value = try {
                todosLosLugares = repositorio.obtenerLugares()
                if (todosLosLugares.isEmpty()) LugaresUiState.Vacio
                else crearExito()
            } catch (e: Exception) {
                LugaresUiState.Error("Sin conexión con el servidor. Intenta de nuevo")
            }
        }
    }

    fun cambiarTexto(texto: String) = aplicar(filtros.copy(texto = texto))

    // Al cambiar el tipo se quita la categoría: "Hospedaje" no existe en Atractivos
    fun cambiarTipo(tipo: TipoLugar?) = aplicar(filtros.copy(tipo = tipo, categoria = null))

    fun cambiarCategoria(categoria: String?) = aplicar(filtros.copy(categoria = categoria))

    fun limpiarFiltros() = aplicar(FiltrosLugares())

    // Guarda los filtros nuevos y vuelve a calcular la lista
    private fun aplicar(nuevos: FiltrosLugares) {
        filtros = nuevos
        if (_uiState.value is LugaresUiState.Exito) _uiState.value = crearExito()
    }

    private fun crearExito() = LugaresUiState.Exito(
        lugares = filtrarLugares(todosLosLugares, filtros),
        categorias = categoriasDe(todosLosLugares, filtros.tipo),
        filtros = filtros
    )
}
