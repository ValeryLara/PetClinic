package com.example.petclinic.Noti

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.petclinic.MainActivity
import com.example.petclinic.R
import com.example.petclinic.data.Cita
import java.util.concurrent.TimeUnit
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class CitaNoti(private val context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {

    override fun doWork(): Result {
        val citaId = inputData.getString("citaId") ?: return Result.failure()
        val citaFecha = inputData.getString("citaFecha") ?: "Fecha desconocida"
        val citaHora = inputData.getString("citaHora") ?: "Hora no definida"
        val citaMotivo = inputData.getString("citaMotivo") ?: "Motivo no especificado"

        mostrarNotificacion(citaId, citaFecha, citaHora, citaMotivo)
        return Result.success()
    }

    private fun mostrarNotificacion(id: String, fecha: String, hora: String, motivo: String) {
        val notificationId = id.hashCode()
        val channelId = "cita_channel"

        // Intent que abre la app al tocar la notificación
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        // Crear canal de notificación (Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Recordatorios de Citas"
            val descriptionText = "Notificaciones de citas próximas"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        // Construir la notificación
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Ícono del sistema
            .setContentTitle("Cita próxima: $motivo")
            .setContentText("Recuerda tu cita el $fecha a las $hora.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        // ✅ Verificar permiso antes de mostrar la notificación
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            with(NotificationManagerCompat.from(context)) {
                notify(notificationId, builder.build())
            }
        } else {
            println("⚠️ No se mostró notificación: permiso POST_NOTIFICATIONS no concedido.")
        }
    }

    companion object {
        // Función que programa la notificación con WorkManager
        fun programarNotificacion(
            context: Context,
            cita: Cita,
            diasAntes: Int = 1
        ) {
            val delayMillis = TimeUnit.DAYS.toMillis(diasAntes.toLong())

            val data = Data.Builder()
                .putString("citaId", cita.id.toString())
                .putString("citaFecha", cita.fecha)
                .putString("citaHora", cita.hora)
                .putString("citaMotivo", cita.motivo)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<CitaNoti>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .build()

            WorkManager.getInstance(context).enqueue(workRequest)
        }
    }
}
