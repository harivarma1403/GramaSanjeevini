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
import com.gramasanjeevini.app.databinding.FragmentAreaSelectionBinding
import com.gramasanjeevini.app.data.PreferencesHelper
import com.gramasanjeevini.app.viewmodel.MainViewModel

class AreaSelectionFragment : Fragment() {
    private var _binding: FragmentAreaSelectionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private var adapter: AreaAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAreaSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        
        if (adapter == null) {
            adapter = AreaAdapter(emptyList()) { selectedArea ->
                viewModel.selectedArea = selectedArea.name
                val prefs = PreferencesHelper(requireContext())
                prefs.selectedArea = selectedArea.name
                
                findNavController().navigate(R.id.action_areaSelection_to_villageSelection)
            }
        }
        
        binding.rvAreas.layoutManager = LinearLayoutManager(context)
        binding.rvAreas.adapter = adapter
        
        viewModel.areas.observe(viewLifecycleOwner) { areas ->
            adapter?.updateData(areas)
        }
        
        binding.etSearchArea.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter?.filterList(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        
        if (viewModel.areas.value.isNullOrEmpty()) {
            viewModel.fetchAreas()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvAreas.adapter = null
        _binding = null
    }
}
