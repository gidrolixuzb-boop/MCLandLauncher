package com.mcland.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mcland.launcher.data.AutoTuneResult
import com.mcland.launcher.data.DeviceHardwareInfo
import com.mcland.launcher.data.GcMode
import com.mcland.launcher.data.LauncherSettings
import com.mcland.launcher.data.RendererBackend
import com.mcland.launcher.engine.JvmLaunchConfigBuilder
import com.mcland.launcher.ui.components.CarbonCard
import com.mcland.launcher.ui.components.CrimsonTogglePill
import com.mcland.launcher.ui.components.TacticalPill
import com.mcland.launcher.ui.theme.DisplayFamily
import com.mcland.launcher.ui.theme.MCLandColors
import com.mcland.launcher.ui.theme.MonoFamily

@Composable
fun PerformanceScreen(
    hardware: DeviceHardwareInfo,
    autoTune: AutoTuneResult,
    settings: LauncherSettings,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onToggleAutoOptimize: (Boolean) -> Unit,
    onOpenTouchEditor: () -> Unit,
    onOpenCrashLogs: () -> Unit
) {
    val scaledW = (hardware.screenWidthPx * settings.resolutionScalePercent) / 100
    val scaledH = (hardware.screenHeightPx * settings.resolutionScalePercent) / 100
    val maxRamSlider = (hardware.totalRamMb * 0.7f).toInt().coerceIn(2048, 8192)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "PERFORMANCE & AUTO-TUNE",
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                letterSpacing = 0.8.sp,
                color = Color.White
            )
            TacticalPill(
                text = "${hardware.socName} • ${hardware.cpuCores} CORES • ${hardware.totalRamMb / 1024} GB RAM • ${hardware.gpuModel}",
                borderColor = MCLandColors.SubtleBorder
            )
        }

        // Auto-Optimize for 60 FPS Hero Banner (ON by default)
        CarbonCard(strongBorder = settings.autoOptimizeEnabled, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "AUTO-OPTIMIZE FOR 60 FPS",
                            fontFamily = DisplayFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                        TacticalPill(
                            text = if (settings.autoOptimizeEnabled) "PROFILE: ${autoTune.profileName}" else "CUSTOM",
                            dotColor = if (settings.autoOptimizeEnabled) MCLandColors.NeonRed else MCLandColors.TextMuted,
                            borderColor = MCLandColors.CrimsonBorder
                        )
                    }
                    Text(
                        text = autoTune.rationale,
                        fontFamily = MonoFamily,
                        fontSize = 10.sp,
                        color = MCLandColors.TextSecondary
                    )
                }
                CrimsonTogglePill(
                    enabled = settings.autoOptimizeEnabled,
                    onToggle = { onToggleAutoOptimize(!settings.autoOptimizeEnabled) },
                    enabledLabel = "ON",
                    disabledLabel = "OFF"
                )
            }
        }

        // Row 1: Renderer + RAM
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CarbonCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "RENDERER PIPELINE",
                        fontFamily = DisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = MCLandColors.TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RendererBackend.entries.forEach { backend ->
                            val active = settings.renderer == backend
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) MCLandColors.Crimson else MCLandColors.DeepSurface)
                                    .border(
                                        1.dp,
                                        if (active) MCLandColors.HighlightRed else MCLandColors.SubtleBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        onUpdateSettings(settings.copy(autoOptimizeEnabled = false, renderer = backend))
                                    }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = backend.displayName,
                                    fontFamily = MonoFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MCLandColors.TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text(
                        text = settings.renderer.description,
                        fontFamily = MonoFamily,
                        fontSize = 9.sp,
                        color = MCLandColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            CarbonCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ALLOCATED RAM",
                            fontFamily = DisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MCLandColors.TextSecondary
                        )
                        Text(
                            text = "${settings.allocatedRamMb} MB",
                            fontFamily = MonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MCLandColors.HighlightRed
                        )
                    }
                    Slider(
                        value = settings.allocatedRamMb.toFloat(),
                        onValueChange = {
                            val snapped = ((it / 256f).toInt() * 256).coerceIn(1024, maxRamSlider)
                            onUpdateSettings(settings.copy(autoOptimizeEnabled = false, allocatedRamMb = snapped))
                        },
                        valueRange = 1024f..maxRamSlider.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = MCLandColors.NeonRed,
                            activeTrackColor = MCLandColors.Crimson,
                            inactiveTrackColor = MCLandColors.InactiveSlate
                        )
                    )
                }
            }
        }

        // Row 2: Resolution Scale + JVM Garbage Collector
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CarbonCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "RESOLUTION SCALE",
                            fontFamily = DisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MCLandColors.TextSecondary
                        )
                        Text(
                            text = "${settings.resolutionScalePercent}% (${scaledW}×${scaledH})",
                            fontFamily = MonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MCLandColors.HighlightRed
                        )
                    }
                    Slider(
                        value = settings.resolutionScalePercent.toFloat(),
                        onValueChange = {
                            val snapped = ((it / 5f).toInt() * 5).coerceIn(50, 100)
                            onUpdateSettings(settings.copy(autoOptimizeEnabled = false, resolutionScalePercent = snapped))
                        },
                        valueRange = 50f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = MCLandColors.NeonRed,
                            activeTrackColor = MCLandColors.Crimson,
                            inactiveTrackColor = MCLandColors.InactiveSlate
                        )
                    )
                }
            }

            CarbonCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "JVM GARBAGE COLLECTOR",
                        fontFamily = DisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = MCLandColors.TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GcMode.entries.forEach { gc ->
                            val active = settings.gcMode == gc
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) MCLandColors.Crimson else MCLandColors.DeepSurface)
                                    .border(
                                        1.dp,
                                        if (active) MCLandColors.HighlightRed else MCLandColors.SubtleBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        onUpdateSettings(settings.copy(autoOptimizeEnabled = false, gcMode = gc))
                                    }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = gc.displayName,
                                    fontFamily = MonoFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MCLandColors.TextSecondary
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(MCLandColors.ObsidianBg)
                            .border(1.dp, MCLandColors.SubtleBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = JvmLaunchConfigBuilder.formatFlagsCompact(settings),
                            fontFamily = MonoFamily,
                            fontSize = 9.sp,
                            color = MCLandColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Bottom Controls & Quick Tool Buttons (Visual Touch Editor + Crash Log Viewer)
        CarbonCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Touch HUD",
                        fontFamily = MonoFamily,
                        fontSize = 11.sp,
                        color = Color.White
                    )
                    CrimsonTogglePill(
                        enabled = settings.touchHudEnabled,
                        onToggle = { onUpdateSettings(settings.copy(touchHudEnabled = !settings.touchHudEnabled)) }
                    )
                    Text(
                        text = "Ext. KBM Raw Input",
                        fontFamily = MonoFamily,
                        fontSize = 11.sp,
                        color = Color.White
                    )
                    CrimsonTogglePill(
                        enabled = settings.rawMouseKeyboardEnabled,
                        onToggle = { onUpdateSettings(settings.copy(rawMouseKeyboardEnabled = !settings.rawMouseKeyboardEnabled)) }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MCLandColors.Crimson)
                            .clickable(onClick = onOpenTouchEditor)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "EDIT TOUCH HUD",
                            fontFamily = DisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MCLandColors.DeepSurface)
                            .border(1.dp, MCLandColors.CrimsonBorder, RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenCrashLogs)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "CRASH LOGS",
                            fontFamily = DisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = MCLandColors.TextPrimary
                        )
                    }
                }
            }
        }
    }
}
