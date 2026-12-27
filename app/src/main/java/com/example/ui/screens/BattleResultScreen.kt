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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.catalog.WorldCatalog
import com.example.data.model.BattleResult
import com.example.data.model.DungeonBuff
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.GildedActionButton
import com.example.ui.components.TreasureChestArt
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
fun BattleResultScreen(
    result: BattleResult,
    onContinue: () -> Unit,
    onOpenVault: () -> Unit,
    onRematch: () -> Unit,
    onPickDungeonBuff: (DungeonBuff) -> Unit,
) {
    val accent = if (result.victory) RelicGoldBright else CrimsonBlood
    val buffChoices = remember(result) { WorldCatalog.dungeonBuffPool.shuffled().take(3) }
    var buffPicked by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.22f),
                        ObsidianVoid,
                        ObsidianVoid,
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            Icon(
                imageVector = if (result.victory) Icons.Filled.EmojiEvents else Icons.Filled.Shield,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(64.dp),
            )
            Text(
                text = if (result.victory) "انتصار!" else "هزيمة",
                style = MaterialTheme.typography.displayMedium,
                color = accent,
            )
            Text(
                text = "${result.config.title} · ${result.config.enemyName}",
                style = MaterialTheme.typography.bodyLarge,
                color = AntiqueParchment,
                textAlign = TextAlign.Center,
            )

            if (result.leveledUp) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ArcaneAmethyst.copy(alpha = 0.25f))
                        .border(1.dp, ArcaneAmethyst, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text("ارتقاء المستوى! الآن مستوى ${result.newLevel} (+120 عملة · +12 جوهرة)", style = MaterialTheme.typography.labelLarge, color = AntiqueParchment)
                }
            }

            if (result.unlockedLoreTitle != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CelestialCyan.copy(alpha = 0.16f))
                        .border(1.dp, CelestialCyan, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text("فصل قصة جديد: ${result.unlockedLoreTitle}", style = MaterialTheme.typography.labelLarge, color = CelestialCyan)
                }
            }

            // Rewards Panel
            FantasyPanelCard(borderColor = RelicGold.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("مكافآت المعركة", style = MaterialTheme.typography.titleMedium, color = RelicGoldBright)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        RewardStat("العملات", "+${result.coinsEarned}", RelicGold)
                        RewardStat("الخبرة", "+${result.xpEarned}", EmeraldVital)
                        RewardStat("الجواهر", "+${result.gemsEarned}", CelestialCyan)
                        RewardStat("الغبار", "+${result.dustEarned}", ArcaneAmethyst)
                    }
                    if (result.stonesEarned > 0) {
                        Text("+${result.stonesEarned} حجر تطور!", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFF75A0))
                    }
                }
            }

            // Chest Earned Showcase
            if (result.chestEarned != null) {
                FantasyPanelCard(borderColor = result.chestEarned.accentColor, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TreasureChestArt(
                            chestType = result.chestEarned,
                            modifier = Modifier.size(72.dp),
                            showRays = true,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("حصلت على صندوق كنز!", style = MaterialTheme.typography.labelSmall, color = result.chestEarned.accentColor)
                            Text(result.chestEarned.displayName, style = MaterialTheme.typography.titleLarge, color = AntiqueParchment)
                            Text("افتحه في الخزنة لاكتشاف بطاقات وشظايا جديدة!", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                        }
                    }
                }
            }

            // Endless Dungeon Buff Picker (every 3 floors!)
            if (result.showDungeonRewardPicker && !buffPicked) {
                FantasyPanelCard(borderColor = ArcaneAmethyst, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ArcaneAmethyst)
                            Text("اختر ميزة الزنزانة", style = MaterialTheme.typography.titleMedium, color = AntiqueParchment)
                        }
                        buffChoices.forEach { buff ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF19223B))
                                    .border(1.dp, ArcaneAmethyst.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        buffPicked = true
                                        onPickDungeonBuff(buff)
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(buff.title, style = MaterialTheme.typography.titleSmall, color = RelicGoldBright)
                                    Text(buff.description, style = MaterialTheme.typography.bodySmall, color = MutedMist)
                                }
                                Text("اختيار", style = MaterialTheme.typography.labelLarge, color = CelestialCyan)
                            }
                        }
                    }
                }
            }

            // Battle Statistics Breakdown
            FantasyPanelCard(borderColor = Color(0xFF334155), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("إحصائيات المعركة", style = MaterialTheme.typography.titleMedium, color = AntiqueParchment)
                    StatLine("عدد الأدوار", result.turns.toString())
                    StatLine("إجمالي الضرر الملحق", result.totalDamageDealt.toString())
                    StatLine("أعلى ضربة واحدة", result.maxSingleHit.toString())
                    StatLine("الضربات الحرجة", result.critsLanded.toString())
                    StatLine("هجمات الكومبو", result.combosTriggered.toString())
                    StatLine("القدرات الخارقة", result.ultimatesUsed.toString())
                }
            }

            Spacer(Modifier.height(6.dp))

            // Action Buttons
            if (result.chestEarned != null) {
                GildedActionButton(
                    text = "افتح الخزنة",
                    icon = Icons.Filled.CardGiftcard,
                    onClick = onOpenVault,
                    accentStart = result.chestEarned.accentColor,
                    accentEnd = result.chestEarned.primaryColor,
                    textColor = ObsidianVoid,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GildedActionButton(
                    text = "إعادة",
                    icon = Icons.Filled.Replay,
                    onClick = onRematch,
                    accentStart = Color(0xFF334155),
                    accentEnd = Color(0xFF1E293B),
                    textColor = AntiqueParchment,
                    modifier = Modifier.weight(1f),
                )
                GildedActionButton(
                    text = "متابعة",
                    onClick = onContinue,
                    enabled = !(result.showDungeonRewardPicker && !buffPicked),
                    modifier = Modifier.weight(1f),
                    testTag = "result_continue_button",
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun RewardStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedMist)
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedMist)
        Text(value, style = MaterialTheme.typography.labelMedium, color = AntiqueParchment)
    }
}
