package com.example.cocinafacil

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class CarruselImagenAdapter(
    private val imagenes: List<String>,
    private val onClick: ((Int) -> Unit)? = null // posición o índice clickeado
) : RecyclerView.Adapter<CarruselImagenAdapter.CarruselViewHolder>() {

    inner class CarruselViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imagen: ImageView = itemView.findViewById(R.id.imgCarrusel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarruselViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_imagen_carrusel, parent, false)
        return CarruselViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarruselViewHolder, position: Int) {
        val ruta = imagenes[position]
        Glide.with(holder.itemView.context)
            .load(ruta)
            .placeholder(R.drawable.img_placeholder)
            .into(holder.imagen)

        // Si se quiere capturar el click (solo se hace en ParaTi)
        holder.itemView.setOnClickListener {
            onClick?.invoke(position)
        }
    }

    override fun getItemCount(): Int = imagenes.size
}

