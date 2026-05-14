package com.example.smartvaultnotes.security

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor() : DefaultLifecycleObserver {

    private var lastBackgroundTime: Long = 0
    var isLocked: Boolean = true
        private set

    companion object {
        private const val TIMEOUT_MS = 30000 // 30 seconds for prototype
    }

    fun init() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    fun unlock() {
        isLocked = false
    }

    fun lock() {
        isLocked = true
    }

    override fun onStart(owner: LifecycleOwner) {
        val currentTime = System.currentTimeMillis()
        if (lastBackgroundTime != 0L && (currentTime - lastBackgroundTime) > TIMEOUT_MS) {
            isLocked = true
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        lastBackgroundTime = System.currentTimeMillis()
    }
}
