package com.movtery.zalithlauncher.ui.screens.game.hud

import android.graphics.BitmapFactory
import android.os.Debug
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.inputmap.keycodes.ControlEventKeycode
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.music.LauncherMusicPlayer
import com.movtery.zalithlauncher.ui.theme.BlackGlowTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private val HudTextShadow = Shadow(color = Color.Black, offset = Offset(1.5f, 1.5f), blurRadius = 4f)

/**
 * Oyun ekranının üzerinde duran HUD katmanı: basılan tuşlar, FPS, karakter, RAM ve müzik noktası.
 * Hiçbiri arka plan çizmez (tuşlar ve müzik hariç, onlar şeffaf kutu kullanır).
 *
 * @param fps oyundan okunan anlık FPS değeri
 */
@Composable
fun HudLayer(
    fps: Int,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { HudSettings.init(context) }
    val editing = HudSettings.editing

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val boxW = constraints.maxWidth.toFloat()
        val boxH = constraints.maxHeight.toFloat()

        //Düzenleme sırasında oyun kontrollerine dokunuş gitmesin
        if (editing != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) { detectTapGestures { } }
            )
        }

        if (HudSettings.isEnabled(HudElement.CHARACTER) || editing == HudElement.CHARACTER) {
            HudItem(HudElement.CHARACTER, boxW, boxH, editable = editing == HudElement.CHARACTER) {
                CharacterHud()
            }
        }
        if (HudSettings.isEnabled(HudElement.KEYS) || editing == HudElement.KEYS) {
            HudItem(HudElement.KEYS, boxW, boxH, editable = editing == HudElement.KEYS) {
                KeysHud()
            }
        }
        if (HudSettings.isEnabled(HudElement.FPS) || editing == HudElement.FPS) {
            HudItem(HudElement.FPS, boxW, boxH, editable = editing == HudElement.FPS) {
                HudText(text = "FPS: ${if (fps > 0) fps.toString() else "--"}")
            }
        }
        if (HudSettings.isEnabled(HudElement.RAM) || editing == HudElement.RAM) {
            HudItem(HudElement.RAM, boxW, boxH, editable = editing == HudElement.RAM) {
                RamHud()
            }
        }
        //Müzik noktası: müzik yüklüyse görünür, her zaman sürüklenebilir
        if (LauncherMusicPlayer.currentTitle != null) {
            HudItem(HudElement.MUSIC, boxW, boxH, editable = false, alwaysDraggable = true) {
                MusicHud()
            }
        }

        if (editing != null) {
            HudEditBar(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            )
        }
    }
}

/** HUD öğesini oran bazlı konumuna yerleştirir, düzenleme sırasında sürüklenebilir yapar */
@Composable
private fun HudItem(
    element: HudElement,
    boxW: Float,
    boxH: Float,
    editable: Boolean,
    alwaysDraggable: Boolean = false,
    content: @Composable () -> Unit,
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val frac = HudSettings.position(element)
    val draggable = editable || alwaysDraggable

    Box(
        modifier = Modifier
            .offset { IntOffset((frac.x * boxW).roundToInt(), (frac.y * boxH).roundToInt()) }
            .onSizeChanged { size = it }
            .then(
                if (editable) {
                    Modifier.border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                } else Modifier
            )
            .then(
                if (draggable) {
                    Modifier.pointerInput(element, boxW, boxH) {
                        detectDragGestures(
                            onDragEnd = {
                                if (alwaysDraggable) HudSettings.savePosition(element)
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            val cur = HudSettings.position(element)
                            val maxX = ((boxW - size.width) / boxW).coerceAtLeast(0f)
                            val maxY = ((boxH - size.height) / boxH).coerceAtLeast(0f)
                            HudSettings.setPosition(
                                element,
                                Offset(
                                    (cur.x + dragAmount.x / boxW).coerceIn(0f, maxX),
                                    (cur.y + dragAmount.y / boxH).coerceIn(0f, maxY)
                                )
                            )
                        }
                    }
                } else Modifier
            )
    ) {
        content()
    }
}

/** Düzenleme modunun üst çubuğu: Kaydet, İptal, Sıfırla */
@Composable
private fun HudEditBar(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.7f))
            .border(1.dp, BlackGlowTheme.EdgeColor, shape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        EditBarButton(text = stringResource(R.string.hud_save)) { HudSettings.saveEdit() }
        EditBarButton(text = stringResource(R.string.hud_cancel)) { HudSettings.cancelEdit() }
        EditBarButton(text = stringResource(R.string.hud_reset)) { HudSettings.resetEdit() }
    }
}

@Composable
private fun EditBarButton(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .border(1.dp, BlackGlowTheme.EdgeColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1
        )
    }
}

/** Arka planı olmayan, okunabilirlik için gölgeli HUD yazısı */
@Composable
private fun HudText(text: String) {
    Text(
        modifier = Modifier.padding(4.dp),
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(shadow = HudTextShadow),
        color = Color.White,
        fontWeight = FontWeight.Bold,
        maxLines = 1
    )
}

/** Oyunun kullandığı bellek (MB). Oyun, launcher ile aynı süreçte çalıştığı için süreç bellek kullanımı okunur. */
@Composable
private fun RamHud() {
    var usedMb by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            usedMb = withContext(Dispatchers.Default) { (Debug.getPss() / 1024L).toInt() }
            delay(1500L)
        }
    }
    HudText(text = "RAM: $usedMb MB")
}

//region Basılan tuşlar

@Composable
private fun KeyCap(
    label: String,
    pressed: Boolean,
    width: androidx.compose.ui.unit.Dp = 34.dp,
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .size(width = width, height = 34.dp)
            .clip(shape)
            .background(if (pressed) Color.White.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.35f))
            .border(1.dp, BlackGlowTheme.EdgeColor, shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (pressed) Color.Black else Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/** W A S D, Space ve fare sol/sağ tık göstergesi */
@Composable
private fun KeysHud() {
    Column(
        modifier = Modifier.padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        KeyCap("W", HudKeyState.isPressed(ControlEventKeycode.GLFW_KEY_W))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            KeyCap("A", HudKeyState.isPressed(ControlEventKeycode.GLFW_KEY_A))
            KeyCap("S", HudKeyState.isPressed(ControlEventKeycode.GLFW_KEY_S))
            KeyCap("D", HudKeyState.isPressed(ControlEventKeycode.GLFW_KEY_D))
        }
        KeyCap("SPACE", HudKeyState.isPressed(ControlEventKeycode.GLFW_KEY_SPACE), width = 110.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            KeyCap("LMB", HudKeyState.isPressed(ControlEventKeycode.GLFW_MOUSE_BUTTON_LEFT), width = 53.dp)
            KeyCap("RMB", HudKeyState.isPressed(ControlEventKeycode.GLFW_MOUSE_BUTTON_RIGHT), width = 53.dp)
        }
    }
}

//endregion

//region Karakter

/**
 * Seçili hesabın skin'iyle önden görünen karakter. Hareketler, ekrandaki kontroller ve gamepad
 * ile basılan tuşlara göre canlandırılır (yürüme, koşma, sinsi yürüme, zıplama, vurma, kullanma).
 * Oyunun gerçek karakter durumu okunmaz.
 */
@Composable
private fun CharacterHud() {
    //Oyun sürecinde hesap listesi henüz yüklenmemiş olabilir
    LaunchedEffect(Unit) {
        if (AccountsManager.currentAccountFlow.value == null) AccountsManager.reloadAccounts()
    }
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val skin by produceState<ImageBitmap?>(null, account?.uniqueUUID) {
        value = withContext(Dispatchers.IO) {
            account?.getSkinFile()?.takeIf { it.exists() }?.let { file ->
                BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
            }
        }
    }

    val walking = HudKeyState.anyPressed(
        ControlEventKeycode.GLFW_KEY_W, ControlEventKeycode.GLFW_KEY_A,
        ControlEventKeycode.GLFW_KEY_S, ControlEventKeycode.GLFW_KEY_D
    )
    val sprinting = walking && HudKeyState.isPressed(ControlEventKeycode.GLFW_KEY_LEFT_CONTROL)
    val sneaking = HudKeyState.isPressed(ControlEventKeycode.GLFW_KEY_LEFT_SHIFT)
    val jumping = HudKeyState.isPressed(ControlEventKeycode.GLFW_KEY_SPACE)
    val attacking = HudKeyState.isPressed(ControlEventKeycode.GLFW_MOUSE_BUTTON_LEFT)
    val using = HudKeyState.isPressed(ControlEventKeycode.GLFW_MOUSE_BUTTON_RIGHT)

    val transition = rememberInfiniteTransition(label = "HudCharacter")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (sprinting) 450 else 700, easing = LinearEasing)
        ),
        label = "CharacterPhase"
    )
    val walkAmt by animateFloatAsState(if (walking) 1f else 0f, tween(180), label = "walk")
    val sneakAmt by animateFloatAsState(if (sneaking) 1f else 0f, tween(120), label = "sneak")
    val jumpAmt by animateFloatAsState(if (jumping) 1f else 0f, tween(140), label = "jump")
    val attackAmt by animateFloatAsState(if (attacking) 1f else 0f, tween(90), label = "attack")
    val useAmt by animateFloatAsState(if (using) 1f else 0f, tween(120), label = "use")

    Canvas(
        modifier = Modifier
            .padding(4.dp)
            .size(width = 64.dp, height = 136.dp)
    ) {
        val u = size.width / 16f
        val swing = sin(phase) * walkAmt
        val legH = 12f * u * (1f - 0.12f * sneakAmt)
        val bob = abs(sin(phase)) * 0.35f * u * walkAmt
        val legTop = 34f * u - legH - jumpAmt * 3f * u - bob
        val bodyTop = legTop - 12f * u + sneakAmt * 1.4f * u
        val headTop = bodyTop - 8f * u
        val legacy = (skin?.height ?: 64) < 64

        val skinColor = Color(0xFFC69C6D)
        val shirtColor = Color(0xFF00AAAA)
        val pantsColor = Color(0xFF3B3B98)

        //Parçayı skin'den (veya skin yoksa düz renkten) çizer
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

        //Bacak: yürürken dönüşümlü kısalır (önden görünüşte ileri-geri sallanma etkisi)
        fun DrawScope.leg(x: Float, baseX: Int, baseY: Int, overlayX: Int, overlayY: Int, forward: Float) {
            scale(scaleX = 1f, scaleY = 1f - 0.16f * max(0f, forward), pivot = Offset(x + 2f * u, legTop)) {
                part(baseX, baseY, 4, 12, x, legTop, 4f * u, legH, pantsColor)
                if (!legacy) part(overlayX, overlayY, 4, 12, x, legTop, 4f * u, legH, pantsColor, overlay = true)
            }
        }

        fun DrawScope.arm(
            x: Float, baseX: Int, baseY: Int, overlayX: Int, overlayY: Int,
            forward: Float, outwardDegrees: Float,
        ) {
            val pivot = Offset(x + 2f * u, bodyTop)
            rotate(degrees = outwardDegrees, pivot = pivot) {
                scale(scaleX = 1f, scaleY = 1f - 0.16f * max(0f, forward), pivot = pivot) {
                    part(baseX, baseY, 4, 12, x, bodyTop, 4f * u, 12f * u, skinColor)
                    if (!legacy) part(overlayX, overlayY, 4, 12, x, bodyTop, 4f * u, 12f * u, skinColor, overlay = true)
                }
            }
        }

        //Bacaklar (izleyicinin solu = oyuncunun sağ bacağı)
        leg(4f * u, 4, 20, 4, 36, forward = swing)
        leg(8f * u, if (legacy) 4 else 20, if (legacy) 20 else 52, 4, 52, forward = -swing)

        //Gövde
        part(20, 20, 8, 12, 4f * u, bodyTop, 8f * u, 12f * u, shirtColor)
        if (!legacy) part(20, 36, 8, 12, 4f * u, bodyTop, 8f * u, 12f * u, shirtColor, overlay = true)

        //Kollar: sağ kol vurma/kullanma ile yana kalkar
        val rightArmAngle = attackAmt * (40f + 30f * sin(phase * 2f)) + useAmt * 50f
        arm(0f, 44, 20, 44, 36, forward = -swing, outwardDegrees = rightArmAngle)
        arm(
            12f * u,
            if (legacy) 44 else 36, if (legacy) 20 else 52,
            52, 52,
            forward = swing, outwardDegrees = 0f
        )

        //Kafa
        part(8, 8, 8, 8, 4f * u, headTop, 8f * u, 8f * u, skinColor)
        part(40, 8, 8, 8, 4f * u, headTop, 8f * u, 8f * u, skinColor, overlay = true)
    }
}

//endregion

//region Müzik noktası

/** Küçük nokta olarak durur, dokununca önceki/oynat/sonraki tuşlarıyla genişler */
@Composable
private fun MusicHud() {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)

    if (!expanded) {
        Box(
            modifier = Modifier
                .padding(6.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (LauncherMusicPlayer.isPlaying) 0.95f else 0.55f))
                .border(1.dp, BlackGlowTheme.EdgeColor, CircleShape)
                .clickable { expanded = true }
        )
    } else {
        Row(
            modifier = Modifier
                .clip(shape)
                .background(Color.Black.copy(alpha = 0.55f))
                .border(1.dp, BlackGlowTheme.EdgeColor, shape)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                modifier = Modifier
                    .widthIn(max = 140.dp)
                    .clickable { expanded = false },
                text = LauncherMusicPlayer.currentTitle.orEmpty(),
                color = Color.White,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            MiniIcon(R.drawable.ic_skip_previous_filled) { LauncherMusicPlayer.previous() }
            MiniIcon(
                if (LauncherMusicPlayer.isPlaying) R.drawable.ic_pause_filled else R.drawable.ic_play_arrow_filled
            ) { LauncherMusicPlayer.togglePlayPause() }
            MiniIcon(R.drawable.ic_skip_next_filled) { LauncherMusicPlayer.next() }
        }
    }
}

@Composable
private fun MiniIcon(iconRes: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = Color.White
        )
    }
}

//endregion
