package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.GlowIconButton
import com.movtery.zalithlauncher.ui.theme.BlackGlowTheme

/**
 * Üst şeridin ortasındaki boş alana, o an açık olan ekranın kendi içeriğini (ör. arama çubuğu)
 * yerleştirmesini sağlar. Ekran kapanınca yuva kendiliğinden temizlenir.
 */
object ShellTopBar {
    private var owner: Any? = null

    var content by mutableStateOf<(@Composable () -> Unit)?>(null)
        private set

    /** [owner] anahtarıyla yuvaya içerik koyar */
    fun show(owner: Any, content: @Composable () -> Unit) {
        this.owner = owner
        this.content = content
    }

    /** Yalnızca içeriği koyan sahibi çağırırsa yuvayı temizler */
    fun hide(owner: Any) {
        if (this.owner === owner) {
            this.owner = null
            this.content = null
        }
    }
}

/**
 * Yeni ana ekran iskeletinin üst şeridi. Menü içermez:
 * - Sol: ana ekranda değilken geri oku ve ana menüye dönen ev ikonu
 * - Orta: ekranın isteğe bağlı içeriği (ör. arama çubuğu), bkz. [ShellTopBar]
 * - Sağ: devam eden görev göstergesi ve Launcher ayarları tuşu
 */
@Composable
fun ShellTopStrip(
    inLauncherScreen: Boolean,
    hasRunningTasks: Boolean,
    isTasksExpanded: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onToggleTasks: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!inLauncherScreen) {
                GlowIconButton(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.generic_back),
                    onClick = onBack
                )
                GlowIconButton(
                    painter = painterResource(R.drawable.ic_home_filled),
                    contentDescription = stringResource(R.string.nav_home),
                    onClick = onHome
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            ShellTopBar.content?.invoke()
        }

        Row(
            modifier = Modifier.padding(end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hasRunningTasks && !isTasksExpanded) {
                Row(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.large)
                        .clickable(onClick = onToggleTasks)
                        .padding(all = 8.dp)
                        .width(120.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(modifier = Modifier.weight(1f))
                    Icon(
                        modifier = Modifier.size(22.dp),
                        painter = painterResource(R.drawable.ic_assignment_filled),
                        contentDescription = stringResource(R.string.main_task_menu)
                    )
                }
            }

            //Sağ üst: Launcher ayarları
            GlowIconButton(
                painter = painterResource(R.drawable.ic_settings_filled),
                contentDescription = stringResource(R.string.generic_setting),
                onClick = onSettings
            )
        }
    }
}

/**
 * Üst şeritte kullanılan ince, yuvarlak arama çubuğu.
 * Klavyedeki "Ara" tuşu ve sağdaki büyüteç [onSearch]'i çalıştırır.
 */
@Composable
fun ShellSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    BasicTextField(
        modifier = modifier.height(36.dp),
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
        cursorBrush = SolidColor(Color.White),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, BlackGlowTheme.EdgeColor, shape)
                    .padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.5f),
                            maxLines = 1
                        )
                    }
                    innerTextField()
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .clickable(onClick = onSearch),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(18.dp),
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }
    )
}
