package com.gramasanjeevini.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gramasanjeevini.app.R
import com.gramasanjeevini.app.data.Area

class AreaAdapter(
    private var allAreas: List<Area>,
    private val onAreaClick: (Area) -> Unit
) : RecyclerView.Adapter<AreaAdapter.AreaViewHolder>() {

    private var filteredAreas = allAreas.toList()

    fun updateData(newAreas: List<Area>) {
        allAreas = newAreas
        filteredAreas = newAreas.toList()
        notifyDataSetChanged()
    }

    fun filterList(query: String) {
        filteredAreas = if (query.isEmpty()) {
            allAreas.toList()
        } else {
            allAreas.filter { it.name.contains(query, ignoreCase = true) }
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AreaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_area, parent, false)
        return AreaViewHolder(view)
    }

    override fun onBindViewHolder(holder: AreaViewHolder, position: Int) {
        val area = filteredAreas[position]
        holder.bind(area)
    }

    override fun getItemCount(): Int = filteredAreas.size

    inner class AreaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvAreaName: TextView = itemView.findViewById(R.id.tvAreaName)

        fun bind(area: Area) {
            tvAreaName.text = area.name
            itemView.setOnClickListener {
                onAreaClick(area)
            }
        }
    }
}

