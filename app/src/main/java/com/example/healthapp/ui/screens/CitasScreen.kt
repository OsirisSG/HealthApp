package com.example.healthapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.healthapp.data.*
import com.example.healthapp.ui.components.AvatarPlaceholder
import com.example.healthapp.ui.components.GlassCard
import com.example.healthapp.ui.theme.AppColors
import com.example.healthapp.viewmodel.HealthViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CitasScreen(viewModel: HealthViewModel) {
    val citasConPaciente by viewModel.citasConPaciente.collectAsState()
    val pacientes by viewModel.pacientes.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var selectedCita by remember { mutableStateOf<CitaConPaciente?>(null) }

    Box(Modifier.fillMaxSize().background(AppColors.Bone)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text("Gestión de Citas", style = MaterialTheme.typography.headlineMedium, color = AppColors.TextPrimary)
                    Text("${citasConPaciente.size} citas registradas", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Detail view for selected cita
            if (selectedCita != null) {
                item {
                    CitaDetailView(
                        citaConPaciente = selectedCita!!,
                        onEstadoChange = { cita, estado ->
                            viewModel.updateEstadoTratamiento(cita, estado)
                            selectedCita = null
                        },
                        onClose = { selectedCita = null },
                    )
                }
            }

            items(citasConPaciente, key = { it.cita.id }) { cp ->
                CitaCard(
                    citaConPaciente = cp,
                    onClick = { selectedCita = cp },
                    onEstadoChange = { cita, estado -> viewModel.updateEstadoTratamiento(cita, estado) },
                    onDelete = { viewModel.deleteCita(it) },
                )
            }

            item { Spacer(Modifier.height(80.dp)) }
        }

        // FAB
        FloatingActionButton(
            onClick = { showForm = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 100.dp)
                .shadow(16.dp, RoundedCornerShape(20.dp), ambientColor = AppColors.Electric.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(20.dp),
            containerColor = AppColors.Electric,
            contentColor = Color.White,
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Nueva cita")
        }
    }

    if (showForm) {
        CitaFormDialog(
            pacientes = pacientes,
            onDismiss = { showForm = false },
            onSave = { pacienteId, tratamiento, tipoCita, duracion, costo ->
                viewModel.insertCita(
                    pacienteId = pacienteId,
                    fecha = System.currentTimeMillis(),
                    tratamiento = tratamiento,
                    duracion = duracion,
                    costo = costo,
                    tipoCita = tipoCita,
                )
                showForm = false
            },
        )
    }
}

/* ───── Cita Card ───── */
@Composable
fun CitaCard(
    citaConPaciente: CitaConPaciente,
    onClick: () -> Unit,
    onEstadoChange: (Cita, EstadoTratamiento) -> Unit,
    onDelete: (Cita) -> Unit,
) {
    val cita = citaConPaciente.cita
    val paciente = citaConPaciente.paciente
    val sdf = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("es")) }
    val estadoColor = when (cita.estadoTratamiento) {
        EstadoTratamiento.Inicio -> AppColors.Electric
        EstadoTratamiento.Proceso -> Color(0xFFF59E0B)
        EstadoTratamiento.Finalizado -> AppColors.Success
    }

    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, shape, ambientColor = Color.Black.copy(alpha = 0.04f))
            .clip(shape)
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                AvatarPlaceholder(nombre = paciente.nombre, size = 40.dp)
                Column {
                    Text(paciente.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                    Text(sdf.format(Date(cita.fecha)), style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = { onDelete(cita) }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Eliminar", tint = AppColors.TextLight, modifier = Modifier.size(16.dp))
            }
        }

        // Treatment info
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(estadoColor.copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(cita.tratamientoNombre, style = MaterialTheme.typography.labelMedium, color = estadoColor)
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(estadoColor.copy(alpha = 0.1f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(cita.estadoTratamiento.displayName, style = MaterialTheme.typography.labelSmall, color = estadoColor)
                }
            }
            Text("$${cita.costo.toInt()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
        }

        // Estado pills
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EstadoTratamiento.entries.forEach { estado ->
                val isSelected = cita.estadoTratamiento == estado
                val pillColor = when (estado) {
                    EstadoTratamiento.Inicio -> AppColors.Electric
                    EstadoTratamiento.Proceso -> Color(0xFFF59E0B)
                    EstadoTratamiento.Finalizado -> AppColors.Success
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isSelected) pillColor.copy(alpha = 0.15f) else Color(0xFFF8FAFC))
                        .then(if (isSelected) Modifier.border(1.dp, pillColor.copy(alpha = 0.4f), RoundedCornerShape(999.dp)) else Modifier)
                        .clickable { onEstadoChange(cita, estado) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(estado.displayName, style = MaterialTheme.typography.labelSmall, color = if (isSelected) pillColor else AppColors.TextLight)
                }
            }
        }
    }
}

/* ───── Cita Detail (right screen style) ───── */
@Composable
fun CitaDetailView(
    citaConPaciente: CitaConPaciente,
    onEstadoChange: (Cita, EstadoTratamiento) -> Unit,
    onClose: () -> Unit,
) {
    val cita = citaConPaciente.cita
    val paciente = citaConPaciente.paciente
    val sdf = remember { SimpleDateFormat("dd 'de' MMMM 'a las' HH:mm", Locale("es")) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Reservar una nueva visita", style = MaterialTheme.typography.headlineSmall, color = AppColors.TextPrimary)
            IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = AppColors.TextLight)
            }
        }

        // Location
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = AppColors.Electric, modifier = Modifier.size(18.dp))
            Text("Centro Médico", style = MaterialTheme.typography.bodyMedium, color = AppColors.TextSecondary)
        }

        // Type pills
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Chequeo", "Consulta").forEach { tipo ->
                val isSelected = cita.tipoCita == tipo
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isSelected) AppColors.Electric.copy(alpha = 0.1f) else Color(0xFFF1F5F9))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(tipo, style = MaterialTheme.typography.labelLarge, color = if (isSelected) AppColors.Electric else AppColors.TextSecondary)
                }
            }
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(AppColors.Electric.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Phone, contentDescription = null, tint = AppColors.Electric, modifier = Modifier.size(20.dp))
            }
        }

        // Appointment info
        GlassCard(modifier = Modifier.fillMaxWidth(), radius = 20.dp, alpha = 0.5f) {
            Text("Tu cita", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(sdf.format(Date(cita.fecha)), style = MaterialTheme.typography.bodyLarge, color = AppColors.TextPrimary)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppColors.BoneDark.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = AppColors.TextSecondary, modifier = Modifier.size(14.dp))
                        Text("Estudio", style = MaterialTheme.typography.labelSmall, color = AppColors.TextSecondary)
                    }
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppColors.Success.copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AppColors.Success, modifier = Modifier.size(14.dp))
                        Text("Confirmada", style = MaterialTheme.typography.labelSmall, color = AppColors.Success)
                    }
                }
            }
        }

        // Visit type (blue card)
        Box(
            Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = AppColors.Electric.copy(alpha = 0.2f))
                .clip(RoundedCornerShape(24.dp))
                .background(AppColors.Electric)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Tipo de visita", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Visit type card 1
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(cita.tipoCita, style = MaterialTheme.typography.labelLarge, color = Color.White)
                            Text("Tiempo", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                            Text(cita.duracion, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            Box(Modifier.align(Alignment.End)) {
                                Icon(Icons.Rounded.ArrowOutward, contentDescription = null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    // Visit type card 2
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Seguimiento", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            Text("Tiempo", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                            Text("1h", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            Box(Modifier.align(Alignment.End)) {
                                Icon(Icons.Rounded.ArrowOutward, contentDescription = null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Doctor info
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFF8FAFC))
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AvatarPlaceholder(nombre = "Doctor", size = 52.dp)
            Column(Modifier.weight(1f)) {
                Text("Doctor Especialista", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                Text(cita.tratamientoNombre, style = MaterialTheme.typography.bodySmall, color = AppColors.TextSecondary)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = AppColors.TextLight, modifier = Modifier.size(14.dp))
                        Text("10:00", style = MaterialTheme.typography.labelSmall, color = AppColors.TextSecondary)
                    }
                    Text("$${cita.costo.toInt()}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AppColors.Electric)
                }
            }
        }
    }
}

/* ───── Cita Form Dialog ───── */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitaFormDialog(
    pacientes: List<Paciente>,
    onDismiss: () -> Unit,
    onSave: (Long, String, String, String, Double) -> Unit,
) {
    var selectedPacienteId by remember { mutableStateOf(pacientes.firstOrNull()?.id ?: 0L) }
    var tratamiento by remember { mutableStateOf("") }
    var tipoCita by remember { mutableStateOf("Consulta") }
    var duracion by remember { mutableStateOf("30m") }
    var costo by remember { mutableStateOf("") }
    var expandedPaciente by remember { mutableStateOf(false) }

    val tratamientos = listOf("Cardiología", "Hepatología", "Neurología", "Traumatología", "Dermatología", "General")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        title = { Text("Nueva Cita", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Patient selector
                Text("Paciente", style = MaterialTheme.typography.labelLarge, color = AppColors.TextPrimary)
                ExposedDropdownMenuBox(expanded = expandedPaciente, onExpandedChange = { expandedPaciente = it }) {
                    OutlinedTextField(
                        value = pacientes.find { it.id == selectedPacienteId }?.nombre ?: "Seleccionar",
                        onValueChange = {},
                        readOnly = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPaciente) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.Electric, unfocusedBorderColor = AppColors.BoneDark),
                    )
                    ExposedDropdownMenu(expanded = expandedPaciente, onDismissRequest = { expandedPaciente = false }) {
                        pacientes.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.nombre) },
                                onClick = { selectedPacienteId = p.id; expandedPaciente = false },
                            )
                        }
                    }
                }

                // Treatment pills
                Text("Tratamiento", style = MaterialTheme.typography.labelLarge, color = AppColors.TextPrimary)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in tratamientos.chunked(3)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { t ->
                                val sel = tratamiento == t
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (sel) AppColors.Electric.copy(alpha = 0.12f) else Color(0xFFF1F5F9))
                                        .then(if (sel) Modifier.border(1.dp, AppColors.Electric.copy(alpha = 0.4f), RoundedCornerShape(999.dp)) else Modifier)
                                        .clickable { tratamiento = t }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(t, style = MaterialTheme.typography.labelMedium, color = if (sel) AppColors.Electric else AppColors.TextSecondary)
                                }
                            }
                        }
                    }
                }

                // Type pills
                Text("Tipo de cita", style = MaterialTheme.typography.labelLarge, color = AppColors.TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Consulta", "Chequeo", "Consulta Inicial").forEach { tipo ->
                        val sel = tipoCita == tipo
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (sel) AppColors.Electric.copy(alpha = 0.12f) else Color(0xFFF1F5F9))
                                .clickable { tipoCita = tipo }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(tipo, style = MaterialTheme.typography.labelMedium, color = if (sel) AppColors.Electric else AppColors.TextSecondary)
                        }
                    }
                }

                // Duration + Cost
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = duracion,
                        onValueChange = { duracion = it },
                        label = { Text("Duración") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.Electric, unfocusedBorderColor = AppColors.BoneDark),
                    )
                    OutlinedTextField(
                        value = costo,
                        onValueChange = { costo = it },
                        label = { Text("Costo $") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.Electric, unfocusedBorderColor = AppColors.BoneDark),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (tratamiento.isNotBlank() && selectedPacienteId > 0) {
                        onSave(selectedPacienteId, tratamiento, tipoCita, duracion, costo.toDoubleOrNull() ?: 0.0)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Electric),
            ) { Text("Registrar Cita") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = AppColors.TextSecondary) }
        },
    )
}
