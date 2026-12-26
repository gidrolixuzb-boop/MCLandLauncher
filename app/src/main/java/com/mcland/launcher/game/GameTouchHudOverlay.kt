package com.mcland.launcher.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mcland.launcher.data.TouchControlProfile
import com.mcland.launcher.ui.theme.DisplayFamily
import com.mcland.launcher.ui.theme.MCLandColors
import com.mcland.launcher.ui.theme.MonoFamily
import kotlin.math.roundToInt

@Composable
fun GameTouchHudOverlay(
    versionLabel: String,
    rendererName: String,
    allocatedRamMb: Int,
    bootModeLabel: String,
    fps: Int,
    frameMs: Float,
    showTelemetry: Boolean,
    showTouchControls: Boolean,
    externalInputActive: Boolean,
    controlProfile: TouchControlProfile,
    onButtonPressed: (keyCode: Int, label: String) -> Unit,
    onLookDrag: (dx: Float, dy: Float) -> Unit,
    onExitToHub: () -> Unit
) {
    var activeHotbarSlot by remember { mutableIntStateOf(1) }
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures { change, drag ->
                    change.consume()
                    onLookDrag(drag.x, drag.y)
                }
            }
    ) {
        val wPx = with(density) { maxWidth.toPx() }
        val hPx = with(density) { maxHeight.toPx() }

        // Top-Left Telemetry Badge
        if (showTelemetry) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MCLandColors.ObsidianBg.copy(alpha = 0.78f))
                    .border(1.dp, MCLandColors.CrimsonBorderStrong, RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MCLandColors.NeonRed)
                )
                Text(
                    text = "FPS: $fps • ${"%.1f".format(frameMs)}ms • ${allocatedRamMb}MB • $rendererName",
                    fontFamily = MonoFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Top-Center Compact Utility Bar
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MCLandColors.ObsidianBg.copy(alpha = 0.78f))
                .border(1.dp, MCLandColors.SubtleBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HudChip("EXIT HUB", MCLandColors.Crimson, onExitToHub)
            HudChip(if (externalInputActive) "KBM ACTIVE" else "TOUCH MODE", MCLandColors.DeepSurface) {}
        }

        // Center Crosshair + Boot Status Indicator
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.size(width = 18.dp, height = 2.dp).background(Color.White.copy(alpha = 0.85f)))
                Box(modifier = Modifier.size(width = 2.dp, height = 18.dp).background(Color.White.copy(alpha = 0.85f)))
            }
            if (bootModeLabel != "NATIVE_OPENJDK_ACTIVE") {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MCLandColors.ObsidianBg.copy(alpha = 0.72f))
                        .border(1.dp, MCLandColors.CrimsonBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$versionLabel • $bootModeLabel",
                        fontFamily = MonoFamily,
                        fontSize = 9.sp,
                        color = MCLandColors.TextSecondary
                    )
                }
            }
        }

        // Custom On-Screen Touch Buttons from Visual Touch Control Editor profile
        val shouldShowButtons = showTouchControls && !(controlProfile.hideWhenMouseActive && externalInputActive)
        if (shouldShowButtons) {
            controlProfile.buttons.forEach { btn ->
                val btnPx = with(density) { btn.sizeDp.dp.toPx() }
                val ox = ((btn.xFraction * wPx) - btnPx / 2f).roundToInt()
                val oy = ((btn.yFraction * hPx) - btnPx / 2f).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(ox, oy) }
                        .size(btn.sizeDp.dp)
                        .alpha(btn.opacity)
                        .clip(CircleShape)
                        .background(
                            if (btn.accentCrimson) MCLandColors.Crimson.copy(alpha = 0.35f)
                            else MCLandColors.ObsidianBg.copy(alpha = 0.62f)
                        )
                        .border(
                            width = if (btn.accentCrimson) 2.dp else 1.2.dp,
                            color = if (btn.accentCrimson) MCLandColors.NeonRed else Color.White.copy(alpha = 0.35f),
                            shape = CircleShape
                        )
                        .clickable { onButtonPressed(btn.keyCode, btn.label) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = btn.label,
                        fontFamily = MonoFamily,
                        fontSize = if (btn.sizeDp >= 60f) 11.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // Bottom-Center 9-Slot Hotbar
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MCLandColors.ObsidianBg.copy(alpha = 0.78f))
                .border(1.dp, MCLandColors.SubtleBorder, RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            for (slot in 1..9) {
                val active = slot == activeHotbarSlot
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) MCLandColors.CrimsonTint else MCLandColors.CarbonCard.copy(alpha = 0.85f))
                        .border(
                            width = if (active) 2.dp else 1.dp,
                            color = if (active) MCLandColors.NeonRed else MCLandColors.SubtleBorder,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable {
                            activeHotbarSlot = slot
                            onButtonPressed(7 + slot, "HOTBAR_$slot")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$slot",
                        fontFamily = MonoFamily,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else MCLandColors.TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun HudChip(label: String, bg: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontFamily = DisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = Color.White
        )
    }
}
