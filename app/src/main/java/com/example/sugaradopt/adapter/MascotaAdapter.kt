// adapter/MascotaAdapter.kt (Ahora con listener de clic)
package com.example.sugaradopt.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sugaradopt.MascotaData
import com.example.sugaradopt.R

class MascotaAdapter(
    private val mascotaList: List<MascotaData>,
    private val itemClickListener: MascotaView.OnItemClickListener // Recibe el listener
) : RecyclerView.Adapter<MascotaView>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MascotaView {
        val layoutInflater = LayoutInflater.from(parent.context)
        val view = layoutInflater.inflate(R.layout.item_mascota, parent, false)
        return MascotaView(view)
    }

    override fun getItemCount(): Int = mascotaList.size

    override fun onBindViewHolder(holder: MascotaView, position: Int) {
        val item = mascotaList[position]
        holder.render(item, itemClickListener) // Pasa el listener al ViewHolder
    }
}
