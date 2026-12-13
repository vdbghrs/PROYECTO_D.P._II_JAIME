package com.waya.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

object FormaGlobo : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val alturaPiquito = with(density) { 8.dp.toPx() }
        val radio = with(density) { 16.dp.toPx() }
        val altoGlobo = size.height - alturaPiquito
        val globo = Path().apply {
            addRoundRect(RoundRect(0f, 0f, size.width, altoGlobo, CornerRadius(radio, radio)))
        }
        val piquito = Path().apply {
            moveTo(radio, altoGlobo - 2f)
            lineTo(radio * 0.6f, size.height)
            lineTo(radio + alturaPiquito * 1.5f, altoGlobo - 2f)
            close()
        }
        return Outline.Generic(Path.combine(PathOperation.Union, globo, piquito))
    }
}

@Composable
fun BotonGlobo(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = FormaGlobo,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.4f)),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 10.dp, bottom = 18.dp),
        content = content
    )
}