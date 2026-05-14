package com.gramasanjeevini.app.data

data class User(
    val uid: String = "", 
    val role: String = "patient",
    val name: String = "",
    val phone: String = "",
    val area: String = "",
    val village: String = "",
    val pharmacyName: String = "",
    val avatarUrl: String = ""
)

data class Area(val id: String = "", val name: String = "")

data class Village(val id: String = "", val areaName: String = "", val name: String = "")

data class Pharmacy(
    val id: String = "", 
    val name: String = "", 
    val areaName: String = "", 
    val villageName: String = "",
    val medicineList: List<String> = emptyList(),
    val emergencyMedicines: List<String> = emptyList(),
    val stockQuantity: Int = 0
)

data class Medicine(
    val id: String = "",
    val shopId: String = "",
    val shopName: String = "",
    val areaName: String = "",
    val villageName: String = "",
    val name: String = "",
    val quantity: Int = 0,
    val expiryDate: String = "",
    val isLifeSaving: Boolean = false
)
