package com.waya.app.ui.lugares

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.waya.app.data.local.lugaresDePrueba
import com.waya.app.data.model.Lugar
import com.waya.app.data.model.TipoLugar
import com.waya.app.ui.theme.WayaTheme

// Pantalla conectada al ViewModel: lee el estado y se lo pasa al contenido.
@Composable
fun LugaresScreen(
    onLugarClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LugaresViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    LugaresContenido(
        estado = estado,
        onReintentar = viewModel::cargarLugares,
        onLugarClick = onLugarClick,
        onTexto = viewModel::cambiarTexto,
        onTipo = viewModel::cambiarTipo,
        onCategoria = viewModel::cambiarCategoria,
        onLimpiar = viewModel::limpiarFiltros,
        modifier = modifier
    )
}

// Solo dibuja según el estado.
@Composable
fun LugaresContenido(
    estado: LugaresUiState,
    onReintentar: () -> Unit,
    onLugarClick: (Int) -> Unit,
    onTexto: (String) -> Unit,
    onTipo: (TipoLugar?) -> Unit,
    onCategoria: (String?) -> Unit,
    onLimpiar: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (estado) {
        is LugaresUiState.Cargando -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }

        is LugaresUiState.Vacio -> Box(modifier.fillMaxSize(), Alignment.Center) {
            Text("Aún no hay lugares registrados")
        }

        is LugaresUiState.Error -> Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(estado.mensaje)
            Button(onClick = onReintentar) { Text("Reintentar") }
        }

        is LugaresUiState.Exito -> Column(modifier.fillMaxSize()) {
            // Los filtros quedan fijos arriba; solo la lista se desplaza
            PanelFiltros(
                estado = estado,
                onTexto = onTexto,
                onTipo = onTipo,
                onCategoria = onCategoria
            )
            if (estado.lugares.isEmpty()) {
                SinResultados(onLimpiar = onLimpiar)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // LazyColumn solo dibuja las tarjetas que se ven en pantalla
                    items(estado.lugares, key = { it.id }) { lugar ->
                        LugarCard(lugar = lugar, onClick = { onLugarClick(lugar.id) })
                    }
                }
            }
        }
    }
}

// Título, buscador y filtros por tipo y categoría (RF-04).
@Composable
fun PanelFiltros(
    estado: LugaresUiState.Exito,
    onTexto: (String) -> Unit,
    onTipo: (TipoLugar?) -> Unit,
    onCategoria: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtros = estado.filtros

    Column(modifier = modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)) {
        Text(text = "Lugares de Puno", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = filtros.texto,
            onValueChange = onTexto,
            label = { Text("Buscar lugar, categoría o distrito") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (filtros.texto.isNotEmpty()) {
                    IconButton(onClick = { onTexto("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Borrar búsqueda")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Filtro por tipo: Todos, Atractivo o Negocio
        FilaDeChips {
            Chip("Todos", filtros.tipo == null) { onTipo(null) }
            TipoLugar.entries.forEach { tipo ->
                Chip(tipo.etiqueta, filtros.tipo == tipo) { onTipo(tipo) }
            }
        }

        // Filtro por categoría: tocar la categoría elegida la quita
        FilaDeChips {
            estado.categorias.forEach { categoria ->
                val elegida = filtros.categoria == categoria
                Chip(categoria, elegida) { onCategoria(if (elegida) null else categoria) }
            }
        }

        val cantidad = estado.lugares.size
        Text(
            text = if (cantidad == 1) "1 resultado" else "$cantidad resultados",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// Fila que se desliza a los costados si los chips no entran en la pantalla.
@Composable
private fun FilaDeChips(contenido: @Composable () -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) { contenido() }
}

@Composable
private fun Chip(texto: String, elegido: Boolean, onClick: () -> Unit) {
    FilterChip(selected = elegido, onClick = onClick, label = { Text(texto) })
}

// Hay lugares, pero ninguno coincide con la búsqueda.
// Va arriba, no al centro, para que el teclado no tape el botón.
@Composable
private fun SinResultados(onLimpiar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Ningún lugar coincide con tu búsqueda")
        Button(onClick = onLimpiar) { Text("Limpiar filtros") }
    }
}

// Tarjeta de un lugar: nombre, tipo, categoría, distrito y calificación.
// Al tocarla se abre el detalle.
@Composable
fun LugarCard(lugar: Lugar, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = lugar.nombre,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${lugar.tipo.etiqueta} · ${lugar.categoria} · ${lugar.distrito}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "★ ${lugar.calificacion}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LugaresExitoPreview() {
    WayaTheme {
        LugaresContenido(
            estado = LugaresUiState.Exito(
                lugares = lugaresDePrueba,
                categorias = categoriasDe(lugaresDePrueba, tipo = null)
            ),
            onReintentar = {},
            onLugarClick = {},
            onTexto = {},
            onTipo = {},
            onCategoria = {},
            onLimpiar = {}
        )
    }
}
