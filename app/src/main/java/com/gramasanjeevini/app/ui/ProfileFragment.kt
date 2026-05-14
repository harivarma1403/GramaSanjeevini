package com.gramasanjeevini.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.gramasanjeevini.app.R
import com.gramasanjeevini.app.databinding.FragmentProfileBinding
import com.gramasanjeevini.app.viewmodel.MainViewModel

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val prefs = com.gramasanjeevini.app.data.PreferencesHelper(requireContext())
        viewModel.fetchUserProfile(prefs.uid)

        viewModel.userProfile.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.tvUserName.text = if(user.name.isNotEmpty()) user.name else "New User"
                binding.tvRole.text = if(user.role == "pharmacist") "Pharmacist" else "Patient"
                val area = if(user.area.isNotEmpty()) user.area else prefs.selectedArea
                val village = if(user.village.isNotEmpty()) user.village else prefs.selectedVillage
                binding.tvLocation.text = "$area • $village"
                
                binding.tvPhone.text = if(user.phone.isNotEmpty()) user.phone else "No Phone Provided"

                if (user.role == "pharmacist") {
                    binding.llPharmacyDetails.visibility = View.VISIBLE
                    binding.tvPharmacyName.text = if(user.pharmacyName.isNotEmpty()) user.pharmacyName else "Pharmacy Name not set"
                } else {
                    binding.llPharmacyDetails.visibility = View.GONE
                }
            } else {
                // Fallback to defaults if no document exists yet
                binding.tvUserName.text = "New User"
                val isPharmacist = viewModel.currentUserRole == "pharmacist"
                binding.tvRole.text = if(isPharmacist) "Pharmacist" else "Patient"
                val area = if(prefs.selectedArea.isNotEmpty()) prefs.selectedArea else "Area Not Selected"
                val village = if(prefs.selectedVillage.isNotEmpty()) prefs.selectedVillage else "Village Not Selected"
                binding.tvLocation.text = "$area • $village"
                binding.tvPhone.text = "No Phone Provided"
                if (isPharmacist) {
                    binding.llPharmacyDetails.visibility = View.VISIBLE
                    binding.tvPharmacyName.text = "Pharmacy Name not set"
                } else {
                    binding.llPharmacyDetails.visibility = View.GONE
                }
            }
        }

        binding.btnLogout.setOnClickListener {
            prefs.clearSelection()
            findNavController().navigate(R.id.action_profile_to_login)
        }
        
        binding.btnEditProfile.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_editProfile)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
