package com.waya.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.waya.app.ui.navegacion.WayaApp
import com.waya.app.ui.theme.WayaTheme

// Punto de entrada de la app: aplica el tema y abre la estructura principal.
// La navegación entre pantallas está en ui/navegacion/WayaApp.kt
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WayaTheme {
                WayaApp()
            }
        }
    }
}
