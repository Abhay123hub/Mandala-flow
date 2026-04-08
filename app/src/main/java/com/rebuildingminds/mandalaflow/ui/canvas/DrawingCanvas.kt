package com.rebuildingminds.mandalaflow.ui.canvas

import android.graphics.Bitmap
import android.graphics.Canvas as NativeCanvas
import android.graphics.Paint as NativePaint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import com.rebuildingminds.mandalaflow.util.ColorUtils
import com.rebuildingminds.mandalaflow.util.FloodFill
import kotlin.math.*

enum class DrawingTool { PENCIL, BRUSH, INK, FILL, ERASER }
enum class DrawingMode { SYMMETRY, FREEFORM }

@Composable
fun DrawingCanvas(
    tool: DrawingTool,
    mode: DrawingMode,
    symmetryLines: Int,
    lineWidth: Int,
    opacity: Float,
    smoothing: Int,
    color: String,
    undoRequested: Int,
    clearRequested: Int,
    onBitmapReady: (Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var nativeCanvas by remember { mutableStateOf<NativeCanvas?>(null) }
    val undoStack = remember { mutableStateListOf<Bitmap>() }
    var canvasSize by remember { mutableIntStateOf(0) }
    var revision by remember { mutableIntStateOf(0) }
    var lastX by remember { mutableFloatStateOf(0f) }
    var lastY by remember { mutableFloatStateOf(0f) }

    val strokePaint = remember {
        NativePaint().apply {
            style = NativePaint.Style.STROKE
            strokeCap = NativePaint.Cap.ROUND
            strokeJoin = NativePaint.Join.ROUND
            isAntiAlias = true
        }
    }

    fun getToolWidth(): Float = when (tool) {
        DrawingTool.PENCIL -> lineWidth.toFloat()
        DrawingTool.BRUSH -> lineWidth * 2.5f
        DrawingTool.INK -> lineWidth * 1.5f
        DrawingTool.ERASER -> lineWidth * 3f
        DrawingTool.FILL -> lineWidth.toFloat()
    }

    fun saveState() {
        bitmap?.let {
            val copy = it.copy(Bitmap.Config.ARGB_8888, false)
            undoStack.add(copy)
            if (undoStack.size > 30) {
                undoStack.removeAt(0).recycle()
            }
        }
    }

    fun drawGuides() {
        val bmp = bitmap ?: return
        val cv = nativeCanvas ?: return
        if (mode != DrawingMode.SYMMETRY) return

        val cx = bmp.width / 2f
        val cy = bmp.height / 2f
        val r = min(cx, cy) - 10f

        val guidePaint = NativePaint().apply {
            style = NativePaint.Style.STROKE
            setColor(0x80CCCCCC.toInt())
            strokeWidth = 0.8f
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(6f, 4f), 0f)
            isAntiAlias = true
        }

        for (i in 0 until symmetryLines) {
            val angle = (i * Math.PI * 2.0 / symmetryLines).toFloat()
            cv.drawLine(cx, cy, cx + r * cos(angle), cy + r * sin(angle), guidePaint)
        }

        // Center dot
        val dotPaint = NativePaint().apply {
            style = NativePaint.Style.FILL
            setColor(0xFF999999.toInt())
        }
        cv.drawCircle(cx, cy, 3f, dotPaint)

        // Border
        val borderPaint = NativePaint().apply {
            style = NativePaint.Style.STROKE
            setColor(0x80CCCCCC.toInt())
            strokeWidth = 1f
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(8f, 4f), 0f)
        }
        cv.drawRect(0f, 0f, bmp.width.toFloat(), bmp.height.toFloat(), borderPaint)
    }

    fun clearAll() {
        val bmp = bitmap ?: return
        val cv = nativeCanvas ?: return
        cv.drawColor(android.graphics.Color.WHITE)
        drawGuides()
        undoStack.forEach { it.recycle() }
        undoStack.clear()
        revision++
    }

    fun drawLineSegment(x1: Float, y1: Float, x2: Float, y2: Float) {
        val cv = nativeCanvas ?: return
        strokePaint.strokeWidth = when (tool) {
            DrawingTool.INK -> {
                val dx = x2 - x1; val dy = y2 - y1
                val speed = sqrt(dx * dx + dy * dy)
                max(1f, getToolWidth() - speed * 0.15f)
            }
            else -> getToolWidth()
        }
        cv.drawLine(x1, y1, x2, y2, strokePaint)
    }

    fun drawSymmetric(x1: Float, y1: Float, x2: Float, y2: Float) {
        val bmp = bitmap ?: return
        val cx = bmp.width / 2f
        val cy = bmp.height / 2f
        val step = (2.0 * Math.PI / symmetryLines).toFloat()

        for (i in 0 until symmetryLines) {
            val angle = i * step
            val cosA = cos(angle); val sinA = sin(angle)

            val rx1 = cx + (x1 - cx) * cosA - (y1 - cy) * sinA
            val ry1 = cy + (x1 - cx) * sinA + (y1 - cy) * cosA
            val rx2 = cx + (x2 - cx) * cosA - (y2 - cy) * sinA
            val ry2 = cy + (x2 - cx) * sinA + (y2 - cy) * cosA
            drawLineSegment(rx1, ry1, rx2, ry2)

            // Mirror
            val mx1 = cx + (x1 - cx) * cosA + (y1 - cy) * sinA
            val my1 = cy - (x1 - cx) * sinA + (y1 - cy) * cosA
            val mx2 = cx + (x2 - cx) * cosA + (y2 - cy) * sinA
            val my2 = cy - (x2 - cx) * sinA + (y2 - cy) * cosA
            drawLineSegment(mx1, my1, mx2, my2)
        }
    }

    // Handle undo
    LaunchedEffect(undoRequested) {
        if (undoRequested > 0 && undoStack.isNotEmpty()) {
            val prev = undoStack.removeLast()
            bitmap?.let { bmp ->
                val cv = NativeCanvas(bmp)
                nativeCanvas = cv
                cv.drawColor(android.graphics.Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
                cv.drawBitmap(prev, 0f, 0f, null)
                prev.recycle()
                revision++
            }
        }
    }

    // Handle clear
    LaunchedEffect(clearRequested) {
        if (clearRequested > 0) clearAll()
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(tool, mode, color, lineWidth, opacity) {
                // Initialize bitmap on first draw
                if (bitmap == null || canvasSize != size.width.coerceAtMost(size.height)) {
                    canvasSize = size.width.coerceAtMost(size.height)
                    val bmp = Bitmap.createBitmap(canvasSize, canvasSize, Bitmap.Config.ARGB_8888)
                    val cv = NativeCanvas(bmp)
                    cv.drawColor(android.graphics.Color.WHITE)
                    bitmap = bmp
                    nativeCanvas = cv
                    drawGuides()
                    revision++
                }

                if (tool == DrawingTool.FILL) {
                    detectTapGestures { tapOffset ->
                        val bmp = bitmap ?: return@detectTapGestures
                        val scaleF = canvasSize.toFloat() / size.width.coerceAtMost(size.height)
                        val px = (tapOffset.x * scaleF).toInt().coerceIn(0, bmp.width - 1)
                        val py = (tapOffset.y * scaleF).toInt().coerceIn(0, bmp.height - 1)
                        saveState()
                        FloodFill.fill(bmp, px, py, ColorUtils.hexToArgb(color), opacity)
                        revision++
                    }
                } else {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val bmp = bitmap ?: return@detectDragGestures
                            val scaleF = bmp.width.toFloat() / size.width.coerceAtMost(size.height)
                            lastX = startOffset.x * scaleF
                            lastY = startOffset.y * scaleF
                            saveState()

                            strokePaint.apply {
                                if (tool == DrawingTool.ERASER) {
                                    xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                                    alpha = 255
                                } else {
                                    xfermode = null
                                    this.color = ColorUtils.hexToArgb(color)
                                    alpha = (opacity * 255).toInt()
                                }
                                strokeWidth = getToolWidth()
                            }
                        },
                        onDrag = { change, _ ->
                            val bmp = bitmap ?: return@detectDragGestures
                            val scaleF = bmp.width.toFloat() / size.width.coerceAtMost(size.height)
                            val x = change.position.x * scaleF
                            val y = change.position.y * scaleF

                            if (mode == DrawingMode.SYMMETRY) {
                                drawSymmetric(lastX, lastY, x, y)
                            } else {
                                drawLineSegment(lastX, lastY, x, y)
                            }

                            lastX = x
                            lastY = y
                            revision++
                        },
                        onDragEnd = {
                            strokePaint.xfermode = null
                            strokePaint.alpha = 255
                            bitmap?.let { onBitmapReady(it) }
                        }
                    )
                }
            }
    ) {
        val bmp = bitmap
        if (bmp != null) {
            // Use revision to force recomposition
            val unused = revision
            drawIntoCanvas { canvas ->
                val scaleF = size.width.coerceAtMost(size.height) / bmp.width.toFloat()
                canvas.nativeCanvas.save()
                canvas.nativeCanvas.scale(scaleF, scaleF)
                canvas.nativeCanvas.drawBitmap(bmp, 0f, 0f, null)
                canvas.nativeCanvas.restore()
            }
        }
    }
}
