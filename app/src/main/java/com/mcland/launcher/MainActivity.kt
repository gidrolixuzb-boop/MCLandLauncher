package com.mcland.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.mcland.launcher.data.CrashLogLevel
import com.mcland.launcher.data.LauncherRoute
import com.mcland.launcher.data.VersionInstallState
import com.mcland.launcher.engine.AutoPerformanceTuner
import com.mcland.launcher.engine.VersionCatalogRepository
import com.mcland.launcher.game.MinecraftGameActivity
import com.mcland.launcher.ui.components.LeftFloatingDock
import com.mcland.launcher.ui.components.ObsidianGridBackground
import com.mcland.launcher.ui.components.TopStatusStrip
import com.mcland.launcher.ui.screens.CrashLogViewerScreen
import com.mcland.launcher.ui.screens.HomeScreen
import com.mcland.launcher.ui.screens.ModsScreen
import com.mcland.launcher.ui.screens.PerformanceScreen
import com.mcland.launcher.ui.screens.RuntimeExtractionScreen
import com.mcland.launcher.ui.screens.SettingsScreen
import com.mcland.launcher.ui.screens.TouchControlEditorScreen
import com.mcland.launcher.ui.screens.VersionsScreen
import com.mcland.launcher.ui.theme.MCLandLauncherTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()

        val app = application as MCLandApp
        val hw = app.hardwareDetector.detect()
        val initialTune = AutoPerformanceTuner.computeOptimalProfile(hw, selectedVersionRequiredJava = 21)

        // Apply Auto-Optimize for 60 FPS automatically on first launch
        var initialSettings = app.preferences.load()
        if (app.preferences.isFirstLaunch() || initialSettings.autoOptimizeEnabled) {
            initialSettings = initialSettings.copy(
                autoOptimizeEnabled = true,
                allocatedRamMb = initialTune.recommendedRamMb,
                resolutionScalePercent = initialTune.recommendedScalePercent,
                renderer = initialTune.recommendedRenderer,
                gcMode = initialTune.recommendedGc,
                targetFps = initialTune.targetFps
            )
            app.preferences.save(initialSettings)
            app.preferences.markFirstLaunchComplete()
            app.crashLogs.append(
                CrashLogLevel.INFO,
                "AUTO-TUNE",
                "Applied ${initialTune.profileName}: ${initialTune.rationale}"
            )
        }

        setContent {
            MCLandLauncherTheme {
                val scope = rememberCoroutineScope()
                var route by remember { mutableStateOf(LauncherRoute.HOME) }
                var settings by remember { mutableStateOf(initialSettings) }
                var versions by remember { mutableStateOf(VersionCatalogRepository.defaultVersions()) }
                var mods by remember { mutableStateOf(VersionCatalogRepository.defaultMods()) }
                var isExtracting by remember { mutableStateOf(false) }
                var driveStatus by remember { mutableStateOf("Not checked yet") }

                val runtimeStates by app.runtimeManager.states.collectAsState()
                val consoleLines by app.runtimeManager.consoleLines.collectAsState()
                val overallProgress by app.runtimeManager.overallProgress.collectAsState()
                val crashEntries by app.crashLogs.entries.collectAsState()

                val selectedVersion = versions.firstOrNull { it.id == settings.selectedVersionId }
                val autoTuneResult = remember(hw, selectedVersion?.requiredJava) {
                    AutoPerformanceTuner.computeOptimalProfile(
                        hw = hw,
                        selectedVersionRequiredJava = selectedVersion?.requiredJava ?: 21
                    )
                }

                fun updateSettings(next: com.mcland.launcher.data.LauncherSettings) {
                    settings = next
                    app.preferences.save(next)
                }

                fun launchInsideMCLand() {
                    val javaVer = selectedVersion?.requiredJava ?: 21
                    app.crashLogs.append(
                        CrashLogLevel.INFO,
                        "LAUNCH",
                        "Starting ${settings.selectedVersionLabel} directly inside MinecraftGameActivity (Java $javaVer, ${settings.renderer.displayName}, ${settings.allocatedRamMb} MB)."
                    )
                    // Direct internal activity launch — ZERO external app redirection
                    val gameIntent = Intent(this@MainActivity, MinecraftGameActivity::class.java).apply {
                        putExtra(MinecraftGameActivity.EXTRA_VERSION_ID, settings.selectedVersionId)
                        putExtra(MinecraftGameActivity.EXTRA_VERSION_LABEL, settings.selectedVersionLabel)
                        putExtra(MinecraftGameActivity.EXTRA_JAVA_MAJOR, javaVer)
                    }
                    startActivity(gameIntent)
                }

                ObsidianGridBackground {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .displayCutoutPadding()
                    ) {
                        val showChrome = route != LauncherRoute.RUNTIME && route != LauncherRoute.TOUCH_EDITOR
                        if (showChrome) {
                            TopStatusStrip(
                                settings = settings,
                                onNavigateSettings = { route = LauncherRoute.SETTINGS }
                            )
                        }

                        Row(modifier = Modifier.weight(1f)) {
                            if (showChrome) {
                                LeftFloatingDock(
                                    activeRoute = route,
                                    onSelectRoute = { route = it }
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                Crossfade(
                                    targetState = route,
                                    animationSpec = tween(durationMillis = 180),
                                    label = "screen_crossfade"
                                ) { current ->
                                    when (current) {
                                        LauncherRoute.HOME -> HomeScreen(
                                            settings = settings,
                                            versions = versions,
                                            runtimesReady = app.runtimeManager.allReady(),
                                            activeProfileName = if (settings.autoOptimizeEnabled) autoTuneResult.profileName else "MANUAL",
                                            onSelectVersion = { v ->
                                                updateSettings(
                                                    settings.copy(
                                                        selectedVersionId = v.id,
                                                        selectedVersionLabel = v.displayTitle
                                                    )
                                                )
                                            },
                                            onPlayClicked = { launchInsideMCLand() },
                                            onOpenRuntime = { route = LauncherRoute.RUNTIME },
                                            onOpenCrashLogs = { route = LauncherRoute.CRASH_LOGS }
                                        )

                                        LauncherRoute.VERSIONS -> VersionsScreen(
                                            versions = versions,
                                            onInstallVersion = { target ->
                                                scope.launch {
                                                    for (step in 1..10) {
                                                        val p = step / 10f
                                                        versions = versions.map {
                                                            if (it.id == target.id) it.copy(
                                                                installState = VersionInstallState.DOWNLOADING,
                                                                downloadProgress = p,
                                                                speedLabel = "${(p * target.sizeMb).toInt()} / ${target.sizeMb} MB • 14.8 MB/s"
                                                            ) else it
                                                        }
                                                        delay(140)
                                                    }
                                                    versions = versions.map {
                                                        if (it.id == target.id) it.copy(
                                                            installState = VersionInstallState.INSTALLED,
                                                            downloadProgress = 1f,
                                                            speedLabel = "Installed"
                                                        ) else it
                                                    }
                                                    app.crashLogs.append(
                                                        CrashLogLevel.INFO,
                                                        "VERSIONS",
                                                        "Installed ${target.displayTitle} (Java ${target.requiredJava})."
                                                    )
                                                }
                                            },
                                            onLaunchVersion = { v ->
                                                updateSettings(
                                                    settings.copy(
                                                        selectedVersionId = v.id,
                                                        selectedVersionLabel = v.displayTitle
                                                    )
                                                )
                                                launchInsideMCLand()
                                            }
                                        )

                                        LauncherRoute.PERFORMANCE -> PerformanceScreen(
                                            hardware = hw,
                                            autoTune = autoTuneResult,
                                            settings = settings,
                                            onUpdateSettings = ::updateSettings,
                                            onToggleAutoOptimize = { enabled ->
                                                if (enabled) {
                                                    updateSettings(
                                                        settings.copy(
                                                            autoOptimizeEnabled = true,
                                                            allocatedRamMb = autoTuneResult.recommendedRamMb,
                                                            resolutionScalePercent = autoTuneResult.recommendedScalePercent,
                                                            renderer = autoTuneResult.recommendedRenderer,
                                                            gcMode = autoTuneResult.recommendedGc,
                                                            targetFps = autoTuneResult.targetFps
                                                        )
                                                    )
                                                } else {
                                                    updateSettings(settings.copy(autoOptimizeEnabled = false))
                                                }
                                            },
                                            onOpenTouchEditor = { route = LauncherRoute.TOUCH_EDITOR },
                                            onOpenCrashLogs = { route = LauncherRoute.CRASH_LOGS }
                                        )

                                        LauncherRoute.MODS -> ModsScreen(
                                            activeVersionLabel = settings.selectedVersionLabel,
                                            mods = mods,
                                            onToggleMod = { id ->
                                                mods = mods.map { if (it.id == id) it.copy(enabled = !it.enabled) else it }
                                            }
                                        )

                                        LauncherRoute.RUNTIME -> RuntimeExtractionScreen(
                                            runtimeStates = runtimeStates,
                                            consoleLines = consoleLines,
                                            overallProgress = overallProgress,
                                            isExtracting = isExtracting,
                                            onRunExtraction = {
                                                scope.launch {
                                                    isExtracting = true
                                                    app.runtimeManager.extractOrVerifyAll()
                                                    isExtracting = false
                                                }
                                            },
                                            onContinueToHome = { route = LauncherRoute.HOME }
                                        )

                                        LauncherRoute.SETTINGS -> SettingsScreen(
                                            settings = settings,
                                            driveStatusMessage = driveStatus,
                                            onUpdateSettings = ::updateSettings,
                                            onSyncDriveManifest = { url ->
                                                scope.launch {
                                                    driveStatus = "Checking..."
                                                    val res = app.driveClient.fetchManifest(url)
                                                    driveStatus = res.fold(
                                                        onSuccess = { m -> "Synced ${m.runtimes.size} packs (${m.updatedAt})" },
                                                        onFailure = { e -> "Manifest error: ${e.message?.take(42)}" }
                                                    )
                                                }
                                            },
                                            onOpenTouchEditor = { route = LauncherRoute.TOUCH_EDITOR },
                                            onOpenCrashLogs = { route = LauncherRoute.CRASH_LOGS }
                                        )

                                        LauncherRoute.TOUCH_EDITOR -> TouchControlEditorScreen(
                                            initialProfile = app.touchStore.loadProfile(settings.activeControlProfile),
                                            onSaveProfile = { saved ->
                                                app.touchStore.saveProfile(saved)
                                                updateSettings(settings.copy(activeControlProfile = saved.name))
                                                app.crashLogs.append(
                                                    CrashLogLevel.INFO,
                                                    "CONTROLS",
                                                    "Saved touch control profile '${saved.name}' (${saved.buttons.size} buttons)."
                                                )
                                            },
                                            onResetPreset = { presetName ->
                                                if (presetName == "Standard") app.touchStore.defaultStandard()
                                                else app.touchStore.defaultPvpClaw()
                                            },
                                            onBack = { route = LauncherRoute.PERFORMANCE }
                                        )

                                        LauncherRoute.CRASH_LOGS -> CrashLogViewerScreen(
                                            entries = crashEntries,
                                            diagnosisHints = app.crashLogs.diagnose(crashEntries),
                                            exportText = app.crashLogs.exportAllText(),
                                            onClearLogs = { app.crashLogs.clear() },
                                            onBack = { route = LauncherRoute.HOME }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
