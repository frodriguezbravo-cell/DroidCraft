package com.droidcraft.app.model

import androidx.annotation.DrawableRes

data class Asignatura(
    val nombre: String,
    @DrawableRes val icono: Int,
    val color: Int
)
