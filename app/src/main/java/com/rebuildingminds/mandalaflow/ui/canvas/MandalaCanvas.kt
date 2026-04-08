package com.rebuildingminds.mandalaflow.ui.canvas

import android.graphics.Region
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import com.rebuildingminds.mandalaflow.data.MandalaPath
import com.rebuildingminds.mandalaflow.data.MandalaPattern
import com.rebuildingminds.mandalaflow.util.ColorUtils

data class FillAction(val pathId: String, val prevColor: Int, val newColor: Int)

@Composable
fun MandalaCanvas(
    pattern: MandalaPattern,
    selectedColor: String,
    undoStack: MutableList<FillAction>,
    onUndoStackChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fillColors = remember { mutableStateMapOf<String, Int>() }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var revision by remember { mutableIntStateOf(0) }

    val strokePaint = remember {
        android.graphics.Paint().apply {
            style = android.graphics.Paint.Style.STROKE
            color = 0xFF333333.toInt()
            strokeWidth = 0.6f
            isAntiAlias = true
        }
    }

    val fillPaint = remember {
        android.graphics.Paint().apply {
            style = android.graphics.Paint.Style.FILL
            isAntiAlias = true
        }
    }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 5f)
        if (scale > 1f) {
            val maxPan = 150f * (scale - 1f)
            offset = Offset(
                (offset.x + panChange.x).coerceIn(-maxPan, maxPan),
                (offset.y + panChange.y).coerceIn(-maxPan, maxPan)
            )
        } else {
            offset = Offset.Zero
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .transformable(transformState)
            .pointerInput(pattern, revision) {
                detectTapGestures { tapOffset ->
                    val canvasSize = size.width.coerceAtMost(size.height).toFloat()
                    val scaleFactor = canvasSize / 500f
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val originX = cx - canvasSize / 2f
                    val originY = cy - canvasSize / 2f

                    // Transform tap coordinates to mandala space
                    val mx = ((tapOffset.x - originX - offset.x) / scale / scaleFactor)
                    val my = ((tapOffset.y - originY - offset.y) / scale / scaleFactor)

                    // Hit test paths in reverse order (top-most first)
                    for (i in pattern.paths.indices.reversed()) {
                        val mp = pattern.paths[i]
                        val bounds = RectF()
                        mp.path.computeBounds(bounds, true)
                        val region = Region()
                        val clip = Region(
                            bounds.left.toInt() - 1,
                            bounds.top.toInt() - 1,
                            bounds.right.toInt() + 1,
                            bounds.bottom.toInt() + 1
                        )
                        region.setPath(mp.path, clip)

                        if (region.contains(mx.toInt(), my.toInt())) {
                            val argbColor = ColorUtils.hexToArgb(selectedColor)
                            val prevColor = fillColors[mp.id] ?: android.graphics.Color.WHITE
                            if (prevColor != argbColor) {
                                undoStack.add(FillAction(mp.id, prevColor, argbColor))
                                fillColors[mp.id] = argbColor
                                revision++
                                onUndoStackChanged()
                            }
                            break
                        }
                    }
                }
            }
    ) {
        drawIntoCanvas { canvas ->
            val nCanvas = canvas.nativeCanvas
            val canvasSize = size.width.coerceAtMost(size.height)
            val scaleFactor = canvasSize / 500f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val originX = cx - canvasSize / 2f
            val originY = cy - canvasSize / 2f

            nCanvas.save()
            nCanvas.translate(originX + offset.x, originY + offset.y)
            nCanvas.scale(scale * scaleFactor, scale * scaleFactor)

            // Draw white background
            nCanvas.drawRect(0f, 0f, 500f, 500f, android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE
                style = android.graphics.Paint.Style.FILL
            })

            // Draw all paths
            for (mp in pattern.paths) {
                fillPaint.color = fillColors[mp.id] ?: android.graphics.Color.WHITE
                nCanvas.drawPath(mp.path, fillPaint)
                nCanvas.drawPath(mp.path, strokePaint)
            }

            nCanvas.restore()
        }
    }

    // Expose undo function via side effect
    LaunchedEffect(undoStack.size) {
        // This is just to trigger recomposition when undo happens
    }
}

fun performUndo(
    undoStack: MutableList<FillAction>,
    fillColors: MutableMap<String, Int>
): Boolean {
    if (undoStack.isEmpty()) return false
    val action = undoStack.removeLast()
    if (action.prevColor == android.graphics.Color.WHITE) {
        fillColors.remove(action.pathId)
    } else {
        fillColors[action.pathId] = action.prevColor
    }
    return true
}
