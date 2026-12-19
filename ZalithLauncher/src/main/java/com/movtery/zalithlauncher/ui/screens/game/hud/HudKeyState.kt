package com.movtery.zalithlauncher.ui.screens.game.hud

import androidx.compose.runtime.mutableStateMapOf
import com.movtery.inputmap.keycodes.ControlEventKeycode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ekrandaki kontroller ve gamepad üzerinden gönderilen tuşların anlık basılma durumu.
 * HUD'daki "basılan tuşlar" ve karakter animasyonu bunu okur.
 * Fiziksel klavye ve fare bu durumu güncellemez.
 */
object HudKeyState {
    private val pressed = mutableStateMapOf<String, Boolean>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun set(key: String, isPressed: Boolean) {
        if (isPressed) pressed[key] = true else pressed.remove(key)
    }

    fun isPressed(key: String): Boolean = pressed[key] == true

    fun anyPressed(vararg keys: String): Boolean = keys.any { isPressed(it) }

    fun clear() {
        pressed.clear()
    }

    /** Anlık bir basışı kısa süre "basılı" gösterir (ör. ekrana dokunarak tıklama) */
    fun pulse(key: String, durationMs: Long = 120L) {
        set(key, true)
        scope.launch {
            delay(durationMs)
            set(key, false)
        }
    }

    /** GLFW fare düğmesi numarasını (0 sol, 1 sağ) HUD tuş adına çevirir */
    private fun mouseKey(button: Int): String? = when (button) {
        0 -> ControlEventKeycode.GLFW_MOUSE_BUTTON_LEFT
        1 -> ControlEventKeycode.GLFW_MOUSE_BUTTON_RIGHT
        else -> null
    }

    fun setMouse(button: Int, isPressed: Boolean) {
        mouseKey(button)?.let { set(it, isPressed) }
    }

    fun pulseMouse(button: Int) {
        mouseKey(button)?.let { pulse(it) }
    }
}
