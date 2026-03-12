package com.example.healthapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.healthapp.ui.theme.AppColors

/* ───────────────────── Glass Card ───────────────────── */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    alpha: Float = 0.65f,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier
            .shadow(12.dp, shape, ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.06f))
            .clip(shape)
            .background(Color.White.copy(alpha = alpha))
            .border(1.dp, Color.White.copy(alpha = 0.5f), shape)
            .padding(20.dp),
        content = content,
    )
}

/* ───────────────────── Neumorphic Card ──────────────── */
@Composable
fun NeuCard(
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier
            .shadow(8.dp, shape, ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.06f))
            .clip(shape)
            .background(Color.White)
            .padding(20.dp),
        content = content,
    )
}

/* ───────────────────── Elevated Card ────────────────── */
@Composable
fun ElevatedGlassCard(
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    backgroundColor: Color = Color.White,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier
            .shadow(16.dp, shape, ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.08f))
            .clip(shape)
            .background(backgroundColor)
            .padding(20.dp),
        content = content,
    )
}

/* ───────────────────── Status Pill ──────────────────── */
@Composable
fun StatusPill(activo: Boolean, modifier: Modifier = Modifier) {
    val bgColor = if (activo) AppColors.Success.copy(alpha = 0.15f) else Color(0xFFF1F5F9)
    val textColor = if (activo) AppColors.Success else AppColors.TextLight
    val text = if (activo) "Activo" else "Inactivo"
    val glowColor = if (activo) AppColors.Success.copy(alpha = 0.3f) else Color.Transparent

    Box(
        modifier = modifier
            .then(
                if (activo) Modifier.shadow(6.dp, RoundedCornerShape(999.dp), ambientColor = glowColor, spotColor = glowColor)
                else Modifier
            )
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(textColor)
            )
            Text(text, style = MaterialTheme.typography.labelMedium, color = textColor)
        }
    }
}

/* ───────────────────── Treatment Estado Pill ────────── */
@Composable
fun EstadoPill(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) color.copy(alpha = 0.15f) else Color(0xFFF1F5F9)
    val txtColor = if (selected) color else AppColors.TextLight

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .then(
                if (selected) Modifier.border(1.5.dp, color.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .noRippleClickable(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = txtColor)
    }
}

/* ───────────────────── Avatar placeholder ───────────── */
@Composable
fun AvatarPlaceholder(nombre: String, size: Dp = 48.dp, modifier: Modifier = Modifier) {
    val initials = nombre.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString("")
    val colors = listOf(AppColors.Electric, AppColors.Coral, AppColors.Success, Color(0xFF8B5CF6), Color(0xFFF59E0B))
    val color = colors[nombre.hashCode().mod(colors.size).let { if (it < 0) it + colors.size else it }]

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(initials, style = MaterialTheme.typography.titleMedium, color = color)
    }
}

/* ───────────────────── Helper: no ripple click ──────── */

@Composable
fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier {
    return this.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick,
    )
}
