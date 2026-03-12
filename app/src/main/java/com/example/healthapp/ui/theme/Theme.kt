package com.example.healthapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ── Paleta de colores ─────────────────────────────────────── */
object AppColors {
    val Bone        = Color(0xFFF2F1EB)
    val BoneDark    = Color(0xFFE8E7E1)
    val Electric    = Color(0xFF2563EB)
    val ElectricLight = Color(0xFF60A5FA)
    val ElectricDark  = Color(0xFF1D4ED8)
    val Coral       = Color(0xFFF87171)
    val CoralLight  = Color(0xFFFCA5A5)
    val Success     = Color(0xFF22C55E)
    val SuccessLight = Color(0xFF86EFAC)
    val GlassBg     = Color(0x99FFFFFF)
    val GlassStrong = Color(0xD9FFFFFF)
    val GlassBorder = Color(0x80FFFFFF)
    val TextPrimary   = Color(0xFF1A1A2E)
    val TextSecondary = Color(0xFF64748B)
    val TextLight     = Color(0xFF94A3B8)
    val CardWhite     = Color(0xFFFFFFFF)
}

/* ── Tipografía ────────────────────────────────────────────── */
private val Sans = FontFamily.Default          // Inter si se embeds; Default=Roboto en Android

val AppTypography = Typography(
    headlineLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold,     fontSize = 28.sp, lineHeight = 34.sp),
    headlineMedium= TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold,     fontSize = 22.sp, lineHeight = 28.sp),
    headlineSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
    titleLarge    = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleMedium   = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium,   fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge     = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal,   fontSize = 16.sp, lineHeight = 24.sp, color = AppColors.TextSecondary),
    bodyMedium    = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal,   fontSize = 14.sp, lineHeight = 20.sp, color = AppColors.TextSecondary),
    bodySmall     = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal,   fontSize = 12.sp, lineHeight = 16.sp, color = AppColors.TextLight),
    labelLarge    = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium   = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium,   fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall    = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium,   fontSize = 10.sp, lineHeight = 14.sp),
)

/* ── Formas ────────────────────────────────────────────────── */
val AppShapes = Shapes(
    small      = RoundedCornerShape(12.dp),
    medium     = RoundedCornerShape(24.dp),
    large      = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/* ── Color scheme Material 3 ───────────────────────────────── */
private val LightColorScheme = lightColorScheme(
    primary            = AppColors.Electric,
    onPrimary          = Color.White,
    primaryContainer   = AppColors.ElectricLight,
    onPrimaryContainer = AppColors.ElectricDark,
    secondary          = AppColors.Coral,
    onSecondary        = Color.White,
    secondaryContainer = AppColors.CoralLight,
    tertiary           = AppColors.Success,
    onTertiary         = Color.White,
    tertiaryContainer  = AppColors.SuccessLight,
    background         = AppColors.Bone,
    onBackground       = AppColors.TextPrimary,
    surface            = AppColors.CardWhite,
    onSurface          = AppColors.TextPrimary,
    surfaceVariant     = AppColors.BoneDark,
    onSurfaceVariant   = AppColors.TextSecondary,
    outline            = AppColors.GlassBorder,
)

/* ── Tema de la app ────────────────────────────────────────── */
@Composable
fun HealthAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography  = AppTypography,
        shapes      = AppShapes,
        content     = content,
    )
}
