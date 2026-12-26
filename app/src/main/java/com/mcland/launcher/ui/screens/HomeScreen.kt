package com.mcland.launcher.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mcland.launcher.data.LauncherSettings
import com.mcland.launcher.data.MinecraftVersionItem
import com.mcland.launcher.ui.components.CarbonCard
import com.mcland.launcher.ui.components.GlowPlayButton
import com.mcland.launcher.ui.components.TacticalPill
import com.mcland.launcher.ui.theme.MCLandColors
import com.mcland.launcher.ui.theme.MonoFamily
import kotlin.math.sin

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    versions: List<MinecraftVersionItem>,
    runtimesReady: Boolean,
    activeProfileName: String,
    onSelectVersion: (MinecraftVersionItem) -> Unit,
    onPlayClicked: () -> Unit,
    onOpenRuntime: () -> Unit,
    onOpenCrashLogs: () -> Unit
) {
    var rotationOffset by remember { mutableFloatStateOf(0f) }
    var dropdownOpen by remember { mutableStateOf(false) }

    val motion = rememberInfiniteTransition(label = "hero_idle")
    val bob by motion.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val emberPhase by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200),
            repeatMode = RepeatMode.Restart
        ),
        label = "ember"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Center Hero Skin Showcase (drag horizontally to rotate yaw silhouette)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 24.dp)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        rotationOffset = (rotationOffset + dragAmount * 0.14f).coerceIn(-18f, 18f)
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(
                modifier = Modifier
                    .width(240.dp)
                    .height(210.dp)
            ) {
                val cx = size.width / 2f + rotationOffset
                val baseY = size.height * 0.84f

                // Hex Arena Rim Glow
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(MCLandColors.Crimson.copy(alpha = 0.45f), Color.Transparent)
                    ),
                    topLeft = Offset(size.width * 0.10f, baseY - 22f),
                    size = Size(size.width * 0.80f, 52f)
                )
                drawOval(
                    color = MCLandColors.CarbonCard,
                    topLeft = Offset(size.width * 0.16f, baseY - 10f),
                    size = Size(size.width * 0.68f, 34f)
                )
                drawOval(
                    color = MCLandColors.CrimsonBorderStrong,
                    topLeft = Offset(size.width * 0.16f, baseY - 10f),
                    size = Size(size.width * 0.68f, 34f),
                    style = Stroke(width = 3f)
                )

                // Floating Crimson Embers
                for (i in 0..4) {
                    val phase = (emberPhase + i * 0.2f) % 1f
                    val ex = size.width * (0.28f + i * 0.11f) + sin(phase * 6.28f) * 8f
                    val ey = baseY - 16f - phase * 110f
                    drawCircle(
                        color = MCLandColors.HighlightRed.copy(alpha = (1f - phase) * 0.7f),
                        radius = 2.8f + (1f - phase) * 1.5f,
                        center = Offset(ex, ey)
                    )
                }

                // Stylized Tactical Minecraft Character (Original MCLand Stealth Red Skin)
                val bodyTop = 58f + bob
                val armorDark = Color(0xFF171720)
                val armorMid = Color(0xFF20202D)
                val rim = MCLandColors.CrimsonBorderStrong

                // Legs
                drawRoundRect(armorDark, Offset(cx - 24f, bodyTop + 68f), Size(21f, 48f), CornerRadius(4f, 4f))
                drawRoundRect(armorDark, Offset(cx + 3f, bodyTop + 68f), Size(21f, 48f), CornerRadius(4f, 4f))
                drawRect(MCLandColors.Crimson.copy(alpha = 0.75f), Offset(cx - 24f, bodyTop + 104f), Size(21f, 5f))
                drawRect(MCLandColors.Crimson.copy(alpha = 0.75f), Offset(cx + 3f, bodyTop + 104f), Size(21f, 5f))

                // Arms
                drawRoundRect(armorDark, Offset(cx - 48f, bodyTop + 2f), Size(18f, 56f), CornerRadius(4f, 4f))
                drawRoundRect(armorDark, Offset(cx + 30f, bodyTop + 2f), Size(18f, 56f), CornerRadius(4f, 4f))
                drawRect(MCLandColors.NeonRed.copy(alpha = 0.8f), Offset(cx - 45f, bodyTop + 36f), Size(12f, 4f))
                drawRect(MCLandColors.NeonRed.copy(alpha = 0.8f), Offset(cx + 33f, bodyTop + 36f), Size(12f, 4f))

                // Torso
                drawRoundRect(armorMid, Offset(cx - 26f, bodyTop), Size(52f, 64f), CornerRadius(5f, 5f))
                drawRoundRect(armorMid, Offset(cx - 26f, bodyTop), Size(52f, 64f), CornerRadius(5f, 5f), style = Stroke(2f))
                drawRoundRect(MCLandColors.DeepSurface, Offset(cx - 14f, bodyTop + 14f), Size(28f, 18f), CornerRadius(3f, 3f))
                drawRoundRect(rim, Offset(cx - 14f, bodyTop + 14f), Size(28f, 18f), CornerRadius(3f, 3f), style = Stroke(1.6f))
                drawRect(MCLandColors.NeonRed, Offset(cx - 4f, bodyTop + 19f), Size(8f, 8f))

                // Head & Visor
                val headTop = bodyTop - 50f
                drawRoundRect(armorDark, Offset(cx - 24f, headTop), Size(48f, 46f), CornerRadius(5f, 5f))
                drawRoundRect(rim, Offset(cx - 24f, headTop), Size(48f, 46f), CornerRadius(5f, 5f), style = Stroke(2.2f))
                drawRect(MCLandColors.ObsidianBg, Offset(cx - 17f, headTop + 17f), Size(34f, 11f))
                drawRect(MCLandColors.NeonRed, Offset(cx - 13f, headTop + 20f), Size(11f, 5f))
                drawRect(MCLandColors.NeonRed, Offset(cx + 2f, headTop + 20f), Size(11f, 5f))
            }

            // Player Identity Badge
            CarbonCard(
                strongBorder = true,
                cornerRadius = 999.dp,
                background = MCLandColors.DeepSurface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MCLandColors.ReadyGreen)
                    )
                    Text(
                        text = settings.playerName,
                        fontFamily = MonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (settings.isMicrosoftAccount) "MICROSOFT" else "OFFLINE",
                            fontFamily = MonoFamily,
                            fontSize = 9.sp,
                            color = MCLandColors.TextSecondary
                        )
                    }
                }
            }
        }

        // Bottom-Left Engine Status Pills
        Row(
            modifier = Modifier.align(Alignment.BottomStart),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TacticalPill(
                text = if (runtimesReady) "ENGINE: READY" else "SETUP RUNTIME",
                dotColor = if (runtimesReady) MCLandColors.ReadyGreen else MCLandColors.WarnAmber,
                modifier = Modifier.clickable(onClick = onOpenRuntime)
            )
            TacticalPill(
                text = "PROFILE: $activeProfileName",
                borderColor = MCLandColors.SubtleBorder
            )
            TacticalPill(
                text = "LOGS",
                borderColor = MCLandColors.SubtleBorder,
                textColor = MCLandColors.TextSecondary,
                modifier = Modifier.clickable(onClick = onOpenCrashLogs)
            )
        }

        // Bottom-Right Launch Panel (Version Selector + Glowing Red PLAY CTA -> MinecraftGameActivity)
        CarbonCard(
            strongBorder = true,
            cornerRadius = 16.dp,
            background = MCLandColors.DeepSurface.copy(alpha = 0.94f),
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MCLandColors.CarbonCard)
                            .border(1.dp, MCLandColors.SubtleBorder, RoundedCornerShape(10.dp))
                            .clickable { dropdownOpen = true }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = settings.selectedVersionLabel,
                            fontFamily = MonoFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Select version",
                            tint = MCLandColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = dropdownOpen,
                        onDismissRequest = { dropdownOpen = false },
                        modifier = Modifier.background(MCLandColors.CarbonCard)
                    ) {
                        versions.forEach { v ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${v.displayTitle} (Java ${v.requiredJava})",
                                        fontFamily = MonoFamily,
                                        fontSize = 11.sp,
                                        color = Color.White
                                    )
                                },
                                onClick = {
                                    dropdownOpen = false
                                    onSelectVersion(v)
                                }
                            )
                        }
                    }
                }

                GlowPlayButton(onClick = onPlayClicked)
            }
        }
    }
}
