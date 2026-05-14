package com.gramasanjeevini.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gramasanjeevini.app.databinding.FragmentHomeBinding
import com.gramasanjeevini.app.viewmodel.MainViewModel
import com.gramasanjeevini.app.data.PreferencesHelper

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private var adapter: MedicineAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        if (adapter == null) {
            adapter = MedicineAdapter()
        }
        
        binding.rvHomeInventory.layoutManager = LinearLayoutManager(context)
        binding.rvHomeInventory.adapter = adapter
        
        viewModel.medicines.observe(viewLifecycleOwner) { items ->
            adapter?.submitList(items)
        }
        
        val prefs = PreferencesHelper(requireContext())
        binding.tvCurrentArea.text = prefs.selectedArea.ifEmpty { "No Area" }
        binding.tvCurrentVillage.text = prefs.selectedVillage.ifEmpty { "No Village" }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvHomeInventory.adapter = null
        _binding = null
    }
}

