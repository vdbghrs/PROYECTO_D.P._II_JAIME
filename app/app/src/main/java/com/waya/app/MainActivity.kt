package com.waya.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.waya.app.ui.navegacion.WayaApp
import com.waya.app.ui.theme.WayaTheme
import dagger.hilt.android.AndroidEntryPoint

// Punto de entrada de la app: aplica el tema y abre la estructura principal.
// La navegación entre pantallas está en ui/navegacion/WayaApp.kt
// @AndroidEntryPoint: permite que Hilt entregue los ViewModel a las pantallas de esta Activity
@AndroidEntryPoint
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
