package com.droidcraft.app.adapter

import android.content.res.ColorStateList
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.droidcraft.app.R
import com.droidcraft.app.data.Repositorio
import com.droidcraft.app.model.Tarea
import com.droidcraft.app.util.Utilidades

class TareaAdapter(
    private var tareas: List<Tarea>,
    private val alCambiarEstado: (Tarea) -> Unit,
    private val alBorrar: (Tarea) -> Unit
) : RecyclerView.Adapter<TareaAdapter.VH>() {

    class VH(vista: View) : RecyclerView.ViewHolder(vista) {
        val imgEstado: ImageView = vista.findViewById(R.id.imgEstado)
        val txtTitulo: TextView = vista.findViewById(R.id.txtTitulo)
        val txtFecha: TextView = vista.findViewById(R.id.txtFecha)
        val txtAsignatura: TextView = vista.findViewById(R.id.txtAsignatura)
        val btnBorrar: ImageView = vista.findViewById(R.id.btnBorrar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_tarea, parent, false)
        return VH(vista)
    }

    override fun getItemCount(): Int = tareas.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val tarea = tareas[position]
        val contexto = holder.itemView.context

        holder.txtTitulo.text = tarea.titulo
        holder.txtFecha.text = "Entrega: " + Utilidades.formatoFecha(tarea.fechaMillis)
        holder.txtAsignatura.text = tarea.asignatura

        val color = Repositorio.asignaturas.firstOrNull { it.nombre == tarea.asignatura }?.color
        if (color != null) {
            holder.txtAsignatura.backgroundTintList = ColorStateList.valueOf(color)
        }

        if (tarea.hecha) {
            holder.imgEstado.setImageResource(R.drawable.ic_hecha)
            holder.imgEstado.imageTintList =
                ColorStateList.valueOf(ContextCompat.getColor(contexto, R.color.acento))
            holder.txtTitulo.paintFlags = holder.txtTitulo.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.imgEstado.setImageResource(R.drawable.ic_circulo)
            holder.imgEstado.imageTintList =
                ColorStateList.valueOf(ContextCompat.getColor(contexto, R.color.texto_suave))
            holder.txtTitulo.paintFlags =
                holder.txtTitulo.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.imgEstado.setOnClickListener { alCambiarEstado(tarea) }
        holder.btnBorrar.setOnClickListener { alBorrar(tarea) }
    }

    fun actualizar(nuevas: List<Tarea>) {
        tareas = nuevas
        notifyDataSetChanged()
    }
}
