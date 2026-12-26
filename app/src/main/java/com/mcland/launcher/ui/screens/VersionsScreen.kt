package com.mcland.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mcland.launcher.data.MinecraftVersionItem
import com.mcland.launcher.data.VersionCategory
import com.mcland.launcher.data.VersionInstallState
import com.mcland.launcher.ui.components.CarbonCard
import com.mcland.launcher.ui.components.CrimsonProgressBar
import com.mcland.launcher.ui.theme.DisplayFamily
import com.mcland.launcher.ui.theme.MCLandColors
import com.mcland.launcher.ui.theme.MonoFamily

@Composable
fun VersionsScreen(
    versions: List<MinecraftVersionItem>,
    onInstallVersion: (MinecraftVersionItem) -> Unit,
    onLaunchVersion: (MinecraftVersionItem) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<VersionCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(versions, selectedCategory, searchQuery) {
        versions.filter { item ->
            val catOk = selectedCategory == null || item.category == selectedCategory
            val qOk = searchQuery.isBlank() ||
                item.displayTitle.contains(searchQuery, ignoreCase = true) ||
                item.loaderBadge.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "VERSIONS & DOWNLOADS",
                    fontFamily = DisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    letterSpacing = 0.8.sp,
                    color = Color.White
                )
                Text(
                    text = "${filtered.size} self-contained builds ready for MCLand Engine",
                    fontFamily = MonoFamily,
                    fontSize = 10.sp,
                    color = MCLandColors.TextSecondary
                )
            }

            Box(
                modifier = Modifier
                    .width(210.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MCLandColors.DeepSurface)
                    .border(1.dp, MCLandColors.CrimsonBorder, RoundedCornerShape(999.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search version...",
                        fontFamily = MonoFamily,
                        fontSize = 11.sp,
                        color = MCLandColors.TextMuted
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(fontFamily = MonoFamily, fontSize = 11.sp, color = Color.White),
                    cursorBrush = SolidColor(MCLandColors.NeonRed),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChipPill(
                label = "All",
                active = selectedCategory == null,
                onClick = { selectedCategory = null }
            )
            VersionCategory.entries.forEach { cat ->
                FilterChipPill(
                    label = cat.label,
                    active = selectedCategory == cat,
                    onClick = { selectedCategory = cat }
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 250.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { item ->
                CarbonCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = item.displayTitle,
                                    fontFamily = MonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SmallTag(item.category.label, MCLandColors.CrimsonTint, MCLandColors.HighlightRed)
                                    SmallTag("Java ${item.requiredJava}", Color.White.copy(alpha = 0.06f), MCLandColors.TextSecondary)
                                }
                            }
                            Text(
                                text = "${item.sizeMb} MB",
                                fontFamily = MonoFamily,
                                fontSize = 10.sp,
                                color = MCLandColors.TextMuted
                            )
                        }

                        when (item.installState) {
                            VersionInstallState.DOWNLOADING -> {
                                CrimsonProgressBar(progress = item.downloadProgress)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.speedLabel.ifBlank { "Downloading..." },
                                        fontFamily = MonoFamily,
                                        fontSize = 10.sp,
                                        color = MCLandColors.TextSecondary
                                    )
                                    Text(
                                        text = "${(item.downloadProgress * 100).toInt()}%",
                                        fontFamily = MonoFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MCLandColors.HighlightRed
                                    )
                                }
                            }
                            VersionInstallState.INSTALLED -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .border(1.dp, MCLandColors.SubtleBorder, RoundedCornerShape(8.dp))
                                        .clickable { onLaunchVersion(item) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "LAUNCH BUILD",
                                        fontFamily = DisplayFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        letterSpacing = 0.8.sp,
                                        color = Color.White
                                    )
                                }
                            }
                            VersionInstallState.AVAILABLE -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MCLandColors.Crimson)
                                        .clickable { onInstallVersion(item) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "INSTALL",
                                        fontFamily = DisplayFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        letterSpacing = 0.8.sp,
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
}

@Composable
private fun FilterChipPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) MCLandColors.Crimson else MCLandColors.CarbonCard)
            .border(
                1.dp,
                if (active) MCLandColors.HighlightRed else MCLandColors.CrimsonBorder,
                RoundedCornerShape(999.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontFamily = DisplayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = if (active) Color.White else MCLandColors.TextSecondary
        )
    }
}

@Composable
private fun SmallTag(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontFamily = MonoFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = fg
        )
    }
}
