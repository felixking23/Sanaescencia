package com.example.sanaescencia.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanaescencia.model.Appointment
import com.example.sanaescencia.model.AppointmentModality
import com.example.sanaescencia.model.AuthUser
import com.example.sanaescencia.model.RoleType
import com.example.sanaescencia.view.components.GpsLocationCard

@Composable
fun HomeScreen(
    currentUser: AuthUser?,
    appointments: List<Appointment>,
    onNavigateToCatalog: () -> Unit,
    onNavigateToPosts: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Saludo
        Text(
            text = "¡Hola, ${currentUser?.name ?: "Cliente"}!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = when (currentUser?.role) {
                RoleType.TERAPEUTA -> "Panel de Terapeuta - Horas Agendadas por Pacientes"
                RoleType.ADMINISTRACION -> "Panel de Administración Sanaesencia"
                else -> "Bienvenido al Centro Integrativo Sanaesencia"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (currentUser?.role == RoleType.TERAPEUTA) {
            Text(
                text = "Tus Horas Agendadas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            val therapistAppointments = appointments.filter { appt ->
                val profName = currentUser.name
                appt.professionalName.contains(profName, ignoreCase = true) ||
                        profName.contains(appt.professionalName, ignoreCase = true) ||
                        currentUser.email == "terapeuta@sanaescencia.cl"
            }

            if (therapistAppointments.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No tienes horas agendadas por pacientes actualmente.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(therapistAppointments) { appt ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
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
                                        label = { Text(appt.status.label, fontSize = 10.sp) }
                                    )
                                }
                                Text(
                                    text = "Paciente: ${appt.patientName} (${appt.patientEmail})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Fecha: ${appt.date} a las ${appt.timeSlot}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                                Text(
                                    text = if (appt.modality == AppointmentModality.PRESENCIA_LOS_VILOS)
                                        "Lugar: Sede Los Vilos · Box ${appt.boxNumber ?: 1}"
                                    else
                                        "Lugar: Remoto via MEDIlink",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Vista Paciente o Admin en HomeScreen
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Tarjeta Ubicación GPS Sede Los Vilos
                GpsLocationCard()

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Acciones Rápidas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (currentUser?.role == RoleType.PACIENTE) {
                    Button(
                        onClick = onNavigateToCatalog,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Storefront, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Explorar Catálogo de Productos Naturales", fontWeight = FontWeight.Bold)
                    }
                }

                if (currentUser?.role == RoleType.ADMINISTRACION) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onNavigateToPosts,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.Article, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gestión de Comunicados y Noticias", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
