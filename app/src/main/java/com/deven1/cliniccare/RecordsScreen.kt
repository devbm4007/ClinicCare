package com.deven1.cliniccare

// ---- IMPORTS ----
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * 📄 RECORDS SCREEN — V3: ab AI ke saath! 🤖
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(viewModel: ClinicViewModel = viewModel()) {

    val records by viewModel.records.collectAsState(initial = emptyList())

    // Add-record popup + form
    var showAddDialog by remember { mutableStateOf(false) }
    var patientName by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Prescription") }

    val teal = Color(0xFF00897B)

    // ================= 🆕 V3: AI RESULT POPUP =================
    // aiLoading = spinner popup | aiResult != null = jawab popup
    if (viewModel.aiLoading) {
        AlertDialog(
            onDismissRequest = { },   // loading mein band nahi
            title = { Text("🤖 AI soch raha hai...") },
            text = {
                Box(Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = teal)
                }
            },
            confirmButton = { }
        )
    }
    viewModel.aiResult?.let { result ->
        AlertDialog(
            onDismissRequest = { viewModel.clearAiResult() },
            title = { Text("🤖 AI Analysis") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(result)
                    // ⚠️ Medical disclaimer — hamesha!
                    Text(
                        "\n⚠️ Ye sirf samajhne ke liye hai — doctor ki salah nahi!",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearAiResult() }) {
                    Text("THEEK HAI", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // ================= ➕ ADD RECORD POPUP =================
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("📄 Naya Record") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextField(value = patientName, onValueChange = { patientName = it },
                        label = { Text("Patient ka naam") })
                    TextField(value = title, onValueChange = { title = it },
                        label = { Text("Title (jaise Blood Test)") })
                    TextField(value = notes, onValueChange = { notes = it },
                        label = { Text("Notes/detail") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Prescription", "Lab Report", "Bill").forEach { t ->
                            Button(
                                onClick = { selectedType = t },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedType == t) teal
                                    else Color.LightGray
                                )
                            ) { Text(t.take(4)) }
                        }
                    }
                    Text("Type: $selectedType", fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.addRecord(
                            MedicalRecord(
                                patientName = patientName.trim(),
                                type = selectedType,
                                title = title.trim(),
                                date = java.text.SimpleDateFormat("dd-MM-yyyy",
                                    java.util.Locale.getDefault())
                                    .format(java.util.Date()),
                                notes = notes.trim()
                            )
                        )
                        patientName = ""; title = ""; notes = ""
                        showAddDialog = false
                    },
                    enabled = patientName.isNotBlank() && title.isNotBlank()
                ) { Text("SAVE", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    // ================= MAIN =================
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📄 Records") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = teal, titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = teal, contentColor = Color.White
            ) { Icon(Icons.Filled.Add, contentDescription = "Add record") }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (records.isEmpty()) {
                Text("Koi record nahi 📄\nNeeche ➕ se pehla banao!",
                    modifier = Modifier.align(Alignment.Center).padding(16.dp))
            } else {
                LazyColumn {
                    items(records) { record ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                val emoji = when (record.type) {
                                    "Prescription" -> "💊"
                                    "Lab Report" -> "🧪"
                                    else -> "🧾"
                                }
                                Text("$emoji ${record.title}", fontWeight = FontWeight.Bold)
                                Text("${record.patientName} • ${record.date}",
                                    style = MaterialTheme.typography.bodySmall)
                                Text(record.notes,
                                    style = MaterialTheme.typography.bodyMedium)

                                // ---- Buttons row ----
                                Row {
                                    // 🆕 V3: AI ANALYSIS — asli jaadu ka button!
                                    TextButton(onClick = { viewModel.analyzeRecord(record) }) {
                                        Text("🤖 AI Analysis", color = teal,
                                            fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = { viewModel.deleteRecord(record) }) {
                                        Text("Delete", color = Color(0xFFC62828))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}