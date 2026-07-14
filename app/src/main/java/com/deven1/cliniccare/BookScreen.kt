package com.deven1.cliniccare

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * BOOK SCREEN — 🆕 DYNAMIC SLOT GRID (AM/PM confusion khatam!)
 * User time TYPE nahi karta — ready slots mein se CHUNTA hai.
 * Break/booked/bahar wale slots grey (dab hi nahi sakte)!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookScreen(
    onBooked: () -> Unit,
    viewModel: ClinicViewModel = viewModel()
) {
    val doctors by viewModel.doctors.collectAsState(initial = emptyList())
    val allAppointments by viewModel.appointments.collectAsState(initial = emptyList())

    var patientName by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }              // slot se bharega
    var selectedDoctor by remember { mutableStateOf<Doctor?>(null) }
    var durationMinutes by remember { mutableStateOf(15) }
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()
    val totalPrice = (durationMinutes / 15) * (selectedDoctor?.feePerSlot ?: 0)
    val teal = Color(0xFF00897B)

    // ---- Clinic schedule: office 9-8, breaks ----
    val breaks = listOf(
        Triple(11 * 60 + 15, 11 * 60 + 30, "T Break☕"),
        Triple(13 * 60 + 30, 14 * 60 + 30, "Lunch break"),
        Triple(16 * 60 + 30, 16 * 60 + 45, "T Break☕")
    )

    // ================= 📅 DATE PICKER =================
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        date = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date(millis))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }

    // ================= MAIN FORM =================
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📝 Book Appointment") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = teal, titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextField(
                value = patientName, onValueChange = { patientName = it },
                label = { Text("Patient ka naam") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()) {
                Text(if (date.isEmpty()) "📅 Date chuno" else "📅 $date")
            }

            // ---- Doctor selection ----
            Text("Doctor chuno:", fontWeight = FontWeight.Bold)
            doctors.forEach { doctor ->
                val isSelected = selectedDoctor?.id == doctor.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedDoctor = doctor }
                        .border(
                            width = if (isSelected) 2.dp else 0.dp,
                            color = if (isSelected) teal else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${if (isSelected) "✅ " else ""}${doctor.name}",
                            fontWeight = FontWeight.Bold)
                        Text("${doctor.specialization} • ₹${doctor.feePerSlot}/15min")
                    }
                }
            }

            // ---- Duration ----
            Text("Kitna time?", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 30, 45, 60).forEach { mins ->
                    Button(
                        onClick = { durationMinutes = mins; time = "" },  // duration badle to slot reset
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (durationMinutes == mins) teal else Color.LightGray
                        )
                    ) { Text("${mins}m") }
                }
            }

            // ---- 🆕 DYNAMIC SLOT GRID ----
            Text("Time chuno:", fontWeight = FontWeight.Bold)
            val allSlots = (9 * 60 until 20 * 60 step 15).toList()
            // Is doctor+date ke saare BOOKED appointments (poore — duration samet!)
            val doctorBookings = allAppointments
                .filter { it.status == "BOOKED" && it.doctorId == selectedDoctor?.id && it.date == date }

            allSlots.chunked(3).forEach { rowSlots ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()) {
                    rowSlots.forEach { slotMins ->
                        val slotEnd = slotMins + durationMinutes
                        // Kaunsa break? (naam ke liye — .firstOrNull null deta hai agar koi nahi)
                        val breakHere = breaks.firstOrNull { (bS, bE, _) ->
                            slotMins < bE && bS < slotEnd
                        }
                        val inBreak = breakHere != null
                        // OVERLAP check: ye slot kisi purani booking ke DAAYRE mein aata hai?
                        // (start match nahi — poora range dekho! 9:15+30min = 9:30 bhi busy)
                        val isBooked = doctorBookings.any { booking ->
                            val bStart = timeToMinutes(booking.time)
                            val bEnd = bStart + booking.durationMinutes
                            slotMins < bEnd && bStart < slotEnd    // dono overlap = busy!
                        }
                        val tooLate = slotEnd > 20 * 60
                        val blocked = inBreak || isBooked || tooLate
                        val isPicked = time == formatMins(slotMins)

                        // ---- 🆕 Rang reason ke hisaab se ----
                        // Priority: chuna hua > booked (laal) > break/late (halka) > khali
                        val slotColor = when {
                            isPicked -> teal                    // 🟩 tumne chuna
                            isBooked -> Color(0xFFE57373)       // 🔴 booked = laal
                            inBreak || tooLate -> Color(0xFFEEEEEE)  // ⬜ break/bahar = halka
                            else -> Color.LightGray             // available
                        }
                        // Booked slot par text safed (laal par saaf dikhe)
                        val slotTextColor = when {
                            isPicked || isBooked -> Color.White
                            else -> Color.DarkGray
                        }

                        Button(
                            onClick = { time = formatMins(slotMins) },
                            enabled = !blocked && selectedDoctor != null && date.isNotBlank(),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(2.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = slotColor,
                                // disabled bhi apna rang rakhe (warna laal grey ho jata)
                                disabledContainerColor = slotColor,
                                disabledContentColor = slotTextColor
                            )
                        ) {
                            // Break slot par naam ("Lunch"), warna time ("09:15 AM")
                            Text(
                                text = if (breakHere != null)
                                    breakHere.third.replace(" break", "")   // "Lunch break" → "Lunch"
                                else formatMins(slotMins),
                                fontSize = 10.sp,
                                color = slotTextColor
                            )
                        }
                    }
                }
            }

            // ---- Price + BOOK ----
            Text("Total: ₹$totalPrice",
                fontSize = 28.sp, fontWeight = FontWeight.Bold, color = teal)

            Button(
                onClick = {
                    viewModel.bookAppointment(
                        Appointment(
                            patientName = patientName.trim(),
                            doctorId = selectedDoctor?.id ?: 0,
                            date = date,
                            time = time,
                            durationMinutes = durationMinutes,
                            totalPrice = totalPrice,
                            status = "BOOKED"
                        )
                    )
                    onBooked()
                },
                enabled = patientName.isNotBlank() && selectedDoctor != null
                        && date.isNotBlank() && time.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = teal)
            ) {
                Text("✅ BOOK — ₹$totalPrice")
            }
        }
    }
}

// ============================================================
// HELPERS (BookScreen ke BAHAR — top-level)
// ============================================================

// "10:30 AM" → minutes (630)
fun timeToMinutes(timeStr: String): Int {
    return try {
        val parts = timeStr.split(" ")
        val hm = parts[0].split(":")
        var h = hm[0].toInt()
        val m = hm[1].toInt()
        val amPm = parts.getOrNull(1) ?: ""
        if (amPm == "PM" && h != 12) h += 12
        if (amPm == "AM" && h == 12) h = 0
        h * 60 + m
    } catch (e: Exception) { -1 }
}

// minutes (630) → "10:30 AM"
fun formatMins(mins: Int): String {
    val h = mins / 60
    val m = mins % 60
    val amPm = if (h < 12) "AM" else "PM"
    val h12 = when { h == 0 -> 12; h > 12 -> h - 12; else -> h }
    return String.format(Locale.getDefault(), "%02d:%02d %s", h12, m, amPm)
}