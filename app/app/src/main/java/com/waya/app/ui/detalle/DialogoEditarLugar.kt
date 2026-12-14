package com.waya.app.ui.detalle

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.waya.app.data.model.Lugar
import com.waya.app.data.model.TipoLugar
import com.waya.app.ui.comun.validarDatosLugar

// RF-13 / RF-14: el responsable edita los datos operativos de SU negocio
// (descripción, dirección, horario, teléfono, recomendaciones).
// El administrador además puede cambiar nombre y categoría (mantiene el catálogo).
// Solo se envían al backend los campos que cambiaron.
@Composable
fun DialogoEditarLugar(
    lugar: Lugar,
    esAdmin: Boolean,
    onGuardar: (cambios: Map<String, String>) -> Unit,
    onCerrar: () -> Unit
) {
    // Cada campo: clave que espera el backend, texto visible y valor actual
    val originales = buildList {
        if (esAdmin) {
            add(Triple("nombre", "Nombre", lugar.nombre))
            add(Triple("categoria", "Categoría", lugar.categoria))
        }
        add(Triple("descripcion", "Descripción", lugar.descripcion))
        // Atractivos: recomendaciones. Negocios: dirección, horario y teléfono (PDF, módulos 2 y 3)
        if (lugar.tipo == TipoLugar.ATRACTIVO || lugar.recomendaciones != null) {
            add(Triple("recomendaciones", "Recomendaciones", lugar.recomendaciones.orEmpty()))
        }
        if (lugar.tipo == TipoLugar.NEGOCIO || lugar.direccion != null) {
            add(Triple("direccion", "Dirección", lugar.direccion.orEmpty()))
            add(Triple("horario", "Horario", lugar.horario.orEmpty()))
            add(Triple("telefono", "Teléfono", lugar.telefono.orEmpty()))
        }
    }
    var valores by remember(lugar.id) { mutableStateOf(originales.associate { it.first to it.third }) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Editar datos del lugar") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                originales.forEach { (clave, etiqueta, _) ->
                    OutlinedTextField(
                        value = valores[clave].orEmpty(),
                        onValueChange = { nuevo -> valores = valores + (clave to nuevo); error = null },
                        label = { Text(etiqueta) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // Solo lo que cambió
                val cambios = originales
                    .filter { (clave, _, original) -> valores[clave].orEmpty().trim() != original.trim() }
                    .associate { (clave, _, _) -> clave to valores[clave].orEmpty().trim() }
                val problema = if (cambios.isEmpty()) "No cambiaste ningún dato" else validarDatosLugar(cambios)
                if (problema != null) error = problema else onGuardar(cambios)
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}
