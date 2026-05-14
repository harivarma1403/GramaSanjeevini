package com.gramasanjeevini.app.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.gramasanjeevini.app.R
import com.gramasanjeevini.app.data.Medicine
import com.gramasanjeevini.app.databinding.FragmentPharmacistBinding
import com.gramasanjeevini.app.viewmodel.MainViewModel

class PharmacistFragment : Fragment() {
    private var _binding: FragmentPharmacistBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private var adapter: MedicineAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPharmacistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        
        if (adapter == null) {
            adapter = MedicineAdapter { clickedMed ->
                showMedicineDialog(clickedMed)
            }
        }
        
        binding.rvPharmacistInventory.layoutManager = LinearLayoutManager(context)
        binding.rvPharmacistInventory.adapter = adapter
        
        viewModel.medicines.observe(viewLifecycleOwner) { items ->
            adapter?.submitList(items)
        }
        
        if (viewModel.medicines.value == null) {
            viewModel.fetchMedicines("")
        }

        binding.btnAddMedicine.setOnClickListener {
            showMedicineDialog(null)
        }

        binding.btnAddArea.setOnClickListener {
            showAddLocationDialog("Area")
        }

        binding.btnAddVillage.setOnClickListener {
            showAddLocationDialog("Village")
        }

        binding.btnAddPharmacy.setOnClickListener {
            showAddLocationDialog("Pharmacy")
        }
    }

    private fun showAddLocationDialog(type: String) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_location, null)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val etArea = dialogView.findViewById<EditText>(R.id.etInput1)
        val etVillage = dialogView.findViewById<EditText>(R.id.etInput2)
        val etPharmacy = dialogView.findViewById<EditText>(R.id.etInput3)

        tvTitle.text = "Add $type"

        when (type) {
            "Area" -> {
                etArea.visibility = View.VISIBLE
            }
            "Village" -> {
                etArea.visibility = View.VISIBLE
                etVillage.visibility = View.VISIBLE
            }
            "Pharmacy" -> {
                etArea.visibility = View.VISIBLE
                etVillage.visibility = View.VISIBLE
                etPharmacy.visibility = View.VISIBLE
            }
        }

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Save") { dialog, _ ->
                val areaName = etArea.text.toString().trim()
                val villageName = etVillage.text.toString().trim()
                val pharmacyName = etPharmacy.text.toString().trim()

                when (type) {
                    "Area" -> {
                        if (areaName.isNotEmpty()) {
                            viewModel.addArea(areaName)
                            Toast.makeText(context, "Area Added!", Toast.LENGTH_SHORT).show()
                        }
                    }
                    "Village" -> {
                        if (areaName.isNotEmpty() && villageName.isNotEmpty()) {
                            viewModel.addVillage(areaName, villageName)
                            Toast.makeText(context, "Village Added!", Toast.LENGTH_SHORT).show()
                        }
                    }
                    "Pharmacy" -> {
                        if (areaName.isNotEmpty() && villageName.isNotEmpty() && pharmacyName.isNotEmpty()) {
                            viewModel.addPharmacy(pharmacyName, areaName, villageName)
                            Toast.makeText(context, "Pharmacy Added!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .create()
            .show()
    }
    
    private fun showMedicineDialog(existingMedicine: Medicine?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_medicine, null)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val etName = dialogView.findViewById<EditText>(R.id.etMedName)
        val etShop = dialogView.findViewById<EditText>(R.id.etShopName)
        val etVillage = dialogView.findViewById<EditText>(R.id.etVillageName)
        val etQty = dialogView.findViewById<EditText>(R.id.etQuantity)
        val etExpiry = dialogView.findViewById<EditText>(R.id.etExpiry)
        val swLifeSaving = dialogView.findViewById<com.google.android.material.materialswitch.MaterialSwitch>(R.id.swLifeSaving)

        if (existingMedicine != null) {
            tvTitle.text = "Edit Medicine"
            etName.setText(existingMedicine.name)
            etShop.setText(existingMedicine.shopName)
            etVillage.setText(existingMedicine.villageName)
            etQty.setText(existingMedicine.quantity.toString())
            etExpiry.setText(existingMedicine.expiryDate)
            swLifeSaving.isChecked = existingMedicine.isLifeSaving
        } else {
            tvTitle.text = "Add New Medicine"
        }

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Save") { dialog, _ ->
                val name = etName.text.toString().trim()
                val shop = etShop.text.toString().trim()
                val village = etVillage.text.toString().trim()
                val qtyStr = etQty.text.toString().trim()
                val expiry = etExpiry.text.toString().trim()
                val isLifeSaving = swLifeSaving.isChecked
                
                Log.d("PharmacistFragment", "Saving Medicine: name=$name, isLifeSaving=$isLifeSaving")

                if (name.isNotEmpty() && shop.isNotEmpty() && village.isNotEmpty() && qtyStr.isNotEmpty() && expiry.isNotEmpty()) {
                    val quantity = qtyStr.toIntOrNull() ?: 0
                    val areaName = viewModel.selectedArea // Use the current selected area
                    if (existingMedicine != null) {
                        viewModel.updateMedicine(existingMedicine.id, name, shop, areaName, village, quantity, expiry, isLifeSaving)
                        Toast.makeText(context, "Medicine Updated Successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.addMedicine(name, shop, areaName, village, quantity, expiry, isLifeSaving)
                        Toast.makeText(context, "Medicine Added Successfully!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvPharmacistInventory.adapter = null
        _binding = null
    }
}
