package com.gramasanjeevini.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gramasanjeevini.app.databinding.FragmentEmergencyBinding
import com.gramasanjeevini.app.viewmodel.MainViewModel

class EmergencyFragment : Fragment() {
    private var _binding: FragmentEmergencyBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private val adapter = MedicineAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEmergencyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.recyclerViewEmergency.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewEmergency.adapter = adapter

        viewModel.emergencyMedicines.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }

        viewModel.fetchEmergencyMedicines()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
