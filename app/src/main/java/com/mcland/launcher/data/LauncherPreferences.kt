package com.mcland.launcher.data

import android.content.Context
import com.mcland.launcher.BuildConfig

class LauncherPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("mcland_launcher_prefs", Context.MODE_PRIVATE)

    fun isFirstLaunch(): Boolean = prefs.getBoolean(KEY_FIRST_LAUNCH, true)

    fun markFirstLaunchComplete() {
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, false).apply()
    }

    fun load(): LauncherSettings {
        val rendererName = prefs.getString(KEY_RENDERER, RendererBackend.ZINK.name) ?: RendererBackend.ZINK.name
        val gcName = prefs.getString(KEY_GC, GcMode.G1GC.name) ?: GcMode.G1GC.name
        return LauncherSettings(
            // Explicitly ON by default on first launch as approved in Step 2
            autoOptimizeEnabled = prefs.getBoolean(KEY_AUTO_OPTIMIZE, true),
            allocatedRamMb = prefs.getInt(KEY_RAM_MB, 4096),
            resolutionScalePercent = prefs.getInt(KEY_RES_SCALE, 85),
            renderer = runCatching { RendererBackend.valueOf(rendererName) }.getOrDefault(RendererBackend.ZINK),
            gcMode = runCatching { GcMode.valueOf(gcName) }.getOrDefault(GcMode.G1GC),
            targetFps = prefs.getInt(KEY_TARGET_FPS, 60),
            touchHudEnabled = prefs.getBoolean(KEY_TOUCH_HUD, true),
            rawMouseKeyboardEnabled = prefs.getBoolean(KEY_RAW_MOUSE, false),
            showInGameTelemetry = prefs.getBoolean(KEY_TELEMETRY, true),
            activeControlProfile = prefs.getString(KEY_CONTROL_PROFILE, "PvP Claw") ?: "PvP Claw",
            selectedVersionId = prefs.getString(KEY_VER_ID, "1.21.4") ?: "1.21.4",
            selectedVersionLabel = prefs.getString(KEY_VER_LABEL, "1.21.4 • Fabric 0.16.9") ?: "1.21.4 • Fabric 0.16.9",
            playerName = prefs.getString(KEY_PLAYER_NAME, "STEVE_PRO") ?: "STEVE_PRO",
            isMicrosoftAccount = prefs.getBoolean(KEY_IS_MSA, true),
            driveManifestUrl = prefs.getString(KEY_DRIVE_URL, BuildConfig.DRIVE_MANIFEST_URL) ?: BuildConfig.DRIVE_MANIFEST_URL
        )
    }

    fun save(settings: LauncherSettings) {
        prefs.edit()
            .putBoolean(KEY_AUTO_OPTIMIZE, settings.autoOptimizeEnabled)
            .putInt(KEY_RAM_MB, settings.allocatedRamMb)
            .putInt(KEY_RES_SCALE, settings.resolutionScalePercent)
            .putString(KEY_RENDERER, settings.renderer.name)
            .putString(KEY_GC, settings.gcMode.name)
            .putInt(KEY_TARGET_FPS, settings.targetFps)
            .putBoolean(KEY_TOUCH_HUD, settings.touchHudEnabled)
            .putBoolean(KEY_RAW_MOUSE, settings.rawMouseKeyboardEnabled)
            .putBoolean(KEY_TELEMETRY, settings.showInGameTelemetry)
            .putString(KEY_CONTROL_PROFILE, settings.activeControlProfile)
            .putString(KEY_VER_ID, settings.selectedVersionId)
            .putString(KEY_VER_LABEL, settings.selectedVersionLabel)
            .putString(KEY_PLAYER_NAME, settings.playerName)
            .putBoolean(KEY_IS_MSA, settings.isMicrosoftAccount)
            .putString(KEY_DRIVE_URL, settings.driveManifestUrl)
            .apply()
    }

    companion object {
        private const val KEY_FIRST_LAUNCH = "first_launch"
        private const val KEY_AUTO_OPTIMIZE = "auto_optimize"
        private const val KEY_RAM_MB = "ram_mb"
        private const val KEY_RES_SCALE = "res_scale"
        private const val KEY_RENDERER = "renderer"
        private const val KEY_GC = "gc_mode"
        private const val KEY_TARGET_FPS = "target_fps"
        private const val KEY_TOUCH_HUD = "touch_hud"
        private const val KEY_RAW_MOUSE = "raw_mouse"
        private const val KEY_TELEMETRY = "telemetry"
        private const val KEY_CONTROL_PROFILE = "control_profile"
        private const val KEY_VER_ID = "version_id"
        private const val KEY_VER_LABEL = "version_label"
        private const val KEY_PLAYER_NAME = "player_name"
        private const val KEY_IS_MSA = "is_msa"
        private const val KEY_DRIVE_URL = "drive_url"
    }
}
