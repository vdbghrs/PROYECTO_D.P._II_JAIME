package com.waya.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.waya.app.data.lugaresDePrueba
import com.waya.app.ui.theme.WayaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WayaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Bienvenida(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// Pantalla de bienvenida: el nombre de la app y una frase debajo
@Composable
fun Bienvenida(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Waya",
            style = MaterialTheme.typography.displayMedium
        )
        Text(
            text = "Descubre Puno a tu ritmo",
            style = MaterialTheme.typography.bodyLarge
        )
        // Muestra cuántos lugares hay en la lista de prueba
        Text(
            text = "${lugaresDePrueba.size} lugares para descubrir",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BienvenidaPreview() {
    WayaTheme {
        Bienvenida()
    }
}