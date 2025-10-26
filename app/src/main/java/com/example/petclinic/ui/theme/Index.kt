package com.example.petclinic.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.*
import com.example.petclinic.data.Cita
import com.example.petclinic.data.Mascota
import com.example.petclinic.viewmodel.PetClinicViewModel
import com.example.petclinic.Noti.CitaNoti
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import android.widget.Toast

@Composable
fun Index(viewModel: PetClinicViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Mascotas") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Citas") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> PantallaMascotas(viewModel)
            1 -> PantallaCitas(viewModel)
        }
    }
}

@Composable
fun PantallaMascotas(viewModel: PetClinicViewModel) {
    val mascotas by viewModel.mascotas.collectAsState()
    var nombre by remember { mutableStateOf("") }
    var especie by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var duenio by remember { mutableStateOf("") }

    Column {
        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
        OutlinedTextField(value = especie, onValueChange = { especie = it }, label = { Text("Especie") })
        OutlinedTextField(value = edad, onValueChange = { edad = it }, label = { Text("Edad") })
        OutlinedTextField(value = duenio, onValueChange = { duenio = it }, label = { Text("Dueño") })

        Button(
            onClick = {
                if (nombre.isNotBlank() && especie.isNotBlank() && edad.isNotBlank() && duenio.isNotBlank()) {
                    viewModel.agregarMascota(
                        Mascota(
                            nombre = nombre,
                            especie = especie,
                            edad = edad.toInt(),
                            duenio = duenio
                        )
                    )
                    // limpiar campos
                    nombre = ""
                    especie = ""
                    edad = ""
                    duenio = ""
                }
            },
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Agregar Mascota")
        }

        LazyColumn {
            items(mascotas) { mascota ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("🐾 ${mascota.nombre} (${mascota.especie}) - ${mascota.edad} años")
                        Text("Dueño: ${mascota.duenio}")
                        Button(onClick = { viewModel.eliminarMascota(mascota) }) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaCitas(viewModel: PetClinicViewModel) {
    val context = LocalContext.current
    val citas by viewModel.citas.collectAsState()
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf("") }
    var mascotaId by remember { mutableStateOf("") }

    Column {
        OutlinedTextField(value = fecha, onValueChange = { fecha = it }, label = { Text("Fecha (dd/MM/yyyy)") })
        OutlinedTextField(value = hora, onValueChange = { hora = it }, label = { Text("Hora (HH:mm)") })
        OutlinedTextField(value = motivo, onValueChange = { motivo = it }, label = { Text("Motivo") })
        OutlinedTextField(value = mascotaId, onValueChange = { mascotaId = it }, label = { Text("ID Mascota") })

        Button(
            onClick = {
                if (fecha.isNotBlank() && hora.isNotBlank() && motivo.isNotBlank() && mascotaId.isNotBlank()) {
                    viewModel.agregarCita(
                        Cita(
                            fecha = fecha,
                            hora = hora,
                            motivo = motivo,
                            mascotaId = mascotaId.toInt()
                        )
                    )

                    // Programar notificación 1 día antes de la cita
                    val data = workDataOf(
                        "fecha" to fecha,
                        "hora" to hora,
                        "motivo" to motivo
                    )

                    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

                    try {
                        val citaDate = dateFormat.parse(fecha)
                        val now = Date()

                        if (citaDate != null) {
                            // 1 día antes (24 horas = 86,400,000 ms)
                            val notificacionTime = citaDate.time - 86_400_000
                            val delayMillis = notificacionTime - now.time

                            if (delayMillis > 0) {
                                val delayMinutes = TimeUnit.MILLISECONDS.toMinutes(delayMillis)

                                val request = OneTimeWorkRequestBuilder<CitaNoti>()
                                    .setInputData(data)
                                    .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                                    .build()

                                WorkManager.getInstance(context).enqueue(request)

                                Toast.makeText(context, "Cita registrada y notificación programada ✅", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "La fecha ingresada ya pasó ⚠️", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(context, "Error al procesar la fecha ❌", Toast.LENGTH_SHORT).show()
                    }

                    // limpiar campos
                    fecha = ""
                    hora = ""
                    motivo = ""
                    mascotaId = ""
                }
            },
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Registrar Cita")
        }

        LazyColumn {
            items(citas) { cita ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("📅 ${cita.fecha} - ${cita.hora}")
                        Text("Motivo: ${cita.motivo}")
                        Text("Mascota ID: ${cita.mascotaId}")
                        Button(onClick = { viewModel.eliminarCita(cita) }) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }
}
