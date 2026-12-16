package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Yükleme göstergesi: parlayan [ballCount] adet beyaz top, ortak bir merkez etrafında döner.
 * Sadece çizim yapar, herhangi bir durum veya ağ işlemi tutmaz.
 */
@Composable
fun OrbitBallsLoader(
    modifier: Modifier = Modifier,
    ballCount: Int = 3,
    ballRadius: Dp = 9.dp,
    orbitRadius: Dp = 30.dp,
    periodMillis: Int = 1500,
) {
    val transition = rememberInfiniteTransition(label = "OrbitBallsLoader")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = periodMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "OrbitAngle"
    )

    //Işıma payı dahil, topların dışarı taşmayacağı kadar alan
    val boxSize = orbitRadius * 2 + ballRadius * 2 + 24.dp

    Canvas(modifier = modifier.size(boxSize)) {
        val orbitPx = orbitRadius.toPx()
        val ballPx = ballRadius.toPx()
        val glowPx = ballPx * 2.4f
        val step = 360.0 / ballCount

        for (i in 0 until ballCount) {
            val radians = Math.toRadians(angle + i * step)
            val pos = Offset(
                x = center.x + (orbitPx * cos(radians)).toFloat(),
                y = center.y + (orbitPx * sin(radians)).toFloat()
            )
            //Dış ışıma
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                    center = pos,
                    radius = glowPx
                ),
                radius = glowPx,
                center = pos
            )
            //Top
            drawCircle(
                color = Color.White,
                radius = ballPx,
                center = pos
            )
        }
    }
}
