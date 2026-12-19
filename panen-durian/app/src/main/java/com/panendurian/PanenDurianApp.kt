package com.panendurian

import android.app.Application
import com.panendurian.data.AppDatabase
import com.panendurian.data.DurianRepository

class PanenDurianApp : Application() {
    val repository: DurianRepository by lazy {
        val db = AppDatabase.buat(this)
        DurianRepository(db.pohonDao(), db.panenDao())
    }
}
