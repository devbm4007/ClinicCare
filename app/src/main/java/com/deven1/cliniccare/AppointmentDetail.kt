package com.deven1.cliniccare

// ---- IMPORTS ----
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * ============================================================
 * DETAIL SCREEN — ek appointment ki poori jankari + actions 📋
 * ============================================================
 * @param appointmentId  route se aayi ID (Int)
 * @param onDone         cancel/delete ke baad wapas list par
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentDetailScreen(
    appointmentId: Int,
    onDone: () -> Unit,
    viewModel: ClinicViewModel = viewModel()
) {
    // Poori list lo (Flow → state), usme se APNA wala dhoondo
    val appointments by viewModel.appointments.collectAsState(initial = emptyList())
    val appointment = appointments.find { it.id == appointmentId }

    // Doctor ka naam — doctorId se doctor dhoondo (do tables ka rishta! 🔗)
    val doctors by viewModel.doctors.collectAsState(initial = emptyList())
    val doctor = doctors.find { it.id == appointment?.doctorId }

    val teal = Color(0xFF00897B)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📋 Appointment Detail") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = teal, titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        // Galat ID → message, crash nahi!
        if (appointment == null) {
            Text("Appointment nahi mila 🤷",
                modifier = Modifier.padding(innerPadding).padding(16.dp))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ---- JANKARI CARD ----
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(appointment.patientName,
                            fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("👨‍⚕️ ${doctor?.name ?: "?"} (${doctor?.specialization ?: "?"})")
                        Text("📅 ${appointment.date} • ⏰ ${appointment.time}")
                        Text("⏳ ${appointment.durationMinutes} min")
                        Text("💰 ₹${appointment.totalPrice}",
                            fontWeight = FontWeight.Bold, color = teal)
                        Text("Status: ${appointment.status}",
                            fontWeight = FontWeight.Bold,
                            color = if (appointment.status == "BOOKED")
                                Color(0xFF2E7D32) else Color(0xFFC62828))
                    }
                }

                // ---- ACTION BUTTONS ----
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // CANCEL — sirf BOOKED par ON
                    Button(
                        onClick = {
                            viewModel.cancelAppointment(appointment)
                            onDone()
                        },
                        enabled = appointment.status == "BOOKED",
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE65100)   // orange
                        ),
                        modifier = Modifier.weight(1f)
                    ) { Text("❌ Cancel") }

                    // DELETE — soft delete (record zinda, list se gayab)
                    OutlinedButton(
                        onClick = {
                            viewModel.deleteAppointment(appointment)
                            onDone()
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("🗑️ Delete") }
                }
            }
        }
    }
}