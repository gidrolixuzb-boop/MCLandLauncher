package com.mcland.launcher.ui.components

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mcland.launcher.ui.theme.DisplayFamily
import com.mcland.launcher.ui.theme.MCLandColors
import com.mcland.launcher.ui.theme.MonoFamily

@Composable
fun ObsidianGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MCLandColors.ObsidianBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 40.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.025f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = Color.White.copy(alpha = 0.025f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MCLandColors.Crimson.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                    radius = size.minDimension * 0.85f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.minDimension * 0.85f
            )
        }
        content()
    }
}

@Composable
fun CarbonCard(
    modifier: Modifier = Modifier,
    strongBorder: Boolean = false,
    cornerRadius: Dp = 12.dp,
    background: Color = MCLandColors.CarbonCard,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderColor = if (strongBorder) MCLandColors.CrimsonBorderStrong else MCLandColors.CrimsonBorder
    Box(
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape),
        content = content
    )
}

@Composable
fun TacticalPill(
    text: String,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
    borderColor: Color = MCLandColors.CrimsonBorder,
    textColor: Color = MCLandColors.TextPrimary
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(MCLandColors.CarbonCard)
            .border(1.dp, borderColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        Text(
            text = text,
            fontFamily = MonoFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun GlowPlayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "PLAY"
) {
    val transition = rememberInfiniteTransition(label = "play_glow")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .shadow(
                elevation = (14 * glowAlpha).dp,
                shape = shape,
                ambientColor = MCLandColors.NeonRed.copy(alpha = glowAlpha),
                spotColor = MCLandColors.NeonRed.copy(alpha = glowAlpha)
            )
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(MCLandColors.Crimson, MCLandColors.NeonRed, MCLandColors.Crimson)
                )
            )
            .border(1.dp, MCLandColors.HighlightRed.copy(alpha = 0.6f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                letterSpacing = 1.6.sp,
                color = Color.White
            )
        }
    }
}

@Composable
fun CrimsonProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(MCLandColors.InactiveSlate)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(height)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(MCLandColors.Crimson, MCLandColors.HighlightRed, MCLandColors.NeonRed)
                    )
                )
        )
    }
}

@Composable
fun CrimsonTogglePill(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    enabledLabel: String = "ON",
    disabledLabel: String = "OFF"
) {
    val bg = if (enabled) MCLandColors.Crimson else MCLandColors.InactiveSlate
    val border = if (enabled) MCLandColors.HighlightRed else MCLandColors.SubtleBorder
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (enabled) enabledLabel else disabledLabel,
            fontFamily = MonoFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) Color.White else MCLandColors.TextSecondary
        )
    }
}
