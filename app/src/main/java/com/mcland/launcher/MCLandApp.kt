package com.mcland.launcher

import android.app.Application
import com.mcland.launcher.data.DriveManifestClient
import com.mcland.launcher.data.LauncherPreferences
import com.mcland.launcher.data.TouchControlProfileStore
import com.mcland.launcher.engine.CrashLogRepository
import com.mcland.launcher.engine.EmbeddedRuntimeManager
import com.mcland.launcher.engine.HardwareDetector

class MCLandApp : Application() {
    lateinit var preferences: LauncherPreferences
        private set
    lateinit var hardwareDetector: HardwareDetector
        private set
    lateinit var crashLogs: CrashLogRepository
        private set
    lateinit var runtimeManager: EmbeddedRuntimeManager
        private set
    lateinit var touchStore: TouchControlProfileStore
        private set
    lateinit var driveClient: DriveManifestClient
        private set

    override fun onCreate() {
        super.onCreate()
        preferences = LauncherPreferences(this)
        hardwareDetector = HardwareDetector(this)
        crashLogs = CrashLogRepository(this).also { it.installUncaughtHandler() }
        runtimeManager = EmbeddedRuntimeManager(this, crashLogs)
        touchStore = TouchControlProfileStore(this)
        driveClient = DriveManifestClient()
    }
}
