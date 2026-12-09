package com.droidcraft.app.model

data class Tarea(
    val id: Long,
    val titulo: String,
    val asignatura: String,
    val fechaMillis: Long,
    val hecha: Boolean = false
)
