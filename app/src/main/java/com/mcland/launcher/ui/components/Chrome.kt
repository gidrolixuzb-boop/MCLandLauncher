package com.mcland.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mcland.launcher.data.LauncherRoute
import com.mcland.launcher.data.LauncherSettings
import com.mcland.launcher.ui.theme.DisplayFamily
import com.mcland.launcher.ui.theme.MCLandColors

@Composable
fun MCLandLogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val hex = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            lineTo(w * 0.90f, h * 0.30f)
            lineTo(w * 0.90f, h * 0.70f)
            lineTo(w * 0.5f, h * 0.92f)
            lineTo(w * 0.10f, h * 0.70f)
            lineTo(w * 0.10f, h * 0.30f)
            close()
        }
        drawPath(hex, color = MCLandColors.CarbonCard)
        drawPath(hex, color = MCLandColors.Crimson, style = Stroke(width = 2.6f))
        val center = Offset(w * 0.5f, h * 0.5f)
        drawLine(MCLandColors.NeonRed, Offset(w * 0.5f, h * 0.08f), center, strokeWidth = 2f)
        drawLine(MCLandColors.NeonRed, center, Offset(w * 0.90f, h * 0.30f), strokeWidth = 2f)
        drawLine(MCLandColors.NeonRed, center, Offset(w * 0.10f, h * 0.30f), strokeWidth = 2f)
        drawCircle(MCLandColors.HighlightRed, radius = 3.2f, center = center)
    }
}

@Composable
fun TopStatusStrip(
    settings: LauncherSettings,
    onNavigateSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(MCLandColors.DeepSurface.copy(alpha = 0.96f))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MCLandLogoMark()
            Spacer(Modifier.width(10.dp))
            Text(
                text = "MCLAND",
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                letterSpacing = 1.4.sp,
                color = Color.White
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "LAUNCHER",
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                letterSpacing = 1.4.sp,
                color = MCLandColors.NeonRed
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TacticalPill(text = "RAM: ${settings.allocatedRamMb} MB")
            TacticalPill(text = settings.renderer.displayName.uppercase())
            TacticalPill(
                text = "TARGET: ${settings.targetFps} FPS",
                dotColor = MCLandColors.NeonRed,
                borderColor = MCLandColors.CrimsonBorderStrong
            )
            IconActionChip(icon = Icons.Rounded.Person, onClick = onNavigateSettings)
            IconActionChip(icon = Icons.Rounded.Settings, onClick = onNavigateSettings)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MCLandColors.CrimsonBorderStrong)
    )
}

@Composable
private fun IconActionChip(
    icon: ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MCLandColors.CarbonCard)
            .border(1.dp, MCLandColors.SubtleBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MCLandColors.TextSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

private data class DockItem(
    val route: LauncherRoute,
    val label: String,
    val icon: ImageVector
)

private val canonicalDockItems = listOf(
    DockItem(LauncherRoute.HOME, "Home", Icons.Rounded.Home),
    DockItem(LauncherRoute.VERSIONS, "Versions", Icons.Rounded.Download),
    DockItem(LauncherRoute.PERFORMANCE, "Perf", Icons.Rounded.Speed),
    DockItem(LauncherRoute.MODS, "Mods", Icons.Rounded.Layers),
    DockItem(LauncherRoute.RUNTIME, "Runtime", Icons.Rounded.Terminal),
    DockItem(LauncherRoute.SETTINGS, "Settings", Icons.Rounded.Settings)
)

@Composable
fun LeftFloatingDock(
    activeRoute: LauncherRoute,
    onSelectRoute: (LauncherRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(start = 12.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        CarbonCard(
            cornerRadius = 16.dp,
            modifier = Modifier.width(54.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                canonicalDockItems.forEach { item ->
                    val isActive = item.route == activeRoute ||
                        (item.route == LauncherRoute.PERFORMANCE && activeRoute == LauncherRoute.TOUCH_EDITOR) ||
                        (item.route == LauncherRoute.SETTINGS && activeRoute == LauncherRoute.CRASH_LOGS)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clickable { onSelectRoute(item.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .width(3.dp)
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                                    .background(MCLandColors.NeonRed)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isActive) MCLandColors.CrimsonTint else Color.Transparent
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isActive) MCLandColors.CrimsonBorderStrong else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (isActive) MCLandColors.NeonRed else MCLandColors.TextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
