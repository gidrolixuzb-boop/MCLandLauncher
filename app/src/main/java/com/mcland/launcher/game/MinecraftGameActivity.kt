package com.mcland.launcher.game

import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.mcland.launcher.MCLandApp
import com.mcland.launcher.data.CrashLogLevel
import com.mcland.launcher.engine.NativeEngineBridge
import com.mcland.launcher.ui.theme.MCLandLauncherTheme

/**
 * Self-contained game execution activity inside MCLand Launcher (`:game` process).
 * ZERO external launcher redirection: embeds GLSurfaceView, OpenJDK/LWJGL3 bootstrapper,
 * custom touch HUD profile, and raw external keyboard/mouse input dispatch.
 */
class MinecraftGameActivity : ComponentActivity() {

    private lateinit var glSurfaceView: GLSurfaceView
    private lateinit var renderer: GameSurfaceRenderer
    private lateinit var app: MCLandApp

    private var liveFps by mutableIntStateOf(60)
    private var liveFrameMs by mutableFloatStateOf(16.6f)
    private var externalInputActive by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app = application as MCLandApp
        hideSystemBars()

        val settings = app.preferences.load()
        val versionLabel = intent.getStringExtra(EXTRA_VERSION_LABEL) ?: settings.selectedVersionLabel
        val javaMajor = intent.getIntExtra(EXTRA_JAVA_MAJOR, 21)
        val controlProfile = app.touchStore.loadProfile(settings.activeControlProfile)

        val runtimePresent = app.runtimeManager.hasAnyNativeBinary(javaMajor)
        val bootReport = NativeEngineBridge.prepareBootReport(
            runtimeDirPath = app.runtimeManager.runtimeRootDir.absolutePath,
            javaMajor = javaMajor,
            runtimePresent = runtimePresent,
            settings = settings
        )

        app.crashLogs.append(
            CrashLogLevel.INFO,
            "GAME",
            "MinecraftGameActivity started [$versionLabel] mode=${bootReport.modeLabel} renderer=${settings.renderer.displayName} javaHome=${bootReport.javaHomePath}"
        )

        renderer = GameSurfaceRenderer { fps, frameMs ->
            runOnUiThread {
                liveFps = fps
                liveFrameMs = frameMs
            }
        }

        glSurfaceView = GLSurfaceView(this).apply {
            setEGLContextClientVersion(2)
            preserveEGLContextOnPause = true
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }

        val overlayView = ComposeView(this).apply {
            setContent {
                MCLandLauncherTheme {
                    GameTouchHudOverlay(
                        versionLabel = versionLabel,
                        rendererName = settings.renderer.displayName.uppercase(),
                        allocatedRamMb = settings.allocatedRamMb,
                        bootModeLabel = bootReport.modeLabel,
                        fps = liveFps,
                        frameMs = liveFrameMs,
                        showTelemetry = settings.showInGameTelemetry,
                        showTouchControls = settings.touchHudEnabled,
                        externalInputActive = externalInputActive,
                        controlProfile = controlProfile,
                        onButtonPressed = { keyCode, label ->
                            if (NativeEngineBridge.isNativeLibraryLoaded) {
                                NativeEngineBridge.nativeForwardKey(keyCode, KeyEvent.ACTION_DOWN, 0)
                                NativeEngineBridge.nativeForwardKey(keyCode, KeyEvent.ACTION_UP, 0)
                            }
                            if (label == "SPRINT" || label == "SPR") {
                                renderer.moveZ = 1f
                            }
                        },
                        onLookDrag = { dx, dy ->
                            renderer.cameraYaw += dx * 0.4f
                            renderer.cameraPitch = (renderer.cameraPitch + dy * 0.3f).coerceIn(-89f, 89f)
                            if (NativeEngineBridge.isNativeLibraryLoaded) {
                                NativeEngineBridge.nativeForwardPointer(0f, 0f, dx, dy, 0)
                            }
                        },
                        onExitToHub = {
                            if (NativeEngineBridge.isNativeLibraryLoaded) {
                                NativeEngineBridge.nativeShutdown()
                            }
                            finish()
                        }
                    )
                }
            }
        }

        val root = FrameLayout(this).apply {
            addView(glSurfaceView)
            addView(overlayView)
        }
        setContentView(root)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val isExternal = (event.source and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD &&
            event.device?.isVirtual == false
        if (isExternal) {
            externalInputActive = true
            if (NativeEngineBridge.isNativeLibraryLoaded) {
                NativeEngineBridge.nativeForwardKey(event.keyCode, event.action, event.metaState)
            }
        }
        if (event.keyCode == KeyEvent.KEYCODE_ESCAPE && event.action == KeyEvent.ACTION_UP) {
            finish()
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
        if ((ev.source and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE) {
            externalInputActive = true
            if (NativeEngineBridge.isNativeLibraryLoaded) {
                NativeEngineBridge.nativeForwardPointer(ev.x, ev.y, 0f, 0f, ev.buttonState)
            }
            return true
        }
        return super.dispatchGenericMotionEvent(ev)
    }

    override fun onResume() {
        super.onResume()
        glSurfaceView.onResume()
        hideSystemBars()
    }

    override fun onPause() {
        glSurfaceView.onPause()
        super.onPause()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    companion object {
        const val EXTRA_VERSION_ID = "extra_version_id"
        const val EXTRA_VERSION_LABEL = "extra_version_label"
        const val EXTRA_JAVA_MAJOR = "extra_java_major"
    }
}
