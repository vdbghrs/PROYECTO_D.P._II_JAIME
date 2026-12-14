package com.waya.app.ui.itinerarios

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.waya.app.ui.comun.validarItinerario

// Diálogo para crear o editar un itinerario: título y fecha (opcional).
// Valida antes de aceptar y muestra el error debajo de los campos.
@Composable
fun DialogoItinerario(
    tituloDialogo: String,
    tituloInicial: String = "",
    fechaInicial: String = "",
    onAceptar: (titulo: String, fecha: String) -> Unit,
    onCancelar: () -> Unit
) {
    var titulo by remember { mutableStateOf(tituloInicial) }
    var fecha by remember { mutableStateOf(fechaInicial) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(tituloDialogo) },
        text = {
            Column {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it; error = null },
                    label = { Text("Título, p. ej. Día 1 en Puno") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it; error = null },
                    label = { Text("Fecha (opcional) AAAA-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val problema = validarItinerario(titulo, fecha)
                if (problema != null) error = problema else onAceptar(titulo, fecha)
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
