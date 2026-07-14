package com.deven1.cliniccare

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 🆕 V4: ROLE SELECT — role + naam 🎭
 * @param onRoleSelected  (role, naam) upar bhejo
 *   Reception → naam khali chalega (sab dikhega)
 *   Patient/Doctor → naam se filter hoga
 */
@Composable
fun RoleSelectScreen(onRoleSelected: (String, String) -> Unit) {
    val teal = Color(0xFF00897B)

    // Naam ki state — Patient/Doctor ke liye
    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🏥 ClinicCare", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = teal)
        Text("Aap kaun hain?", fontSize = 18.sp, modifier = Modifier.padding(vertical = 16.dp))

        // Naam input — Patient/Doctor ke liye (Reception khali chhod sakta hai)
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Apna naam (Patient/Doctor ke liye)") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        // Patient — naam zaroori
        Button(
            onClick = { onRoleSelected("Patient", name.trim()) },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = teal)
        ) { Text("👤 Patient", fontSize = 18.sp) }

        // Doctor — naam zaroori (jaise "Dr. Sharma")
        Button(
            onClick = { onRoleSelected("Doctor", name.trim()) },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = teal)
        ) { Text("👨‍⚕️ Doctor", fontSize = 18.sp) }

        // Reception — naam nahi chahiye, sab dikhega
        Button(
            onClick = { onRoleSelected("Reception", "") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = teal)
        ) { Text("🏥 Reception (sab)", fontSize = 18.sp) }
    }
}