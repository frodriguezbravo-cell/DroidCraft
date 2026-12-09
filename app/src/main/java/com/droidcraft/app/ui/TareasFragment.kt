package com.droidcraft.app.ui

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.droidcraft.app.MainActivity
import com.droidcraft.app.R
import com.droidcraft.app.adapter.TareaAdapter
import com.droidcraft.app.data.Repositorio
import com.droidcraft.app.model.Tarea
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton

class TareasFragment : Fragment(R.layout.fragment_tareas) {

    private lateinit var repo: Repositorio
    private lateinit var adapter: TareaAdapter
    private lateinit var rvTareas: RecyclerView
    private lateinit var txtVacio: TextView
    private lateinit var txtProgreso: TextView
    private lateinit var progreso: ProgressBar

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repo = Repositorio.get(requireContext())
        rvTareas = view.findViewById(R.id.rvTareas)
        txtVacio = view.findViewById(R.id.txtVacio)
        txtProgreso = view.findViewById(R.id.txtProgreso)
        progreso = view.findViewById(R.id.progreso)

        adapter = TareaAdapter(
            tareas = repo.tareasOrdenadas(),
            alCambiarEstado = { tarea ->
                repo.cambiarEstado(tarea.id)
                refrescar()
            },
            alBorrar = { tarea -> confirmarBorrado(tarea) }
        )
        rvTareas.layoutManager = LinearLayoutManager(requireContext())
        rvTareas.adapter = adapter

        view.findViewById<FloatingActionButton>(R.id.fabNueva).setOnClickListener {
            (requireActivity() as MainActivity).irA(R.id.nav_nueva)
        }

        refrescar()
    }

    private fun refrescar() {
        val lista = repo.tareasOrdenadas()
        adapter.actualizar(lista)

        val total = lista.size
        val hechas = lista.count { it.hecha }
        txtProgreso.text = "$hechas de $total tareas hechas"
        progreso.progress = if (total == 0) 0 else hechas * 100 / total

        rvTareas.visibility = if (total == 0) View.GONE else View.VISIBLE
        txtVacio.visibility = if (total == 0) View.VISIBLE else View.GONE
    }

    private fun confirmarBorrado(tarea: Tarea) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("¿Borrar tarea?")
            .setMessage(tarea.titulo)
            .setPositiveButton("Borrar") { _, _ ->
                repo.borrarTarea(tarea.id)
                refrescar()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
