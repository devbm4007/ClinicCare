package com.deven1.cliniccare

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * 🆕 V4 L2: FIREBASE REPO — appointments ab CLOUD par! ☁️
 * Room phone par tha; ye sab phones ke beech share hota hai.
 */
object FirebaseRepo {
    // "appointments" naam ki cloud jagah (Room ki table jaisa)
    private val ref = FirebaseDatabase.getInstance().getReference("appointments")

    // ---- CLOUD par likho ----
// Har appointment ka apna id (key). autoGenerate nahi — hum khud id banayenge.
    fun saveAppointment(appointment: Appointment) {
        // id 0 hai (naya) to cloud se unique key lo, warna wahi id
        val key = if (appointment.id == 0) ref.push().key ?: return
        else appointment.id.toString()
        // id ko key ke hash se banao (simple: key ka hashCode)
        val withId = appointment.copy(id = key.hashCode())
        ref.child(key).setValue(withId)
    }

    fun updateAppointment(appointment: Appointment) {
        // update = same key par dobara likho (status badalna, etc.)
        ref.child(appointment.id.toString()).setValue(appointment)
    }

    // ---- CLOUD se PADHO (real-time Flow!) ----
// ValueEventListener = "cloud badla? turant batao!" — Firebase ka Flow
    fun getAppointments(): Flow<List<Appointment>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Har cloud entry ko Appointment object mein badlo
                val list = snapshot.children.mapNotNull {
                    it.getValue(Appointment::class.java)
                }
                trySend(list)   // Flow ko naya data bhejo
            }
            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        ref.addValueEventListener(listener)
        // Flow band ho to listener hatao (memory leak se bachav)
        awaitClose { ref.removeEventListener(listener) }
    }
}