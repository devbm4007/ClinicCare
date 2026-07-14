package com.deven1.cliniccare

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

/**
 * NAVIGATION — 🆕 V4: RoleSelect pehla darwaza, role + naam app-wide 🎭
 * (Is file mein SIRF navigation — koi screen/card yahan nahi!)
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // 🆕 V4: app-level state — kaun logged-in hai (role + naam)
    var currentRole by remember { mutableStateOf("") }
    var currentName by remember { mutableStateOf("") }

    NavHost(navController = navController, startDestination = "role") {

        // ---- KAMRA 0: ROLE SELECT ----
        composable("role") {
            RoleSelectScreen(
                // role + naam dono aate hain
                onRoleSelected = { role, name ->
                    currentRole = role
                    currentName = name
                    navController.navigate("list")
                }
            )
        }

        // ---- KAMRA 1: LIST ----
        composable("list") {
            AppointmentListScreen(
                currentRole = currentRole,
                currentName = currentName,
                onAppointmentClick = { id -> navController.navigate("detail/$id") },
                onBookClick = { navController.navigate("book") },
                onRecordsClick = { navController.navigate("records") }
            )
        }

        // ---- KAMRA 2: BOOK ----
        composable("book") {
            BookScreen(onBooked = { navController.popBackStack() })
        }

        // ---- KAMRA 3: DETAIL ----
        composable("detail/{appointmentId}") { backStackEntry ->
            val appointmentId = backStackEntry.arguments
                ?.getString("appointmentId")?.toIntOrNull() ?: 0
            AppointmentDetailScreen(
                appointmentId = appointmentId,
                onDone = { navController.popBackStack() }
            )
        }

        // ---- KAMRA 4: RECORDS ----
        composable("records") { RecordsScreen() }
    }
}