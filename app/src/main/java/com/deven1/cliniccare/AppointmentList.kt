package com.deven1.cliniccare

// ---- IMPORTS ----
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * ============================================================
 * APPOINTMENT LIST — 🆕 V4: ROLE + NAAM se FILTER 🎭
 * ============================================================
 * Patient → sirf apne | Doctor → apna schedule | Reception → sab
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentListScreen(
    currentRole: String,
    currentName: String,
    onAppointmentClick: (Int) -> Unit,
    onBookClick: () -> Unit,
    onRecordsClick: () -> Unit,
    viewModel: ClinicViewModel = viewModel()
) {
    val appointments by viewModel.appointments.collectAsState(initial = emptyList())
    val doctors by viewModel.doctors.collectAsState(initial = emptyList())

    // ---- 🆕 V4: ROLE-BASED FILTER ----
    val roleFiltered = when (currentRole) {

        // Patient → sirf apne naam wale
        "Patient" -> appointments.filter {
            it.patientName.trim().equals(currentName.trim(), ignoreCase = true)
        }

        // Doctor → naam se doctor dhoondo, phir uske appointments
        // FLEXIBLE match: "contains" — "Sharma" bhi "Dr. Sharma" dhoondh lega
        // (dot/space/spelling ka farak kam — user-friendly!)
        "Doctor" -> {
            val myDoctor = doctors.find { doc ->
                doc.name.trim().contains(currentName.trim(), ignoreCase = true) ||
                        currentName.trim().contains(doc.name.trim(), ignoreCase = true)
            }
            appointments.filter { it.doctorId == myDoctor?.id }
        }

        // Reception → sab
        else -> appointments
    }

    // Soft-delete filter (DELETED chhupao)
    val visibleAppointments = roleFiltered.filter { it.status != "DELETED" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🏥 ClinicCare • $currentRole") },
                actions = {
                    TextButton(onClick = onRecordsClick) {
                        Text("📄", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF00897B),
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            // 🆕 V4: FAB sirf Reception
            if (currentRole == "Reception") {
                FloatingActionButton(
                    onClick = onBookClick,
                    containerColor = Color(0xFF00897B),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Book")
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (visibleAppointments.isEmpty()) {
                Text(
                    if (currentRole == "Reception") "Koi appointment nahi 📅"
                    else "$currentName ke liye koi appointment nahi 📅",
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else {
                LazyColumn {
                    items(visibleAppointments) { appointment ->
                        AppointmentCard(
                            appointment = appointment,
                            onClick = { onAppointmentClick(appointment.id) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * APPOINTMENT CARD 🎴 — BOOKED hara 🟢, CANCELLED laal 🔴
 */
@Composable
fun AppointmentCard(appointment: Appointment, onClick: () -> Unit) {
    val statusColor = if (appointment.status == "BOOKED") Color(0xFF2E7D32)
    else Color(0xFFC62828)

    Card(
        modifier = Modifier
            .clickable { onClick() }
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(appointment.patientName, style = MaterialTheme.typography.titleMedium)
            Row {
                Text("${appointment.date} • ${appointment.time} • ",
                    style = MaterialTheme.typography.bodyMedium)
                Text("₹${appointment.totalPrice}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold)
            }
            Text("● ${appointment.status}",
                style = MaterialTheme.typography.bodySmall,
                color = statusColor,
                fontWeight = FontWeight.Bold)
        }
    }
}