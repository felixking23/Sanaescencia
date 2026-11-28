package com.example.sanaescencia.view.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanaescencia.model.AppointmentModality
import com.example.sanaescencia.model.BoxStatus
import com.example.sanaescencia.model.Specialty
import com.example.sanaescencia.repository.SanaesenciaRepository
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    preselectedSpecialty: Specialty? = null,
    boxes: List<BoxStatus>,
    onBookSuccess: (Specialty, String, String, AppointmentModality, Int?, Long) -> Unit
) {
    val specialties by SanaesenciaRepository.specialties.collectAsState()

    var currentStep by remember { mutableIntStateOf(if (preselectedSpecialty != null) 3 else 1) }

    var selectedProfessional by remember { mutableStateOf(preselectedSpecialty?.professional ?: "") }
    var selectedSpecialty by remember { mutableStateOf(preselectedSpecialty) }

    var selectedDateMillis by remember { mutableStateOf<Long?>(System.currentTimeMillis()) }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    val dateFormatter = remember {
        SimpleDateFormat("EEEE d 'de' MMMM, yyyy", Locale("es", "ES"))
    }
    val displayDate = remember(selectedDateMillis) {
        selectedDateMillis?.let { dateFormatter.format(Date(it)) } ?: "Seleccionar fecha"
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis()
    )

    var selectedTime24h by remember { mutableStateOf("15:00") }
    var selectedModality by remember { mutableStateOf(AppointmentModality.PRESENCIA_LOS_VILOS) }

    val professionals = specialties.map { it.professional }.distinct()
    val servicesForProfessional = specialties.filter { it.professional == selectedProfessional }

    // Horas en formato 24 horas
    val timeSlots24h = listOf(
        "08:00", "09:00", "10:00", "11:00", "12:00",
        "14:00", "15:00", "16:00", "17:00", "18:00", "19:30"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Agendar Cita Terapéutica",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Paso $currentStep de 5: " + when(currentStep) {
                        1 -> "Elegir Profesional"
                        2 -> "Elegir Servicio"
                        3 -> "Disponibilidad (Calendario y Hora 24h)"
                        4 -> "Elegir Modalidad"
                        else -> "Confirmar Agenda"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (currentStep > 1 && preselectedSpecialty == null) {
                TextButton(onClick = { currentStep-- }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Atrás")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { currentStep / 5f },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (currentStep) {
                1 -> {
                    Column {
                        Text("1. Selecciona al Profesional / Terapeuta:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(professionals) { prof ->
                                val profSpecialties = specialties.filter { it.professional == prof }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedProfessional = prof
                                            selectedSpecialty = profSpecialties.firstOrNull()
                                            currentStep = 2
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selectedProfessional == prof)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(prof, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                            Text("${profSpecialties.size} servicios disponibles", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        }
                                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Column {
                        Text("2. Servicios de $selectedProfessional:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(servicesForProfessional) { service ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedSpecialty = service
                                            currentStep = 3
                                        },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(service.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                            Text("$${service.price}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(service.description, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Duración: ${service.durationMinutes} min", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // 3. Elegir disponibilidad (Calendario M3 y Hora en formato 24 horas)
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text("3. Selecciona la Fecha con el Calendario:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedCard(
                            onClick = { showDatePickerDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Fecha de la sesión", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    Text(displayDate, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Selecciona la Hora (Formato 24 Horas):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))

                        val chunkedTimes = timeSlots24h.chunked(3)
                        chunkedTimes.forEach { rowTimes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowTimes.forEach { time24 ->
                                    FilterChip(
                                        selected = selectedTime24h == time24,
                                        onClick = { selectedTime24h = time24 },
                                        label = { Text(time24, fontWeight = FontWeight.Bold) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { currentStep = 4 },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Continuar a Modalidad", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                4 -> {
                    Column {
                        Text("4. Selecciona la Modalidad de Atención:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedModality = AppointmentModality.PRESENCIA_LOS_VILOS },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedModality == AppointmentModality.PRESENCIA_LOS_VILOS)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Presencial - Los Vilos", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text("Caupolicán 220 (Box asignado por administración)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                                RadioButton(selected = selectedModality == AppointmentModality.PRESENCIA_LOS_VILOS, onClick = { selectedModality = AppointmentModality.PRESENCIA_LOS_VILOS })
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedModality = AppointmentModality.ONLINE_MEDILINK },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedModality == AppointmentModality.ONLINE_MEDILINK)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Computer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Online - Plataforma MEDIlink", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text("Atención remota por videollamada segura", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                                RadioButton(selected = selectedModality == AppointmentModality.ONLINE_MEDILINK, onClick = { selectedModality = AppointmentModality.ONLINE_MEDILINK })
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))
                        Button(
                            onClick = { currentStep = 5 },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Revisar y Confirmar", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                5 -> {
                    var showSuccessDialog by remember { mutableStateOf(false) }

                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text("5. Confirmar Agenda Definitiva:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Profesional: ${selectedSpecialty?.professional ?: selectedProfessional}", fontWeight = FontWeight.Bold)
                                }
                                HorizontalDivider()
                                Text("• Servicio: ${selectedSpecialty?.name ?: "Terapia General"}")
                                Text("• Fecha: $displayDate")
                                Text("• Hora (24h): $selectedTime24h hrs")
                                Text("• Modalidad: ${selectedModality.label}")
                                Text("• Valor: $${selectedSpecialty?.price ?: 30000}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        Button(
                            onClick = { showSuccessDialog = true },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Confirmar Agenda Definitiva", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (showSuccessDialog) {
                        AlertDialog(
                            onDismissRequest = {},
                            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(48.dp)) },
                            title = { Text("¡Hora Asignada con Éxito!", fontWeight = FontWeight.Bold) },
                            text = { Text("Tu cita ha sido asignada y registrada correctamente en el sistema.", style = MaterialTheme.typography.bodyMedium) },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        showSuccessDialog = false
                                        val specToBook = selectedSpecialty ?: Specialty(
                                            id = "spec_default",
                                            name = "Consulta General",
                                            professional = selectedProfessional.ifBlank { "Dra. Camila Soto" },
                                            description = "Atención integrativa",
                                            price = 30000
                                        )

                                        val timeParts = selectedTime24h.split(":")
                                        val hour = timeParts.getOrNull(0)?.toIntOrNull() ?: 12
                                        val minute = timeParts.getOrNull(1)?.toIntOrNull() ?: 0

                                        val calendar = Calendar.getInstance().apply {
                                            timeInMillis = selectedDateMillis ?: System.currentTimeMillis()
                                            set(Calendar.HOUR_OF_DAY, hour)
                                            set(Calendar.MINUTE, minute)
                                            set(Calendar.SECOND, 0)
                                        }
                                        val apptTimestamp = calendar.timeInMillis

                                        onBookSuccess(
                                            specToBook,
                                            displayDate,
                                            "$selectedTime24h hrs",
                                            selectedModality,
                                            if (selectedModality == AppointmentModality.PRESENCIA_LOS_VILOS) 1 else null,
                                            apptTimestamp
                                        )
                                    }
                                ) {
                                    Text("Aceptar")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDatePickerDialog) {
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDateMillis = datePickerState.selectedDateMillis
                        showDatePickerDialog = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePickerDialog = false }
                ) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
