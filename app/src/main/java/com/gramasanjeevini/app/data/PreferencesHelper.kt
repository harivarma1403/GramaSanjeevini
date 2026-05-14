package com.gramasanjeevini.app.data

import android.content.Context
import android.content.SharedPreferences

class PreferencesHelper(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("GramaSanjeeviniPrefs", Context.MODE_PRIVATE)

    var uid: String
        get() {
            var id = prefs.getString("uid", "")
            if (id.isNullOrEmpty()) {
                id = java.util.UUID.randomUUID().toString()
                prefs.edit().putString("uid", id).apply()
            }
            return id!!
        }
        set(value) = prefs.edit().putString("uid", value).apply()

    var userName: String
        get() = prefs.getString("userName", "") ?: ""
        set(value) = prefs.edit().putString("userName", value).apply()

    var userPhone: String
        get() = prefs.getString("userPhone", "") ?: ""
        set(value) = prefs.edit().putString("userPhone", value).apply()

    var pharmacyName: String
        get() = prefs.getString("pharmacyName", "") ?: ""
        set(value) = prefs.edit().putString("pharmacyName", value).apply()

    var selectedRole: String
        get() = prefs.getString("selectedRole", "") ?: ""
        set(value) = prefs.edit().putString("selectedRole", value).apply()

    var selectedArea: String
        get() = prefs.getString("selectedArea", "") ?: ""
        set(value) = prefs.edit().putString("selectedArea", value).apply()

    var selectedVillage: String
        get() = prefs.getString("selectedVillage", "") ?: ""
        set(value) = prefs.edit().putString("selectedVillage", value).apply()

    fun clearSelection() {
        prefs.edit().remove("selectedRole")
            .remove("selectedArea")
            .remove("selectedVillage")
            .remove("userName")
            .remove("userPhone")
            .remove("pharmacyName")
            .apply()
    }
}
