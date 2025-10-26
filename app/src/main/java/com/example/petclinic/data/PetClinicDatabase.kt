package com.example.petclinic.data
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Mascota::class, Cita::class],
    version = 1,
    exportSchema = false
)
abstract class PetClinicDatabase: RoomDatabase() {
    abstract fun mascotaDao(): MascotaDao
    abstract fun citaDao(): CitaDao
}