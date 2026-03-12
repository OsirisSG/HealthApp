package com.example.healthapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.healthapp.ui.components.*
import com.example.healthapp.ui.theme.AppColors
import com.example.healthapp.viewmodel.HealthViewModel

@Composable
fun DashboardScreen(viewModel: HealthViewModel) {
    val citasInicio by viewModel.citasInicio.collectAsState()
    val citasProceso by viewModel.citasProceso.collectAsState()
    val citasFinalizado by viewModel.citasFinalizado.collectAsState()
    val totalPacientes by viewModel.totalPacientes.collectAsState()
    val pacientesActivos by viewModel.pacientesActivos.collectAsState()
    var showBanner by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bone)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // ── Header ──
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Hola, Doctor 👋", style = MaterialTheme.typography.headlineMedium, color = AppColors.TextPrimary)
                Text("¿Cómo se siente hoy?", style = MaterialTheme.typography.bodyMedium)
            }
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(AppColors.Electric.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = AppColors.Electric, modifier = Modifier.size(24.dp))
            }
        }

        // ── Banner Estado de Salud ──
        AnimatedVisibility(visible = showBanner, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = AppColors.Electric.copy(alpha = 0.2f))
                    .clip(RoundedCornerShape(28.dp))
                    .background(AppColors.Electric)
                    .padding(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Text("Estado de Salud", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                        IconButton(onClick = { showBanner = false }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        "Manténgase en buena forma\npara evitar diversas enfermedades",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text("Comenzar", style = MaterialTheme.typography.labelLarge, color = AppColors.Electric)
                    }
                }
            }
        }

        // ── Heart Visualization ──
        Text("Sistema Circulatorio", style = MaterialTheme.typography.headlineSmall)
        HeartVisualization(modifier = Modifier.fillMaxWidth())

        // ── Metric Cards ──
        Text("Resumen de Métricas", style = MaterialTheme.typography.headlineSmall)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            MetricCard(
                title = "Procesos\nIniciados",
                value = citasInicio.toString(),
                icon = Icons.Rounded.PlayArrow,
                color = AppColors.Electric,
                style = MetricStyle.SOLID,
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "En\nCurso",
                value = citasProceso.toString(),
                icon = Icons.Rounded.Autorenew,
                color = AppColors.ElectricLight,
                style = MetricStyle.GLASS,
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Finali-\nzados",
                value = citasFinalizado.toString(),
                icon = Icons.Rounded.CheckCircle,
                color = AppColors.Success,
                style = MetricStyle.NEU,
                modifier = Modifier.weight(1f),
            )
        }

        // ── Condition Section ──
        Text("Tu Condición", style = MaterialTheme.typography.headlineSmall)

        ConditionCard(icon = Icons.Rounded.Favorite, label = "Ritmo Cardíaco", value = "130 bpm", accent = AppColors.Coral, showWave = true)
        ConditionCard(icon = Icons.Rounded.Bloodtype, label = "Presión Arterial", value = "170/60", accent = AppColors.Electric)
        ConditionCard(icon = Icons.Rounded.Science, label = "Hemoglobina", value = "80-90", accent = AppColors.Success)

        // ── Bottom message ──
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(AppColors.Success.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = AppColors.Success, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f)) {
                Text("Estás en buena forma física", style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary)
                Text("$pacientesActivos pacientes activos de $totalPacientes", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/* ───── Metric Card Styles ───── */
enum class MetricStyle { SOLID, GLASS, NEU }

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    style: MetricStyle,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    val bgMod = when (style) {
        MetricStyle.SOLID -> Modifier
            .shadow(12.dp, shape, ambientColor = color.copy(alpha = 0.3f), spotColor = color.copy(alpha = 0.3f))
            .clip(shape)
            .background(color)
        MetricStyle.GLASS -> Modifier
            .shadow(8.dp, shape, ambientColor = Color.Black.copy(alpha = 0.05f))
            .clip(shape)
            .background(Color.White.copy(alpha = 0.65f))
            .border(1.dp, Color.White.copy(alpha = 0.5f), shape)
        MetricStyle.NEU -> Modifier
            .shadow(8.dp, shape, ambientColor = Color.Black.copy(alpha = 0.06f))
            .clip(shape)
            .background(Color.White)
    }
    val contentColor = when (style) {
        MetricStyle.SOLID -> Color.White
        else -> AppColors.TextPrimary
    }
    val iconTint = when (style) {
        MetricStyle.SOLID -> Color.White.copy(alpha = 0.3f)
        MetricStyle.NEU -> color.copy(alpha = 0.2f)
        MetricStyle.GLASS -> color.copy(alpha = 0.3f)
    }

    Box(modifier = modifier.then(bgMod).padding(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = contentColor)
            Text(title, style = MaterialTheme.typography.labelMedium, color = contentColor.copy(alpha = 0.75f))
            if (style == MetricStyle.NEU) {
                Box(Modifier.padding(top = 2.dp)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AppColors.Success, modifier = Modifier.size(20.dp))
                }
            }
        }
        if (style == MetricStyle.GLASS) {
            WaveChart(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                color = color,
            )
        }
    }
}

/* ───── Condition Card ───── */
@Composable
fun ConditionCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    showWave: Boolean = false,
) {
    NeuCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(accent.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Column {
                    Text(label, style = MaterialTheme.typography.bodySmall, color = AppColors.TextLight)
                    Spacer(Modifier.height(2.dp))
                    Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                }
            }
            Box(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Ahora", style = MaterialTheme.typography.labelSmall, color = accent)
            }
        }
        if (showWave) {
            Spacer(Modifier.height(8.dp))
            WaveChart(color = accent)
        }
    }
}
