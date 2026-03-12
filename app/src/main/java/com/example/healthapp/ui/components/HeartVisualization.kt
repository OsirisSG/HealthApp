package com.example.healthapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.healthapp.ui.theme.AppColors

/* ───────── Heart Visualization with floating labels ───────── */

@Composable
fun HeartVisualization(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "hb")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scale",
    )
    val floatY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float",
    )
    val floatY2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, delayMillis = 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float2",
    )

    Box(modifier = modifier.height(340.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
        // Heart canvas
        Canvas(
            modifier = Modifier
                .size(240.dp)
                .graphicsLayer(scaleX = scale, scaleY = scale)
        ) {
            drawHeart()
        }

        // Floating labels
        FloatingGlassLabel(
            text = "Ritmo Cardíaco",
            value = "130 bpm",
            dotColor = AppColors.Coral,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 12.dp, y = (40 + floatY).dp)
        )
        FloatingGlassLabel(
            text = "Presión Arterial",
            value = "170/60",
            dotColor = AppColors.Electric,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-8).dp, y = (20 + floatY2).dp)
        )
        FloatingGlassLabel(
            text = "Hemoglobina",
            value = "80-90",
            dotColor = AppColors.Success,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 20.dp, y = (-30 + floatY).dp)
        )

        // Blue annotation dots on heart
        Box(
            Modifier
                .align(Alignment.Center)
                .offset(x = (-30).dp, y = (-20).dp)
                .size(14.dp)
                .clip(CircleShape)
                .background(AppColors.Electric)
                .border(2.dp, Color.White, CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.Center)
                .offset(x = 25.dp, y = 10.dp)
                .size(14.dp)
                .clip(CircleShape)
                .background(AppColors.Electric)
                .border(2.dp, Color.White, CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.Center)
                .offset(x = 0.dp, y = 35.dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(AppColors.Coral)
                .border(2.dp, Color.White, CircleShape)
        )
    }
}

/* ─────── Heart path drawing ─────── */
private fun DrawScope.drawHeart() {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    val heartPath = Path().apply {
        moveTo(cx, cy + h * 0.30f)
        cubicTo(cx - w * 0.02f, cy + h * 0.20f, cx - w * 0.38f, cy + h * 0.10f, cx - w * 0.38f, cy - h * 0.08f)
        cubicTo(cx - w * 0.38f, cy - h * 0.30f, cx - w * 0.18f, cy - h * 0.38f, cx, cy - h * 0.18f)
        cubicTo(cx + w * 0.18f, cy - h * 0.38f, cx + w * 0.38f, cy - h * 0.30f, cx + w * 0.38f, cy - h * 0.08f)
        cubicTo(cx + w * 0.38f, cy + h * 0.10f, cx + w * 0.02f, cy + h * 0.20f, cx, cy + h * 0.30f)
        close()
    }

    // Glow shadow
    drawPath(
        heartPath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0x40FF4B4B), Color.Transparent),
            center = Offset(cx, cy),
            radius = w * 0.55f,
        ),
    )

    // Main fill gradient
    drawPath(
        heartPath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6B6B), Color(0xFFCC2936), Color(0xFF8B1A1A)),
            center = Offset(cx - w * 0.08f, cy - h * 0.10f),
            radius = w * 0.50f,
        ),
    )

    // Specular highlight (top-left)
    val highlightPath = Path().apply {
        moveTo(cx - w * 0.12f, cy - h * 0.28f)
        cubicTo(cx - w * 0.25f, cy - h * 0.30f, cx - w * 0.30f, cy - h * 0.10f, cx - w * 0.18f, cy - h * 0.06f)
        cubicTo(cx - w * 0.08f, cy - h * 0.12f, cx - w * 0.05f, cy - h * 0.25f, cx - w * 0.12f, cy - h * 0.28f)
        close()
    }
    drawPath(
        highlightPath,
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
            center = Offset(cx - w * 0.18f, cy - h * 0.20f),
            radius = w * 0.18f,
        ),
    )

    // Veins (thin lines)
    val veinColor = Color(0xFF991B1B).copy(alpha = 0.35f)
    drawLine(veinColor, Offset(cx, cy - h * 0.12f), Offset(cx - w * 0.08f, cy + h * 0.10f), strokeWidth = 2f)
    drawLine(veinColor, Offset(cx, cy - h * 0.12f), Offset(cx + w * 0.06f, cy + h * 0.08f), strokeWidth = 1.5f)
    drawLine(veinColor, Offset(cx - w * 0.08f, cy + h * 0.10f), Offset(cx - w * 0.02f, cy + h * 0.22f), strokeWidth = 1.2f)
    drawLine(veinColor, Offset(cx + w * 0.06f, cy + h * 0.08f), Offset(cx + w * 0.02f, cy + h * 0.20f), strokeWidth = 1.2f)

    // Aorta-like tubes at top
    val aortaColor = Color(0xFFDC2626).copy(alpha = 0.6f)
    drawLine(aortaColor, Offset(cx - w * 0.05f, cy - h * 0.18f), Offset(cx - w * 0.12f, cy - h * 0.34f), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(aortaColor, Offset(cx + w * 0.05f, cy - h * 0.18f), Offset(cx + w * 0.10f, cy - h * 0.32f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawLine(Color(0xFFEF4444).copy(alpha = 0.5f), Offset(cx, cy - h * 0.16f), Offset(cx, cy - h * 0.36f), strokeWidth = 4f, cap = StrokeCap.Round)

    // Outline
    drawPath(heartPath, color = Color(0xFF7F1D1D).copy(alpha = 0.2f), style = Stroke(width = 1.5f))
}

/* ─────── Floating glass label ─────── */
@Composable
fun FloatingGlassLabel(
    text: String,
    value: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = Color.Black.copy(alpha = 0.05f))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.85f))
            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Column {
            Text(text, style = MaterialTheme.typography.labelSmall, color = AppColors.TextLight)
            Text(value, style = MaterialTheme.typography.labelLarge, color = AppColors.TextPrimary)
        }
    }
}

/* ───────── Wave line chart (decorative) ───────── */
@Composable
fun WaveChart(
    modifier: Modifier = Modifier,
    color: Color = AppColors.Electric,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
        ),
        label = "phase",
    )

    Canvas(modifier = modifier.fillMaxWidth().height(50.dp)) {
        val w = size.width
        val h = size.height
        val midY = h / 2f
        val path = Path()
        path.moveTo(0f, midY)
        for (x in 0..w.toInt() step 2) {
            val xf = x.toFloat()
            val angle = (xf / w * 720f + phase) * (Math.PI / 180f)
            val y = midY + (h * 0.3f * kotlin.math.sin(angle)).toFloat()
            path.lineTo(xf, y)
        }
        drawPath(path, color = color.copy(alpha = 0.5f), style = Stroke(width = 2.5f, cap = StrokeCap.Round))

        // Second wave, offset
        val path2 = Path()
        path2.moveTo(0f, midY)
        for (x in 0..w.toInt() step 2) {
            val xf = x.toFloat()
            val angle = (xf / w * 540f + phase + 90) * (Math.PI / 180f)
            val y = midY + (h * 0.2f * kotlin.math.sin(angle)).toFloat()
            path2.lineTo(xf, y)
        }
        drawPath(path2, color = color.copy(alpha = 0.25f), style = Stroke(width = 1.5f, cap = StrokeCap.Round))
    }
}
