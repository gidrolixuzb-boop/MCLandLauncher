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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import com.mcland.launcher.BuildConfig
import com.mcland.launcher.data.LauncherSettings
import com.mcland.launcher.ui.components.CarbonCard
import com.mcland.launcher.ui.components.CrimsonTogglePill
import com.mcland.launcher.ui.theme.DisplayFamily
import com.mcland.launcher.ui.theme.MCLandColors
import com.mcland.launcher.ui.theme.MonoFamily

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    driveStatusMessage: String,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onSyncDriveManifest: (String) -> Unit,
    onOpenTouchEditor: () -> Unit,
    onOpenCrashLogs: () -> Unit
) {
    var offlineNameDraft by remember(settings.playerName) { mutableStateOf(settings.playerName) }
    var driveUrlDraft by remember(settings.driveManifestUrl) { mutableStateOf(settings.driveManifestUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "SETTINGS, ACCOUNTS & CLOUD MIRROR",
            fontFamily = DisplayFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
            letterSpacing = 0.8.sp,
            color = Color.White
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Account Card
            CarbonCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "PLAYER ACCOUNT",
                        fontFamily = DisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MCLandColors.HighlightRed
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Account Mode", fontFamily = DisplayFamily, fontSize = 12.sp, color = Color.White)
                        CrimsonTogglePill(
                            enabled = settings.isMicrosoftAccount,
                            onToggle = {
                                onUpdateSettings(settings.copy(isMicrosoftAccount = !settings.isMicrosoftAccount))
                            },
                            enabledLabel = "MICROSOFT",
                            disabledLabel = "OFFLINE"
                        )
                    }

                    Text("Display Name / Offline Profile", fontFamily = MonoFamily, fontSize = 10.sp, color = MCLandColors.TextSecondary)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MCLandColors.DeepSurface)
                            .border(1.dp, MCLandColors.CrimsonBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        BasicTextField(
                            value = offlineNameDraft,
                            onValueChange = { offlineNameDraft = it.take(16) },
                            singleLine = true,
                            textStyle = TextStyle(fontFamily = MonoFamily, fontSize = 12.sp, color = Color.White),
                            cursorBrush = SolidColor(MCLandColors.NeonRed),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MCLandColors.Crimson)
                            .clickable {
                                val cleaned = offlineNameDraft.trim().ifBlank { "PLAYER" }
                                onUpdateSettings(settings.copy(playerName = cleaned))
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("SAVE PROFILE", fontFamily = DisplayFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.White)
                    }
                }
            }

            // Google Drive & Tools Card
            CarbonCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "GOOGLE DRIVE RUNTIME & APK MIRROR",
                        fontFamily = DisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MCLandColors.HighlightRed
                    )
                    Text(
                        text = "Channel: ${BuildConfig.APP_CHANNEL} v${BuildConfig.VERSION_NAME}",
                        fontFamily = MonoFamily,
                        fontSize = 10.sp,
                        color = MCLandColors.TextSecondary
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MCLandColors.DeepSurface)
                            .border(1.dp, MCLandColors.CrimsonBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        BasicTextField(
                            value = driveUrlDraft,
                            onValueChange = { driveUrlDraft = it },
                            singleLine = true,
                            textStyle = TextStyle(fontFamily = MonoFamily, fontSize = 10.sp, color = Color.White),
                            cursorBrush = SolidColor(MCLandColors.NeonRed),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MCLandColors.Crimson)
                                .clickable {
                                    onUpdateSettings(settings.copy(driveManifestUrl = driveUrlDraft.trim()))
                                    onSyncDriveManifest(driveUrlDraft.trim())
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text("CHECK DRIVE MANIFEST", fontFamily = DisplayFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.White)
                        }
                        Text(
                            text = driveStatusMessage,
                            fontFamily = MonoFamily,
                            fontSize = 9.sp,
                            color = MCLandColors.TextSecondary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        // Utility Shortcuts Row
        CarbonCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Show In-Game Telemetry HUD", fontFamily = DisplayFamily, fontSize = 12.sp, color = Color.White)
                    CrimsonTogglePill(
                        enabled = settings.showInGameTelemetry,
                        onToggle = { onUpdateSettings(settings.copy(showInGameTelemetry = !settings.showInGameTelemetry)) }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MCLandColors.CrimsonTint)
                            .border(1.dp, MCLandColors.CrimsonBorderStrong, RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenTouchEditor)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("VISUAL TOUCH EDITOR", fontFamily = DisplayFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MCLandColors.DeepSurface)
                            .border(1.dp, MCLandColors.CrimsonBorder, RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenCrashLogs)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("CRASH LOG VIEWER", fontFamily = DisplayFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.White)
                    }
                }
            }
        }
    }
}
