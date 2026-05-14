package com.gramasanjeevini.app.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import com.gramasanjeevini.app.data.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirebaseRepository {
    private val db = FirebaseFirestore.getInstance()

    init {
        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
            .build()
        db.firestoreSettings = settings
        
        // Pre-populate data if empty
        checkAndPrepopulateData()
    }

    private var medicinesListener: ListenerRegistration? = null
    private var emergencyMedicinesListener: ListenerRegistration? = null
    private var expiringMedicinesListener: ListenerRegistration? = null
    private var areasListener: ListenerRegistration? = null
    private var villagesListener: ListenerRegistration? = null
    private var pharmaciesListener: ListenerRegistration? = null
    private var userProfileListener: ListenerRegistration? = null

    private fun checkAndPrepopulateData() {
        db.collection("areas").limit(1).get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                Log.d("FirestoreSync", "Database is empty, prepopulating...")
                val mockAreas = listOf(
                    Area("a1", "Kolar Area"),
                    Area("a2", "Malur Area"),
                    Area("a3", "Bangarpet Area"),
                    Area("a4", "Mulbagal Area")
                )
                val mockVillages = listOf(
                    Village("v1", "Kolar Area", "Village A"),
                    Village("v2", "Kolar Area", "Village B"),
                    Village("v3", "Kolar Area", "Village C"),
                    Village("v4", "Malur Area", "Village D"),
                    Village("v5", "Malur Area", "Village E"),
                    Village("v6", "Bangarpet Area", "Village F"),
                    Village("v7", "Bangarpet Area", "Village G")
                )
                val mockPharmacies = listOf(
                    Pharmacy("p1", "Sri Lakshmi Medicals", "Kolar Area", "Village A"),
                    Pharmacy("p2", "Janatha Pharma", "Kolar Area", "Village B"),
                    Pharmacy("p3", "Rural Health Medico", "Kolar Area", "Village C"),
                    Pharmacy("p4", "Malur Health Care", "Malur Area", "Village D"),
                    Pharmacy("p5", "Bangarpet Medico", "Bangarpet Area", "Village F")
                )
                val mockMedicines = listOf(
                    Medicine("m1", "p1", "Sri Lakshmi Medicals", "Kolar Area", "Village A", "Paracetamol", 100, "2026-12-01", false),
                    Medicine("m2", "p2", "Janatha Pharma", "Kolar Area", "Village B", "Insulin", 50, "2025-05-01", true),
                    Medicine("m3", "p3", "Rural Health Medico", "Kolar Area", "Village C", "Anti Venom", 10, "2027-01-01", true),
                    Medicine("m4", "p1", "Sri Lakshmi Medicals", "Kolar Area", "Village A", "ORS", 200, "2025-10-10", false),
                    Medicine("m5", "p2", "Janatha Pharma", "Kolar Area", "Village B", "Amoxicillin", 150, "2026-06-01", false),
                    Medicine("m6", "p3", "Rural Health Medico", "Kolar Area", "Village C", "BP Tablets", 80, "2025-08-01", false),
                    Medicine("m7", "p4", "Malur Health Care", "Malur Area", "Village D", "Paracetamol", 120, "2026-12-01", false),
                    Medicine("m8", "p5", "Bangarpet Medico", "Bangarpet Area", "Village F", "Insulin", 30, "2025-05-01", true)
                )

                mockAreas.forEach { db.collection("areas").document(it.id).set(it) }
                mockVillages.forEach { db.collection("villages").document(it.id).set(it) }
                mockPharmacies.forEach { db.collection("pharmacies").document(it.id).set(it) }
                mockMedicines.forEach { db.collection("medicines").document(it.id).set(it) }
            }
        }
    }

    fun listenAreas(onResult: (List<Area>) -> Unit) {
        areasListener?.remove()
        areasListener = db.collection("areas").addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.w("FirestoreSync", "Listen failed.", e)
                return@addSnapshotListener
            }
            val areas = snapshot?.toObjects(Area::class.java) ?: emptyList()
            onResult(areas)
        }
    }

    fun listenVillages(areaName: String, onResult: (List<Village>) -> Unit) {
        villagesListener?.remove()
        var query: Query = db.collection("villages")
        if (areaName.isNotEmpty()) {
            query = query.whereEqualTo("areaName", areaName)
        }
        villagesListener = query.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.w("FirestoreSync", "Listen failed.", e)
                return@addSnapshotListener
            }
            val villages = snapshot?.toObjects(Village::class.java) ?: emptyList()
            onResult(villages)
        }
    }

    fun listenPharmacies(areaName: String, villageName: String, onResult: (List<Pharmacy>) -> Unit) {
        pharmaciesListener?.remove()
        var query: Query = db.collection("pharmacies")
        if (areaName.isNotEmpty()) query = query.whereEqualTo("areaName", areaName)
        if (villageName.isNotEmpty()) query = query.whereEqualTo("villageName", villageName)
        
        pharmaciesListener = query.addSnapshotListener { snapshot, e ->
            if (e != null) return@addSnapshotListener
            onResult(snapshot?.toObjects(Pharmacy::class.java) ?: emptyList())
        }
    }

    fun listenMedicines(searchQuery: String, areaName: String, villageName: String, onResult: (List<Medicine>) -> Unit) {
        medicinesListener?.remove()
        var query: Query = db.collection("medicines")
        if (areaName.isNotEmpty()) query = query.whereEqualTo("areaName", areaName)
        if (villageName.isNotEmpty()) query = query.whereEqualTo("villageName", villageName)

        medicinesListener = query.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.e("FirestoreSync", "Error fetching medicines", e)
                return@addSnapshotListener
            }
            var results = snapshot?.toObjects(Medicine::class.java) ?: emptyList()
            if (searchQuery.isNotEmpty()) {
                results = results.filter { it.name.contains(searchQuery, ignoreCase = true) }
            }
            Log.d("FirestoreSync", "Fetched ${results.size} medicines successfully")
            onResult(results)
        }
    }

    fun listenEmergencyMedicines(areaName: String, villageName: String, onResult: (List<Medicine>) -> Unit) {
        emergencyMedicinesListener?.remove()
        var query: Query = db.collection("medicines").whereEqualTo("isLifeSaving", true)
        if (areaName.isNotEmpty()) query = query.whereEqualTo("areaName", areaName)
        if (villageName.isNotEmpty()) query = query.whereEqualTo("villageName", villageName)

        emergencyMedicinesListener = query.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.e("FirestoreSync", "Error fetching life saving medicines", e)
                return@addSnapshotListener
            }
            val results = snapshot?.toObjects(Medicine::class.java) ?: emptyList()
            Log.d("FirestoreSync", "Fetched ${results.size} life saving medicines")
            onResult(results)
        }
    }

    fun listenExpiringMedicines(areaName: String, villageName: String, onResult: (List<Medicine>) -> Unit) {
        expiringMedicinesListener?.remove()
        var query: Query = db.collection("medicines")
        if (areaName.isNotEmpty()) query = query.whereEqualTo("areaName", areaName)
        if (villageName.isNotEmpty()) query = query.whereEqualTo("villageName", villageName)

        expiringMedicinesListener = query.addSnapshotListener { snapshot, e ->
            if (e != null) return@addSnapshotListener
            val results = snapshot?.toObjects(Medicine::class.java) ?: emptyList()
            onResult(results.filter { it.expiryDate.startsWith("2025") }) // Simple mock logic for expiring
        }
    }

    suspend fun addMedicine(medicine: Medicine) = withContext(Dispatchers.IO) {
        try {
            db.collection("medicines").document(medicine.id).set(medicine).await()
            Log.d("FirestoreSync", "Successfully uploaded medicine: ${medicine.name}, isLifeSaving: ${medicine.isLifeSaving}")
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Failed to upload medicine", e)
        }
    }
    
    suspend fun addArea(area: Area) = withContext(Dispatchers.IO) {
        db.collection("areas").document(area.id).set(area).await()
    }

    suspend fun addVillage(village: Village) = withContext(Dispatchers.IO) {
        db.collection("villages").document(village.id).set(village).await()
    }

    suspend fun addPharmacy(pharmacy: Pharmacy) = withContext(Dispatchers.IO) {
        db.collection("pharmacies").document(pharmacy.id).set(pharmacy).await()
    }

    suspend fun updateMedicine(medicine: Medicine) = withContext(Dispatchers.IO) {
        db.collection("medicines").document(medicine.id).set(medicine).await()
        Log.d("FirestoreSync", "Successfully updated medicine: ${medicine.name}, isLifeSaving: ${medicine.isLifeSaving}")
    }

    fun listenUserProfile(uid: String, onResult: (User?) -> Unit) {
        userProfileListener?.remove()
        userProfileListener = db.collection("users").document(uid).addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.w("FirestoreSync", "Listen failed.", e)
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                onResult(snapshot.toObject(User::class.java))
            } else {
                onResult(null)
            }
        }
    }

    suspend fun saveUserProfile(user: User) = withContext(Dispatchers.IO) {
        db.collection("users").document(user.uid).set(user).await()
    }
}

