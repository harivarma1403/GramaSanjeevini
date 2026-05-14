package com.gramasanjeevini.app.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.gramasanjeevini.app.R
import com.gramasanjeevini.app.databinding.FragmentSplashBinding
import com.gramasanjeevini.app.data.PreferencesHelper
import com.gramasanjeevini.app.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {
    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!
    private var navigated = false
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.llSplashContent.animate().alpha(1f).setDuration(1000).start()
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                if (!navigated) {
                    Log.d("GramaSanjeevini", "SplashFragment: Delaying navigation")
                    delay(1500)
                    navigated = true
                    val prefs = PreferencesHelper(requireContext())
                    val role = prefs.selectedRole
                    
                    if (role == "pharmacist") {
                        Log.d("GramaSanjeevini", "SplashFragment: Navigating to Pharmacist")
                        viewModel.currentUserRole = role
                        findNavController().navigate(R.id.action_splash_to_pharmacist)
                    } else if (role == "patient") {
                        viewModel.currentUserRole = role
                        if (prefs.selectedArea.isNotEmpty() && prefs.selectedVillage.isNotEmpty()) {
                            Log.d("GramaSanjeevini", "SplashFragment: Navigating to Home with auto-load")
                            viewModel.selectedArea = prefs.selectedArea
                            viewModel.selectedVillage = prefs.selectedVillage
                            viewModel.refreshAllData()
                            findNavController().navigate(R.id.action_splash_to_home)
                        } else {
                            Log.d("GramaSanjeevini", "SplashFragment: Navigating to Area Selection")
                            findNavController().navigate(R.id.action_splash_to_areaSelection)
                        }
                    } else {
                        Log.d("GramaSanjeevini", "SplashFragment: Navigating to Role Selection")
                        findNavController().navigate(R.id.action_splash_to_login)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
