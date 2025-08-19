package com.example.cocinafacil

import android.app.Activity
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class IngredientesPasosTabsActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout
    private lateinit var btnHechoGlobal: TextView

    private lateinit var adapter: IngredientesPasosPagerAdapter
    private val titulos = listOf("Ingredientes", "Pasos")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ingredientes_pasos)

        viewPager = findViewById(R.id.viewPager)
        tabLayout = findViewById(R.id.tabLayout)
        btnHechoGlobal = findViewById(R.id.btnHechoGlobal)

        adapter = IngredientesPasosPagerAdapter(this)
        viewPager.adapter = adapter

        viewPager.offscreenPageLimit = 2

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = titulos[position]
        }.attach()

        // Seleccionar tab inicial si se recibe "tipo"
        val tipo = intent.getStringExtra("tipo")
        val tabIndex = when (tipo) {
            "ingredientes" -> 0
            "pasos" -> 1
            else -> 0
        }
        viewPager.setCurrentItem(tabIndex, false)

        btnHechoGlobal.setOnClickListener {
            guardarDatosDeFragmentos()
        }


        val btnCerrar = findViewById<ImageButton>(R.id.btnCerrarGlobal)
        btnCerrar.setOnClickListener {
            finish()
        }
    }

    private fun guardarDatosDeFragmentos() {
        val ingredientesFragment = adapter.getIngredientesFragment()
        val pasosFragment = adapter.getPasosFragment()

        val ingredientes = ingredientesFragment?.obtenerIngredientes() ?: emptyList()
        val pasos = pasosFragment?.obtenerPasos() ?: emptyList()

        IngredientesPasosRepository.ingredientes.clear()
        IngredientesPasosRepository.ingredientes.addAll(ingredientes)

        IngredientesPasosRepository.pasos.clear()
        IngredientesPasosRepository.pasos.addAll(pasos)

        setResult(RESULT_OK)
        finish()
    }

    private inline fun <reified T : Fragment> obtenerFragmento(): T? {
        val fragmentManager = supportFragmentManager
        for (fragment in fragmentManager.fragments) {
            if (fragment is T) return fragment
            // Si es un ViewPager2 con FragmentStateAdapter, se deben buscar hijos también
            fragment.childFragmentManager.fragments.forEach {
                if (it is T) return it
            }
        }
        return null
    }
}
