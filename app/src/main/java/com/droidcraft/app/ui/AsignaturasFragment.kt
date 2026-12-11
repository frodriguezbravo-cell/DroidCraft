package com.droidcraft.app.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.droidcraft.app.R
import com.droidcraft.app.adapter.AsignaturaAdapter
import com.droidcraft.app.data.Repositorio

class AsignaturasFragment : Fragment(R.layout.fragment_asignaturas) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repo = Repositorio.get(requireContext())

        val conteos = repo.cargarTareas()
            .groupingBy { it.asignatura }
            .eachCount()

        val rv = view.findViewById<RecyclerView>(R.id.rvAsignaturas)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = AsignaturaAdapter(Repositorio.asignaturas, conteos)
    }
}
