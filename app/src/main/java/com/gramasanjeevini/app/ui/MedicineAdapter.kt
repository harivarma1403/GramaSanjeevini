package com.gramasanjeevini.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gramasanjeevini.app.data.Medicine
import com.gramasanjeevini.app.databinding.ItemMedicineBinding

class MedicineAdapter(private val onItemClick: ((Medicine) -> Unit)? = null) : RecyclerView.Adapter<MedicineAdapter.ViewHolder>() {

    private var medicines = listOf<Medicine>()

    fun submitList(list: List<Medicine>) {
        medicines = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMedicineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val medicine = medicines[position]
        holder.bind(medicine)
        holder.itemView.setOnClickListener {
            onItemClick?.invoke(medicine)
        }
    }

    override fun getItemCount() = medicines.size

    class ViewHolder(val binding: ItemMedicineBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(medicine: Medicine) {
            binding.tvMedName.text = medicine.name
            binding.tvShopName.text = medicine.shopName
            binding.tvVillage.text = medicine.villageName
            binding.tvQuantity.text = "Qty: ${medicine.quantity}"
            binding.tvExpiry.text = "Exp: ${medicine.expiryDate}"

            if (medicine.isLifeSaving) {
                binding.tvEmergencyBadge.visibility = View.VISIBLE
                binding.cardView.setCardBackgroundColor(0xFFFFEBEE.toInt())
                binding.cardView.strokeWidth = 4
                binding.cardView.strokeColor = 0xFFD32F2F.toInt() // Emergency Red
            } else {
                binding.tvEmergencyBadge.visibility = View.GONE
                binding.cardView.setCardBackgroundColor(0xFFFFFFFF.toInt())
                binding.cardView.strokeWidth = 0
            }
        }
    }
}
