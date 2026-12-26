package com.mcland.launcher.engine

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.mcland.launcher.data.DeviceHardwareInfo

class HardwareDetector(private val context: Context) {

    fun detect(): DeviceHardwareInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val totalRamMb = (memInfo.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1024)
        val availRamMb = (memInfo.availMem / (1024L * 1024L)).toInt().coerceAtLeast(512)
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)

        val socName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.takeIf { it.isNotBlank() && it != "unknown" } ?: Build.HARDWARE
        } else {
            Build.HARDWARE
        }.uppercase()

        val supportsVulkan = context.packageManager.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION)
        val gpuModel = inferGpuFamily(socName, supportsVulkan)

        val dm = context.resources.displayMetrics
        val w = maxOf(dm.widthPixels, dm.heightPixels)
        val h = minOf(dm.widthPixels, dm.heightPixels)

        return DeviceHardwareInfo(
            socName = socName,
            cpuCores = cores,
            totalRamMb = totalRamMb,
            availableRamMb = availRamMb,
            gpuModel = gpuModel,
            apiLevel = Build.VERSION.SDK_INT,
            supportsVulkan = supportsVulkan,
            screenWidthPx = w,
            screenHeightPx = h
        )
    }

    private fun inferGpuFamily(soc: String, supportsVulkan: Boolean): String = when {
        soc.contains("SM8") || soc.contains("SM7") || soc.contains("QCOM") -> "Adreno GPU"
        soc.contains("MT") || soc.contains("DIMENSITY") || soc.contains("EXYNOS") -> "Mali / Xclipse GPU"
        soc.contains("TENSOR") -> "Immortalis / Mali GPU"
        supportsVulkan -> "Vulkan 1.1+ GPU"
        else -> "OpenGL ES 3.x GPU"
    }
}
