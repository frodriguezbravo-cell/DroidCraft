package com.droidcraft.app.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.droidcraft.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Utilidades {

    private const val CANAL_ID = "recordatorios"

    fun formatoFecha(millis: Long): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale("es", "ES")).format(Date(millis))
    }

    fun faltaPermiso(context: Context): Boolean {
        return Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
    }

    fun mostrarAviso(context: Context, titulo: String, fechaMillis: Long) {
        if (faltaPermiso(context)) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CANAL_ID, "Recordatorios", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_tareas)
            .setContentTitle("Tarea guardada")
            .setContentText("$titulo · entrega ${formatoFecha(fechaMillis)}")
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notificacion)
    }
}
