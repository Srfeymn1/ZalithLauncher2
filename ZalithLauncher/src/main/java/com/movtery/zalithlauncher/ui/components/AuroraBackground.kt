package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/** Hareketli ışık lekesi: renk, yörünge fazı, hız ve boyut oranı */
private class AuroraBlob(
    val color: Color,
    val phaseX: Float,
    val phaseY: Float,
    val speedX: Int,
    val speedY: Int,
    val radiusFraction: Float,
)

private val AuroraBlobs = listOf(
    AuroraBlob(Color(0xFF3B6CFF), 0.00f, 0.10f, 1, 2, 0.55f), //mavi
    AuroraBlob(Color(0xFF9B5CFF), 0.30f, 0.55f, 2, 1, 0.50f), //mor
    AuroraBlob(Color(0xFFFF5CAE), 0.60f, 0.25f, 1, 1, 0.45f), //pembe
    AuroraBlob(Color(0xFFBFD4FF), 0.85f, 0.80f, 2, 2, 0.35f), //beyaz/açık mavi
    AuroraBlob(Color(0xFF5C8DFF), 0.45f, 0.95f, 1, 3, 0.40f), //ikinci mavi
)

/**
 * Koyu zemin üzerinde mavi, mor, pembe ve beyaz ışık lekelerinin yavaşça birbirine karışarak
 * hareket ettiği, yarı saydam görünümlü arka plan.
 */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "AuroraBackground")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "AuroraProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        //Derin koyu zemin
        drawRect(color = Color(0xFF05060F))

        val radiusBase = max(size.width, size.height)
        AuroraBlobs.forEach { blob ->
            val angleX = ((progress * blob.speedX) + blob.phaseX) * 2f * PI.toFloat()
            val angleY = ((progress * blob.speedY) + blob.phaseY) * 2f * PI.toFloat()
            val center = Offset(
                x = size.width * (0.5f + 0.42f * cos(angleX)),
                y = size.height * (0.5f + 0.42f * sin(angleY))
            )
            val radius = radiusBase * blob.radiusFraction
            //Toplamalı karıştırma: renkler üst üste binince birbirine karışır
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(blob.color.copy(alpha = 0.55f), Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center,
                blendMode = BlendMode.Plus
            )
        }
    }
}
