package com.waya.app.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waya.app.data.model.Resena
import com.waya.app.data.model.ResumenResenas
import com.waya.app.ui.comun.validarResena
import com.waya.app.ui.theme.WayaTheme

// Sección de reseñas de la ficha (RF-10, RF-11).
// Muestra el promedio, el formulario (si hay sesión) y la lista de reseñas.
@Composable
fun SeccionResenas(
    resumen: ResumenResenas?,
    error: String?,
    haySesion: Boolean,
    onGuardar: (puntuacion: Int, comentario: String) -> Unit,
    onEliminar: (resenaId: Int) -> Unit,
    esAdmin: Boolean = false,
    onModerar: (resenaId: Int, ocultar: Boolean) -> Unit = { _, _ -> }
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider()
        Text("Reseñas", style = MaterialTheme.typography.titleLarge)

        when {
            error != null -> Text(error)
            resumen == null -> Text("Cargando reseñas…")
            else -> {
                // RF-11: promedio calculado por el backend (solo reseñas publicadas)
                Text(
                    text = resumen.promedio?.let { "★ $it de 5 · ${resumen.total} " +
                        (if (resumen.total == 1) "reseña" else "reseñas") }
                        ?: "Todavía no hay reseñas. ¡Sé el primero!",
                    style = MaterialTheme.typography.titleMedium
                )

                val mia = resumen.resenas.find { it.esMia }
                if (haySesion) {
                    // Se reinicia el formulario cuando cambia la reseña propia
                    FormularioResena(mia, onGuardar)
                } else {
                    Text(
                        "Inicia sesión en Perfil para dejar tu reseña.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                resumen.resenas.forEach { resena ->
                    TarjetaResena(
                        resena,
                        esAdmin = esAdmin,
                        onEliminar = { onEliminar(resena.id) },
                        onModerar = { ocultar -> onModerar(resena.id, ocultar) }
                    )
                }
            }
        }
    }
}

// Formulario: estrellas de 1 a 5 y comentario. Valida antes de enviar.
@Composable
private fun FormularioResena(
    mia: Resena?,
    onGuardar: (Int, String) -> Unit
) {
    var puntuacion by remember { mutableIntStateOf(mia?.puntuacion ?: 0) }
    var comentario by remember { mutableStateOf(mia?.comentario.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    // Si llega la reseña guardada, el formulario la muestra
    LaunchedEffect(mia) {
        puntuacion = mia?.puntuacion ?: 0
        comentario = mia?.comentario.orEmpty()
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(
                if (mia == null) "Tu reseña" else "Editar tu reseña",
                style = MaterialTheme.typography.labelLarge
            )
            Row {
                (1..5).forEach { n ->
                    IconButton(onClick = { puntuacion = n; error = null }) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = "$n estrellas",
                            tint = if (n <= puntuacion) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
            OutlinedTextField(
                value = comentario,
                onValueChange = { comentario = it; error = null },
                label = { Text("Comentario") },
                modifier = Modifier.fillMaxWidth()
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = {
                    val problema = validarResena(puntuacion, comentario)
                    if (problema != null) error = problema else onGuardar(puntuacion, comentario)
                },
                modifier = Modifier.padding(top = 8.dp)
            ) { Text(if (mia == null) "Publicar reseña" else "Actualizar reseña") }
        }
    }
}

@Composable
private fun TarjetaResena(
    resena: Resena,
    esAdmin: Boolean,
    onEliminar: () -> Unit,
    onModerar: (ocultar: Boolean) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${"★".repeat(resena.puntuacion)}${"☆".repeat(5 - resena.puntuacion)}  ${resena.autor}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f)
            )
            Text(resena.fecha, style = MaterialTheme.typography.bodySmall)
        }
        Text(resena.comentario, style = MaterialTheme.typography.bodyMedium)
        if (resena.estado == "oculta") {
            Text(
                if (esAdmin) "Oculta por moderación: el público no la ve"
                else "Oculta por moderación: solo tú la ves",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        Row {
            if (resena.esMia) {
                TextButton(onClick = onEliminar) { Text("Eliminar mi reseña") }
            }
            // RF-14 / CA-08: el administrador oculta o vuelve a publicar
            if (esAdmin) {
                val oculta = resena.estado == "oculta"
                TextButton(onClick = { onModerar(!oculta) }) {
                    Text(if (oculta) "Volver a publicar" else "Ocultar reseña")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SeccionResenasPreview() {
    WayaTheme {
        SeccionResenas(
            resumen = ResumenResenas(
                promedio = 4.5,
                total = 2,
                resenas = listOf(
                    Resena(1, 5, "Muy bonito, ir temprano.", "publicada", "Ana", "13/12/2026", false),
                    Resena(2, 4, "Vale la pena.", "publicada", "Turista Demo", "13/12/2026", true)
                )
            ),
            error = null,
            haySesion = true,
            onGuardar = { _, _ -> },
            onEliminar = {}
        )
    }
}
