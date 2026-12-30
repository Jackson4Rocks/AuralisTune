package com.jackson4rocks.auralismusic

import android.app.Application
import android.os.Build
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder

class AuralisApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (isPotokenProcess()) return
        InnerTubeHolder.init(this)
    }

    private fun isPotokenProcess(): Boolean {
        if (Build.VERSION.SDK_INT < 28) return false
        return try {
            applicationInfo.processName?.endsWith(":potoken") == true ||
                getProcessName().endsWith(":potoken")
        } catch (_: Throwable) {
            false
        }
    }
}