package com.rebuildingminds.mandalaflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rebuildingminds.mandalaflow.ui.theme.COLORING_PALETTE
import com.rebuildingminds.mandalaflow.ui.theme.TextDark
import com.rebuildingminds.mandalaflow.util.ColorUtils

@Composable
fun ColorBar(
    selectedColor: String,
    onColorSelected: (String) -> Unit,
    onOpenPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xF2FFFFFF))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Color wheel button
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    Brush.sweepGradient(
                        listOf(
                            Color.Red, Color.Yellow, Color.Green,
                            Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                        )
                    )
                )
                .border(2.dp, Color(0xFFDDDDDD), CircleShape)
                .clickable { onOpenPicker() }
        )

        // Color swatches
        COLORING_PALETTE.forEach { hex ->
            val color = ColorUtils.hexToColor(hex)
            val isSelected = hex.equals(selectedColor, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (isSelected) Modifier.border(3.dp, TextDark, CircleShape)
                        else Modifier.border(3.dp, Color.Transparent, CircleShape)
                    )
                    .clickable { onColorSelected(hex) }
            )
        }
    }
}
