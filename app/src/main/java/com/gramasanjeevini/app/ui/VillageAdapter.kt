package com.gramasanjeevini.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gramasanjeevini.app.R
import com.gramasanjeevini.app.data.Village

class VillageAdapter(
    private var villages: List<Village>,
    private val onVillageClick: (Village) -> Unit
) : RecyclerView.Adapter<VillageAdapter.VillageViewHolder>() {

    private var filteredVillages = villages.toList()

    fun updateData(newVillages: List<Village>) {
        villages = newVillages
        filteredVillages = newVillages.toList()
        notifyDataSetChanged()
    }

    fun filterList(query: String) {
        filteredVillages = if (query.isEmpty()) {
            villages.toList()
        } else {
            villages.filter { it.name.contains(query, ignoreCase = true) }
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VillageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_village, parent, false)
        return VillageViewHolder(view)
    }

    override fun onBindViewHolder(holder: VillageViewHolder, position: Int) {
        val village = filteredVillages[position]
        holder.bind(village)
    }

    override fun getItemCount(): Int = filteredVillages.size

    inner class VillageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvVillageName: TextView = itemView.findViewById(R.id.tvVillageName)

        fun bind(village: Village) {
            tvVillageName.text = village.name
            itemView.setOnClickListener {
                onVillageClick(village)
            }
        }
    }
}
