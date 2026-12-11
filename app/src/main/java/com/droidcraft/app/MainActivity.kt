package com.droidcraft.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.droidcraft.app.ui.AjustesFragment
import com.droidcraft.app.ui.AsignaturasFragment
import com.droidcraft.app.ui.NuevaTareaFragment
import com.droidcraft.app.ui.TareasFragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var menuInferior: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.toolbar)
        menuInferior = findViewById(R.id.bottomNav)

        menuInferior.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_tareas -> {
                    mostrar(TareasFragment(), "Mi agenda")
                    true
                }
                R.id.nav_nueva -> {
                    mostrar(NuevaTareaFragment(), "Nueva tarea")
                    true
                }
                R.id.nav_asignaturas -> {
                    mostrar(AsignaturasFragment(), "Asignaturas")
                    true
                }
                R.id.nav_ajustes -> {
                    mostrar(AjustesFragment(), "Ajustes")
                    true
                }
                else -> false
            }
        }

        if (savedInstanceState == null) {
            menuInferior.selectedItemId = R.id.nav_tareas
        }
    }

    private fun mostrar(fragment: Fragment, titulo: String) {
        toolbar.title = titulo
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedor, fragment)
            .commit()
    }
    fun irA(idMenu: Int) {
        menuInferior.selectedItemId = idMenu
    }
}
