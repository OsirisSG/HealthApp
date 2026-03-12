package com.example.healthapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.healthapp.data.Genero
import com.example.healthapp.data.Paciente
import com.example.healthapp.ui.components.AvatarPlaceholder
import com.example.healthapp.ui.components.StatusPill
import com.example.healthapp.ui.theme.AppColors
import com.example.healthapp.viewmodel.HealthViewModel

@Composable
fun PacientesScreen(viewModel: HealthViewModel) {
    val pacientes by viewModel.pacientes.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editingPaciente by remember { mutableStateOf<Paciente?>(null) }

    Box(Modifier.fillMaxSize().background(AppColors.Bone)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Pacientes", style = MaterialTheme.typography.headlineMedium, color = AppColors.TextPrimary)
                        Text("${pacientes.size} registros", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            items(pacientes, key = { it.id }) { paciente ->
                PacienteCard(
                    paciente = paciente,
                    onEdit = { editingPaciente = it; showDialog = true },
                    onDelete = { viewModel.deletePaciente(it) },
                )
            }

            item { Spacer(Modifier.height(80.dp)) }
        }

        // FAB
        FloatingActionButton(
            onClick = { editingPaciente = null; showDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 100.dp)
                .shadow(16.dp, RoundedCornerShape(20.dp), ambientColor = AppColors.Electric.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(20.dp),
            containerColor = AppColors.Electric,
            contentColor = Color.White,
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Agregar paciente")
        }
    }

    if (showDialog) {
        PacienteDialog(
            paciente = editingPaciente,
            onDismiss = { showDialog = false },
            onSave = { nombre, edad, genero ->
                if (editingPaciente != null) {
                    viewModel.updatePaciente(editingPaciente!!.copy(nombre = nombre, edad = edad, genero = genero))
                } else {
                    viewModel.insertPaciente(nombre, edad, genero)
                }
                showDialog = false
            },
        )
    }
}

/* ───── Patient Card ───── */
@Composable
fun PacienteCard(
    paciente: Paciente,
    onEdit: (Paciente) -> Unit,
    onDelete: (Paciente) -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    var showActions by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, shape, ambientColor = Color.Black.copy(alpha = 0.04f))
            .clip(shape)
            .background(Color.White)
            .clickable { showActions = !showActions }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AvatarPlaceholder(nombre = paciente.nombre)

        Column(modifier = Modifier.weight(1f)) {
            Text(paciente.nombre, style = MaterialTheme.typography.titleLarge, color = AppColors.TextPrimary)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${paciente.edad} años", style = MaterialTheme.typography.bodySmall)
                Text("•", style = MaterialTheme.typography.bodySmall)
                Text(paciente.genero.displayName, style = MaterialTheme.typography.bodySmall)
            }
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusPill(activo = paciente.activo)

            AnimatedVisibility(visible = showActions, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { onEdit(paciente) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Editar", tint = AppColors.Electric, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onDelete(paciente) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = AppColors.Coral, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

/* ───── Add/Edit Dialog ───── */
@Composable
fun PacienteDialog(
    paciente: Paciente?,
    onDismiss: () -> Unit,
    onSave: (String, Int, Genero) -> Unit,
) {
    var nombre by remember { mutableStateOf(paciente?.nombre ?: "") }
    var edad by remember { mutableStateOf(paciente?.edad?.toString() ?: "") }
    var genero by remember { mutableStateOf(paciente?.genero ?: Genero.Hombre) }
    val isEditing = paciente != null

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        title = {
            Text(
                if (isEditing) "Editar Paciente" else "Nuevo Paciente",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Electric,
                        unfocusedBorderColor = AppColors.BoneDark,
                    ),
                )
                OutlinedTextField(
                    value = edad,
                    onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 3) edad = it },
                    label = { Text("Edad") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Electric,
                        unfocusedBorderColor = AppColors.BoneDark,
                    ),
                )
                Text("Género", style = MaterialTheme.typography.labelLarge, color = AppColors.TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Genero.entries.forEach { g ->
                        val selected = genero == g
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) AppColors.Electric.copy(alpha = 0.12f) else AppColors.BoneDark.copy(alpha = 0.5f))
                                .clickable { genero = g }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Text(
                                g.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) AppColors.Electric else AppColors.TextSecondary,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val edadInt = edad.toIntOrNull() ?: 0
                    if (nombre.isNotBlank() && edadInt > 0) onSave(nombre, edadInt, genero)
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Electric),
            ) {
                Text(if (isEditing) "Guardar" else "Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = AppColors.TextSecondary) }
        },
    )
}
