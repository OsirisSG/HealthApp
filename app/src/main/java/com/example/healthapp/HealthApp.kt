package com.example.healthapp

import android.app.Application
import com.example.healthapp.data.HealthDatabase

class HealthApp : Application() {
    val database: HealthDatabase by lazy {
        HealthDatabase.getDatabase(this)
    }
}
