package com.sherif.smartsuite

import android.app.Application
import net.sqlcipher.database.SQLiteDatabase

class SmartSuiteApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // SQLCipher ships native libraries that must be loaded before the first database open.
        SQLiteDatabase.loadLibs(this)
    }
}
