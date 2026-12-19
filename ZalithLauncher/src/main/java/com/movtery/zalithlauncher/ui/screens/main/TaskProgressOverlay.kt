package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.theme.BlackGlowTheme
import com.movtery.zalithlauncher.utils.file.formatFileSize

/**
 * İndirme/kurulum çalışırken ekranın ortasında beliren yuvarlak yükleme ekranı.
 *
 * - Yuvarlağın etrafında ilerleme halkası döner (ilerleme bilinmiyorsa sürekli döner)
 * - Ortada yalnızca o an çalışan (ilk) görevin adı, yüzdesi ve hızı yazar
 * - Kullanıcı kapatamaz: geri tuşu ve boş alana dokunuşlar yutulur, görev bitince kendiliğinden kaybolur
 */
@Composable
fun TaskProgressOverlay(modifier: Modifier = Modifier) {
    val tasks by TaskSystem.tasksFlow.collectAsStateWithLifecycle()
    val task = tasks.firstOrNull() ?: return

    val progress by task.progress.collectAsStateWithLifecycle()
    val message by task.message.collectAsStateWithLifecycle()
    val rateBytesPerSec by task.rateBytesPerSec.collectAsStateWithLifecycle()

    //Geri tuşu bu ekranı kapatmaz
    BackHandler(enabled = true) { }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            //Arkadaki ekrana dokunuşlar geçmez
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(250.dp),
            contentAlignment = Alignment.Center
        ) {
            //Yuvarlak zemin
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(all = 12.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.88f))
                    .border(1.dp, BlackGlowTheme.EdgeColor, CircleShape)
            )

            //Yuvarlağın etrafında dönen/dolan halka
            if (progress < 0f) {
                CircularProgressIndicator(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White,
                    strokeWidth = 7.dp,
                    trackColor = Color.White.copy(alpha = 0.12f),
                    strokeCap = StrokeCap.Round
                )
            } else {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White,
                    strokeWidth = 7.dp,
                    trackColor = Color.White.copy(alpha = 0.12f),
                    strokeCap = StrokeCap.Round
                )
            }

            //Ortada: yalnızca şu an indirilen şey
            Column(
                modifier = Modifier.padding(horizontal = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
            ) {
                message?.let { text ->
                    AndroidStringText(
                        text = text,
                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (progress >= 0f) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                rateBytesPerSec?.let { bytes ->
                    val rateText = remember(bytes) { "${formatFileSize(bytes)}/s" }
                    Text(
                        text = rateText,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

/**
 * İndirme/kurulum sırasında sağ altta duran küçük yükleme çubuğu (engelleyici değil).
 * Çubuğun üstünde yalnızca o an çalışan (ilk) görevin adı küçük yazıyla görünür.
 */
@Composable
fun TaskProgressStrip(modifier: Modifier = Modifier) {
    val tasks by TaskSystem.tasksFlow.collectAsStateWithLifecycle()
    val task = tasks.firstOrNull() ?: return

    val progress by task.progress.collectAsStateWithLifecycle()
    val message by task.message.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .padding(end = 16.dp, bottom = 10.dp)
            .width(240.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        message?.let { text ->
            AndroidStringText(
                modifier = Modifier.fillMaxWidth(),
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.85f),
                    shadow = Shadow(color = Color.Black, offset = Offset(1f, 1f), blurRadius = 3f)
                ),
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val barModifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(RoundedCornerShape(2.dp))
        if (progress < 0f) {
            LinearProgressIndicator(
                modifier = barModifier,
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.15f)
            )
        } else {
            LinearProgressIndicator(
                progress = { progress },
                modifier = barModifier,
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.15f)
            )
        }
    }
}
