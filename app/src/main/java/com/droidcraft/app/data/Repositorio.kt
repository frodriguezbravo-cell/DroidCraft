package com.droidcraft.app.data

import android.content.Context
import android.graphics.Color
import com.droidcraft.app.R
import com.droidcraft.app.model.Ajustes
import com.droidcraft.app.model.Asignatura
import com.droidcraft.app.model.Tarea
import org.json.JSONArray
import org.json.JSONObject

class Repositorio private constructor(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("droidcraft", Context.MODE_PRIVATE)

    companion object {
        private const val CLAVE_TAREAS = "tareas"
        private const val CLAVE_NOTIFICACIONES = "notificaciones"
        private const val CLAVE_ORDEN_FECHA = "orden_por_fecha"

        @Volatile
        private var instancia: Repositorio? = null

        fun get(context: Context): Repositorio {
            return instancia ?: synchronized(this) {
                instancia ?: Repositorio(context).also { instancia = it }
            }
        }

        val asignaturas = listOf(
            Asignatura("PMDM", R.drawable.ic_movil, Color.parseColor("#82B1FF")),
            Asignatura("Acceso a datos", R.drawable.ic_datos, Color.parseColor("#FFD180")),
            Asignatura("Interfaces", R.drawable.ic_interfaz, Color.parseColor("#B39DDB")),
            Asignatura("Procesos y servicios", R.drawable.ic_procesos, Color.parseColor("#80CBC4"))
        )
    }


    fun cargarTareas(): MutableList<Tarea> {
        val lista = mutableListOf<Tarea>()
        val arr = JSONArray(prefs.getString(CLAVE_TAREAS, "[]"))
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            lista.add(
                Tarea(
                    id = o.getLong("id"),
                    titulo = o.getString("titulo"),
                    asignatura = o.getString("asignatura"),
                    fechaMillis = o.getLong("fecha"),
                    hecha = o.getBoolean("hecha")
                )
            )
        }
        return lista
    }

    private fun guardarTareas(lista: List<Tarea>) {
        val arr = JSONArray()
        for (t in lista) {
            val o = JSONObject()
            o.put("id", t.id)
            o.put("titulo", t.titulo)
            o.put("asignatura", t.asignatura)
            o.put("fecha", t.fechaMillis)
            o.put("hecha", t.hecha)
            arr.put(o)
        }
        prefs.edit().putString(CLAVE_TAREAS, arr.toString()).apply()
    }

    fun agregarTarea(tarea: Tarea) {
        val lista = cargarTareas()
        lista.add(tarea)
        guardarTareas(lista)
    }

    fun cambiarEstado(id: Long) {
        val lista = cargarTareas().map { if (it.id == id) it.copy(hecha = !it.hecha) else it }
        guardarTareas(lista)
    }

    fun borrarTarea(id: Long) {
        guardarTareas(cargarTareas().filter { it.id != id })
    }

    fun borrarTodas() {
        guardarTareas(emptyList())
    }

    fun tareasOrdenadas(): List<Tarea> {
        val lista = cargarTareas()
        return if (cargarAjustes().ordenPorFecha) {
            lista.sortedBy { it.fechaMillis }
        } else {
            lista.sortedWith(compareBy({ it.asignatura }, { it.fechaMillis }))
        }
    }


    fun cargarAjustes(): Ajustes {
        return Ajustes(
            notificaciones = prefs.getBoolean(CLAVE_NOTIFICACIONES, true),
            ordenPorFecha = prefs.getBoolean(CLAVE_ORDEN_FECHA, true)
        )
    }

    fun guardarAjustes(ajustes: Ajustes) {
        prefs.edit()
            .putBoolean(CLAVE_NOTIFICACIONES, ajustes.notificaciones)
            .putBoolean(CLAVE_ORDEN_FECHA, ajustes.ordenPorFecha)
            .apply()
    }
}
