package com.example.sanaescencia.view.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanaescencia.model.AuthUser
import com.example.sanaescencia.model.RoleType
import com.example.sanaescencia.model.base64ToBitmap
import java.time.LocalDate
import java.time.YearMonth

private val defaultStandardSlots = listOf(
    "08:00 hrs", "09:00 hrs", "10:00 hrs", "11:00 hrs",
    "12:00 hrs", "13:00 hrs", "14:00 hrs", "15:00 hrs",
    "16:00 hrs", "17:00 hrs", "18:00 hrs", "19:00 hrs"
)

private val monthsSpanish = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

private fun makeDateKey(year: Int, monthIndex: Int, day: Int): String {
    val m = (monthIndex + 1).toString().padStart(2, '0')
    val d = day.toString().padStart(2, '0')
    return "$year-$m-$d"
}

private fun getDefaultMonToFriKeys(year: Int, monthIndex: Int): List<String> {
    val yearMonth = YearMonth.of(year, monthIndex + 1)
    val daysInMonth = yearMonth.lengthOfMonth()
    return (1..daysInMonth).filter { day ->
        val dow = LocalDate.of(year, monthIndex + 1, day).dayOfWeek.value
        dow in 1..5 // Lunes a Viernes
    }.map { makeDateKey(year, monthIndex, it) }
}

private fun getDefaultMonToSatKeys(year: Int, monthIndex: Int): List<String> {
    val yearMonth = YearMonth.of(year, monthIndex + 1)
    val daysInMonth = yearMonth.lengthOfMonth()
    return (1..daysInMonth).filter { day ->
        val dow = LocalDate.of(year, monthIndex + 1, day).dayOfWeek.value
        dow in 1..6 // Lunes a Sábado
    }.map { makeDateKey(year, monthIndex, it) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminHoursScreen(
    therapists: List<AuthUser>,
    therapistSchedules: Map<String, List<String>>,
    therapistWorkingDays: Map<String, List<String>>,
    onUpdateSchedule: (email: String, slots: List<String>) -> Unit,
    onUpdateWorkingDays: (email: String, days: List<String>) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTherapist by remember { mutableStateOf<AuthUser?>(null) }
    var editingSlots by remember { mutableStateOf<List<String>>(emptyList()) }
    var editingDays by remember { mutableStateOf<List<String>>(emptyList()) }
    
    // Control de Mes y Año para revisión del Calendario
    var currentMonthIndex by remember { mutableIntStateOf(4) } // Mayo (índice 4) por defecto
    var currentYear by remember { mutableIntStateOf(2025) }
    var showMonthDropdown by remember { mutableStateOf(false) }

    var customSlotInput by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf<String?>(null) }

    if (selectedTherapist != null) {
        val currentTherapist = selectedTherapist!!

        // Cálculo dinámico de días y desplazamiento del mes seleccionado
        val yearMonth = YearMonth.of(currentYear, currentMonthIndex + 1)
        val daysInMonth = yearMonth.lengthOfMonth()
        // Offset de inicio (Lunes=0 ... Domingo=6)
        val firstDayOffset = LocalDate.of(currentYear, currentMonthIndex + 1, 1).dayOfWeek.value - 1
        
        // Días seleccionados activos en el mes actualmente visualizado
        val currentMonthPrefix = "$currentYear-${(currentMonthIndex + 1).toString().padStart(2, '0')}"
        val daysSelectedInCurrentMonth = editingDays.count { it.startsWith(currentMonthPrefix) }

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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Configuración de Agenda",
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
                        Text("RUT: ${currentTherapist.rut.ifBlank { "Sin RUT" }}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text(currentTherapist.detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- SECCIÓN CALENDARIO DE DÍAS DE TRABAJO ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Calendario de Días Laborales",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "$daysSelectedInCurrentMonth días este mes",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Selecciona cualquier mes para revisar y haz clic en cada día para indicar si trabaja:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // CONTENEDOR DEL CALENDARIO CON SELECTOR Y NAVEGACIÓN DE MES
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // BARRA DE NAVEGACIÓN DE MES Y AÑO
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (currentMonthIndex == 0) {
                                            currentMonthIndex = 11
                                            currentYear--
                                        } else {
                                            currentMonthIndex--
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.ChevronLeft, contentDescription = "Mes anterior")
                                }

                                Box {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { showMonthDropdown = true }
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "${monthsSpanish[currentMonthIndex]} $currentYear",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Elegir Mes", tint = MaterialTheme.colorScheme.primary)
                                    }

                                    DropdownMenu(
                                        expanded = showMonthDropdown,
                                        onDismissRequest = { showMonthDropdown = false }
                                    ) {
                                        monthsSpanish.forEachIndexed { index, monthName ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "$monthName $currentYear",
                                                        fontWeight = if (index == currentMonthIndex) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (index == currentMonthIndex) MaterialTheme.colorScheme.primary else Color.Unspecified
                                                    )
                                                },
                                                onClick = {
                                                    currentMonthIndex = index
                                                    showMonthDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        if (currentMonthIndex == 11) {
                                            currentMonthIndex = 0
                                            currentYear++
                                        } else {
                                            currentMonthIndex++
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.ChevronRight, contentDescription = "Siguiente mes")
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Botones de selección rápida para el mes visualizado
                            val currentMonToFri = getDefaultMonToFriKeys(currentYear, currentMonthIndex)
                            val currentMonToSat = getDefaultMonToSatKeys(currentYear, currentMonthIndex)
                            val currentAllMonth = (1..daysInMonth).map { makeDateKey(currentYear, currentMonthIndex, it) }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = editingDays.containsAll(currentMonToFri),
                                    onClick = {
                                        editingDays = (editingDays.filterNot { it.startsWith(currentMonthPrefix) } + currentMonToFri).distinct()
                                    },
                                    label = { Text("Lu-Vi (${monthsSpanish[currentMonthIndex]})", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = editingDays.containsAll(currentMonToSat),
                                    onClick = {
                                        editingDays = (editingDays.filterNot { it.startsWith(currentMonthPrefix) } + currentMonToSat).distinct()
                                    },
                                    label = { Text("Lu-Sá", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = editingDays.containsAll(currentAllMonth),
                                    onClick = {
                                        editingDays = (editingDays.filterNot { it.startsWith(currentMonthPrefix) } + currentAllMonth).distinct()
                                    },
                                    label = { Text("Todo el mes", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = currentAllMonth.none { editingDays.contains(it) },
                                    onClick = {
                                        editingDays = editingDays.filterNot { it.startsWith(currentMonthPrefix) }
                                    },
                                    label = { Text("Limpiar mes", fontSize = 10.sp) }
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Encabezado de días de la semana (Lu a Do)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                listOf("Lu", "Ma", "Mi", "Ju", "Vi", "Sá", "Do").forEach { dayHeader ->
                                    Text(
                                        text = dayHeader,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Matriz de días del mes dinámico
                            val totalCells = firstDayOffset + daysInMonth
                            val totalRows = (totalCells + 6) / 7
                            var dayCounter = 1

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (week in 0 until totalRows) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceAround
                                    ) {
                                        for (col in 0..6) {
                                            val cellIndex = week * 7 + col
                                            if (cellIndex < firstDayOffset || dayCounter > daysInMonth) {
                                                Spacer(modifier = Modifier.weight(1f).height(38.dp))
                                            } else {
                                                val dayNum = dayCounter
                                                val dateKey = makeDateKey(currentYear, currentMonthIndex, dayNum)
                                                val isWorkingDay = editingDays.contains(dateKey)

                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(38.dp)
                                                        .padding(2.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(
                                                            if (isWorkingDay) MaterialTheme.colorScheme.primary
                                                            else Color(0xFFF0F0F0)
                                                        )
                                                        .clickable {
                                                            editingDays = if (isWorkingDay) {
                                                                editingDays - dateKey
                                                            } else {
                                                                editingDays + dateKey
                                                            }
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Text(
                                                            text = dayNum.toString(),
                                                            fontSize = 12.sp,
                                                            fontWeight = if (isWorkingDay) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (isWorkingDay) Color.White else Color.DarkGray
                                                        )
                                                        if (isWorkingDay) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(4.dp)
                                                                    .clip(CircleShape)
                                                                    .background(Color.White)
                                                            )
                                                        }
                                                    }
                                                }
                                                dayCounter++
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- SECCIÓN HORARIOS DE ATENCIÓN (AGREGAR Y ELIMINAR BLOQUES) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bloques Horarios Asignados",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (editingSlots.isNotEmpty()) {
                    TextButton(onClick = { editingSlots = emptyList() }) {
                        Text("Eliminar Todos", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            }

            Text(
                text = "Horarios registrados para atención clínica. Agrega o elimina bloques de tiempo:",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Formulario para Agregar Horario
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Agregar Nuevo Bloque Horario",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customSlotInput,
                            onValueChange = { customSlotInput = it },
                            placeholder = { Text("Ej: 09:00 hrs, 15:30 hrs") },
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
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de Horas Registradas con botón para eliminarlas individualmente
            if (editingSlots.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("No hay horarios registrados.", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = { editingSlots = defaultStandardSlots }) {
                            Text("Cargar Estándar")
                        }
                    }
                }
            } else {
                Text(
                    text = "Horarios Actuales (${editingSlots.size}):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    editingSlots.sorted().forEach { slot ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            tonalElevation = 1.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = slot,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { editingSlots = editingSlots - slot },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Eliminar horario",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Botón Guardar Agenda
            Button(
                onClick = {
                    onUpdateSchedule(currentTherapist.email, editingSlots.sorted())
                    onUpdateWorkingDays(currentTherapist.email, editingDays.sorted())
                    successMessage = "Horarios y calendario guardados para ${currentTherapist.name}"
                    selectedTherapist = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar Agenda (${editingDays.size} días / ${editingSlots.size} bloques)", fontWeight = FontWeight.Bold)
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
                text = "Selecciona un terapeuta para asignar sus días de calendario y horarios de atención",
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
                        val assignedDays = therapistWorkingDays[therapist.email] ?: getDefaultMonToFriKeys(2025, 4)

                        ElevatedCard(
                            onClick = {
                                selectedTherapist = therapist
                                editingSlots = therapistSchedules[therapist.email] ?: defaultStandardSlots.take(5)
                                editingDays = therapistWorkingDays[therapist.email] ?: getDefaultMonToFriKeys(2025, 4)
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
                                        text = "RUT: ${therapist.rut.ifBlank { "Sin RUT" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = therapist.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        AssistChip(
                                            onClick = {
                                                selectedTherapist = therapist
                                                editingSlots = therapistSchedules[therapist.email] ?: defaultStandardSlots.take(5)
                                                editingDays = therapistWorkingDays[therapist.email] ?: getDefaultMonToFriKeys(2025, 4)
                                            },
                                            label = {
                                                Text(
                                                    "${assignedDays.size} días / ${assignedSlots.size} bloques",
                                                    fontSize = 10.sp
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(13.dp))
                                            }
                                        )
                                    }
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
