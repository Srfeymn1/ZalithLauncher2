package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.theme.BlackGlowTheme

/** Kenar çubuğunun ekranın hangi kenarında duracağı */
enum class SideBarEdge { Left, Right }

/**
 * Ekranın bir kenarında duran, normalde kapalı çubuk.
 * Kapalıyken yalnızca yarı saydam ince bir çizgi görünür; çizgiye dokununca çubuk açılır.
 * Çubuğun dışına dokunmak ya da [content] içinden `collapse()` çağırmak onu tekrar kapatır.
 */
@Composable
fun BoxScope.EdgeSideBar(
    side: SideBarEdge,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(collapse: () -> Unit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val isLeft = side == SideBarEdge.Left
    val alignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd

    //Açıkken çubuğun dışına dokunmak kapatır
    if (expanded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { expanded = false } }
        )
    }

    //Kapalı hal: yarı saydam ince çizgi (dokunma alanı çizgiden geniştir)
    AnimatedVisibility(
        modifier = modifier.align(alignment),
        visible = !expanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .width(32.dp)
                .height(140.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { expanded = true },
            contentAlignment = alignment
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(80.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.35f))
            )
        }
    }

    //Açık hal: kenardan kayarak gelen cam görünümlü çubuk
    AnimatedVisibility(
        modifier = modifier.align(alignment),
        visible = expanded,
        enter = slideInHorizontally { if (isLeft) -it else it } + fadeIn(),
        exit = slideOutHorizontally { if (isLeft) -it else it } + fadeOut()
    ) {
        val shape = RoundedCornerShape(20.dp)
        Column(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .clip(shape)
                .background(Color.Black.copy(alpha = 0.55f))
                .border(1.dp, BlackGlowTheme.EdgeColor, shape)
                //Çubuğun üstüne dokunmak dışarı dokunma sayılmaz
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(all = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            content { expanded = false }
        }
    }
}
