package com.waya.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.waya.app.ui.bienvenida.BienvenidaScreen
import com.waya.app.ui.theme.WayaTheme

// Punto de entrada de la app: solo aplica el tema y muestra la primera pantalla.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WayaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BienvenidaScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
