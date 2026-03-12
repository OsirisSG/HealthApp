package com.example.healthapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.healthapp.data.CitaConPaciente
import com.example.healthapp.data.EstadoTratamiento
import com.example.healthapp.ui.components.AvatarPlaceholder
import com.example.healthapp.ui.theme.AppColors
import com.example.healthapp.viewmodel.HealthViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReportesScreen(viewModel: HealthViewModel) {
    val citasConPaciente by viewModel.citasConPaciente.collectAsState()
    val totalPacientes by viewModel.totalPacientes.collectAsState()
    val pacientesActivos by viewModel.pacientesActivos.collectAsState()
    val citasInicio by viewModel.citasInicio.collectAsState()
    val citasProceso by viewModel.citasProceso.collectAsState()
    val citasFinalizado by viewModel.citasFinalizado.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppColors.Bone),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column {
                Text("Reportes", style = MaterialTheme.typography.headlineMedium, color = AppColors.TextPrimary)
                Text("Módulo de reportes y estadísticas", style = MaterialTheme.typography.bodyMedium)
            }
        }

        // ── Summary cards ──
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryChip("Total Pacientes", totalPacientes.toString(), AppColors.Electric, Modifier.weight(1f))
                SummaryChip("Activos", pacientesActivos.toString(), AppColors.Success, Modifier.weight(1f))
                SummaryChip("Inactivos", (totalPacientes - pacientesActivos).toString(), AppColors.TextLight, Modifier.weight(1f))
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryChip("Inicio", citasInicio.toString(), AppColors.Electric, Modifier.weight(1f))
                SummaryChip("En Proceso", citasProceso.toString(), Color(0xFFF59E0B), Modifier.weight(1f))
                SummaryChip("Finalizados", citasFinalizado.toString(), AppColors.Success, Modifier.weight(1f))
            }
        }

        // ── Table header ──
        item {
            Spacer(Modifier.height(6.dp))
            Text("Pacientes vs. Tratamientos", style = MaterialTheme.typography.headlineSmall, color = AppColors.TextPrimary)
        }

        item {
            // Table header row
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(AppColors.Electric.copy(alpha = 0.08f))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Paciente", style = MaterialTheme.typography.labelLarge, color = AppColors.Electric, modifier = Modifier.weight(1.5f))
                Text("Tratamiento", style = MaterialTheme.typography.labelLarge, color = AppColors.Electric, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                Text("Estado", style = MaterialTheme.typography.labelLarge, color = AppColors.Electric, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("Costo", style = MaterialTheme.typography.labelLarge, color = AppColors.Electric, modifier = Modifier.weight(0.7f), textAlign = TextAlign.End)
            }
        }

        // ── Table rows ──
        itemsIndexed(citasConPaciente) { index, cp ->
            ReporteRow(cp, isEven = index % 2 == 0, isLast = index == citasConPaciente.size - 1)
        }

        if (citasConPaciente.isEmpty()) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                        .background(Color.White)
                        .padding(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.TableChart, contentDescription = null, tint = AppColors.TextLight, modifier = Modifier.size(40.dp))
                        Text("Sin datos disponibles", style = MaterialTheme.typography.bodyMedium, color = AppColors.TextLight)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

/* ───── Summary Chip ───── */
@Composable
fun SummaryChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.04f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
    }
}

/* ───── Report Table Row ───── */
@Composable
fun ReporteRow(cp: CitaConPaciente, isEven: Boolean, isLast: Boolean) {
    val sdf = remember { SimpleDateFormat("dd/MM/yy", Locale("es")) }
    val estadoColor = when (cp.cita.estadoTratamiento) {
        EstadoTratamiento.Inicio -> AppColors.Electric
        EstadoTratamiento.Proceso -> Color(0xFFF59E0B)
        EstadoTratamiento.Finalizado -> AppColors.Success
    }
    val shape = if (isLast) RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp) else RoundedCornerShape(0.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isEven) Color.White else Color(0xFFFAFAFA))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Patient
        Row(Modifier.weight(1.5f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AvatarPlaceholder(nombre = cp.paciente.nombre, size = 30.dp)
            Column {
                Text(cp.paciente.nombre, style = MaterialTheme.typography.labelMedium, color = AppColors.TextPrimary, maxLines = 1)
                Text("${cp.paciente.edad} años", style = MaterialTheme.typography.labelSmall, color = AppColors.TextLight)
            }
        }

        // Treatment
        Text(cp.cita.tratamientoNombre, style = MaterialTheme.typography.labelMedium, color = AppColors.TextSecondary, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center, maxLines = 1)

        // Estado
        Box(
            Modifier
                .weight(1f)
                .wrapContentWidth(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(999.dp))
                .background(estadoColor.copy(alpha = 0.1f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(cp.cita.estadoTratamiento.displayName, style = MaterialTheme.typography.labelSmall, color = estadoColor, maxLines = 1)
        }

        // Cost
        Text("$${cp.cita.costo.toInt()}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary, modifier = Modifier.weight(0.7f), textAlign = TextAlign.End)
    }
}
