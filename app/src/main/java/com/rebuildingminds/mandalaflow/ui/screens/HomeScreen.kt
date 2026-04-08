package com.rebuildingminds.mandalaflow.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rebuildingminds.mandalaflow.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToGallery: () -> Unit,
    onNavigateToDrawing: () -> Unit
) {
    val titleAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 600, easing = EaseOutBack),
        label = "titleAnim"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 500, delayMillis = 200),
        label = "cardAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(BgGradientStart, BgGradientMid, BgGradientEnd))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Title
            Text(
                text = "Mandala Flow",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .graphicsLayer(alpha = titleAlpha, scaleX = titleAlpha, scaleY = titleAlpha)
                    .padding(bottom = 32.dp)
            )

            // Card
            Box(
                modifier = Modifier
                    .graphicsLayer(alpha = cardAlpha, translationY = (1f - cardAlpha) * 30f)
                    .shadow(8.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .padding(horizontal = 40.dp, vertical = 32.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Coloring Book
                    HomeItem(
                        label = "Coloring Book",
                        gradient = Brush.linearGradient(listOf(ColoringGradientStart, ColoringGradientEnd)),
                        onClick = onNavigateToGallery
                    )
                    // Drawing
                    HomeItem(
                        label = "Drawing",
                        gradient = Brush.linearGradient(listOf(DrawingGradientStart, DrawingGradientEnd)),
                        onClick = onNavigateToDrawing
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeItem(
    label: String,
    gradient: Brush,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .shadow(6.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(gradient),
            contentAlignment = Alignment.Center
        ) {
            // Simple icon representation using Canvas
            androidx.compose.foundation.Canvas(modifier = Modifier.size(64.dp)) {
                drawIntoCanvas { canvas ->
                    val paint = android.graphics.Paint().apply {
                        color = 0x40FFFFFF
                        style = android.graphics.Paint.Style.FILL
                        isAntiAlias = true
                    }
                    val nCanvas = canvas.nativeCanvas
                    val cx = size.width / 2f
                    val cy = size.height / 2f

                    // Draw abstract mandala icon
                    nCanvas.drawCircle(cx, cy, 20f, paint)
                    paint.style = android.graphics.Paint.Style.STROKE
                    paint.color = 0xFFFFFFFF.toInt()
                    paint.strokeWidth = 1.5f
                    nCanvas.drawCircle(cx, cy, 12f, paint)
                    nCanvas.drawCircle(cx, cy, 24f, paint)

                    // Radial lines
                    for (i in 0 until 8) {
                        val angle = i * Math.PI / 4.0
                        val cos = kotlin.math.cos(angle).toFloat()
                        val sin = kotlin.math.sin(angle).toFloat()
                        nCanvas.drawLine(cx + 12f * cos, cy + 12f * sin, cx + 24f * cos, cy + 24f * sin, paint)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            textAlign = TextAlign.Center
        )
    }
}
