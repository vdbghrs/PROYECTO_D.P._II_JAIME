package com.waya.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.waya.app.R

// Fondo con una foto real de Puno: Islas de los Uros (lago Titicaca).
// Foto: W. Bulach, Wikimedia Commons, licencia CC BY-SA 4.0.
// alpha = 0.45f la hace transparente para que el texto se lea bien.
@Composable
fun Modifier.fondoFotoPuno(): Modifier = this.paint(
    painter = painterResource(R.drawable.fondo_puno),
    sizeToIntrinsics = false,
    contentScale = ContentScale.Crop,
    alpha = 0.45f
)