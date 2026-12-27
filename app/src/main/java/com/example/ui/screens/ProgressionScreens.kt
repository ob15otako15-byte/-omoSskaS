package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.CardCatalog
import com.example.data.catalog.WorldCatalog
import com.example.data.local.AchievementStateEntity
import com.example.data.local.OwnedCardEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.model.MissionItem
import com.example.data.repository.GameRepository
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.GildedActionButton
import com.example.ui.components.OrnateHeaderBar
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import com.example.ui.theme.SlateBorder

@Composable
fun MissionsScreen(
    missions: List<MissionItem>,
    onBack: () -> Unit,
    onClaim: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar("المهام", "الأهداف اليومية والأسبوعية", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(missions, key = { it.id }) { m ->
                val done = m.progress >= m.target
                FantasyPanelCard(borderColor = if (m.claimed) EmeraldVital.copy(alpha = 0.4f) else if (done) RelicGoldBright else SlateBorder, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.TaskAlt, contentDescription = null, tint = if (m.isWeekly) ArcaneAmethyst else CelestialCyan)
                                Text(m.title, style = MaterialTheme.typography.titleSmall, color = AntiqueParchment)
                            }
                            Text("${m.progress.coerceAtMost(m.target)}/${m.target}", style = MaterialTheme.typography.labelMedium, color = RelicGoldBright)
                        }
                        LinearProgressIndicator(
                            progress = { (m.progress.toFloat() / m.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                            color = if (done) EmeraldVital else RelicGold,
                            trackColor = Color(0xFF1E293B),
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${m.rewardCoins} ذ · ${m.rewardGems} جوهرة · ${m.rewardDust} غبار" + (m.rewardChest?.let { " · ${it.displayName}" } ?: ""), style = MaterialTheme.typography.bodySmall, color = MutedMist, modifier = Modifier.weight(1f))
                            if (m.claimed) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "تم الاستلام", tint = EmeraldVital)
                            } else if (done) {
                                GildedActionButton("استلام", onClick = { onClaim(m.id) }, modifier = Modifier.height(40.dp))
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
fun AchievementsScreen(
    profile: PlayerProfileEntity,
    ownedCards: List<OwnedCardEntity>,
    achievementStates: Map<String, AchievementStateEntity>,
    repository: GameRepository,
    onBack: () -> Unit,
    onClaim: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar(
            title = "الإنجازات",
            subtitle = "${achievementStates.values.count { it.claimed }}/${WorldCatalog.achievements.size} مُستلمة",
            onBack = onBack,
        )
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(WorldCatalog.achievements, key = { it.id }) { a ->
                val prog = repository.computeAchievementProgress(a.id, profile, ownedCards)
                val claimed = achievementStates[a.id]?.claimed == true
                val ready = prog >= a.target && !claimed
                FantasyPanelCard(borderColor = if (claimed) EmeraldVital.copy(alpha = 0.45f) else if (ready) RelicGoldBright else if (a.isSecret) ArcaneAmethyst.copy(alpha = 0.5f) else SlateBorder, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = if (claimed) EmeraldVital else if (ready) RelicGoldBright else MutedMist)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(if (a.isSecret && prog == 0 && !claimed) "؟؟؟ إنجاز سري" else a.title, style = MaterialTheme.typography.titleSmall, color = AntiqueParchment)
                            Text(a.description, style = MaterialTheme.typography.bodySmall, color = MutedMist)
                            Text("${prog.coerceAtMost(a.target)}/${a.target} · ${a.rewardCoins} ذ · ${a.rewardGems} جوهرة" + (a.rewardTitle?.let { " · لقب: $it" } ?: ""), style = MaterialTheme.typography.labelSmall, color = CelestialCyan)
                        }
                        when {
                            claimed -> Icon(Icons.Filled.CheckCircle, contentDescription = "تم الاستلام", tint = EmeraldVital)
                            ready -> GildedActionButton("استلام", onClick = { onClaim(a.id) }, modifier = Modifier.height(40.dp))
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileAndStatsScreen(
    profile: PlayerProfileEntity,
    ownedCount: Int,
    onBack: () -> Unit,
    onSaveName: (String) -> Unit,
    onSelectTitle: (String) -> Unit,
) {
    var nameInput by remember(profile.playerName) { mutableStateOf(profile.playerName) }
    val unlockedTitles = GameRepository.csvToSet(profile.unlockedTitlesCsv)
    val bossesSlain = GameRepository.csvToSet(profile.bossesDefeatedCsv).size
    val xpNeeded = GameRepository.xpNeededForLevel(profile.level)

    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar("الملف الشخصي والإحصاءات", "سجل البطل", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                FantasyPanelCard(borderColor = RelicGold.copy(alpha = 0.7f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("هوية البطل", style = MaterialTheme.typography.titleMedium, color = RelicGoldBright)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it.take(18) },
                                label = { Text("الاسم", color = MutedMist) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = AntiqueParchment, unfocusedTextColor = AntiqueParchment, focusedBorderColor = RelicGold, unfocusedBorderColor = SlateBorder),
                                modifier = Modifier.weight(1f),
                            )
                            GildedActionButton("حفظ", onClick = { onSaveName(nameInput) }, modifier = Modifier.height(50.dp))
                        }
                        Text("المستوى ${profile.level} · الخبرة ${profile.xp}/$xpNeeded", style = MaterialTheme.typography.labelLarge, color = CelestialCyan)
                        LinearProgressIndicator(
                            progress = { (profile.xp.toFloat() / xpNeeded.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = CelestialCyan,
                            trackColor = Color(0xFF1E293B),
                        )
                    }
                }
            }

            item {
                FantasyPanelCard(borderColor = ArcaneAmethyst.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("الألقاب المفتوحة (${unlockedTitles.size}/${WorldCatalog.allTitles.size})", style = MaterialTheme.typography.titleMedium, color = ArcaneAmethyst)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            WorldCatalog.allTitles.forEach { t ->
                                val unlocked = t in unlockedTitles
                                val active = profile.selectedTitle == t
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (active) RelicGold else if (unlocked) Color(0xFF1B243D) else Color(0xFF0E1322))
                                        .border(1.dp, if (active) RelicGoldBright else if (unlocked) ArcaneAmethyst else SlateBorder, RoundedCornerShape(50))
                                        .clickable(enabled = unlocked) { onSelectTitle(t) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text(t, style = MaterialTheme.typography.labelSmall, color = if (active) ObsidianVoid else if (unlocked) AntiqueParchment else MutedMist.copy(alpha = 0.45f), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                FantasyPanelCard(borderColor = CelestialCyan.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("إحصاءات المعارك الشاملة", style = MaterialTheme.typography.titleMedium, color = CelestialCyan)
                        ProfileStatRow("إجمالي الفوز / الخسارة", "${profile.totalWins} / ${profile.totalLosses}")
                        ProfileStatRow("نسبة الفوز", if (profile.totalWins + profile.totalLosses > 0) "${(profile.totalWins * 100 / (profile.totalWins + profile.totalLosses))}%" else "—")
                        ProfileStatRow("البطاقات المكتشفة", "$ownedCount / ${CardCatalog.allCards.size}")
                        ProfileStatRow("الزعماء الكبار المهزومون", "$bossesSlain / 10")
                        ProfileStatRow("إجمالي الضرر الملحَق", profile.totalDamageDealt.toString())
                        ProfileStatRow("أعلى ضربة واحدة", profile.maxSingleHit.toString())
                        ProfileStatRow("الضربات الحرجة", profile.totalCrits.toString())
                        ProfileStatRow("الضربات المتتالية", profile.totalCombos.toString())
                        ProfileStatRow("القدرات القصوى المُطلَقة", profile.totalUltimates.toString())
                        ProfileStatRow("الصناديق المفتوحة", profile.totalChestsOpened.toString())
                        ProfileStatRow("الترقيات / التطورات", "${profile.totalUpgrades} / ${profile.totalEvolutions}")
                        ProfileStatRow("أفضل طابق في الزنزانة", "الطابق ${profile.bestEndlessFloor}")
                        ProfileStatRow("أفضل سلسلة بقاء", "${profile.bestSurvivalStreak} فوز")
                        ProfileStatRow("طابق برج الخلود", "الطابق ${profile.towerFloor}")
                        ProfileStatRow("أفضل هجوم زعماء", "${profile.bossRushBest}/10")
                        ProfileStatRow("انتصارات صيد الكنوز", profile.treasureHuntsWon.toString())
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun ProfileStatRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedMist)
        Text(value, style = MaterialTheme.typography.labelMedium, color = AntiqueParchment)
    }
}
