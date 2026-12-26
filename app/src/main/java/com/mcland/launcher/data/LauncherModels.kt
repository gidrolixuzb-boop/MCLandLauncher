package com.mcland.launcher.data

enum class LauncherRoute {
    HOME,
    VERSIONS,
    PERFORMANCE,
    MODS,
    RUNTIME,
    SETTINGS,
    TOUCH_EDITOR,
    CRASH_LOGS
}

enum class RendererBackend(
    val displayName: String,
    val libName: String,
    val description: String
) {
    HOLY_GL4ES("Holy GL4ES", "libgl4es_114.so", "Best stability for legacy MC 1.8–1.16 & Mali GPUs"),
    ZINK("Zink", "libOSMesa.so + libvulkan_freedreno.so", "High-FPS Vulkan translation for Adreno & Sodium"),
    ANGLE("ANGLE", "libEGL_angle.so", "Modern OpenGL ES 3.x translation for newer SoCs"),
    VULKAN("Vulkan", "libvulkan.so", "Direct Vulkan backend for compatible mods/shaders")
}

enum class GcMode(val displayName: String) {
    G1GC("G1GC"),
    ZGC("ZGC"),
    SERIAL("Serial")
}

enum class JavaRuntimeSlot(
    val id: String,
    val label: String,
    val mcRange: String,
    val majorVersion: Int,
    val archiveName: String,
    val estimatedBytes: Long
) {
    JAVA_8("jre8", "Java 8 Runtime", "MC 1.8 – 1.16.5", 8, "jre8-arm64.tar.xz", 48_000_000L),
    JAVA_17("jre17", "Java 17 Runtime", "MC 1.17 – 1.20.4", 17, "jre17-arm64.tar.xz", 72_000_000L),
    JAVA_21("jre21", "Java 21 Runtime", "MC 1.20.5 – 1.21.x", 21, "jre21-arm64.tar.xz", 86_000_000L),
    LWJGL_NATIVES("lwjgl3", "LWJGL3 & Native Libs", "GL4ES / Zink / ANGLE / OpenAL", 0, "lwjgl3-natives-arm64.zip", 45_000_000L)
}

enum class RuntimeStatus { READY, EXTRACTING, DOWNLOADING, QUEUED, ERROR }

data class RuntimeEntryState(
    val slot: JavaRuntimeSlot,
    val status: RuntimeStatus,
    val progress: Float = 0f,
    val detail: String = ""
)

enum class VersionCategory(val label: String) {
    RELEASE("Release"),
    SNAPSHOT("Snapshot"),
    OPTIMIZED("OptiFine / Sodium"),
    MODDED("Forge / Fabric"),
    LEGACY("Old Versions")
}

enum class VersionInstallState { AVAILABLE, DOWNLOADING, INSTALLED }

data class MinecraftVersionItem(
    val id: String,
    val displayTitle: String,
    val category: VersionCategory,
    val loaderBadge: String,
    val requiredJava: Int,
    val sizeMb: Int,
    val installState: VersionInstallState,
    val downloadProgress: Float = 0f,
    val speedLabel: String = ""
)

data class ModPackItem(
    val id: String,
    val name: String,
    val version: String,
    val type: String,
    val enabled: Boolean,
    val description: String
)

data class DeviceHardwareInfo(
    val socName: String,
    val cpuCores: Int,
    val totalRamMb: Int,
    val availableRamMb: Int,
    val gpuModel: String,
    val apiLevel: Int,
    val supportsVulkan: Boolean,
    val screenWidthPx: Int,
    val screenHeightPx: Int
)

data class AutoTuneResult(
    val profileName: String,
    val recommendedRamMb: Int,
    val recommendedScalePercent: Int,
    val recommendedRenderer: RendererBackend,
    val recommendedGc: GcMode,
    val targetFps: Int,
    val rationale: String
)

data class LauncherSettings(
    val autoOptimizeEnabled: Boolean = true, // Approved default: ON at first launch
    val allocatedRamMb: Int = 4096,
    val resolutionScalePercent: Int = 85,
    val renderer: RendererBackend = RendererBackend.ZINK,
    val gcMode: GcMode = GcMode.G1GC,
    val targetFps: Int = 60,
    val touchHudEnabled: Boolean = true,
    val rawMouseKeyboardEnabled: Boolean = false,
    val showInGameTelemetry: Boolean = true,
    val activeControlProfile: String = "PvP Claw",
    val selectedVersionId: String = "1.21.4",
    val selectedVersionLabel: String = "1.21.4 • Fabric 0.16.9",
    val playerName: String = "STEVE_PRO",
    val isMicrosoftAccount: Boolean = true,
    val driveManifestUrl: String = ""
)

enum class TouchControlType {
    DPAD_MOVE,
    ATTACK,
    USE,
    JUMP,
    SNEAK,
    SPRINT,
    INVENTORY,
    DROP,
    CHAT,
    DEBUG_F3,
    HOTBAR_CYCLE
}

data class TouchButtonConfig(
    val id: String,
    val label: String,
    val type: TouchControlType,
    val xFraction: Float,   // 0f..1f horizontal center in landscape canvas
    val yFraction: Float,   // 0f..1f vertical center in landscape canvas
    val sizeDp: Float,      // button diameter / width
    val opacity: Float,     // 0.25f..1f
    val accentCrimson: Boolean = false,
    val keyCode: Int = 0    // Mapped Android/GLFW keycode for external sync
)

data class TouchControlProfile(
    val name: String,
    val buttons: List<TouchButtonConfig>,
    val snapToGrid: Boolean = true,
    val hideWhenMouseActive: Boolean = true
)

enum class CrashLogLevel { INFO, WARN, ERROR, FATAL }

data class CrashLogEntry(
    val id: Long,
    val timestamp: String,
    val level: CrashLogLevel,
    val source: String,
    val message: String,
    val stackTrace: String? = null
)

data class DriveManifestEntry(
    val id: String,
    val name: String,
    val version: String,
    val fileId: String,
    val downloadUrl: String,
    val sha256: String,
    val sizeBytes: Long
)

data class DriveManifest(
    val schemaVersion: Int,
    val updatedAt: String,
    val latestApk: DriveManifestEntry?,
    val runtimes: List<DriveManifestEntry>
)
