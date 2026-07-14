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
 * ============================================================
 * CLINIC VIEWMODEL — app ka DIMAAG 🧠 | V3: AI ke saath 🤖
 * ============================================================
 * "Button neeche, khabar upar, kaam malik karega!"
 */
class ClinicViewModel(application: Application) : AndroidViewModel(application) {

    // Database ka naukar (DAO)
    private val dao = ClinicDb.get(application).appointmentDao()

    // ---- Sample doctors (EK hi init!) ----
    init {
        viewModelScope.launch {
            dao.addDoctor(Doctor(1, "Dr. Sharma", "Cardiologist", 500))
            dao.addDoctor(Doctor(2, "Dr. Gupta", "Dentist", 300))
            dao.addDoctor(Doctor(3, "Dr. Khan", "General Physician", 200))
        }
    }

    // ---- Zinda dharayein (Flow 🚰) ----
    val appointments = dao.getAllAppointments()
    val doctors = dao.getAllDoctors()
    val records = dao.getAllRecords()

    // ---- APPOINTMENTS ----
    fun bookAppointment(appointment: Appointment) {
        viewModelScope.launch { dao.addAppointment(appointment) }
    }

    // Soft delete — record zinda, sirf chhupta hai (Deven ka design 😎)
    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            dao.updateAppointment(appointment.copy(status = "DELETED"))
        }
    }

    fun cancelAppointment(appointment: Appointment) {
        viewModelScope.launch {
            dao.updateAppointment(appointment.copy(status = "CANCELLED"))
        }
    }

    // ---- RECORDS (V2) ----
    fun addRecord(record: MedicalRecord) {
        viewModelScope.launch { dao.addRecord(record) }
    }

    fun deleteRecord(record: MedicalRecord) {
        viewModelScope.launch { dao.deleteRecord(record) }
    }

    // ---- 🆕 V3: AI ANALYSIS ----
    // AI ka jawab (null = abhi kuch nahi) + loading switch
    var aiResult by mutableStateOf<String?>(null)
        private set
    var aiLoading by mutableStateOf(false)
        private set

    // Record ke notes Gemini ko bhejo, jawab aiResult mein
    // Wahi Loading/Error/Success pattern — Movie Explorer wala!
    fun analyzeRecord(record: MedicalRecord) {
        viewModelScope.launch {
            aiLoading = true
            aiResult = null
            try {
                aiResult = GeminiService.analyzeRecord(record.type, record.notes)
            } catch (e: Exception) {
                aiResult = "Kuch gadbad: ${e.message}"   // net/key issue yahan dikhega
            }
            aiLoading = false
        }
    }

    // Popup band karne par jawab saaf karo
    fun clearAiResult() { aiResult = null }
}