package com.mcland.launcher

import com.mcland.launcher.data.DeviceHardwareInfo
import com.mcland.launcher.data.GcMode
import com.mcland.launcher.data.RendererBackend
import com.mcland.launcher.engine.AutoPerformanceTuner
import org.junit.Assert.assertEquals
import org.junit.Test

class AutoPerformanceTunerTest {

    @Test
    fun flagshipAdrenoGetsUltra60ZinkZgc() {
        val hw = DeviceHardwareInfo(
            socName = "SM8550",
            cpuCores = 8,
            totalRamMb = 12_288,
            availableRamMb = 8_000,
            gpuModel = "Adreno GPU",
            apiLevel = 34,
            supportsVulkan = true,
            screenWidthPx = 2400,
            screenHeightPx = 1080
        )
        val result = AutoPerformanceTuner.computeOptimalProfile(hw, selectedVersionRequiredJava = 21)
        assertEquals("ULTRA-60", result.profileName)
        assertEquals(4096, result.recommendedRamMb)
        assertEquals(85, result.recommendedScalePercent)
        assertEquals(RendererBackend.ZINK, result.recommendedRenderer)
        assertEquals(GcMode.ZGC, result.recommendedGc)
        assertEquals(60, result.targetFps)
    }

    @Test
    fun legacyJava8AlwaysSelectsHolyGl4es() {
        val hw = DeviceHardwareInfo(
            socName = "SM8550",
            cpuCores = 8,
            totalRamMb = 12_288,
            availableRamMb = 8_000,
            gpuModel = "Adreno GPU",
            apiLevel = 34,
            supportsVulkan = true,
            screenWidthPx = 2400,
            screenHeightPx = 1080
        )
        val result = AutoPerformanceTuner.computeOptimalProfile(hw, selectedVersionRequiredJava = 8)
        assertEquals(RendererBackend.HOLY_GL4ES, result.recommendedRenderer)
    }

    @Test
    fun budgetDeviceGetsStable60SerialGc() {
        val hw = DeviceHardwareInfo(
            socName = "MT6765",
            cpuCores = 4,
            totalRamMb = 3_072,
            availableRamMb = 1_400,
            gpuModel = "OpenGL ES 3.x GPU",
            apiLevel = 29,
            supportsVulkan = false,
            screenWidthPx = 1600,
            screenHeightPx = 720
        )
        val result = AutoPerformanceTuner.computeOptimalProfile(hw, selectedVersionRequiredJava = 17)
        assertEquals("STABLE-60", result.profileName)
        assertEquals(1280, result.recommendedRamMb)
        assertEquals(60, result.recommendedScalePercent)
        assertEquals(GcMode.SERIAL, result.recommendedGc)
    }
}
