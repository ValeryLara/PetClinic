package com.example.petclinic.data

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "citas")
data class Cita(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fecha: String,
    val hora: String,
    val motivo: String,
    val mascotaId: Int
)
