package com.rebuildingminds.mandalaflow.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rebuildingminds.mandalaflow.data.MandalaData
import com.rebuildingminds.mandalaflow.ui.theme.*

@Composable
fun GalleryScreen(
    onBack: () -> Unit,
    onSelectMandala: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(BgGradientStart, BgGradientMid, BgGradientEnd)))
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(TextDark)
            ) {
                Icon(Icons.Filled.ChevronLeft, "Back", tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Text(
                "Coloring Book",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
        }

        // Grid
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color.White)
                .padding(12.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MandalaData.count()) { index ->
                    GalleryItem(index = index, onClick = { onSelectMandala(index) })
                }
            }
        }
    }
}

@Composable
private fun GalleryItem(index: Int, onClick: () -> Unit) {
    val pattern = remember(index) { MandalaData.get(index) }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFAFAFA))
            .border(1.5.dp, Color(0xFFEEEEEE), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIntoCanvas { canvas ->
                val nCanvas = canvas.nativeCanvas
                val scale = size.width / 500f

                nCanvas.save()
                nCanvas.scale(scale, scale)

                val fillPaint = android.graphics.Paint().apply {
                    style = android.graphics.Paint.Style.FILL
                    color = android.graphics.Color.WHITE
                    isAntiAlias = true
                }
                val strokePaint = android.graphics.Paint().apply {
                    style = android.graphics.Paint.Style.STROKE
                    color = 0xFF333333.toInt()
                    strokeWidth = 0.6f
                    isAntiAlias = true
                }

                for (mp in pattern.paths) {
                    nCanvas.drawPath(mp.path, fillPaint)
                    nCanvas.drawPath(mp.path, strokePaint)
                }

                nCanvas.restore()
            }
        }
    }
}
