package com.rebuildingminds.mandalaflow.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rebuildingminds.mandalaflow.ui.canvas.DrawingCanvas
import com.rebuildingminds.mandalaflow.ui.canvas.DrawingMode
import com.rebuildingminds.mandalaflow.ui.canvas.DrawingTool
import com.rebuildingminds.mandalaflow.ui.components.ColorPickerSheet
import com.rebuildingminds.mandalaflow.ui.components.SliderControl
import com.rebuildingminds.mandalaflow.ui.theme.*
import com.rebuildingminds.mandalaflow.util.ColorUtils
import com.rebuildingminds.mandalaflow.util.SaveUtils

@Composable
fun DrawingScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var tool by remember { mutableStateOf(DrawingTool.PENCIL) }
    var mode by remember { mutableStateOf(DrawingMode.SYMMETRY) }
    var symmetryLines by remember { mutableIntStateOf(12) }
    var lineWidth by remember { mutableIntStateOf(3) }
    var opacity by remember { mutableFloatStateOf(1f) }
    var smoothing by remember { mutableIntStateOf(40) }
    var color by remember { mutableStateOf("#333333") }
    var undoRequested by remember { mutableIntStateOf(0) }
    var clearRequested by remember { mutableIntStateOf(0) }
    var pickerOpen by remember { mutableStateOf(false) }
    var sidebarVisible by remember { mutableStateOf(false) }
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val tools = listOf(
        Triple(DrawingTool.PENCIL, "Pencil", Icons.Filled.Edit),
        Triple(DrawingTool.BRUSH, "Brush", Icons.Filled.Brush),
        Triple(DrawingTool.INK, "Ink", Icons.Filled.Draw),
        Triple(DrawingTool.FILL, "Fill", Icons.Filled.FormatColorFill),
        Triple(DrawingTool.ERASER, "Eraser", Icons.Filled.Delete)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(BgGradientStart, BgGradientMid, BgGradientEnd)))
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xF2FFFFFF))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Back button
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color(0xFFE0E0E0), CircleShape)
                    .background(Color.White)
            ) {
                Icon(Icons.Filled.ChevronLeft, "Back", tint = TextDark, modifier = Modifier.size(18.dp))
            }

            // Tool buttons
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                tools.forEach { (t, label, icon) ->
                    val isActive = tool == t
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .then(
                                if (isActive) Modifier
                                    .background(Color(0xFFF0F0F0))
                                    .border(1.5.dp, Color(0xFFDDDDDD), RoundedCornerShape(10.dp))
                                else Modifier
                            )
                            .clickable { tool = t }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            icon, label,
                            tint = if (isActive) TextDark else TextMedium,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            label,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) TextDark else TextLight
                        )
                    }
                }
            }

            // Right controls
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Color preview
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ColorUtils.hexToColor(color))
                        .border(2.5.dp, Color(0xFFDDDDDD), RoundedCornerShape(8.dp))
                        .clickable { pickerOpen = true }
                )
                // Undo
                IconButton(
                    onClick = { undoRequested++ },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.5.dp, Color(0xFFE0E0E0), RoundedCornerShape(10.dp))
                        .background(Color.White)
                ) {
                    Icon(Icons.Filled.Undo, "Undo", tint = TextDark, modifier = Modifier.size(18.dp))
                }
                // Clear
                IconButton(
                    onClick = { clearRequested++ },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.5.dp, Color(0xFFE0E0E0), RoundedCornerShape(10.dp))
                        .background(Color.White)
                ) {
                    Icon(Icons.Filled.DeleteForever, "Clear", tint = TextDark, modifier = Modifier.size(18.dp))
                }
                // Save
                IconButton(
                    onClick = {
                        currentBitmap?.let { bmp ->
                            val ok = SaveUtils.saveBitmapToGallery(context, bmp, "mandala_drawing")
                            Toast.makeText(
                                context,
                                if (ok) "✅ Saved to Gallery!" else "Save failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentGreen)
                ) {
                    Icon(Icons.Filled.Check, "Save", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Body: Sidebar + Canvas
        Row(modifier = Modifier.fillMaxSize()) {
            // Sidebar toggle (mobile)
            IconButton(
                onClick = { sidebarVisible = !sidebarVisible },
                modifier = Modifier
                    .size(36.dp)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, Color(0xFFE0E0E0), RoundedCornerShape(10.dp))
                    .background(Color.White)
            ) {
                Icon(Icons.Filled.Menu, "Settings", tint = TextDark, modifier = Modifier.size(18.dp))
            }

            // Sidebar
            if (sidebarVisible) {
                Column(
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                        .background(Color(0xF2FFFFFF))
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Mode tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(DrawingMode.SYMMETRY to "Symmetry", DrawingMode.FREEFORM to "Freeform").forEach { (m, label) ->
                            val active = mode == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .then(
                                        if (active) Modifier
                                            .background(Color(0xFFF0F0F0))
                                            .border(1.5.dp, Color(0xFFCCCCCC), RoundedCornerShape(10.dp))
                                        else Modifier.border(1.5.dp, Color(0xFFE0E0E0), RoundedCornerShape(10.dp))
                                    )
                                    .clickable { mode = m }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                    color = if (active) TextDark else TextMedium)
                            }
                        }
                    }

                    // Symmetry lines slider
                    if (mode == DrawingMode.SYMMETRY) {
                        SliderControl(
                            label = "Symmetry lines",
                            value = symmetryLines.toFloat(),
                            onValueChange = { symmetryLines = it.toInt() },
                            valueRange = 4f..24f,
                            steps = 9,
                            displayValue = symmetryLines.toString(),
                            accentColor = AccentPurple
                        )
                    }

                    SliderControl(
                        label = "Line width",
                        value = lineWidth.toFloat(),
                        onValueChange = { lineWidth = it.toInt() },
                        valueRange = 1f..20f,
                        displayValue = lineWidth.toString(),
                        accentColor = AccentPurple
                    )

                    SliderControl(
                        label = "Opacity",
                        value = opacity * 100f,
                        onValueChange = { opacity = it / 100f },
                        valueRange = 5f..100f,
                        displayValue = "${(opacity * 100).toInt()}",
                        accentColor = AccentPink
                    )

                    SliderControl(
                        label = "Smoothing",
                        value = smoothing.toFloat(),
                        onValueChange = { smoothing = it.toInt() },
                        valueRange = 0f..100f,
                        displayValue = smoothing.toString(),
                        accentColor = AccentBlue
                    )
                }
            }

            // Canvas area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .shadow(4.dp, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                ) {
                    DrawingCanvas(
                        tool = tool,
                        mode = mode,
                        symmetryLines = symmetryLines,
                        lineWidth = lineWidth,
                        opacity = opacity,
                        smoothing = smoothing,
                        color = color,
                        undoRequested = undoRequested,
                        clearRequested = clearRequested,
                        onBitmapReady = { currentBitmap = it }
                    )
                }
            }
        }
    }

    // Color picker
    ColorPickerSheet(
        isOpen = pickerOpen,
        onDismiss = { pickerOpen = false },
        onColorSelected = { color = it },
        initialColor = color
    )
}
