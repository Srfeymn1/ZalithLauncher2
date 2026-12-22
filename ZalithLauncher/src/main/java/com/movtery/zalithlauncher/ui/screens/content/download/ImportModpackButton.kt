package com.movtery.zalithlauncher.ui.screens.content.download

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.theme.BlackGlowTheme
import com.movtery.zalithlauncher.viewmodel.AllSupportPackDisplay
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackImportOperation
import com.movtery.zalithlauncher.viewmodel.ModpackImportViewModel
import com.movtery.zalithlauncher.viewmodel.sendKeepScreen

/**
 * İndirmeler ekranının sağ altında duran "İçe aktar" tuşu.
 * Eski, filtre panelindeki içe aktarma düğmesiyle aynı işi yapar: önce uyumluluk uyarısı gösterilir,
 * onaylanınca dosya seçilir ve [ModpackImportViewModel] ile içe aktarma başlar.
 */
@Composable
fun ImportModpackButton(
    importViewModel: ModpackImportViewModel,
    eventViewModel: EventViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showWarning by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            importViewModel.import(
                context = context,
                uri = it,
                onStart = {
                    eventViewModel.sendKeepScreen(true)
                },
                onStop = {
                    eventViewModel.sendKeepScreen(false)
                }
            )
        }
    }

    if (showWarning) {
        //Paket uyumluluğu uyarısı (sorumluluk reddi)
        SimpleAlertDialog(
            title = stringResource(R.string.generic_tip),
            text = {
                Text(text = stringResource(R.string.import_modpack_tip))
                Spacer(Modifier.height(8.dp))
                AllSupportPackDisplay(modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Text(text = stringResource(R.string.download_modpack_warning1))
                Text(text = stringResource(R.string.download_modpack_warning2))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.download_modpack_warning3),
                    fontWeight = FontWeight.Bold
                )
            },
            confirmText = stringResource(R.string.generic_import),
            onCancel = {
                showWarning = false
            },
            onConfirm = {
                showWarning = false
                //Her dosya seçilebilir, paket türü içe aktarma sırasında denetlenir
                filePicker.launch("*/*")
            }
        )
    }

    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.75f))
            .border(1.dp, BlackGlowTheme.EdgeColor, shape)
            .clickable {
                if (importViewModel.importOperation == ModpackImportOperation.None) {
                    showWarning = true
                }
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painterResource(R.drawable.ic_upload),
            contentDescription = null,
            tint = Color.White
        )
        Text(
            text = stringResource(R.string.import_modpack),
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            maxLines = 1
        )
    }
}

