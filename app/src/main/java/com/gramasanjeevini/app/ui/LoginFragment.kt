package com.gramasanjeevini.app.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.gramasanjeevini.app.R
import com.gramasanjeevini.app.databinding.FragmentLoginBinding
import com.gramasanjeevini.app.data.PreferencesHelper
import com.gramasanjeevini.app.viewmodel.MainViewModel

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("GramaSanjeevini", "LoginFragment: onViewCreated - Role Selection")

        binding.cvUser.setOnClickListener {
            Log.d("GramaSanjeevini", "LoginFragment: Continue as User clicked")
            viewModel.currentUserRole = "patient"
            PreferencesHelper(requireContext()).selectedRole = "patient"
            findNavController().navigate(R.id.action_login_to_areaSelection)
        }
        
        binding.cvPharmacist.setOnClickListener {
            Log.d("GramaSanjeevini", "LoginFragment: Continue as Pharmacist clicked")
            viewModel.currentUserRole = "pharmacist"
            PreferencesHelper(requireContext()).selectedRole = "pharmacist"
            findNavController().navigate(R.id.action_login_to_pharmacist)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

