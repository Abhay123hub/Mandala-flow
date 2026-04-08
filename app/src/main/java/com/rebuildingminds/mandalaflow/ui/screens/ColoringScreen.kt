package com.rebuildingminds.mandalaflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rebuildingminds.mandalaflow.data.MandalaData
import com.rebuildingminds.mandalaflow.ui.canvas.FillAction
import com.rebuildingminds.mandalaflow.ui.canvas.MandalaCanvas
import com.rebuildingminds.mandalaflow.ui.components.ColorBar
import com.rebuildingminds.mandalaflow.ui.components.ColorPickerSheet
import com.rebuildingminds.mandalaflow.ui.theme.TextDark

@Composable
fun ColoringScreen(
    mandalaIndex: Int,
    onBack: () -> Unit
) {
    val pattern = remember(mandalaIndex) { MandalaData.get(mandalaIndex) }
    var selectedColor by remember { mutableStateOf("#FF0000") }
    val undoStack = remember { mutableStateListOf<FillAction>() }
    var undoEnabled by remember { mutableStateOf(false) }
    var pickerOpen by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        // Top toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xF2FFFFFF))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Back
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
                // Undo
                IconButton(
                    onClick = {
                        if (undoStack.isNotEmpty()) {
                            undoStack.removeLast()
                            undoEnabled = undoStack.isNotEmpty()
                        }
                    },
                    enabled = undoEnabled,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color(0xFFE0E0E0), CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        Icons.Filled.Undo, "Undo",
                        tint = if (undoEnabled) TextDark else TextDark.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .shadow(4.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(12.dp)
            ) {
                MandalaCanvas(
                    pattern = pattern,
                    selectedColor = selectedColor,
                    undoStack = undoStack,
                    onUndoStackChanged = { undoEnabled = undoStack.isNotEmpty() }
                )
            }
        }

        // Color bar
        ColorBar(
            selectedColor = selectedColor,
            onColorSelected = { selectedColor = it },
            onOpenPicker = { pickerOpen = true }
        )
    }

    // Color picker
    ColorPickerSheet(
        isOpen = pickerOpen,
        onDismiss = { pickerOpen = false },
        onColorSelected = { selectedColor = it },
        initialColor = selectedColor
    )
}
