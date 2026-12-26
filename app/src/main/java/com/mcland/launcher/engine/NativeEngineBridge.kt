package com.mcland.launcher.engine

import android.view.Surface
import com.mcland.launcher.data.LauncherSettings

/**
 * Self-contained native bridge contract for loading embedded OpenJDK (libjvm.so),
 * LWJGL3, and GL4ES/Zink/ANGLE libraries inside MinecraftGameActivity.
 *
 * When `libmcland_bridge.so` (built from `/native/CMakeLists.txt` with NDK) is packaged
 * alongside extracted runtime packs, [isNativeLibraryLoaded] returns true and executes
 * JNI directly inside the isolated `:game` process.
 */
object NativeEngineBridge {

    val isNativeLibraryLoaded: Boolean = runCatching {
        System.loadLibrary("mcland_bridge")
        true
    }.getOrDefault(false)

    data class EngineBootReport(
        val nativeBridgeAvailable: Boolean,
        val runtimeBinaryPresent: Boolean,
        val javaHomePath: String,
        val jvmFlags: List<String>,
        val envVars: Map<String, String>,
        val modeLabel: String
    )

    fun prepareBootReport(
        runtimeDirPath: String,
        javaMajor: Int,
        runtimePresent: Boolean,
        settings: LauncherSettings
    ): EngineBootReport {
        val flags = JvmLaunchConfigBuilder.buildJvmFlags(settings, javaMajor)
        val env = JvmLaunchConfigBuilder.buildEnvironmentVars(settings)
        val mode = when {
            isNativeLibraryLoaded && runtimePresent -> "NATIVE_OPENJDK_ACTIVE"
            runtimePresent -> "RUNTIME_VERIFIED_SURFACE_HOST"
            else -> "ENGINE_READY_AWAITING_JRE_PACK"
        }
        return EngineBootReport(
            nativeBridgeAvailable = isNativeLibraryLoaded,
            runtimeBinaryPresent = runtimePresent,
            javaHomePath = "$runtimeDirPath/jre$javaMajor",
            jvmFlags = flags,
            envVars = env,
            modeLabel = mode
        )
    }

    // Native entry points implemented in /native/mcland_bridge.cpp when NDK build is enabled
    external fun nativeBindSurface(surface: Surface, width: Int, height: Int): Int
    external fun nativeStartJvm(javaHome: String, args: Array<String>): Int
    external fun nativeForwardKey(keyCode: Int, action: Int, modifiers: Int)
    external fun nativeForwardPointer(x: Float, y: Float, dx: Float, dy: Float, buttons: Int)
    external fun nativeShutdown()
}
