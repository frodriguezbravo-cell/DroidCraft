package com.droidcraft.app.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.droidcraft.app.R
import com.droidcraft.app.model.Asignatura

class AsignaturaAdapter(
    private val asignaturas: List<Asignatura>,
    private val conteos: Map<String, Int>
) : RecyclerView.Adapter<AsignaturaAdapter.VH>() {

    class VH(vista: View) : RecyclerView.ViewHolder(vista) {
        val imgIcono: ImageView = vista.findViewById(R.id.imgIcono)
        val txtNombre: TextView = vista.findViewById(R.id.txtNombre)
        val txtConteo: TextView = vista.findViewById(R.id.txtConteo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_asignatura, parent, false)
        return VH(vista)
    }

    override fun getItemCount(): Int = asignaturas.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val asignatura = asignaturas[position]
        val cantidad = conteos[asignatura.nombre] ?: 0

        holder.txtNombre.text = asignatura.nombre
        holder.txtConteo.text = if (cantidad == 1) "1 tarea" else "$cantidad tareas"
        holder.imgIcono.setImageResource(asignatura.icono)
        holder.imgIcono.backgroundTintList = ColorStateList.valueOf(asignatura.color)
    }
}
