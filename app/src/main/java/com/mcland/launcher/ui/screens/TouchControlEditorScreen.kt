package com.mcland.launcher.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mcland.launcher.data.TouchControlProfile
import com.mcland.launcher.ui.components.CarbonCard
import com.mcland.launcher.ui.components.CrimsonTogglePill
import com.mcland.launcher.ui.theme.DisplayFamily
import com.mcland.launcher.ui.theme.MCLandColors
import com.mcland.launcher.ui.theme.MonoFamily
import kotlin.math.roundToInt

/**
 * Interactive Visual Touch Control Editor (drag to move, resize, opacity, snap-to-grid,
 * profile switching, and auto-hide when external keyboard/mouse is active).
 */
@Composable
fun TouchControlEditorScreen(
    initialProfile: TouchControlProfile,
    onSaveProfile: (TouchControlProfile) -> Unit,
    onResetPreset: (String) -> TouchControlProfile,
    onBack: () -> Unit
) {
    var profile by remember(initialProfile.name) { mutableStateOf(initialProfile) }
    var selectedId by remember { mutableStateOf(initialProfile.buttons.firstOrNull()?.id) }
    var savedBanner by remember { mutableStateOf(false) }

    val selectedButton = profile.buttons.firstOrNull { it.id == selectedId }
    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top Toolbar
        CarbonCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "VISUAL TOUCH CONTROL EDITOR",
                        fontFamily = DisplayFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                    listOf("PvP Claw", "Standard").forEach { presetName ->
                        val active = profile.name == presetName
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) MCLandColors.Crimson else MCLandColors.DeepSurface)
                                .border(1.dp, if (active) MCLandColors.HighlightRed else MCLandColors.SubtleBorder, RoundedCornerShape(6.dp))
                                .clickable {
                                    profile = onResetPreset(presetName)
                                    savedBanner = false
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(presetName, fontFamily = MonoFamily, fontSize = 10.sp, color = Color.White)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (savedBanner) {
                        Text("SAVED", fontFamily = MonoFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MCLandColors.ReadyGreen)
                    }
                    ActionChip("RESET", MCLandColors.DeepSurface) {
                        profile = onResetPreset(profile.name)
                        savedBanner = false
                    }
                    ActionChip("SAVE", MCLandColors.Crimson) {
                        onSaveProfile(profile)
                        savedBanner = true
                    }
                    ActionChip("BACK", MCLandColors.InactiveSlate, onBack)
                }
            }
        }

        // Interactive Landscape Canvas
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MCLandColors.DeepSurface)
                .border(1.dp, MCLandColors.CrimsonBorderStrong, RoundedCornerShape(14.dp))
        ) {
            val canvasW = with(density) { maxWidth.toPx() }
            val canvasH = with(density) { maxHeight.toPx() }

            if (profile.snapToGrid) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stepX = size.width / 20f
                    val stepY = size.height / 12f
                    for (i in 1..19) {
                        drawLine(Color.White.copy(alpha = 0.05f), Offset(i * stepX, 0f), Offset(i * stepX, size.height), 1f)
                    }
                    for (j in 1..11) {
                        drawLine(Color.White.copy(alpha = 0.05f), Offset(0f, j * stepY), Offset(size.width, j * stepY), 1f)
                    }
                }
            }

            // Hint watermark
            Text(
                text = "DRAG BUTTONS TO REPOSITION • TAP TO RESIZE / ADJUST OPACITY",
                fontFamily = MonoFamily,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.25f),
                modifier = Modifier.align(Alignment.Center)
            )

            profile.buttons.forEach { btn ->
                val isSelected = btn.id == selectedId
                val btnPx = with(density) { btn.sizeDp.dp.toPx() }
                val offsetX = ((btn.xFraction * canvasW) - btnPx / 2f).roundToInt()
                val offsetY = ((btn.yFraction * canvasH) - btnPx / 2f).roundToInt()

                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetX, offsetY) }
                        .size(btn.sizeDp.dp)
                        .alpha(btn.opacity)
                        .clip(CircleShape)
                        .background(
                            if (btn.accentCrimson) MCLandColors.Crimson.copy(alpha = 0.35f)
                            else MCLandColors.ObsidianBg.copy(alpha = 0.72f)
                        )
                        .border(
                            width = if (isSelected) 2.5.dp else 1.4.dp,
                            color = if (isSelected) MCLandColors.NeonRed
                            else if (btn.accentCrimson) MCLandColors.HighlightRed
                            else Color.White.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                        .clickable { selectedId = btn.id }
                        .pointerInput(btn.id, profile.snapToGrid, canvasW, canvasH) {
                            detectDragGestures(
                                onDragStart = { selectedId = btn.id },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    savedBanner = false
                                    profile = profile.copy(
                                        buttons = profile.buttons.map { item ->
                                            if (item.id == btn.id) {
                                                var nx = (item.xFraction + dragAmount.x / canvasW).coerceIn(0.05f, 0.95f)
                                                var ny = (item.yFraction + dragAmount.y / canvasH).coerceIn(0.08f, 0.92f)
                                                if (profile.snapToGrid) {
                                                    nx = (nx * 40f).roundToInt() / 40f
                                                    ny = (ny * 24f).roundToInt() / 24f
                                                }
                                                item.copy(xFraction = nx, yFraction = ny)
                                            } else item
                                        }
                                    )
                                }
                            )
                        },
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

        // Bottom Property Inspector Bar
        CarbonCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (selectedButton != null) {
                    Text(
                        text = "SELECTED: ${selectedButton.label}",
                        fontFamily = MonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = MCLandColors.HighlightRed
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("SIZE ${selectedButton.sizeDp.toInt()}dp", fontFamily = MonoFamily, fontSize = 10.sp, color = Color.White)
                        Slider(
                            value = selectedButton.sizeDp,
                            onValueChange = { newSize ->
                                savedBanner = false
                                profile = profile.copy(
                                    buttons = profile.buttons.map {
                                        if (it.id == selectedButton.id) it.copy(sizeDp = newSize) else it
                                    }
                                )
                            },
                            valueRange = 36f..160f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = MCLandColors.NeonRed,
                                activeTrackColor = MCLandColors.Crimson,
                                inactiveTrackColor = MCLandColors.InactiveSlate
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("ALPHA ${(selectedButton.opacity * 100).toInt()}%", fontFamily = MonoFamily, fontSize = 10.sp, color = Color.White)
                        Slider(
                            value = selectedButton.opacity,
                            onValueChange = { newAlpha ->
                                savedBanner = false
                                profile = profile.copy(
                                    buttons = profile.buttons.map {
                                        if (it.id == selectedButton.id) it.copy(opacity = newAlpha) else it
                                    }
                                )
                            },
                            valueRange = 0.25f..1f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = MCLandColors.NeonRed,
                                activeTrackColor = MCLandColors.Crimson,
                                inactiveTrackColor = MCLandColors.InactiveSlate
                            )
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("GRID", fontFamily = MonoFamily, fontSize = 10.sp, color = MCLandColors.TextSecondary)
                    CrimsonTogglePill(
                        enabled = profile.snapToGrid,
                        onToggle = { profile = profile.copy(snapToGrid = !profile.snapToGrid) }
                    )
                    Text("AUTO-HIDE KBM", fontFamily = MonoFamily, fontSize = 10.sp, color = MCLandColors.TextSecondary)
                    CrimsonTogglePill(
                        enabled = profile.hideWhenMouseActive,
                        onToggle = { profile = profile.copy(hideWhenMouseActive = !profile.hideWhenMouseActive) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionChip(label: String, bg: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, MCLandColors.SubtleBorder, RoundedCornerShape(6.dp))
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
