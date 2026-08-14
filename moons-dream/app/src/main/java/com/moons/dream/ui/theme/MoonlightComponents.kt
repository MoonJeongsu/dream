package com.moons.dream.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val stars = listOf(
    0.08f to 0.12f,
    0.22f to 0.28f,
    0.39f to 0.08f,
    0.57f to 0.19f,
    0.78f to 0.10f,
    0.91f to 0.31f,
    0.15f to 0.57f,
    0.72f to 0.63f,
    0.88f to 0.82f,
    0.31f to 0.88f,
)

@Composable
fun MoonlightBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Midnight, DeepIndigo, Midnight),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Lavender.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.78f, size.height * 0.08f),
                    radius = size.width * 0.62f,
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width * 0.78f, size.height * 0.08f),
            )
            stars.forEachIndexed { index, (x, y) ->
                drawCircle(
                    color = MoonSilver.copy(alpha = if (index % 3 == 0) 0.72f else 0.38f),
                    radius = if (index % 3 == 0) 1.8.dp.toPx() else 1.dp.toPx(),
                    center = Offset(size.width * x, size.height * y),
                )
            }
        }
        content()
    }
}

@Composable
fun MoonlightHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CrescentMoon(modifier = Modifier.size(50.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MoonSilver,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Mist,
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Glass.copy(alpha = 0.92f),
            contentColor = MoonSilver,
        ),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(MoonGlow.copy(alpha = 0.35f), Color.Transparent),
            ),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        content()
    }
}

@Composable
fun CrescentMoon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawMoon()
    }
}

@Composable
fun moonlightTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MoonSilver,
    unfocusedTextColor = MoonSilver,
    focusedLabelColor = MoonGlow,
    unfocusedLabelColor = Mist,
    focusedPlaceholderColor = Mist.copy(alpha = 0.75f),
    unfocusedPlaceholderColor = Mist.copy(alpha = 0.75f),
    focusedBorderColor = MoonGlow,
    unfocusedBorderColor = Mist.copy(alpha = 0.45f),
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
    cursorColor = MoonGlow,
    focusedLeadingIconColor = MoonGlow,
    unfocusedLeadingIconColor = Mist,
)

private fun DrawScope.drawMoon() {
    val radius = size.minDimension * 0.42f
    val center = Offset(size.width * 0.48f, size.height * 0.5f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, MoonGlow),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
    drawCircle(
        color = DeepIndigo,
        radius = radius * 0.92f,
        center = Offset(center.x + radius * 0.48f, center.y - radius * 0.16f),
    )
    drawCircle(
        color = Color.White,
        radius = 1.8.dp.toPx(),
        center = Offset(size.width * 0.82f, size.height * 0.24f),
    )
}
