package com.mcland.launcher.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mcland.launcher.data.CrashLogEntry
import com.mcland.launcher.data.CrashLogLevel
import com.mcland.launcher.ui.components.CarbonCard
import com.mcland.launcher.ui.theme.DisplayFamily
import com.mcland.launcher.ui.theme.MCLandColors
import com.mcland.launcher.ui.theme.MonoFamily

/**
 * Clean CM Client Red & Black Crash & JVM Log Viewer with level filters, search,
 * automated diagnosis hints, stack trace highlighting, copy-to-clipboard, and clear.
 */
@Composable
fun CrashLogViewerScreen(
    entries: List<CrashLogEntry>,
    diagnosisHints: List<String>,
    exportText: String,
    onClearLogs: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var filterLevel by remember { mutableStateOf<CrashLogLevel?>(null) }
    var search by remember { mutableStateOf("") }
    var copiedBanner by remember { mutableStateOf(false) }

    val filtered = remember(entries, filterLevel, search) {
        entries.filter { e ->
            val lvlOk = filterLevel == null || e.level == filterLevel
            val qOk = search.isBlank() ||
                e.message.contains(search, ignoreCase = true) ||
                e.source.contains(search, ignoreCase = true) ||
                (e.stackTrace?.contains(search, ignoreCase = true) == true)
            lvlOk && qOk
        }.asReversed()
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
                    text = "CRASH & JVM LOG VIEWER",
                    fontFamily = DisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    letterSpacing = 0.8.sp,
                    color = Color.White
                )
                Text(
                    text = "${filtered.size} entries shown • Persisted to /files/logs/mcland_latest.log",
                    fontFamily = MonoFamily,
                    fontSize = 10.sp,
                    color = MCLandColors.TextSecondary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (copiedBanner) {
                    Text("COPIED", fontFamily = MonoFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MCLandColors.ReadyGreen)
                }
                LogActionChip("COPY ALL", MCLandColors.Crimson) {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("MCLand Logs", exportText))
                    copiedBanner = true
                }
                LogActionChip("CLEAR", MCLandColors.DeepSurface) {
                    onClearLogs()
                    copiedBanner = false
                }
                LogActionChip("BACK", MCLandColors.InactiveSlate, onBack)
            }
        }

        // Level filter + Search
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LevelChip("ALL", filterLevel == null) { filterLevel = null }
                CrashLogLevel.entries.forEach { lvl ->
                    LevelChip(lvl.name, filterLevel == lvl) { filterLevel = lvl }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.35f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MCLandColors.DeepSurface)
                    .border(1.dp, MCLandColors.CrimsonBorder, RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                if (search.isEmpty()) {
                    Text("Filter logs...", fontFamily = MonoFamily, fontSize = 10.sp, color = MCLandColors.TextMuted)
                }
                BasicTextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    textStyle = TextStyle(fontFamily = MonoFamily, fontSize = 10.sp, color = Color.White),
                    cursorBrush = SolidColor(MCLandColors.NeonRed),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Automated Crash Diagnosis Banner
        if (diagnosisHints.isNotEmpty()) {
            CarbonCard(strongBorder = true, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "AUTO-DIAGNOSIS",
                        fontFamily = MonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = MCLandColors.HighlightRed
                    )
                    diagnosisHints.forEach { hint ->
                        Text(
                            text = "• $hint",
                            fontFamily = DisplayFamily,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Log Console List
        CarbonCard(
            background = MCLandColors.DeepSurface,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.id }) { entry ->
                    val lvlColor = when (entry.level) {
                        CrashLogLevel.FATAL -> MCLandColors.NeonRed
                        CrashLogLevel.ERROR -> MCLandColors.ErrorRed
                        CrashLogLevel.WARN -> MCLandColors.WarnAmber
                        CrashLogLevel.INFO -> MCLandColors.ReadyGreen
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(MCLandColors.ObsidianBg)
                            .border(
                                1.dp,
                                if (entry.level == CrashLogLevel.FATAL || entry.level == CrashLogLevel.ERROR)
                                    MCLandColors.CrimsonBorderStrong else MCLandColors.SubtleBorder,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(entry.timestamp, fontFamily = MonoFamily, fontSize = 9.sp, color = MCLandColors.TextMuted)
                            Text(entry.level.name, fontFamily = MonoFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = lvlColor)
                            Text("[${entry.source}]", fontFamily = MonoFamily, fontSize = 9.sp, color = MCLandColors.TextSecondary)
                        }
                        Text(
                            text = entry.message,
                            fontFamily = MonoFamily,
                            fontSize = 10.sp,
                            color = Color.White
                        )
                        if (!entry.stackTrace.isNullOrBlank()) {
                            Text(
                                text = entry.stackTrace,
                                fontFamily = MonoFamily,
                                fontSize = 9.sp,
                                color = MCLandColors.HighlightRed.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) MCLandColors.Crimson else MCLandColors.CarbonCard)
            .border(1.dp, if (active) MCLandColors.HighlightRed else MCLandColors.SubtleBorder, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontFamily = MonoFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) Color.White else MCLandColors.TextSecondary
        )
    }
}

@Composable
private fun LogActionChip(label: String, bg: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, MCLandColors.SubtleBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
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
