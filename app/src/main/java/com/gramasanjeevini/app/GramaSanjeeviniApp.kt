package com.gramasanjeevini.app

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

class GramaSanjeeviniApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            Log.d("GramaSanjeevini", "Initializing Firebase in App onCreate")
            FirebaseApp.initializeApp(this)
            Log.d("GramaSanjeevini", "Firebase Initialized Successfully")
        } catch (e: Exception) {
            Log.e("GramaSanjeevini", "Firebase init failed: ${e.message}")
            e.printStackTrace()
        }
    }
}
