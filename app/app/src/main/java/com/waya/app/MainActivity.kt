package com.waya.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.waya.app.ui.bienvenida.BienvenidaScreen
import com.waya.app.ui.detalle.DetalleScreen
import com.waya.app.ui.lugares.LugaresScreen
import com.waya.app.ui.theme.WayaTheme

// Punto de entrada de la app: aplica el tema y decide qué pantalla mostrar.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WayaTheme {
                // Cambio simple entre pantallas.
                // En el Paso 5 se reemplaza por Navigation Compose.
                var mostrarLugares by rememberSaveable { mutableStateOf(false) }
                var lugarSeleccionado by rememberSaveable { mutableStateOf<Int?>(null) }

                // Botón "atrás" del celular: detalle -> lista -> bienvenida
                BackHandler(enabled = lugarSeleccionado != null) { lugarSeleccionado = null }
                BackHandler(enabled = lugarSeleccionado == null && mostrarLugares) {
                    mostrarLugares = false
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    val id = lugarSeleccionado
                    when {
                        id != null -> DetalleScreen(
                            lugarId = id,
                            onVolver = { lugarSeleccionado = null },
                            modifier = modifier
                        )

                        mostrarLugares -> LugaresScreen(
                            onLugarClick = { lugarSeleccionado = it },
                            modifier = modifier
                        )

                        else -> BienvenidaScreen(
                            onExplorar = { mostrarLugares = true },
                            modifier = modifier
                        )
                    }
                }
            }
        }
    }
}
