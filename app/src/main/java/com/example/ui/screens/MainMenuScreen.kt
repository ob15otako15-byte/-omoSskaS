package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.CardCatalog
import com.example.data.local.PlayerProfileEntity
import com.example.data.repository.GameRepository
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.GildedActionButton
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import com.example.ui.theme.RelicGoldDeep
import com.example.ui.theme.SlateBorder

@Composable
fun MainMenuScreen(
    profile: PlayerProfileEntity,
    ownedCount: Int,
    chestCount: Int,
    deckPower: Int,
    onPlayCampaign: () -> Unit,
    onOpenModes: () -> Unit,
    onOpenDeckBuilder: () -> Unit,
    onOpenWorkshops: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenLore: () -> Unit,
    onOpenEncyclopedia: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVault: () -> Unit,
) {
    val bossesSlain = GameRepository.csvToSet(profile.bossesDefeatedCsv).size
    val transition = rememberInfiniteTransition(label = "embers")
    val emberPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "ember_phase",
    )
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_keyart) else null
    val previewEmblem = if (LocalInspectionMode.current) painterResource(R.drawable.ic_legends_emblem) else null

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed atmospheric fantasy key art
        AsyncImage(
            model = R.drawable.img_hero_keyart,
            contentDescription = "خلفية قلعة أساطير مطلقة",
            placeholder = previewHero,
            error = previewHero,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Rich dark gradient scrim for crisp UI legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.55f),
                            ObsidianVoid.copy(alpha = 0.35f),
                            ObsidianVoid.copy(alpha = 0.88f),
                            ObsidianVoid.copy(alpha = 0.98f),
                        ),
                    ),
                ),
        )
        // Floating golden embers overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0..22) {
                val x = ((i * 73 + 19) % 100) / 100f * size.width
                val base = ((i * 41) % 100) / 100f
                val y = ((base - emberPhase * (0.6f + (i % 3) * 0.2f) + 2f) % 1f) * size.height
                drawCircle(
                    color = if (i % 3 == 0) CelestialCyan.copy(alpha = 0.45f) else RelicGold.copy(alpha = 0.5f),
                    radius = (1.5f + (i % 3)).dp.toPx(),
                    center = Offset(x, y),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(10.dp))

            // Hero Emblem Crest
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .border(2.dp, RelicGold.copy(alpha = 0.85f), CircleShape)
                    .background(ObsidianVoid.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = R.drawable.ic_legends_emblem,
                    contentDescription = "شعار أساطير مطلقة",
                    placeholder = previewEmblem,
                    error = previewEmblem,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "أساطير مطلقة",
                style = MaterialTheme.typography.displayMedium,
                color = RelicGoldBright,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "الأختام السبعة · ${profile.selectedTitle}",
                style = MaterialTheme.typography.labelMedium,
                color = CelestialCyan,
            )

            Spacer(Modifier.height(16.dp))

            // Live Account Progress Summary Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniMetricCard("البطاقات", "$ownedCount/${CardCatalog.allCards.size}", RelicGold, Modifier.weight(1f))
                MiniMetricCard("قوة المجموعة", deckPower.toString(), CelestialCyan, Modifier.weight(1f))
                MiniMetricCard("الزعماء", "$bossesSlain/10", EmeraldVital, Modifier.weight(1f))
                MiniMetricCard("الصناديق", chestCount.toString(), ArcaneAmethyst, Modifier.weight(1f), onClick = onOpenVault)
            }

            Spacer(Modifier.height(18.dp))

            // Primary Campaign CTA
            GildedActionButton(
                text = "ابدأ الحملة",
                icon = Icons.Filled.PlayArrow,
                onClick = onPlayCampaign,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                testTag = "menu_play_campaign_button",
            )

            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GildedActionButton(
                    text = "أوضاع اللعب",
                    icon = Icons.Filled.Explore,
                    onClick = onOpenModes,
                    accentStart = ArcaneAmethyst,
                    accentEnd = Color(0xFF5B21B6),
                    textColor = AntiqueParchment,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_modes_button",
                )
                GildedActionButton(
                    text = if (chestCount > 0) "الخزنة ($chestCount)" else "الخزنة",
                    icon = Icons.Filled.Shield,
                    onClick = onOpenVault,
                    accentStart = CelestialCyan,
                    accentEnd = Color(0xFF0369A1),
                    textColor = ObsidianVoid,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_vault_button",
                )
            }

            Spacer(Modifier.height(18.dp))

            // Secondary Sanctum Hub Grid (2 rows x 4 tiles)
            Text(
                text = "قاعة الحرم",
                style = MaterialTheme.typography.titleLarge,
                color = RelicGold,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MenuQuickTile("المجموعات", Icons.Filled.Style, RelicGold, onOpenDeckBuilder, Modifier.weight(1f))
                    MenuQuickTile("الورشة", Icons.Filled.Build, Color(0xFFFF7A59), onOpenWorkshops, Modifier.weight(1f))
                    MenuQuickTile("المهام", Icons.Filled.TaskAlt, EmeraldVital, onOpenMissions, Modifier.weight(1f))
                    MenuQuickTile("الإنجازات", Icons.Filled.EmojiEvents, Color(0xFFFBBF24), onOpenAchievements, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MenuQuickTile("الملف", Icons.Filled.Person, CelestialCyan, onOpenProfile, Modifier.weight(1f))
                    MenuQuickTile("القصة", Icons.Filled.AutoStories, ArcaneAmethyst, onOpenLore, Modifier.weight(1f))
                    MenuQuickTile("الموسوعة", Icons.Filled.MenuBook, Color(0xFF93C5FD), onOpenEncyclopedia, Modifier.weight(1f))
                    MenuQuickTile("الإعدادات", Icons.Filled.Settings, MutedMist, onOpenSettings, Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(14.dp))

            // Offline badge
            FantasyPanelCard(borderColor = EmeraldVital.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("لعبة خيالية بدون إنترنت 100%", style = MaterialTheme.typography.labelLarge, color = EmeraldVital, fontSize = 11.sp)
                        Text("مفتوح ${profile.highestRegionUnlocked}/10 أقاليم · حفظ تلقائي على جهازك.", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                    }
                    Text("م ${profile.level}", style = MaterialTheme.typography.titleLarge, color = RelicGoldBright)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MiniMetricCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    FantasyPanelCard(borderColor = color.copy(alpha = 0.45f), onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, color = MutedMist, maxLines = 1)
        }
    }
}

@Composable
private fun MenuQuickTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF141B2E).copy(alpha = 0.92f))
            .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = AntiqueParchment, maxLines = 1)
    }
}
