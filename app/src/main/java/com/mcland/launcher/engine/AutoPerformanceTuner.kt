package com.mcland.launcher.engine

import com.mcland.launcher.data.AutoTuneResult
import com.mcland.launcher.data.DeviceHardwareInfo
import com.mcland.launcher.data.GcMode
import com.mcland.launcher.data.RendererBackend

/**
 * Pure, unit-testable auto-tuning engine targeting stable 60 FPS across
 * low-end, mid-range, and flagship Android devices.
 */
object AutoPerformanceTuner {

    fun computeOptimalProfile(
        hw: DeviceHardwareInfo,
        selectedVersionRequiredJava: Int = 21
    ): AutoTuneResult {
        val ramMb = when {
            hw.totalRamMb >= 11_000 -> 4096
            hw.totalRamMb >= 7_500 -> 3072
            hw.totalRamMb >= 5_500 -> 2560
            hw.totalRamMb >= 3_800 -> 1792
            else -> 1280
        }

        val scalePercent = when {
            hw.totalRamMb >= 10_000 && hw.cpuCores >= 8 && hw.supportsVulkan -> 85
            hw.totalRamMb >= 7_500 && hw.cpuCores >= 8 -> 75
            hw.totalRamMb >= 5_500 -> 70
            else -> 60
        }

        val gpuLower = hw.gpuModel.lowercase()
        val renderer = when {
            selectedVersionRequiredJava == 8 -> RendererBackend.HOLY_GL4ES
            hw.supportsVulkan && gpuLower.contains("adreno") && hw.totalRamMb >= 6_000 -> RendererBackend.ZINK
            hw.apiLevel >= 30 && gpuLower.contains("mali") && hw.supportsVulkan -> RendererBackend.ANGLE
            else -> RendererBackend.HOLY_GL4ES
        }

        val gcMode = when {
            selectedVersionRequiredJava >= 21 && hw.totalRamMb >= 10_000 && hw.cpuCores >= 8 -> GcMode.ZGC
            hw.totalRamMb >= 3_800 -> GcMode.G1GC
            else -> GcMode.SERIAL
        }

        val profileName = when {
            hw.totalRamMb >= 10_000 && hw.cpuCores >= 8 -> "ULTRA-60"
            hw.totalRamMb >= 6_000 -> "BALANCED-60"
            else -> "STABLE-60"
        }

        val rationale = "Detected ${hw.totalRamMb / 1024} GB RAM, ${hw.cpuCores} cores, ${hw.gpuModel}. " +
            "Selected ${renderer.displayName} + ${gcMode.displayName} at $scalePercent% scale with ${ramMb} MB heap."

        return AutoTuneResult(
            profileName = profileName,
            recommendedRamMb = ramMb,
            recommendedScalePercent = scalePercent,
            recommendedRenderer = renderer,
            recommendedGc = gcMode,
            targetFps = 60,
            rationale = rationale
        )
    }
}
