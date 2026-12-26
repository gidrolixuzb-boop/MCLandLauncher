package com.mcland.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mcland.launcher.data.RuntimeEntryState
import com.mcland.launcher.data.RuntimeStatus
import com.mcland.launcher.ui.components.CarbonCard
import com.mcland.launcher.ui.components.CrimsonProgressBar
import com.mcland.launcher.ui.theme.DisplayFamily
import com.mcland.launcher.ui.theme.MCLandColors
import com.mcland.launcher.ui.theme.MonoFamily

@Composable
fun RuntimeExtractionScreen(
    runtimeStates: List<RuntimeEntryState>,
    consoleLines: List<String>,
    overallProgress: Float,
    isExtracting: Boolean,
    onRunExtraction: () -> Unit,
    onContinueToHome: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left Panel (42%): Engine checklist
        CarbonCard(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight(),
            cornerRadius = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MCLandColors.CrimsonTint)
                            .border(1.dp, MCLandColors.CrimsonBorderStrong, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Terminal,
                            contentDescription = null,
                            tint = MCLandColors.NeonRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "EMBEDDED ENGINE RUNTIME",
                        fontFamily = DisplayFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        letterSpacing = 0.6.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Local OpenJDK 8 / 17 / 21 & LWJGL3 native libraries. Zero external launchers required.",
                        fontFamily = DisplayFamily,
                        fontSize = 11.sp,
                        color = MCLandColors.TextSecondary
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    runtimeStates.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MCLandColors.DeepSurface)
                                .border(
                                    1.dp,
                                    if (entry.status == RuntimeStatus.EXTRACTING) MCLandColors.CrimsonBorderStrong
                                    else MCLandColors.SubtleBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = entry.slot.label,
                                    fontFamily = DisplayFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = entry.slot.mcRange,
                                    fontFamily = MonoFamily,
                                    fontSize = 9.sp,
                                    color = MCLandColors.TextMuted
                                )
                            }
                            when (entry.status) {
                                RuntimeStatus.READY -> Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MCLandColors.ReadyGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "READY",
                                        fontFamily = MonoFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MCLandColors.ReadyGreen
                                    )
                                }
                                RuntimeStatus.EXTRACTING, RuntimeStatus.DOWNLOADING -> Text(
                                    text = "${(entry.progress * 100).toInt()}%",
                                    fontFamily = MonoFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MCLandColors.HighlightRed
                                )
                                RuntimeStatus.ERROR -> Text(
                                    text = "ERROR",
                                    fontFamily = MonoFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MCLandColors.ErrorRed
                                )
                                RuntimeStatus.QUEUED -> Text(
                                    text = "QUEUED",
                                    fontFamily = MonoFamily,
                                    fontSize = 10.sp,
                                    color = MCLandColors.TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right Panel (58%): Live Console & Glowing Red Linear Progress Bar
        CarbonCard(
            strongBorder = true,
            background = MCLandColors.DeepSurface,
            cornerRadius = 16.dp,
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EXTRACTION PROGRESS",
                        fontFamily = MonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = MCLandColors.HighlightRed
                    )
                    Text(
                        text = "${(overallProgress * 100).toInt()}%",
                        fontFamily = MonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MCLandColors.ObsidianBg)
                        .border(1.dp, MCLandColors.SubtleBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        items(consoleLines) { line ->
                            val color = when {
                                line.startsWith("[OK]") || line.startsWith("[DONE]") -> MCLandColors.ReadyGreen
                                line.startsWith("[EXTRACT]") || line.startsWith("[START]") -> MCLandColors.HighlightRed
                                line.startsWith("[ERROR]") -> MCLandColors.ErrorRed
                                else -> MCLandColors.TextSecondary
                            }
                            Text(
                                text = line,
                                fontFamily = MonoFamily,
                                fontSize = 10.sp,
                                color = color
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CrimsonProgressBar(progress = overallProgress, height = 10.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isExtracting) "Preparing embedded engine..." else "Drive CDN pack sync ready",
                            fontFamily = MonoFamily,
                            fontSize = 10.sp,
                            color = MCLandColors.TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MCLandColors.Crimson)
                                    .clickable(enabled = !isExtracting, onClick = onRunExtraction)
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = if (isExtracting) "RUNNING..." else "VERIFY / EXTRACT",
                                    fontFamily = DisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MCLandColors.CarbonCard)
                                    .border(1.dp, MCLandColors.SubtleBorder, RoundedCornerShape(8.dp))
                                    .clickable(onClick = onContinueToHome)
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "OPEN HUB",
                                    fontFamily = DisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
