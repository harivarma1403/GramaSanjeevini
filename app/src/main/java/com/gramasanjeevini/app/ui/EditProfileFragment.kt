package com.gramasanjeevini.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.gramasanjeevini.app.data.PreferencesHelper
import com.gramasanjeevini.app.data.User
import com.gramasanjeevini.app.databinding.FragmentEditProfileBinding
import com.gramasanjeevini.app.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class EditProfileFragment : Fragment() {
    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var prefs: PreferencesHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PreferencesHelper(requireContext())

        // Setup Toolbar
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        // Configure UI based on role
        val isPharmacist = viewModel.currentUserRole == "pharmacist"
        if (isPharmacist) {
            binding.tilPharmacyName.visibility = View.VISIBLE
        } else {
            binding.tilPharmacyName.visibility = View.GONE
        }

        // Pre-fill fields from SharedPreferences/ViewModel
        binding.etName.setText(prefs.userName)
        binding.etPhone.setText(prefs.userPhone)
        binding.etArea.setText(prefs.selectedArea)
        binding.etVillage.setText(prefs.selectedVillage)
        if (isPharmacist) {
            binding.etPharmacyName.setText(prefs.pharmacyName)
        }

        binding.btnSaveProfile.setOnClickListener {
            saveProfile()
        }
        
        binding.ivEditAvatar.setOnClickListener {
            Toast.makeText(requireContext(), "Avatar selection coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveProfile() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val area = binding.etArea.text.toString().trim()
        val village = binding.etVillage.text.toString().trim()
        val pharmacyName = binding.etPharmacyName.text.toString().trim()
        val isPharmacist = viewModel.currentUserRole == "pharmacist"

        // Validation
        if (name.isEmpty()) {
            binding.tilName.error = "Name cannot be empty"
            return
        }
        if (phone.isEmpty() || phone.length < 10) {
            binding.tilPhone.error = "Enter a valid phone number"
            return
        }
        if (area.isEmpty()) {
            binding.tilArea.error = "Area cannot be empty"
            return
        }
        if (village.isEmpty()) {
            binding.tilVillage.error = "Village cannot be empty"
            return
        }
        if (isPharmacist && pharmacyName.isEmpty()) {
            binding.tilPharmacyName.error = "Pharmacy Name cannot be empty"
            return
        }

        // Clear errors
        binding.tilName.error = null
        binding.tilPhone.error = null
        binding.tilArea.error = null
        binding.tilVillage.error = null
        binding.tilPharmacyName.error = null

        // UI Loading State
        binding.btnSaveProfile.text = ""
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSaveProfile.isEnabled = false

        val user = User(
            uid = prefs.uid,
            role = viewModel.currentUserRole,
            name = name,
            phone = phone,
            area = area,
            village = village,
            pharmacyName = if (isPharmacist) pharmacyName else "",
            avatarUrl = ""
        )

        // Save to ViewModel/Firestore
        viewModel.saveUserProfile(user)

        // Save to SharedPreferences locally for instant fallback
        prefs.userName = name
        prefs.userPhone = phone
        prefs.selectedArea = area
        prefs.selectedVillage = village
        if (isPharmacist) {
            prefs.pharmacyName = pharmacyName
        }

        // Delay slightly for UX before popping back to Profile screen
        lifecycleScope.launch {
            delay(500)
            Toast.makeText(requireContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
