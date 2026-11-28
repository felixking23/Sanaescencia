package com.example.sanaescencia.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.sanaescencia.model.Appointment
import com.example.sanaescencia.model.AppointmentModality
import com.example.sanaescencia.model.AppointmentStatus
import com.example.sanaescencia.model.AuthUser

@Composable
fun HorasScreen(
    currentUser: AuthUser?,
    appointments: List<Appointment>,
    onStartBooking: () -> Unit,
    onCancelAppointment: (String) -> Unit
) {
    val userAppointments = appointments.filter {
        it.patientEmail.equals(currentUser?.email, ignoreCase = true) || currentUser?.email == "paciente@sanaescencia.cl"
    }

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
                    text = "Mis Horas Asignadas",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Gestión de tus atenciones y citas en Sanaesencia",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón destacado "Asignar Hora"
        Button(
            onClick = onStartBooking,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.AddCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Asignar Hora", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Historial de Horas y Citas (${userAppointments.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (userAppointments.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.EventBusy, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No tienes horas asignadas actualmente.", color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(userAppointments) { appt ->
                    var showCancelConfirm by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (appt.status == AppointmentStatus.CANCELADA)
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            else
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = appt.specialtyName,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text(appt.status.label, fontSize = 10.sp) },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = if (appt.status == AppointmentStatus.CANCELADA)
                                            MaterialTheme.colorScheme.errorContainer
                                        else
                                            MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                            Text(
                                text = "Terapeuta: ${appt.professionalName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Fecha y Hora: ${appt.date} a las ${appt.timeSlot}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.DarkGray
                            )
                            Text(
                                text = if (appt.modality == AppointmentModality.PRESENCIA_LOS_VILOS)
                                    "Lugar: Sede Los Vilos (Caupolicán 220)"
                                else
                                    "Lugar: Remoto via MEDIlink",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            if (appt.status == AppointmentStatus.AGENDADA) {
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { showCancelConfirm = true },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.align(Alignment.End),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Cancelar Hora")
                                }
                            }
                        }
                    }

                    if (showCancelConfirm) {
                        AlertDialog(
                            onDismissRequest = { showCancelConfirm = false },
                            title = { Text("Cancelar Hora Asignada", fontWeight = FontWeight.Bold) },
                            text = { Text("¿Estás seguro de que deseas cancelar tu hora de ${appt.specialtyName} con ${appt.professionalName} para el ${appt.date} a las ${appt.timeSlot}?") },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        showCancelConfirm = false
                                        onCancelAppointment(appt.id)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Text("Sí, Cancelar")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showCancelConfirm = false }) {
                                    Text("Volver")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
