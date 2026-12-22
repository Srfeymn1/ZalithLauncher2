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
 * Belirsiz süreli "yükleniyor" göstergesi: parlayan beyaz toplar ortak bir merkez etrafında döner.
 * Boyut, bileşenin gerçek alanından hesaplanır; küçük veya büyük alanlarda orantılı çizilir.
 * Eski dalgalı çubuk, dönen halka ve LoadingIndicator göstergelerinin yerine kullanılır.
 */
@Composable
fun LoadingBalls(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    ballCount: Int = 3,
    periodMillis: Int = 1500,
) {
    val transition = rememberInfiniteTransition(label = "LoadingBalls")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = periodMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "LoadingBallsAngle"
    )

    Canvas(modifier = modifier.size(size)) {
        val side = this.size.minDimension
        val orbitPx = side * 0.30f
        val ballPx = side * 0.10f
        val glowPx = ballPx * 2.4f
        val step = 360.0 / ballCount

        for (i in 0 until ballCount) {
            val radians = Math.toRadians(angle + i * step)
            val pos = Offset(
                x = center.x + (orbitPx * cos(radians)).toFloat(),
                y = center.y + (orbitPx * sin(radians)).toFloat()
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                    center = pos,
                    radius = glowPx
                ),
                radius = glowPx,
                center = pos
            )
            drawCircle(color = Color.White, radius = ballPx, center = pos)
        }
    }
}
