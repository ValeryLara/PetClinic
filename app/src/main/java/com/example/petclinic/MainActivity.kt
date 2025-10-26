package com.example.petclinic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.room.Room
import com.example.petclinic.data.PetClinicDatabase
import com.example.petclinic.data.PetClinicRepository
import com.example.petclinic.ui.theme.Index
import com.example.petclinic.ui.theme.Index
import com.example.petclinic.viewmodel.PetClinicViewModel
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        NotificationUtils.createNotificationChannel(this)
        super.onCreate(savedInstanceState)

        val db = Room.databaseBuilder(
            applicationContext,
            PetClinicDatabase::class.java,
            "petclinic_db"
        ).build()

        val repo = PetClinicRepository(db.mascotaDao(), db.citaDao())

        setContent {
            MaterialTheme {
                val viewModel = remember { PetClinicViewModel(repo) }
                viewModel.cargarDatos()
                Index(viewModel)
                SolicitarPermisoNotificaciones()

            }
        }
    }
}
@Composable
fun SolicitarPermisoNotificaciones() {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                println("✅ Permiso de notificaciones concedido.")
            } else {
                println("🚫 Permiso de notificaciones denegado.")
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
