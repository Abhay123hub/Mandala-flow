package com.rebuildingminds.mandalaflow.util

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.roundToInt

object FloodFill {

    fun fill(
        bitmap: Bitmap,
        startX: Int,
        startY: Int,
        fillColor: Int,
        opacity: Float = 1f,
        tolerance: Int = 32
    ) {
        val w = bitmap.width
        val h = bitmap.height
        if (startX < 0 || startX >= w || startY < 0 || startY >= h) return

        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        val targetPixel = pixels[startY * w + startX]
        val tR = (targetPixel shr 16) and 0xFF
        val tG = (targetPixel shr 8) and 0xFF
        val tB = targetPixel and 0xFF
        val tA = (targetPixel shr 24) and 0xFF

        val fR = (fillColor shr 16) and 0xFF
        val fG = (fillColor shr 8) and 0xFF
        val fB = fillColor and 0xFF
        val fA = (opacity * 255).roundToInt()

        if (tR == fR && tG == fG && tB == fB && tA == fA) return

        val actualFill = (fA shl 24) or (fR shl 16) or (fG shl 8) or fB
        val visited = BooleanArray(w * h)
        val stack = ArrayDeque<Int>()
        stack.addLast(startY * w + startX)

        while (stack.isNotEmpty()) {
            val pos = stack.removeLast()
            if (pos < 0 || pos >= w * h || visited[pos]) continue

            val c = pixels[pos]
            val cR = (c shr 16) and 0xFF
            val cG = (c shr 8) and 0xFF
            val cB = c and 0xFF
            val cA = (c shr 24) and 0xFF

            if (abs(cR - tR) > tolerance || abs(cG - tG) > tolerance ||
                abs(cB - tB) > tolerance || abs(cA - tA) > tolerance
            ) continue

            visited[pos] = true
            pixels[pos] = actualFill

            val x = pos % w
            val y = pos / w
            if (x + 1 < w) stack.addLast(pos + 1)
            if (x - 1 >= 0) stack.addLast(pos - 1)
            if (y + 1 < h) stack.addLast(pos + w)
            if (y - 1 >= 0) stack.addLast(pos - w)
        }

        bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    }
}
