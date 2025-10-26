package com.example.petclinic.data
import androidx.room.*
@Dao
interface MascotaDao {

    @Query("SELECT * FROM mascotas")
    suspend fun obtenerMascotas(): List<Mascota>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarMascota(mascota: Mascota)

    @Delete
    suspend fun eliminarMascota(mascota: Mascota)
}