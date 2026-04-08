package com.rebuildingminds.mandalaflow.util

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object ColorUtils {

    fun hslToColor(h: Float, s: Float, l: Float): Color {
        val sN = s / 100f
        val lN = l / 100f
        val a = sN * min(lN, 1f - lN)
        fun f(n: Float): Float {
            val k = (n + h / 30f) % 12f
            return lN - a * max(min(k - 3f, min(9f - k, 1f)), -1f)
        }
        return Color(f(0f), f(8f), f(4f))
    }

    fun hslToHex(h: Float, s: Float, l: Float): String {
        val c = hslToColor(h, s, l)
        return colorToHex(c)
    }

    fun hexToColor(hex: String): Color {
        val cleaned = hex.removePrefix("#")
        if (cleaned.length != 6) return Color.Black
        val r = cleaned.substring(0, 2).toIntOrNull(16) ?: 0
        val g = cleaned.substring(2, 4).toIntOrNull(16) ?: 0
        val b = cleaned.substring(4, 6).toIntOrNull(16) ?: 0
        return Color(r / 255f, g / 255f, b / 255f)
    }

    fun hexToArgb(hex: String): Int {
        val cleaned = hex.removePrefix("#")
        if (cleaned.length != 6) return 0xFF000000.toInt()
        return (0xFF000000 or cleaned.toLong(16)).toInt()
    }

    fun colorToHex(color: Color): String {
        val r = (color.red * 255).roundToInt()
        val g = (color.green * 255).roundToInt()
        val b = (color.blue * 255).roundToInt()
        return String.format("#%02X%02X%02X", r, g, b)
    }

    fun colorToArgb(color: Color): Int {
        return android.graphics.Color.argb(
            (color.alpha * 255).roundToInt(),
            (color.red * 255).roundToInt(),
            (color.green * 255).roundToInt(),
            (color.blue * 255).roundToInt()
        )
    }

    fun argbToColor(argb: Int): Color {
        return Color(
            red = ((argb shr 16) and 0xFF) / 255f,
            green = ((argb shr 8) and 0xFF) / 255f,
            blue = (argb and 0xFF) / 255f,
            alpha = ((argb shr 24) and 0xFF) / 255f
        )
    }
}
