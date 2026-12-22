package com.movtery.zalithlauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.movtery.zalithlauncher.ui.components.OrbitBallsLoader

/**
 * Yükleme ekranı: siyah zemin, ortada merkez etrafında dönen 3 parlak beyaz top.
 */
@Composable
fun EmptyLoadingScreen(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        OrbitBallsLoader()
    }
}
