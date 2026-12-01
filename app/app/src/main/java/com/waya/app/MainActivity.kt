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
import com.waya.app.ui.lugares.LugaresScreen
import com.waya.app.ui.theme.WayaTheme

// Punto de entrada de la app: aplica el tema y decide qué pantalla mostrar.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WayaTheme {
                // Cambio simple entre dos pantallas.
                // En el Paso 5 se reemplaza por Navigation Compose.
                var mostrarLugares by rememberSaveable { mutableStateOf(false) }

                // El botón "atrás" del celular vuelve a la bienvenida
                BackHandler(enabled = mostrarLugares) { mostrarLugares = false }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    if (mostrarLugares) {
                        LugaresScreen(modifier = modifier)
                    } else {
                        BienvenidaScreen(
                            onExplorar = { mostrarLugares = true },
                            modifier = modifier
                        )
                    }
                }
            }
        }
    }
}
