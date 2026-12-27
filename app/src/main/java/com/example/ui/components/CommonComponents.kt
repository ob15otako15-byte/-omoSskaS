package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PlayerProfileEntity
import com.example.data.model.Element
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.DeepNight
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import com.example.ui.theme.RelicGoldDeep
import com.example.ui.theme.SlateBorder

@Composable
fun ResourceHudBar(
    profile: PlayerProfileEntity,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = DeepNight.copy(alpha = 0.92f),
        tonalElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(width = 0.5.dp, color = SlateBorder.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Level Badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MidnightSlate)
                    .border(1.dp, RelicGold.copy(alpha = 0.7f), RoundedCornerShape(50))
                    .clickable(onClick = onProfileClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("hud_profile_chip"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(RelicGoldBright, RelicGoldDeep))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = profile.level.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianVoid,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = profile.playerName,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 11.sp,
                    color = AntiqueParchment,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Currency pills
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                CurrencyPill(Icons.Filled.MonetizationOn, formatCompact(profile.coins), RelicGold)
                CurrencyPill(Icons.Filled.Diamond, formatCompact(profile.gems), CelestialCyan)
                CurrencyPill(Icons.Filled.AutoAwesome, formatCompact(profile.arcaneDust), ArcaneAmethyst)
                CurrencyPill(Icons.Filled.Star, profile.evolutionStones.toString(), Color(0xFFFF75A0))
            }
        }
    }
}

@Composable
private fun CurrencyPill(icon: ImageVector, text: String, tint: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF0A0F1D))
            .border(0.8.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, fontSize = 10.sp, color = AntiqueParchment)
    }
}

@Composable
fun OrnateHeaderBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("header_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = RelicGold)
            }
        } else {
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = RelicGoldBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedMist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun GildedActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    accentStart: Color = RelicGoldBright,
    accentEnd: Color = RelicGoldDeep,
    textColor: Color = ObsidianVoid,
    testTag: String? = null,
) {
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(accentStart, accentEnd))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B)))
    }
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(brush)
            .border(1.dp, if (enabled) Color.White.copy(alpha = 0.35f) else SlateBorder, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = if (enabled) textColor else MutedMist, modifier = Modifier.size(18.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) textColor else MutedMist,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun FantasyPanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SlateBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF171E33).copy(alpha = 0.94f), Color(0xFF0E1322).copy(alpha = 0.96f))),
            )
            .border(1.dp, borderColor.copy(alpha = 0.8f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        content()
    }
}

@Composable
fun ElementBadge(element: Element, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(element.color.copy(alpha = 0.16f))
            .border(0.8.dp, element.color.copy(alpha = 0.7f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(element.color),
        )
        Text(
            text = element.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = element.accent,
        )
    }
}

fun formatCompact(value: Int): String = when {
    value >= 100_000 -> "${value / 1000} ألف"
    value >= 10_000 -> String.format(java.util.Locale.US, "%.1f ألف", value / 1000f)
    else -> value.toString()
}
