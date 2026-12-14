package com.waya.app.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waya.app.data.model.Itinerario
import com.waya.app.data.model.Lugar
import com.waya.app.data.model.ResumenResenas
import com.waya.app.data.model.Usuario
import com.waya.app.data.remote.mensajeDeError
import com.waya.app.data.repository.FavoritoRepository
import com.waya.app.data.repository.GestionRepository
import com.waya.app.data.repository.ItinerarioRepository
import com.waya.app.data.repository.LugarRepository
import com.waya.app.data.repository.ResenaRepository
import com.waya.app.data.repository.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// Estados de la pantalla de detalle (RF-15)
sealed interface DetalleUiState {
    data object Cargando : DetalleUiState
    data object NoEncontrado : DetalleUiState
    data class Exito(val lugar: Lugar) : DetalleUiState
    data class Error(val mensaje: String) : DetalleUiState
}

// Lo que el usuario puede hacer en la ficha además de leerla.
data class AccionesDetalle(
    val esFavorito: Boolean = false,                 // RF-09
    val resenas: ResumenResenas? = null,             // RF-10, RF-11
    val errorResenas: String? = null,
    val itinerarios: List<Itinerario>? = null,       // RF-08 (null = aún no se cargaron)
    val mensaje: String? = null,                     // aviso corto para el usuario
    val puedeEditar: Boolean = false,                // RF-13: es su negocio (o es admin)
    val editando: Boolean = false                    // diálogo "Editar datos" abierto
)

// Pide al repositorio un lugar por su id y lo expone como estado (RF-02, RF-03).
// También maneja favorito, reseñas y "agregar a itinerario".
// Hilt le entrega los 5 repositorios (@Inject constructor); la pantalla no los crea.
@HiltViewModel
class DetalleViewModel @Inject constructor(
    private val repositorio: LugarRepository,
    sesion: SesionRepository,
    private val favoritos: FavoritoRepository,
    private val resenas: ResenaRepository,
    private val itinerarios: ItinerarioRepository,
    private val gestion: GestionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Cargando)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private val _acciones = MutableStateFlow(AccionesDetalle())
    val acciones: StateFlow<AccionesDetalle> = _acciones.asStateFlow()

    val usuario: StateFlow<Usuario?> = sesion.usuario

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
            if (_uiState.value is DetalleUiState.Exito) cargarExtras(id)
        }
    }

    // Reseñas (para todos) y si es favorito (solo con sesión)
    private suspend fun cargarExtras(id: Int) {
        try {
            val resumen = resenas.obtenerResumen(id)
            _acciones.update { it.copy(resenas = resumen, errorResenas = null) }
        } catch (e: Exception) {
            _acciones.update { it.copy(errorResenas = mensajeDeError(e, "No se pudieron cargar las reseñas")) }
        }
        if (usuario.value != null) {
            try {
                val esFavorito = favoritos.obtenerFavoritos().any { it.id == id }
                _acciones.update { it.copy(esFavorito = esFavorito) }
            } catch (_: Exception) {
                // Si falla, el corazón queda vacío; no impide ver la ficha
            }
        }
        // RF-13: ¿puede editar este lugar? (el backend lo vuelve a comprobar al guardar)
        val rol = usuario.value?.rol
        if (rol == "administrator" || rol == "business_manager") {
            try {
                val puede = gestion.misNegocios().any { it.id == id }
                _acciones.update { it.copy(puedeEditar = puede) }
            } catch (_: Exception) {
                // Sin la lista de negocios simplemente no aparece el botón "Editar"
            }
        }
    }

    // ---- Editar datos del lugar (RF-13, RF-14) ----
    fun abrirEdicion() = _acciones.update { it.copy(editando = true) }
    fun cerrarEdicion() = _acciones.update { it.copy(editando = false) }

    fun guardarCambiosLugar(lugarId: Int, cambios: Map<String, String>) {
        viewModelScope.launch {
            try {
                val actualizado = gestion.actualizarLugar(lugarId, cambios)
                _uiState.value = DetalleUiState.Exito(actualizado)
                _acciones.update { it.copy(editando = false, mensaje = "Datos actualizados") }
            } catch (e: Exception) {
                avisar(mensajeDeError(e, "No se pudieron guardar los cambios"))
            }
        }
    }

    // ---- Moderar una reseña (RF-14, CA-08): solo el administrador ----
    fun moderarResena(lugarId: Int, resenaId: Int, ocultar: Boolean) {
        viewModelScope.launch {
            try {
                gestion.moderarResena(resenaId, ocultar)
                val resumen = resenas.obtenerResumen(lugarId)
                _acciones.update {
                    it.copy(resenas = resumen, mensaje = if (ocultar) "Reseña ocultada" else "Reseña publicada")
                }
            } catch (e: Exception) {
                avisar(mensajeDeError(e, "No se pudo moderar la reseña"))
            }
        }
    }

    // ---- Favorito (RF-09) ----
    fun cambiarFavorito(lugarId: Int) {
        if (usuario.value == null) return avisar("Inicia sesión en Perfil para guardar favoritos")
        val eraFavorito = _acciones.value.esFavorito
        viewModelScope.launch {
            try {
                if (eraFavorito) favoritos.quitar(lugarId) else favoritos.agregar(lugarId)
                _acciones.update {
                    it.copy(
                        esFavorito = !eraFavorito,
                        mensaje = if (eraFavorito) "Quitado de favoritos" else "Guardado en favoritos"
                    )
                }
            } catch (e: Exception) {
                avisar(mensajeDeError(e, "No se pudo cambiar el favorito"))
            }
        }
    }

    // ---- Reseñas (RF-10). La validación del formulario se hace antes en la pantalla ----
    fun guardarResena(lugarId: Int, puntuacion: Int, comentario: String) {
        viewModelScope.launch {
            try {
                val resumen = resenas.guardar(lugarId, puntuacion, comentario)
                _acciones.update { it.copy(resenas = resumen, mensaje = "Reseña guardada") }
            } catch (e: Exception) {
                avisar(mensajeDeError(e, "No se pudo guardar la reseña"))
            }
        }
    }

    fun eliminarResena(lugarId: Int, resenaId: Int) {
        viewModelScope.launch {
            try {
                resenas.eliminar(resenaId)
                val resumen = resenas.obtenerResumen(lugarId)
                _acciones.update { it.copy(resenas = resumen, mensaje = "Reseña eliminada") }
            } catch (e: Exception) {
                avisar(mensajeDeError(e, "No se pudo eliminar la reseña"))
            }
        }
    }

    // ---- Agregar a itinerario (RF-08) ----
    fun cargarItinerarios() {
        if (usuario.value == null) return avisar("Inicia sesión en Perfil para usar itinerarios")
        viewModelScope.launch {
            try {
                _acciones.update { it.copy(itinerarios = itinerarios.obtenerItinerarios()) }
            } catch (e: Exception) {
                avisar(mensajeDeError(e, "No se pudieron cargar tus itinerarios"))
            }
        }
    }

    fun cerrarItinerarios() = _acciones.update { it.copy(itinerarios = null) }

    fun agregarAItinerario(itinerario: Itinerario, lugarId: Int) {
        viewModelScope.launch {
            try {
                itinerarios.agregarLugar(itinerario.id, lugarId)
                _acciones.update {
                    it.copy(itinerarios = null, mensaje = "Agregado a \"${itinerario.titulo}\"")
                }
            } catch (e: Exception) {
                _acciones.update {
                    it.copy(itinerarios = null, mensaje = mensajeDeError(e, "No se pudo agregar"))
                }
            }
        }
    }

    fun mensajeMostrado() = _acciones.update { it.copy(mensaje = null) }

    private fun avisar(texto: String) = _acciones.update { it.copy(mensaje = texto) }
}
