package com.gramasanjeevini.app.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramasanjeevini.app.data.Area
import com.gramasanjeevini.app.data.FirebaseRepository
import com.gramasanjeevini.app.data.Medicine
import com.gramasanjeevini.app.data.Village
import com.gramasanjeevini.app.data.Pharmacy
import com.gramasanjeevini.app.data.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel : ViewModel() {
    private val repo = FirebaseRepository()

    private val _areas = MutableLiveData<List<Area>>()
    val areas: LiveData<List<Area>> = _areas

    private val _villages = MutableLiveData<List<Village>>()
    val villages: LiveData<List<Village>> = _villages

    private val _pharmacies = MutableLiveData<List<Pharmacy>>()
    val pharmacies: LiveData<List<Pharmacy>> = _pharmacies

    private val _medicines = MutableLiveData<List<Medicine>>()
    val medicines: LiveData<List<Medicine>> = _medicines

    private val _emergencyMedicines = MutableLiveData<List<Medicine>>()
    val emergencyMedicines: LiveData<List<Medicine>> = _emergencyMedicines

    private val _expiringMedicines = MutableLiveData<List<Medicine>>()
    val expiringMedicines: LiveData<List<Medicine>> = _expiringMedicines

    private val _userProfile = MutableLiveData<User?>()
    val userProfile: LiveData<User?> = _userProfile

    var currentUserRole: String = "patient"
    var selectedArea: String = ""
    var selectedVillage: String = ""

    init {
        refreshAllData()
    }

    fun fetchAreas() {
        repo.listenAreas { result ->
            _areas.postValue(result)
        }
    }

    fun fetchVillages(areaName: String) {
        repo.listenVillages(areaName) { result ->
            _villages.postValue(result)
        }
    }

    fun fetchPharmacies(areaName: String, villageName: String) {
        repo.listenPharmacies(areaName, villageName) { result ->
            _pharmacies.postValue(result)
        }
    }

    fun fetchMedicines(query: String = "") {
        repo.listenMedicines(query, selectedArea, selectedVillage) { result ->
            _medicines.postValue(result)
        }
    }

    fun fetchEmergencyMedicines() {
        repo.listenEmergencyMedicines(selectedArea, selectedVillage) { result ->
            _emergencyMedicines.postValue(result)
        }
    }

    fun fetchExpiringMedicines() {
        repo.listenExpiringMedicines(selectedArea, selectedVillage) { result ->
            _expiringMedicines.postValue(result)
        }
    }

    fun addMedicine(name: String, shopName: String, areaName: String, villageName: String, quantity: Int, expiryDate: String, isLifeSaving: Boolean) {
        viewModelScope.launch {
            val med = Medicine(
                id = "m${System.currentTimeMillis()}",
                shopId = "p${System.currentTimeMillis()}",
                shopName = shopName,
                areaName = areaName,
                villageName = villageName,
                name = name,
                quantity = quantity,
                expiryDate = expiryDate,
                isLifeSaving = isLifeSaving
            )
            repo.addMedicine(med)
            // Removed refreshAllData() because snapshot listener will auto-update
        }
    }
    
    fun addArea(name: String) {
        viewModelScope.launch {
            repo.addArea(Area("a${System.currentTimeMillis()}", name))
        }
    }

    fun addVillage(areaName: String, name: String) {
        viewModelScope.launch {
            repo.addVillage(Village("v${System.currentTimeMillis()}", areaName, name))
        }
    }

    fun addPharmacy(name: String, areaName: String, villageName: String) {
        viewModelScope.launch {
            repo.addPharmacy(Pharmacy("p${System.currentTimeMillis()}", name, areaName, villageName))
        }
    }
    
    fun updateMedicine(id: String, name: String, shopName: String, areaName: String, villageName: String, quantity: Int, expiryDate: String, isLifeSaving: Boolean) {
        viewModelScope.launch {
            val med = Medicine(
                id = id,
                shopId = "p1",
                shopName = shopName,
                areaName = areaName,
                villageName = villageName,
                name = name,
                quantity = quantity,
                expiryDate = expiryDate,
                isLifeSaving = isLifeSaving
            )
            repo.updateMedicine(med)
        }
    }
    
    fun refreshAllData() {
        fetchMedicines("")
        fetchEmergencyMedicines()
        fetchExpiringMedicines()
    }

    fun fetchUserProfile(uid: String) {
        repo.listenUserProfile(uid) { user ->
            _userProfile.postValue(user)
        }
    }

    fun saveUserProfile(user: User) {
        viewModelScope.launch {
            repo.saveUserProfile(user)
        }
    }
}
