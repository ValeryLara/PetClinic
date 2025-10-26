package com.example.petclinic.data

class PetClinicRepository(
    private val mascotaDao: MascotaDao,
    private val citaDao: CitaDao
) {
    suspend fun obtenerMascotas() = mascotaDao.obtenerMascotas()
    suspend fun agregarMascota(mascota: Mascota) = mascotaDao.insertarMascota(mascota)
    suspend fun eliminarMascota(mascota: Mascota) = mascotaDao.eliminarMascota(mascota)
    suspend fun obtenerCitas() = citaDao.obtenerCitas()
    suspend fun agregarCita(cita: Cita) = citaDao.insertarCita(cita)
    suspend fun eliminarCita(cita: Cita) = citaDao.eliminarCita(cita)
}