package com.nyx.launcher

import android.app.Application
import com.nyx.launcher.core.DataCore

class NyxApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DataCore.initializeEnvironment(this)
    }
}
