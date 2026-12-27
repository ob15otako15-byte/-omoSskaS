package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PlayerProfileEntity
import com.example.data.model.AiDifficulty
import com.example.data.model.DailyChallenge
import com.example.data.model.Element
import com.example.data.repository.GameRepository
import com.example.ui.EndlessRunState
import com.example.ui.components.ElementBadge
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.GildedActionButton
import com.example.ui.components.OrnateHeaderBar
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright

@Composable
fun ModesScreen(
    profile: PlayerProfileEntity,
    endlessRun: EndlessRunState,
    survivalStreak: Int,
    dailyChallenges: List<DailyChallenge>,
    onStartCampaign: () -> Unit,
    onStartEndless: (reset: Boolean) -> Unit,
    onStartSurvival: (reset: Boolean) -> Unit,
    onStartDaily: (DailyChallenge) -> Unit,
    onStartBossRush: () -> Unit,
    onStartTower: () -> Unit,
    onStartTreasureHunt: (tier: Int) -> Unit,
    onStartTraining: (AiDifficulty, Element) -> Unit,
) {
    val completedDailies = GameRepository.csvToSet(profile.completedDailyIdsCsv)
    var trainDiff by remember { mutableStateOf(AiDifficulty.TACTICIAN) }
    var trainElem by remember { mutableStateOf(Element.FIRE) }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar(
            title = "أوضاع اللعب",
            subtitle = "جميع الأوضاع الـ 8 تعمل بالكامل بدون إنترنت",
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                ModeBannerCard(
                    title = "الحملة القصصية",
                    subtitle = "10 أقاليم · 150 مواجهة · الأختام السبعة",
                    statBadge = "إقليم ${profile.highestRegionUnlocked}/10",
                    icon = Icons.Filled.Layers,
                    accent = RelicGoldBright,
                    ctaLabel = "الخريطة",
                    onClick = onStartCampaign,
                    testTag = "mode_campaign",
                )
            }
            item {
                ModeBannerCard(
                    title = "الزنزانة اللانهائية",
                    subtitle = "الطابق ${endlessRun.floor} · اختر ميزة كل 3 انتصارات!",
                    statBadge = "أفضل ط${profile.bestEndlessFloor}",
                    icon = Icons.Filled.AllInclusive,
                    accent = ArcaneAmethyst,
                    ctaLabel = "طابق ${endlessRun.floor}",
                    onClick = { onStartEndless(false) },
                    testTag = "mode_endless",
                )
            }
            item {
                ModeBannerCard(
                    title = "ساحة البقاء",
                    subtitle = "صحتك تنتقل بين الموجات. السلسلة الحالية: $survivalStreak",
                    statBadge = "أفضل ${profile.bestSurvivalStreak}",
                    icon = Icons.Filled.Shield,
                    accent = EmeraldVital,
                    ctaLabel = if (survivalStreak > 0) "موجة ${survivalStreak + 1}" else "دخول",
                    onClick = { onStartSurvival(false) },
                    testTag = "mode_survival",
                )
            }
            item {
                ModeBannerCard(
                    title = "هجوم الزعماء",
                    subtitle = "اهزم الزعماء الـ 10 ذوي المرحلتين تباعاً.",
                    statBadge = "أفضل ${profile.bossRushBest}/10",
                    icon = Icons.Filled.Whatshot,
                    accent = CrimsonBlood,
                    ctaLabel = "تحدَّ",
                    onClick = onStartBossRush,
                    testTag = "mode_boss_rush",
                )
            }
            item {
                ModeBannerCard(
                    title = "برج الخلود",
                    subtitle = "تقدم دائم في الطوابق مع صناديق خرافية.",
                    statBadge = "طابق ${profile.towerFloor}",
                    icon = Icons.Filled.LocalFireDepartment,
                    accent = CelestialCyan,
                    ctaLabel = "اصعد",
                    onClick = onStartTower,
                    testTag = "mode_tower",
                )
            }

            // Daily Challenges (seeded offline by LocalDate.now())
            item {
                FantasyPanelCard(borderColor = RelicGold.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Today, contentDescription = null, tint = RelicGoldBright)
                            Column {
                                Text("التحديات اليومية", style = MaterialTheme.typography.titleMedium, color = RelicGoldBright)
                                Text("تتجدد تلقائياً بدون إنترنت حسب التاريخ (${dailyChallenges.firstOrNull()?.dateKey.orEmpty()})", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                            }
                        }
                        dailyChallenges.forEach { dc ->
                            val done = dc.id in completedDailies
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF10172A))
                                    .border(1.dp, if (done) EmeraldVital.copy(alpha = 0.6f) else dc.enemyElement.color.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable(enabled = !done) { onStartDaily(dc) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(dc.title, style = MaterialTheme.typography.titleSmall, color = AntiqueParchment)
                                        ElementBadge(dc.enemyElement)
                                    }
                                    Text("${dc.modifierLabel} · ${dc.rewardCoins} ذ · ${dc.rewardGems} جوهرة · ${dc.rewardChest.displayName}", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                                }
                                if (done) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "مكتمل", tint = EmeraldVital)
                                } else {
                                    Text("العب", style = MaterialTheme.typography.labelLarge, color = RelicGoldBright, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Treasure Hunts (4 selectable chest tiers)
            item {
                FantasyPanelCard(borderColor = Color(0xFFFBBF24).copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = Color(0xFFFBBF24))
                            Column {
                                Text("صيد الكنوز", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFBBF24))
                                Text("فرص عالية لأحجار التطور والصناديق · فزت: ${profile.treasureHuntsWon}", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("فضي" to 1, "ذهبي" to 2, "بلوري" to 3, "أسطوري" to 4).forEach { (label, tier) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF141C32))
                                        .border(1.dp, RelicGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                        .clickable { onStartTreasureHunt(tier) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("م$tier · $label", style = MaterialTheme.typography.labelSmall, color = AntiqueParchment, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Training Arena (custom difficulty + element!)
            item {
                FantasyPanelCard(borderColor = CelestialCyan.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = CelestialCyan)
                            Column {
                                Text("ساحة التدريب", style = MaterialTheme.typography.titleMedium, color = CelestialCyan)
                                Text("جرّب مجموعاتك بحرية ضد ذكاء وعنصر مخصص.", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(AiDifficulty.entries) { d ->
                                val selected = d == trainDiff
                                Box(
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) CelestialCyan else Color(0xFF141C32))
                                        .clickable { trainDiff = d }
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(d.label, style = MaterialTheme.typography.labelSmall, color = if (selected) ObsidianVoid else AntiqueParchment)
                                }
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(Element.entries) { e ->
                                val selected = e == trainElem
                                Box(
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) e.color else Color(0xFF141C32))
                                        .border(1.dp, e.color.copy(alpha = 0.6f), RoundedCornerShape(50))
                                        .clickable { trainElem = e }
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(e.displayName, style = MaterialTheme.typography.labelSmall, color = if (selected) ObsidianVoid else e.accent)
                                }
                            }
                        }
                        GildedActionButton(
                            text = "ابدأ التدريب",
                            onClick = { onStartTraining(trainDiff, trainElem) },
                            accentStart = CelestialCyan,
                            accentEnd = Color(0xFF0284C7),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun ModeBannerCard(
    title: String,
    subtitle: String,
    statBadge: String,
    icon: ImageVector,
    accent: Color,
    ctaLabel: String,
    onClick: () -> Unit,
    testTag: String,
) {
    FantasyPanelCard(borderColor = accent.copy(alpha = 0.65f), onClick = onClick, modifier = Modifier.fillMaxWidth().testTag(testTag)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = AntiqueParchment)
                    Text(
                        text = statBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedMist)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(ctaLabel, style = MaterialTheme.typography.labelSmall, color = ObsidianVoid, fontWeight = FontWeight.Bold)
            }
        }
    }
}
