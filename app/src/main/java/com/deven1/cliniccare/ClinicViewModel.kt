package com.deven1.cliniccare

// ---- IMPORTS ----
import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/**
 * CLINIC VIEWMODEL — app ka DIMAAG 🧠
 * V3: AI 🤖 | V4 L2: appointments cloud par ☁️
 */
class ClinicViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = ClinicDb.get(application).appointmentDao()

    // ---- Sample doctors (Room par hi) ----
    init {
        viewModelScope.launch {
            dao.addDoctor(Doctor(1, "Dr. Sharma", "Cardiologist", 500))
            dao.addDoctor(Doctor(2, "Dr. Gupta", "Dentist", 300))
            dao.addDoctor(Doctor(3, "Dr. Khan", "General Physician", 200))
        }
    }

    // ---- Flows ----
    // 🆕 V4 L2: appointments CLOUD se, doctors+records Room se
    val appointments = FirebaseRepo.getAppointments()
    val doctors = dao.getAllDoctors()
    val records = dao.getAllRecords()

    // ---- APPOINTMENTS (ab Firebase!) ----
    fun bookAppointment(appointment: Appointment) {
        FirebaseRepo.saveAppointment(appointment)
    }

    fun deleteAppointment(appointment: Appointment) {
        FirebaseRepo.updateAppointment(appointment.copy(status = "DELETED"))
    }

    fun cancelAppointment(appointment: Appointment) {
        FirebaseRepo.updateAppointment(appointment.copy(status = "CANCELLED"))
    }

    // ---- RECORDS (Room par) ----
    fun addRecord(record: MedicalRecord) {
        viewModelScope.launch { dao.addRecord(record) }
    }

    fun deleteRecord(record: MedicalRecord) {
        viewModelScope.launch { dao.deleteRecord(record) }
    }

    // ---- V3: AI ANALYSIS ----
    var aiResult by mutableStateOf<String?>(null)
        private set
    var aiLoading by mutableStateOf(false)
        private set

    fun analyzeRecord(record: MedicalRecord) {
        viewModelScope.launch {
            aiLoading = true
            aiResult = null
            try {
                aiResult = GeminiService.analyzeRecord(record.type, record.notes)
            } catch (e: Exception) {
                aiResult = "Kuch gadbad: ${e.message}"
            }
            aiLoading = false
        }
    }

    fun clearAiResult() { aiResult = null }
}