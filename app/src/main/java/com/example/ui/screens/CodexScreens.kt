package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.catalog.WorldCatalog
import com.example.data.local.PlayerProfileEntity
import com.example.data.model.AbilityType
import com.example.data.model.CardRarity
import com.example.data.model.Element
import com.example.data.model.StatusEffectType
import com.example.data.repository.GameRepository
import com.example.ui.components.BattleLanesDiagram
import com.example.ui.components.ElementBadge
import com.example.ui.components.ElementalTriangleDiagram
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.GildedActionButton
import com.example.ui.components.OrnateHeaderBar
import com.example.ui.components.RarityTiersShowcase
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import com.example.ui.theme.SlateBorder

@Composable
fun LoreCodexScreen(
    profile: PlayerProfileEntity,
    onBack: () -> Unit,
) {
    val bossesSlain = GameRepository.csvToSet(profile.bossesDefeatedCsv)
    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar("القصة والتاريخ", "سجلات الأختام السبعة القديمة", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(WorldCatalog.loreEntries, key = { it.id }) { entry ->
                val unlocked = (entry.requiredRegionId == 0 || profile.highestRegionUnlocked >= entry.requiredRegionId) &&
                    (entry.requiredBossId == null || entry.requiredBossId in bossesSlain)
                FantasyPanelCard(borderColor = if (entry.isSecret && unlocked) CelestialCyan else if (unlocked) RelicGold.copy(alpha = 0.6f) else SlateBorder, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(entry.chapter, style = MaterialTheme.typography.labelSmall, color = if (entry.isSecret) CelestialCyan else RelicGold)
                            if (!unlocked) Icon(Icons.Filled.Lock, contentDescription = "مقفل", tint = MutedMist)
                        }
                        Text(if (unlocked) entry.title else "سجل مختوم", style = MaterialTheme.typography.titleMedium, color = if (unlocked) AntiqueParchment else MutedMist)
                        Text(
                            text = if (unlocked) entry.body else "شرط الفتح: ${entry.unlockCondition.ifBlank { "تقدم أكثر في الحملة القصصية." }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (unlocked) AntiqueParchment.copy(alpha = 0.88f) else MutedMist,
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
fun EncyclopediaScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar("الموسوعة", "العناصر والقدرات والحالات والندرات", onBack = onBack)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { BattleLanesDiagram() }
            item { ElementalTriangleDiagram() }
            item { RarityTiersShowcase() }
            item {
                FantasyPanelCard(borderColor = RelicGold.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("جدول المواجهات الكامل (+25% / -15%)", style = MaterialTheme.typography.titleMedium, color = RelicGoldBright)
                        Element.entries.forEach { elem ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                ElementBadge(elem)
                                Text("قوي ضد ${elem.beatsLabel()}", style = MaterialTheme.typography.bodySmall, color = AntiqueParchment)
                            }
                        }
                    }
                }
            }
            item {
                FantasyPanelCard(borderColor = ArcaneAmethyst.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("مستويات ندرة البطاقات", style = MaterialTheme.typography.titleMedium, color = ArcaneAmethyst)
                        CardRarity.entries.forEach { r ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(r.displayName, style = MaterialTheme.typography.labelLarge, color = r.color)
                                Text("أقصى م.${r.maxLevel} · أقصى ★${r.maxEvolution} · صناعة ${r.craftDustCost} غبار", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                            }
                        }
                    }
                }
            }
            item {
                FantasyPanelCard(borderColor = CelestialCyan.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("تأثيرات الحالة", style = MaterialTheme.typography.titleMedium, color = CelestialCyan)
                        StatusEffectType.entries.forEach { st ->
                            val desc = when (st) {
                                StatusEffectType.BURN -> "يُلحق ضرر نار في نهاية كل دور."
                                StatusEffectType.POISON -> "يُلحق ضرر سم متراكم في كل دور."
                                StatusEffectType.STUN -> "يمنع الوحدة المصابة من الهجوم."
                                StatusEffectType.RAGE -> "يعزز هجوم الزعيم في المرحلة الثانية."
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(st.label, style = MaterialTheme.typography.labelSmall, color = st.color)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = AntiqueParchment)
                            }
                        }
                    }
                }
            }
            item {
                FantasyPanelCard(borderColor = EmeraldVital.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("قدرات القتال", style = MaterialTheme.typography.titleMedium, color = EmeraldVital)
                        AbilityType.entries.forEach { ab ->
                            Column {
                                Text(ab.title, style = MaterialTheme.typography.labelLarge, color = RelicGoldBright)
                                Text(ab.shortDesc, style = MaterialTheme.typography.bodySmall, color = MutedMist)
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
fun SettingsScreen(
    profile: PlayerProfileEntity,
    onBack: () -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onMusicVolume: (Float) -> Unit,
    onSfxVolume: (Float) -> Unit,
    onToggleFastCombat: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
) {
    var confirmReset by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar("الإعدادات", "الصوت والقتال والحفظ المحلي", onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FantasyPanelCard(borderColor = RelicGold.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الصوت والموسيقى", style = MaterialTheme.typography.titleMedium, color = RelicGoldBright)
                    SettingSwitchRow("موسيقى الخلفية", profile.musicEnabled, onToggleMusic)
                    Slider(
                        value = profile.musicVolume,
                        onValueChange = onMusicVolume,
                        enabled = profile.musicEnabled,
                        colors = SliderDefaults.colors(thumbColor = RelicGold, activeTrackColor = RelicGold),
                    )
                    SettingSwitchRow("المؤثرات الصوتية", profile.sfxEnabled, onToggleSfx)
                    Slider(
                        value = profile.sfxVolume,
                        onValueChange = onSfxVolume,
                        enabled = profile.sfxEnabled,
                        colors = SliderDefaults.colors(thumbColor = CelestialCyan, activeTrackColor = CelestialCyan),
                    )
                }
            }

            FantasyPanelCard(borderColor = CelestialCyan.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("أسلوب اللعب والحفظ", style = MaterialTheme.typography.titleMedium, color = CelestialCyan)
                    SettingSwitchRow("تسريع حسم القتال", profile.fastCombat, onToggleFastCombat)
                    Text("يُحفظ كل تقدمك تلقائياً على جهازك (قاعدة بيانات Room محلية). تعمل اللعبة 100% بدون إنترنت أو حسابات أو إعلانات.", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                }
            }

            FantasyPanelCard(borderColor = CrimsonBlood.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("منطقة الخطر", style = MaterialTheme.typography.titleMedium, color = CrimsonBlood)
                    Text("إعادة تعيين كل البطاقات والصناديق والعملات وتقدم الحملة من البداية.", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                    GildedActionButton(
                        text = "إعادة تعيين الحفظ",
                        onClick = { confirmReset = true },
                        accentStart = CrimsonBlood,
                        accentEnd = Color(0xFF7F1D1D),
                        textColor = AntiqueParchment,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = Color(0xFF111626),
            title = { Text("إعادة تعيين كل التقدم؟", color = CrimsonBlood) },
            text = { Text("سيؤدي هذا إلى مسح مجموعتك وصناديقك وتاريخ الحملة نهائياً.", color = AntiqueParchment) },
            confirmButton = {
                TextButton(onClick = { confirmReset = false; onResetProgress() }) {
                    Text("مسح وإعادة التعيين", color = CrimsonBlood)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("إلغاء", color = RelicGold) }
            },
        )
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AntiqueParchment)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = RelicGold),
        )
    }
}
