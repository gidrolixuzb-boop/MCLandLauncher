package com.mcland.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mcland.launcher.data.ModPackItem
import com.mcland.launcher.ui.components.CarbonCard
import com.mcland.launcher.ui.components.CrimsonTogglePill
import com.mcland.launcher.ui.theme.DisplayFamily
import com.mcland.launcher.ui.theme.MCLandColors
import com.mcland.launcher.ui.theme.MonoFamily

@Composable
fun ModsScreen(
    activeVersionLabel: String,
    mods: List<ModPackItem>,
    onToggleMod: (String) -> Unit
) {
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
                    text = "MODS & RESOURCE PACKS",
                    fontFamily = DisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    letterSpacing = 0.8.sp,
                    color = Color.White
                )
                Text(
                    text = "Active build: $activeVersionLabel • ${mods.count { it.enabled }} enabled",
                    fontFamily = MonoFamily,
                    fontSize = 10.sp,
                    color = MCLandColors.TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MCLandColors.DeepSurface)
                    .border(1.dp, MCLandColors.CrimsonBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "LOCAL /mods FOLDER",
                    fontFamily = MonoFamily,
                    fontSize = 10.sp,
                    color = MCLandColors.HighlightRed
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 260.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(mods, key = { it.id }) { mod ->
                CarbonCard(strongBorder = mod.enabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = mod.name,
                                fontFamily = DisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${mod.version} • ${mod.type}",
                                fontFamily = MonoFamily,
                                fontSize = 10.sp,
                                color = MCLandColors.HighlightRed
                            )
                            Text(
                                text = mod.description,
                                fontFamily = DisplayFamily,
                                fontSize = 11.sp,
                                color = MCLandColors.TextSecondary
                            )
                        }
                        CrimsonTogglePill(
                            enabled = mod.enabled,
                            onToggle = { onToggleMod(mod.id) }
                        )
                    }
                }
            }
        }
    }
}
