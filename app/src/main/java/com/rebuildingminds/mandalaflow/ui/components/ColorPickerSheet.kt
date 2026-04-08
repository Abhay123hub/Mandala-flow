package com.rebuildingminds.mandalaflow.ui.components

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.SweepGradient
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rebuildingminds.mandalaflow.ui.theme.*
import com.rebuildingminds.mandalaflow.util.ColorUtils
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPickerSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onColorSelected: (String) -> Unit,
    initialColor: String = "#333333"
) {
    if (!isOpen) return

    var currentHex by remember { mutableStateOf(initialColor) }
    var hue by remember { mutableFloatStateOf(0f) }
    var saturation by remember { mutableFloatStateOf(100f) }
    var lightness by remember { mutableFloatStateOf(50f) }
    var hexInput by remember { mutableStateOf(initialColor) }
    var cursorPos by remember { mutableStateOf(Offset(100f, 100f)) }
    val recentColors = remember { mutableStateListOf<String>() }

    fun updateFromHSL() {
        currentHex = ColorUtils.hslToHex(hue, saturation, lightness)
        hexInput = currentHex
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Pick a Color",
                style = MaterialTheme.typography.headlineMedium,
                color = TextDark,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Color Wheel
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val cx = 100f; val cy = 100f
                                val dx = offset.x - cx; val dy = offset.y - cy
                                val dist = sqrt(dx * dx + dy * dy)
                                if (dist <= 100f) {
                                    hue = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360) % 360).toFloat()
                                    saturation = min(100f, (dist / 95f) * 100f)
                                    cursorPos = offset
                                    updateFromHSL()
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                val cx = 100f; val cy = 100f
                                val dx = change.position.x - cx
                                val dy = change.position.y - cy
                                val dist = sqrt(dx * dx + dy * dy)
                                if (dist <= 100f) {
                                    hue = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360) % 360).toFloat()
                                    saturation = min(100f, (dist / 95f) * 100f)
                                    cursorPos = change.position
                                    updateFromHSL()
                                }
                            }
                        }
                ) {
                    drawIntoCanvas { canvas ->
                        val nCanvas = canvas.nativeCanvas
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension / 2f - 5f

                        val colors = IntArray(360) { i ->
                            android.graphics.Color.HSVToColor(floatArrayOf(i.toFloat(), 1f, 1f))
                        }
                        val sweepPaint = AndroidPaint().apply {
                            shader = SweepGradient(cx, cy, colors, null)
                            style = AndroidPaint.Style.FILL
                            isAntiAlias = true
                        }
                        nCanvas.drawCircle(cx, cy, r, sweepPaint)

                        val whitePaint = AndroidPaint().apply {
                            shader = android.graphics.RadialGradient(
                                cx, cy, r,
                                android.graphics.Color.WHITE,
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Shader.TileMode.CLAMP
                            )
                            style = AndroidPaint.Style.FILL
                        }
                        nCanvas.drawCircle(cx, cy, r, whitePaint)
                    }
                }

                // Cursor
                Box(
                    modifier = Modifier
                        .offset(
                            x = (cursorPos.x - 100f).dp * 0.5f,
                            y = (cursorPos.y - 100f).dp * 0.5f
                        )
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(ColorUtils.hexToColor(currentHex))
                        .border(3.dp, Color.White, CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Brightness Slider
            Text("Brightness", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextMedium)
            Slider(
                value = lightness,
                onValueChange = { lightness = it; updateFromHSL() },
                valueRange = 10f..90f,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = AccentPurple,
                    inactiveTrackColor = Color(0xFFE0E0E0)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Preview + Hex + Select
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ColorUtils.hexToColor(currentHex))
                        .border(2.dp, Color(0xFFEEEEEE), RoundedCornerShape(14.dp))
                )

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { v ->
                        val cleaned = v.filter { it.isLetterOrDigit() || it == '#' }.take(7)
                        hexInput = cleaned
                        if (cleaned.matches(Regex("^#[0-9a-fA-F]{6}$"))) {
                            currentHex = cleaned
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )

                Button(
                    onClick = {
                        if (!recentColors.contains(currentHex)) {
                            recentColors.add(0, currentHex)
                            if (recentColors.size > 10) recentColors.removeLast()
                        }
                        onColorSelected(currentHex)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Select", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Presets
            Text("Presets", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextMedium,
                modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(10),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                items(PICKER_PRESETS) { hex ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ColorUtils.hexToColor(hex))
                            .then(
                                if (hex == currentHex)
                                    Modifier.border(2.dp, TextDark, RoundedCornerShape(6.dp))
                                else Modifier
                            )
                            .clickable { currentHex = hex; hexInput = hex }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Recent
            Text("Recent", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextMedium,
                modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(4.dp))

            if (recentColors.isEmpty()) {
                Text("No recent colors yet", fontSize = 11.sp, color = Color.Gray,
                    modifier = Modifier.fillMaxWidth())
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    recentColors.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(ColorUtils.hexToColor(hex))
                                .clickable { currentHex = hex; hexInput = hex }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
