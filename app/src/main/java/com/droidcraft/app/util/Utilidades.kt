package com.droidcraft.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Utilidades {

    fun formatoFecha(millis: Long): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale("es", "ES")).format(Date(millis))
    }
}
