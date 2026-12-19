package com.movtery.zalithlauncher.ui.screens.content

import android.graphics.BitmapFactory
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.SideBarEdge
import com.movtery.zalithlauncher.ui.components.EdgeSideBar
import com.movtery.zalithlauncher.ui.components.GlowIconButton
import com.movtery.zalithlauncher.ui.components.PlayButton
import com.movtery.zalithlauncher.ui.components.SkinFigure
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Yeni ana ekran: ortada Minecraft karakteri, altında kıyafet (skin) ikonu.
 * - Karaktere dokunmak hesap ekranını açar (hesap yoksa doğrudan giriş menüsü)
 * - Kıyafet ikonu skin/pelerin ekranını açar
 * - Sol kenarda (normalde kapalı çubuk): İndirmeler
 * - Sağ kenarda (normalde kapalı çubuk): Sürümler, Oyna, Sürüm ayarları
 * Tüm tuşlar yalnızca mevcut ekranlara ve başlatma akışına yönlendirir.
 */
@Composable
fun HomeScreen(
    backStackViewModel: ScreenBackStackViewModel,
    onOpenDownloads: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenAppearance: () -> Unit,
    onVersions: () -> Unit,
    onPlay: () -> Unit,
    onVersionSettings: () -> Unit,
) {
    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
            //Skin dosyası değişince (lastModified) yeniden yüklenir
            val skinFile = account?.getSkinFile()
            val skin by produceState<ImageBitmap?>(null, account?.uniqueUUID, skinFile?.lastModified()) {
                value = withContext(Dispatchers.IO) {
                    skinFile?.takeIf { it.exists() }?.let { file ->
                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                    }
                }
            }

            //Ortada karakter ve altında kıyafet ikonu
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SkinFigure(
                    modifier = Modifier.clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = onOpenAccount
                    ),
                    skin = skin
                )
                GlowIconButton(
                    painter = painterResource(R.drawable.ic_checkroom),
                    contentDescription = stringResource(R.string.account_wardrobe),
                    onClick = onOpenAppearance
                )
            }

            //Sol kenar: İndirmeler
            EdgeSideBar(side = SideBarEdge.Left) { collapse ->
                GlowIconButton(
                    painter = painterResource(R.drawable.ic_download_2_filled),
                    contentDescription = stringResource(R.string.home_downloads),
                    onClick = {
                        collapse()
                        onOpenDownloads()
                    }
                )
            }

            //Sağ kenar: Sürümler, Oyna, Sürüm ayarları
            EdgeSideBar(side = SideBarEdge.Right) { collapse ->
                GlowIconButton(
                    painter = painterResource(R.drawable.ic_dashboard_outlined),
                    contentDescription = stringResource(R.string.page_title_version_list),
                    onClick = {
                        collapse()
                        onVersions()
                    }
                )
                PlayButton(
                    onClick = {
                        collapse()
                        onPlay()
                    }
                )
                GlowIconButton(
                    painter = painterResource(R.drawable.ic_tune),
                    contentDescription = stringResource(R.string.versions_manage_settings),
                    onClick = {
                        collapse()
                        onVersionSettings()
                    }
                )
            }
        }
    }
}
