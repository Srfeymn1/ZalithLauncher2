package com.movtery.zalithlauncher.ui.screens.game.hud

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/**
 * Oyun içi ekranda gösterilebilen HUD öğeleri.
 * Konumlar ekran boyutuna oranla (0..1) saklanır, böylece çözünürlük değişse de yeri korunur.
 */
enum class HudElement(val prefKey: String, val defaultX: Float, val defaultY: Float) {
    KEYS("keys", 0.03f, 0.58f),
    FPS("fps", 0.46f, 0.01f),
    CHARACTER("character", 0.01f, 0.02f),
    RAM("ram", 0.82f, 0.01f),
    MUSIC("music", 0.93f, 0.45f);

    val defaultPosition: Offset get() = Offset(defaultX, defaultY)
}

/**
 * HUD öğelerinin açık/kapalı durumu ve konumları. Ayarlar SharedPreferences'ta saklanır.
 * Yalnızca oyun sürecinde (VMActivity) kullanılır.
 */
object HudSettings {
    private const val PREFS_NAME = "hud_settings"

    private var prefs: SharedPreferences? = null
    private var initialized = false
    private val enabledMap = mutableStateMapOf<HudElement, Boolean>()
    private val positionMap = mutableStateMapOf<HudElement, Offset>()
    private var editSnapshot: Offset? = null

    /** Şu anda konumu düzenlenen öğe, yoksa null */
    var editing by mutableStateOf<HudElement?>(null)
        private set

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        HudElement.entries.forEach { e ->
            enabledMap[e] = p.getBoolean("${e.prefKey}_enabled", false)
            positionMap[e] = Offset(
                p.getFloat("${e.prefKey}_x", e.defaultX),
                p.getFloat("${e.prefKey}_y", e.defaultY)
            )
        }
    }

    fun isEnabled(element: HudElement): Boolean = enabledMap[element] ?: false

    fun setEnabled(element: HudElement, enabled: Boolean) {
        enabledMap[element] = enabled
        prefs?.edit()?.putBoolean("${element.prefKey}_enabled", enabled)?.apply()
    }

    fun position(element: HudElement): Offset = positionMap[element] ?: element.defaultPosition

    /** Sürükleme sırasında konumu günceller (kalıcı kaydetmez) */
    fun setPosition(element: HudElement, position: Offset) {
        positionMap[element] = position
    }

    /** Mevcut konumu kalıcı olarak kaydeder */
    fun savePosition(element: HudElement) {
        val pos = position(element)
        prefs?.edit()
            ?.putFloat("${element.prefKey}_x", pos.x)
            ?.putFloat("${element.prefKey}_y", pos.y)
            ?.apply()
    }

    /** Düzenleme modunu başlatır, iptal edilirse dönülecek konumu saklar */
    fun startEdit(element: HudElement) {
        editSnapshot = position(element)
        editing = element
    }

    fun saveEdit() {
        editing?.let { savePosition(it) }
        editSnapshot = null
        editing = null
    }

    fun cancelEdit() {
        val element = editing
        val snapshot = editSnapshot
        if (element != null && snapshot != null) positionMap[element] = snapshot
        editSnapshot = null
        editing = null
    }

    /** Düzenlenen öğeyi varsayılan konumuna getirir (kaydetmek için Kaydet'e basılmalıdır) */
    fun resetEdit() {
        editing?.let { positionMap[it] = it.defaultPosition }
    }
}
