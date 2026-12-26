package com.movtery.zalithlauncher.ui.screens.game.elements

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.theme.BlackGlowTheme
import kotlin.math.roundToInt

/** Hile menüsü ayarları: tuş açık mı ve ekrandaki yeri (0..1 oranı) */
private object CheatSettings {
    var enabled by mutableStateOf(false)
        private set
    var position by mutableStateOf(Offset(0.85f, 0.3f))
    private var loaded = false

    private fun prefs(context: Context) =
        context.getSharedPreferences("cheat_menu", Context.MODE_PRIVATE)

    fun init(context: Context) {
        if (loaded) return
        loaded = true
        val p = prefs(context)
        enabled = p.getBoolean("enabled", false)
        position = Offset(p.getFloat("x", 0.85f), p.getFloat("y", 0.3f))
    }

    fun updateEnabled(context: Context, value: Boolean) {
        enabled = value
        prefs(context).edit().putBoolean("enabled", value).apply()
    }

    fun savePosition(context: Context) {
        prefs(context).edit().putFloat("x", position.x).putFloat("y", position.y).apply()
    }
}

/** Launcher menüsündeki "Hile" sekmesi */
@Composable
internal fun CheatCatalogContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { CheatSettings.init(context) }
    val shape = RoundedCornerShape(14.dp)

    Box(modifier = modifier.padding(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, BlackGlowTheme.EdgeColor, shape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.cheat_button_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.cheat_button_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
            Switch(
                checked = CheatSettings.enabled,
                onCheckedChange = { CheatSettings.updateEnabled(context, it) }
            )
        }
    }
}

/** Yüzen yuvarlak tuş ve tıklanınca açılan (şimdilik boş) hile menüsü */
@Composable
internal fun CheatOverlay(hidden: Boolean) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { CheatSettings.init(context) }
    var opened by remember { mutableStateOf(false) }
    val show = CheatSettings.enabled && !hidden
    LaunchedEffect(show) { if (!show) opened = false }
    if (!show) return

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val size = 48.dp
        val maxX: Float
        val maxY: Float
        with(LocalDensity.current) {
            maxX = (maxWidth - size).toPx().coerceAtLeast(1f)
            maxY = (maxHeight - size).toPx().coerceAtLeast(1f)
        }

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (CheatSettings.position.x * maxX).roundToInt(),
                        (CheatSettings.position.y * maxY).roundToInt()
                    )
                }
                .size(size)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
                .border(1.dp, BlackGlowTheme.EdgeColor, CircleShape)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { opened = !opened })
                }
                .pointerInput(maxX, maxY) {
                    detectDragGestures(
                        onDragEnd = { CheatSettings.savePosition(context) },
                        onDragCancel = { CheatSettings.savePosition(context) }
                    ) { change, drag ->
                        change.consume()
                        val p = CheatSettings.position
                        CheatSettings.position = Offset(
                            (p.x + drag.x / maxX).coerceIn(0f, 1f),
                            (p.y + drag.y / maxY).coerceIn(0f, 1f)
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "H", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }

        if (opened) {
            val shape = RoundedCornerShape(21.dp)
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 360.dp)
                    .fillMaxWidth(0.6f)
                    .clip(shape)
                    .background(Color.Black.copy(alpha = 0.75f))
                    .border(1.dp, BlackGlowTheme.EdgeColor, shape)
                    //Menüye dokunuşlar oyuna geçmesin
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = {}
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.cheat_menu_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { opened = false }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        text = "✕",
                        color = Color.White
                    )
                }
                Text(
                    text = stringResource(R.string.cheat_menu_empty),
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        }
    }
}
