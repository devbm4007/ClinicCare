package com.deven1.cliniccare

// ---- IMPORTS ----
import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// ============================================================
//  ClinicDb.kt — TEEN tables: doctors + appointments + records
// ============================================================

// ---- DOCTOR entity ----
@Entity(tableName = "doctors")
data class Doctor(
    @PrimaryKey val id: Int,
    val name: String,
    val specialization: String,
    val feePerSlot: Int
)

// ---- APPOINTMENT entity (yahi tooti thi — ab sahi!) ----
//default value bhi dena hai firebase k liye
@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientName: String = "",
    val doctorId: Int = 0,
    val date: String = "",
    val time: String = "",
    val durationMinutes: Int = 0,
    val totalPrice: Int = 0,
    val status: String = "BOOKED"
)

// ---- RECORD entity (V2) ----
@Entity(tableName = "records")
data class MedicalRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientName: String,
    val type: String,
    val title: String,
    val date: String,
    val notes: String
)

// ---- DAO — SAB functions interface ke ANDAR ----
@Dao
interface AppointmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addAppointment(appointment: Appointment)

    @Update
    suspend fun updateAppointment(appointment: Appointment)

    @Delete
    suspend fun deleteAppointment(appointment: Appointment)

    @Query("SELECT * FROM appointments ORDER BY date, time")
    fun getAllAppointments(): Flow<List<Appointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addDoctor(doctor: Doctor)

    @Query("SELECT * FROM doctors")
    fun getAllDoctors(): Flow<List<Doctor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addRecord(record: MedicalRecord)

    @Delete
    suspend fun deleteRecord(record: MedicalRecord)

    @Query("SELECT * FROM records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<MedicalRecord>>
}

// ---- DATABASE — teen entities, version 2 ----
@Database(
    entities = [Doctor::class, Appointment::class, MedicalRecord::class],
    version = 2
)
abstract class ClinicDb : RoomDatabase() {
    abstract fun appointmentDao(): AppointmentDao

    companion object {
        @Volatile private var INSTANCE: ClinicDb? = null

        fun get(context: Context): ClinicDb =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ClinicDb::class.java,
                    "clinic_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}