package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.theme.BlackGlowTheme
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

/**
 * Yeni sade ana ekran: siyah zemin, ortada üç kart.
 * Sol: İndirmeler | Orta: Hesap | Sağ: Görünüşler
 * Kartlar yalnızca mevcut ekranlara yönlendirir, kendi iş mantığı taşımaz.
 */
@Composable
fun HomeScreen(
    backStackViewModel: ScreenBackStackViewModel,
    onOpenDownloads: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenAppearance: () -> Unit,
) {
    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeCard(
                    painter = painterResource(R.drawable.ic_download_2_filled),
                    title = stringResource(R.string.home_downloads),
                    onClick = onOpenDownloads
                )
                HomeCard(
                    painter = painterResource(R.drawable.ic_person_filled),
                    title = stringResource(R.string.home_account),
                    subtitle = account?.username,
                    onClick = onOpenAccount
                )
                HomeCard(
                    painter = painterResource(R.drawable.ic_checkroom),
                    title = stringResource(R.string.home_appearance),
                    onClick = onOpenAppearance
                )
            }

            }
        }
    }
}

@Composable
private fun HomeCard(
    painter: Painter,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .width(212.dp)
            .height(188.dp)
            .drawBehind {
                val glowRadius = size.maxDimension * 0.7f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(BlackGlowTheme.GlowColor.copy(alpha = 0.10f), Color.Transparent),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )
            }
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.60f))
            .border(1.dp, BlackGlowTheme.EdgeColor, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            modifier = Modifier.size(54.dp),
            painter = painter,
            contentDescription = null,
            tint = BlackGlowTheme.GlowColor
        )
        Text(
            modifier = Modifier.padding(top = 12.dp),
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = BlackGlowTheme.GlowColor,
            maxLines = 1
        )
        if (!subtitle.isNullOrEmpty()) {
            Text(
                modifier = Modifier.padding(top = 2.dp),
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
