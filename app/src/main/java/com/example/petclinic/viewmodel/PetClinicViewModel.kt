package com.example.petclinic.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.petclinic.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class PetClinicViewModel (private val repo: PetClinicRepository) : ViewModel() {
    private val _mascotas = MutableStateFlow<List<Mascota>>(emptyList())
    val mascotas = _mascotas.asStateFlow()

    private val _citas = MutableStateFlow<List<Cita>>(emptyList())
    val citas = _citas.asStateFlow()

    fun cargarDatos() {
        viewModelScope.launch {
            _mascotas.value = repo.obtenerMascotas()
            _citas.value = repo.obtenerCitas()
        }
    }

    fun agregarMascota(mascota: Mascota) {
        viewModelScope.launch {
            repo.agregarMascota(mascota)
            cargarDatos()
        }
    }

    fun eliminarMascota(mascota: Mascota) {
        viewModelScope.launch {
            repo.eliminarMascota(mascota)
            cargarDatos()
        }
    }

    fun agregarCita(cita: Cita) {
        viewModelScope.launch {
            repo.agregarCita(cita)
            cargarDatos()
        }
    }

    fun eliminarCita(cita: Cita) {
        viewModelScope.launch {
            repo.eliminarCita(cita)
            cargarDatos()
        }
    }
}