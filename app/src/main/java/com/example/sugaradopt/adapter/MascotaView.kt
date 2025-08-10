// adapter/MascotaView.kt (Ahora con listener de clic)
package com.example.sugaradopt.adapter

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sugaradopt.MascotaData
import com.example.sugaradopt.R

/**
 * ViewHolder para mostrar un solo elemento Mascota en un RecyclerView.
 * Contiene las referencias a las vistas y un método render para vincular datos.
 */
class MascotaView(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val ivMascota: ImageView = itemView.findViewById(R.id.ivMascota)
    private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
    private val tvEdad: TextView = itemView.findViewById(R.id.tvEdad)
    private val tvTipo: TextView = itemView.findViewById(R.id.tvTipo)
    private val tvRaza: TextView = itemView.findViewById(R.id.tvRaza)
    private val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
    private val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcion)


    /**
     * Vincula los datos de un objeto MascotaData a las vistas en el ViewHolder.
     * @param mascota El objeto MascotaData que contiene los datos a mostrar.
     * @param listener El listener para manejar los clics en los elementos.
     */
    fun render(mascota: MascotaData, listener: OnItemClickListener?) {
        tvNombre.text = mascota.nombre
        tvEdad.text = mascota.edad
        tvTipo.text = mascota.tipo
        tvRaza.text = mascota.raza
        tvEstado.text = mascota.estado
        tvDescripcion.text = mascota.descripcion

        Glide.with(itemView.context)
            .load(mascota.imagenBitmap)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_close_clear_cancel)
            .into(ivMascota)

        // Configurar el listener de clic para el elemento completo
        itemView.setOnClickListener {
            listener?.onItemClick(mascota, adapterPosition) // Notificar el clic con el objeto y la posición
        }
    }

    /**
     * Interfaz para manejar los clics en los elementos del RecyclerView.
     */
    interface OnItemClickListener {
        fun onItemClick(mascota: MascotaData, position: Int)
    }
}
