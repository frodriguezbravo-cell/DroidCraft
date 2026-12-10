package com.droidcraft.app.ui

import android.Manifest
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.droidcraft.app.MainActivity
import com.droidcraft.app.R
import com.droidcraft.app.data.Repositorio
import com.droidcraft.app.model.Tarea
import com.droidcraft.app.util.Utilidades
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.Calendar

class NuevaTareaFragment : Fragment(R.layout.fragment_nueva) {

    private lateinit var repo: Repositorio
    private lateinit var etTitulo: EditText
    private lateinit var spAsignatura: Spinner
    private lateinit var btnFecha: Button
    private lateinit var swRecordatorio: SwitchMaterial

    private var fechaMillis: Long = 0L

    private val pedirPermiso =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (!concedido) {
                swRecordatorio.isChecked = false
                Toast.makeText(requireContext(), "Sin permiso no habrá avisos", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repo = Repositorio.get(requireContext())
        etTitulo = view.findViewById(R.id.etTitulo)
        spAsignatura = view.findViewById(R.id.spAsignatura)
        btnFecha = view.findViewById(R.id.btnFecha)
        swRecordatorio = view.findViewById(R.id.swRecordatorio)

        val nombres = Repositorio.asignaturas.map { it.nombre }
        val adaptadorSpinner =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nombres)
        adaptadorSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spAsignatura.adapter = adaptadorSpinner

        btnFecha.setOnClickListener { mostrarCalendario() }

        swRecordatorio.setOnCheckedChangeListener { _, marcado ->
            if (marcado && Utilidades.faltaPermiso(requireContext())) {
                pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        view.findViewById<Button>(R.id.btnGuardar).setOnClickListener { guardar() }
    }

    private fun mostrarCalendario() {
        val hoy = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, anio, mes, dia ->
                val elegida = Calendar.getInstance()
                elegida.set(anio, mes, dia, 0, 0, 0)
                elegida.set(Calendar.MILLISECOND, 0)
                fechaMillis = elegida.timeInMillis
                btnFecha.text = Utilidades.formatoFecha(fechaMillis)
            },
            hoy.get(Calendar.YEAR),
            hoy.get(Calendar.MONTH),
            hoy.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun guardar() {
        val titulo = etTitulo.text.toString().trim()
        if (titulo.isEmpty()) {
            etTitulo.error = "Escribe un título"
            return
        }
        if (fechaMillis == 0L) {
            Toast.makeText(requireContext(), "Elige una fecha de entrega", Toast.LENGTH_SHORT).show()
            return
        }

        val asignatura = spAsignatura.selectedItem.toString()
        repo.agregarTarea(Tarea(System.currentTimeMillis(), titulo, asignatura, fechaMillis))

        if (swRecordatorio.isChecked && repo.cargarAjustes().notificaciones) {
            Utilidades.mostrarAviso(requireContext(), titulo, fechaMillis)
        }

        Toast.makeText(requireContext(), "Tarea guardada", Toast.LENGTH_SHORT).show()
        (requireActivity() as MainActivity).irA(R.id.nav_tareas)
    }
}
