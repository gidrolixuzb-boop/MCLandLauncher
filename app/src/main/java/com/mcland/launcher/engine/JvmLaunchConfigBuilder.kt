package com.mcland.launcher.engine

import com.mcland.launcher.data.GcMode
import com.mcland.launcher.data.LauncherSettings
import com.mcland.launcher.data.RendererBackend

object JvmLaunchConfigBuilder {

    fun buildJvmFlags(settings: LauncherSettings, javaMajor: Int = 21): List<String> {
        val ram = settings.allocatedRamMb.coerceIn(1024, 8192)
        val xms = (ram / 2).coerceAtLeast(512)
        val baseFlags = mutableListOf(
            "-Xms${xms}M",
            "-Xmx${ram}M",
            "-XX:+UnlockExperimentalVMOptions",
            "-XX:+AlwaysPreTouch",
            "-Dorg.lwjgl.opengl.libname=${settings.renderer.libName}",
            "-Duser.timezone=UTC",
            "-Dfml.ignoreInvalidMinecraftCertificates=true",
            "-Dminecraft.launcher.brand=MCLandLauncher"
        )

        when (settings.gcMode) {
            GcMode.G1GC -> baseFlags += listOf(
                "-XX:+UseG1GC",
                "-XX:G1NewSizePercent=20",
                "-XX:G1ReservePercent=20",
                "-XX:MaxGCPauseMillis=50",
                "-XX:G1HeapRegionSize=32M"
            )
            GcMode.ZGC -> {
                baseFlags += "-XX:+UseZGC"
                if (javaMajor >= 21) baseFlags += "-XX:+ZGenerational"
            }
            GcMode.SERIAL -> baseFlags += listOf(
                "-XX:+UseSerialGC",
                "-XX:MinHeapFreeRatio=20",
                "-XX:MaxHeapFreeRatio=40"
            )
        }

        return baseFlags
    }

    fun buildEnvironmentVars(settings: LauncherSettings): Map<String, String> = mapOf(
        "LIBGL_ES" to if (settings.renderer == RendererBackend.HOLY_GL4ES) "2" else "3",
        "LIBGL_MIPMAP" to "3",
        "MESA_LOADER_DRIVER_OVERRIDE" to if (settings.renderer == RendererBackend.ZINK) "zink" else "",
        "GALLIUM_DRIVER" to if (settings.renderer == RendererBackend.ZINK) "zink" else "",
        "MCLAND_TARGET_FPS" to settings.targetFps.toString(),
        "MCLAND_RES_SCALE" to (settings.resolutionScalePercent / 100f).toString(),
        "MCLAND_RAW_INPUT" to if (settings.rawMouseKeyboardEnabled) "1" else "0"
    ).filterValues { it.isNotBlank() }

    fun formatFlagsCompact(settings: LauncherSettings, javaMajor: Int = 21): String =
        buildJvmFlags(settings, javaMajor).joinToString(" ")
}
