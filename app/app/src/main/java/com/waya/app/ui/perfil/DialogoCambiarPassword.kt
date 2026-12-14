package com.waya.app.ui.perfil

import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.waya.app.ui.comun.validarCambioPassword

// RF-01: el usuario cambia su contraseña (por ejemplo, la temporal que le dio el administrador).
@Composable
fun DialogoCambiarPassword(
    errorServidor: String?,
    onGuardar: (actual: String, nueva: String) -> Unit,
    onCerrar: () -> Unit
) {
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Cambiar contraseña") },
        text = {
            Column {
                OutlinedTextField(actual, { actual = it; error = null }, label = { Text("Contraseña actual") },
                    singleLine = true, visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(nueva, { nueva = it; error = null }, label = { Text("Nueva contraseña") },
                    singleLine = true, visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(confirmacion, { confirmacion = it; error = null },
                    label = { Text("Repite la nueva contraseña") },
                    singleLine = true, visualTransformation = PasswordVisualTransformation())
                (error ?: errorServidor)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val problema = validarCambioPassword(actual, nueva, confirmacion)
                if (problema != null) error = problema else onGuardar(actual, nueva)
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}
