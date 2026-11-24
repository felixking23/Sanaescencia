package com.example.sanaescencia.view.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanaescencia.model.AuthUser
import com.example.sanaescencia.model.RoleType
import com.example.sanaescencia.model.base64ToBitmap

private val defaultStandardSlots = listOf(
    "08:00 hrs", "09:00 hrs", "10:00 hrs", "11:00 hrs",
    "12:00 hrs", "13:00 hrs", "14:00 hrs", "15:00 hrs",
    "16:00 hrs", "17:00 hrs", "18:00 hrs", "19:00 hrs"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminHoursScreen(
    therapists: List<AuthUser>,
    therapistSchedules: Map<String, List<String>>,
    onUpdateSchedule: (email: String, slots: List<String>) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTherapist by remember { mutableStateOf<AuthUser?>(null) }
    var editingSlots by remember { mutableStateOf<List<String>>(emptyList()) }
    var customSlotInput by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf<String?>(null) }

    if (selectedTherapist != null) {
        val currentTherapist = selectedTherapist!!
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header con botón volver
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = { selectedTherapist = null }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Horarios de Atención",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentTherapist.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tarjeta Info Terapeuta
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val bitmap = base64ToBitmap(currentTherapist.profileImageUri)
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0F7FA)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Color(0xFF00796B))
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(currentTherapist.name, fontWeight = FontWeight.Bold)
                        Text("RUT: ${if (currentTherapist.rut.isNotBlank()) currentTherapist.rut else "Sin RUT"}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text(currentTherapist.detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Título de Bloques
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Seleccionar Horarios Disponibles",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row {
                    TextButton(onClick = { editingSlots = defaultStandardSlots }) {
                        Text("Todos", fontSize = 12.sp)
                    }
                    TextButton(onClick = { editingSlots = emptyList() }) {
                        Text("Ninguno", fontSize = 12.sp)
                    }
                }
            }

            Text(
                text = "Toca un bloque para activarlo o desactivarlo para la agenda de este terapeuta:",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Chips de horarios estándar
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val allSlots = (defaultStandardSlots + editingSlots).distinct()
                allSlots.forEach { slot ->
                    val isSelected = editingSlots.contains(slot)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            editingSlots = if (isSelected) {
                                editingSlots - slot
                            } else {
                                editingSlots + slot
                            }
                        },
                        label = { Text(slot, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Agregar bloque personalizado
            Text(
                text = "Agregar Bloque Horario Personalizado",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customSlotInput,
                    onValueChange = { customSlotInput = it },
                    placeholder = { Text("Ej: 13:30 hrs") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (customSlotInput.isNotBlank()) {
                            val formatted = if (customSlotInput.contains("hrs", ignoreCase = true)) customSlotInput.trim() else "${customSlotInput.trim()} hrs"
                            if (!editingSlots.contains(formatted)) {
                                editingSlots = editingSlots + formatted
                            }
                            customSlotInput = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Agregar")
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Botón Guardar
            Button(
                onClick = {
                    onUpdateSchedule(currentTherapist.email, editingSlots.sorted())
                    successMessage = "Horarios guardados correctamente para ${currentTherapist.name}"
                    selectedTherapist = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar Horarios (${editingSlots.size} Bloques)", fontWeight = FontWeight.Bold)
            }
        }
    } else {
        // Vista Principal: Lista de Terapeutas con Buscador por Nombre y RUT
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Gestión de horas",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Selecciona un terapeuta para asignar sus horarios de atención",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar por nombre o RUT...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            successMessage?.let { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(msg, color = Color(0xFF1B5E20), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        IconButton(onClick = { successMessage = null }) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            val filteredTherapists = therapists.filter { user ->
                user.role == RoleType.TERAPEUTA && (
                    searchQuery.isBlank() ||
                    user.name.contains(searchQuery, ignoreCase = true) ||
                    user.rut.contains(searchQuery, ignoreCase = true)
                )
            }

            if (filteredTherapists.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.PersonSearch, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (searchQuery.isBlank()) "No hay terapeutas registrados aún." else "No se encontraron terapeutas para \"$searchQuery\"",
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredTherapists) { therapist ->
                        val assignedSlots = therapistSchedules[therapist.email] ?: emptyList()

                        ElevatedCard(
                            onClick = {
                                selectedTherapist = therapist
                                editingSlots = therapistSchedules[therapist.email] ?: defaultStandardSlots.take(5)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val bitmap = base64ToBitmap(therapist.profileImageUri)
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE0F7FA)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bitmap != null) {
                                        Image(
                                            bitmap = bitmap.asImageBitmap(),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            Icons.Default.MedicalServices,
                                            contentDescription = null,
                                            tint = Color(0xFF00796B),
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = therapist.name,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "RUT: ${if (therapist.rut.isNotBlank()) therapist.rut else "Sin RUT"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = therapist.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    AssistChip(
                                        onClick = {
                                            selectedTherapist = therapist
                                            editingSlots = therapistSchedules[therapist.email] ?: defaultStandardSlots.take(5)
                                        },
                                        label = {
                                            Text(
                                                if (assignedSlots.isNotEmpty()) "${assignedSlots.size} horarios asignados" else "Sin horarios asignados",
                                                fontSize = 11.sp
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp))
                                        }
                                    )
                                }

                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = "Asignar Horarios",
                                    tint = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
