package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.theme.BlackGlowTheme

private val PlayGreen = Color(0xFF2EA44F)
private val BarShape = RoundedCornerShape(16.dp)

/**
 * Ana ekranın altında, tam ortada duran ince dikdörtgen gezinme çubuğu.
 *
 * Soldan sağa: Sürümler | OYNA | Sürüm ayarları (Launcher ayarları sağ üst köşededir)
 *
 * Çubuk yalnızca yönlendirme yapar. Her tuşun işlevi, çağıran tarafın verdiği
 * mevcut ekran ve başlatma akışlarına bağlıdır.
 */
@Composable
fun GlowBottomBar(
    onVersions: () -> Unit,
    onPlay: () -> Unit,
    onVersionSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(50.dp)
            .glowEdge()
            .clip(BarShape)
            .background(Color.Black.copy(alpha = 0.60f))
            .border(1.dp, BlackGlowTheme.EdgeColor, BarShape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlowIconButton(
            painter = painterResource(R.drawable.ic_dashboard_outlined),
            contentDescription = stringResource(R.string.page_title_version_list),
            onClick = onVersions
        )
        PlayButton(onClick = onPlay)
        GlowIconButton(
            painter = painterResource(R.drawable.ic_tune),
            contentDescription = stringResource(R.string.versions_manage_settings),
            onClick = onVersionSettings
        )
    }
}

/** Beyaz, parlıyormuş gibi görünen yuvarlak ikon tuşu */
@Composable
fun GlowIconButton(
    painter: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .drawBehind {
                val glowRadius = size.minDimension * 0.75f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(BlackGlowTheme.GlowColor.copy(alpha = 0.22f), Color.Transparent),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )
            }
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            painter = painter,
            contentDescription = contentDescription,
            tint = BlackGlowTheme.GlowColor
        )
    }
}

/** Yeşil arka planlı, yalnızca yazıdan oluşan OYNA tuşu */
@Composable
internal fun PlayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .height(38.dp)
            .widthIn(min = 104.dp)
            .drawBehind {
                val glowRadius = size.maxDimension * 0.8f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(PlayGreen.copy(alpha = 0.35f), Color.Transparent),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )
            }
            .clip(shape)
            .background(PlayGreen)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.nav_play),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1
        )
    }
}

/** Çubuğun dış kenarında yumuşak beyaz bir ışıma çizer */
private fun Modifier.glowEdge(): Modifier = this.drawBehind {
    val radius = CornerRadius(16.dp.toPx())
    val widths = listOf(14.dp, 9.dp, 5.dp, 2.dp)
    val alphas = listOf(0.03f, 0.05f, 0.08f, 0.12f)
    widths.forEachIndexed { index, width ->
        drawRoundRect(
            color = Color.White.copy(alpha = alphas[index]),
            cornerRadius = radius,
            style = Stroke(width = width.toPx())
        )
    }
}
