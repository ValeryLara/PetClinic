package com.example.petclinic.data
import androidx.room.*

@Dao
interface CitaDao {
    @Query("SELECT * FROM citas")
    suspend fun obtenerCitas(): List<Cita>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarCita(cita: Cita)

    @Delete
    suspend fun eliminarCita(cita: Cita)
}