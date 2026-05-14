package com.example.smartvaultnotes

import android.app.Application
import com.example.smartvaultnotes.security.SessionManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SmartVaultApplication : Application() {
    
    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate() {
        super.onCreate()
        sessionManager.init()
    }
}
