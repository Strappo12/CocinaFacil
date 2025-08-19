package com.example.cocinafacil

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class IngredientesPasosPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    private var ingredientesFragment: IngredientesFragment? = null
    private var pasosFragment: PasosFragment? = null

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> IngredientesFragment().also { ingredientesFragment = it }
            1 -> PasosFragment().also { pasosFragment = it }
            else -> throw IllegalArgumentException("Posición inválida")
        }
    }

    fun getIngredientesFragment(): IngredientesFragment? = ingredientesFragment
    fun getPasosFragment(): PasosFragment? = pasosFragment
}
