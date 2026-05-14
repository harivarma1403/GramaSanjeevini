package com.gramasanjeevini.app.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.gramasanjeevini.app.R
import com.gramasanjeevini.app.databinding.FragmentVillageSelectionBinding
import com.gramasanjeevini.app.data.PreferencesHelper
import com.gramasanjeevini.app.viewmodel.MainViewModel

class VillageSelectionFragment : Fragment() {
    private var _binding: FragmentVillageSelectionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var villageAdapter: VillageAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVillageSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.rvVillages.layoutManager = LinearLayoutManager(requireContext())
        
        villageAdapter = VillageAdapter(emptyList()) { village ->
            val prefs = PreferencesHelper(requireContext())
            prefs.selectedVillage = village.name
            viewModel.selectedVillage = village.name
            
            // Refresh medicines based on new area/village selection
            viewModel.refreshAllData()
            
            // Navigate to Home Dashboard
            findNavController().navigate(R.id.action_villageSelection_to_home)
        }
        binding.rvVillages.adapter = villageAdapter

        viewModel.villages.observe(viewLifecycleOwner) { villages ->
            villageAdapter.updateData(villages)
        }

        binding.etSearchVillage.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                villageAdapter.filterList(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        if (viewModel.currentUserRole == "pharmacist") {
            binding.fabAddVillage.visibility = View.VISIBLE
            binding.fabAddVillage.setOnClickListener {
                // To be implemented
            }
        } else {
            binding.fabAddVillage.visibility = View.GONE
        }

        val prefs = PreferencesHelper(requireContext())
        val selectedArea = prefs.selectedArea
        if (selectedArea.isNotEmpty()) {
            viewModel.fetchVillages(selectedArea)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvVillages.adapter = null
        _binding = null
    }
}
