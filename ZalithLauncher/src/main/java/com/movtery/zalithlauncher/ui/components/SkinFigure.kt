package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Skin dosyasından çizilen, önden görünen Minecraft karakteri (hafifçe nefes alır).
 * [skin] boşsa varsayılan renklerle basit bir karakter çizilir.
 */
@Composable
fun SkinFigure(
    skin: ImageBitmap?,
    modifier: Modifier = Modifier,
    unit: Dp = 6.dp,
) {
    val transition = rememberInfiniteTransition(label = "SkinFigure")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing)
        ),
        label = "SkinFigurePhase"
    )

    Canvas(modifier = modifier.size(width = unit * 16, height = unit * 34)) {
        val u = size.width / 16f
        val bob = sin(phase) * 0.25f * u
        val legTop = 34f * u - 12f * u
        val bodyTop = legTop - 12f * u + bob
        val headTop = bodyTop - 8f * u
        val legacy = (skin?.height ?: 64) < 64

        val skinColor = Color(0xFFC69C6D)
        val shirtColor = Color(0xFF00AAAA)
        val pantsColor = Color(0xFF3B3B98)

        fun DrawScope.part(
            sx: Int, sy: Int, sw: Int, sh: Int,
            dx: Float, dy: Float, dw: Float, dh: Float,
            fallback: Color, overlay: Boolean = false,
        ) {
            val img = skin
            if (img != null) {
                drawImage(
                    image = img,
                    srcOffset = IntOffset(sx, sy),
                    srcSize = IntSize(sw, sh),
                    dstOffset = IntOffset(dx.roundToInt(), dy.roundToInt()),
                    dstSize = IntSize(dw.roundToInt(), dh.roundToInt()),
                    filterQuality = FilterQuality.None
                )
            } else if (!overlay) {
                drawRect(color = fallback, topLeft = Offset(dx, dy), size = Size(dw, dh))
            }
        }

        //Bacaklar
        part(4, 20, 4, 12, 4f * u, legTop, 4f * u, 12f * u, pantsColor)
        if (!legacy) part(4, 36, 4, 12, 4f * u, legTop, 4f * u, 12f * u, pantsColor, overlay = true)
        part(if (legacy) 4 else 20, if (legacy) 20 else 52, 4, 12, 8f * u, legTop, 4f * u, 12f * u, pantsColor)
        if (!legacy) part(4, 52, 4, 12, 8f * u, legTop, 4f * u, 12f * u, pantsColor, overlay = true)

        //Gövde
        part(20, 20, 8, 12, 4f * u, bodyTop, 8f * u, 12f * u, shirtColor)
        if (!legacy) part(20, 36, 8, 12, 4f * u, bodyTop, 8f * u, 12f * u, shirtColor, overlay = true)

        //Kollar
        part(44, 20, 4, 12, 0f, bodyTop, 4f * u, 12f * u, skinColor)
        if (!legacy) part(44, 36, 4, 12, 0f, bodyTop, 4f * u, 12f * u, skinColor, overlay = true)
        part(if (legacy) 44 else 36, if (legacy) 20 else 52, 4, 12, 12f * u, bodyTop, 4f * u, 12f * u, skinColor)
        if (!legacy) part(52, 52, 4, 12, 12f * u, bodyTop, 4f * u, 12f * u, skinColor, overlay = true)

        //Kafa
        part(8, 8, 8, 8, 4f * u, headTop, 8f * u, 8f * u, skinColor)
        part(40, 8, 8, 8, 4f * u, headTop, 8f * u, 8f * u, skinColor, overlay = true)
    }
}
