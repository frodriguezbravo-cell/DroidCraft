package com.droidcraft.app.ui

import android.Manifest
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.droidcraft.app.R
import com.droidcraft.app.data.Repositorio
import com.droidcraft.app.model.Ajustes
import com.droidcraft.app.util.Utilidades
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial

class AjustesFragment : Fragment(R.layout.fragment_ajustes) {

    private lateinit var repo: Repositorio
    private lateinit var swNotificaciones: SwitchMaterial
    private lateinit var rbFecha: RadioButton

    private val pedirPermiso =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (!concedido) {
                swNotificaciones.isChecked = false
                Toast.makeText(requireContext(), "Sin permiso no habrá avisos", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repo = Repositorio.get(requireContext())
        swNotificaciones = view.findViewById(R.id.swNotificaciones)
        rbFecha = view.findViewById(R.id.rbFecha)
        val rbAsignatura = view.findViewById<RadioButton>(R.id.rbAsignatura)
        val rgOrden = view.findViewById<RadioGroup>(R.id.rgOrden)

        val ajustes = repo.cargarAjustes()
        swNotificaciones.isChecked = ajustes.notificaciones
        rbFecha.isChecked = ajustes.ordenPorFecha
        rbAsignatura.isChecked = !ajustes.ordenPorFecha

        swNotificaciones.setOnCheckedChangeListener { _, marcado ->
            if (marcado && Utilidades.faltaPermiso(requireContext())) {
                pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            guardar()
        }
        rgOrden.setOnCheckedChangeListener { _, _ -> guardar() }

        view.findViewById<Button>(R.id.btnBorrarTodo).setOnClickListener { confirmarBorrarTodo() }
    }

    private fun guardar() {
        repo.guardarAjustes(Ajustes(swNotificaciones.isChecked, rbFecha.isChecked))
    }

    private fun confirmarBorrarTodo() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("¿Borrar todo?")
            .setMessage("Esta acción no se puede deshacer.")
            .setPositiveButton("Borrar") { _, _ ->
                repo.borrarTodas()
                Toast.makeText(requireContext(), "Tareas borradas", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
