package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import com.example.data.model.BattleConfig
import com.example.data.model.CardCategory
import com.example.data.model.CardRarity
import com.example.data.model.OwnedCardUi
import com.example.ui.components.CardEmblemArt
import com.example.ui.components.ElementBadge
import com.example.ui.components.FantasyCardTile
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.GildedActionButton
import com.example.ui.components.OrnateHeaderBar
import com.example.ui.components.RulesGuideDialog
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright

@Composable
fun BattlePrepScreen(
    config: BattleConfig,
    deckCards: List<OwnedCardUi>,
    deckPower: Int,
    onBack: () -> Unit,
    onEditDeck: () -> Unit,
    onEnterBattle: () -> Unit,
) {
    var showRules by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar(
            title = "الاستعداد للمعركة",
            subtitle = config.subtitle,
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showRules = true }) {
                    Icon(Icons.Filled.HelpOutline, contentDescription = "القوانين", tint = CelestialCyan)
                }
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Enemy / Boss Preview Card
            FantasyPanelCard(
                borderColor = if (config.bossDefinition != null) CrimsonBlood else config.enemyElement.color,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(config.enemyElement.color.copy(alpha = 0.22f), Color.Transparent)))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(2.dp, if (config.bossDefinition != null) CrimsonBlood else config.enemyElement.color, RoundedCornerShape(14.dp)),
                    ) {
                        CardEmblemArt(
                            category = if (config.bossDefinition != null) CardCategory.ANCIENT_GOD else CardCategory.SHADOW_CREATURE,
                            element = config.enemyElement,
                            rarity = if (config.bossDefinition != null) CardRarity.ANCIENT else CardRarity.EPIC,
                            visualSeed = config.bossDefinition?.visualSeed ?: config.enemyName.hashCode(),
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (config.bossDefinition != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Whatshot, contentDescription = null, tint = CrimsonBlood, modifier = Modifier.size(14.dp))
                                Text("زعيم رئيسي · مرحلتان", style = MaterialTheme.typography.labelSmall, color = CrimsonBlood)
                            }
                        }
                        Text(config.enemyName, style = MaterialTheme.typography.headlineMedium, color = AntiqueParchment)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            ElementBadge(config.enemyElement)
                            Text("صحة ${config.enemyMaxHp}", style = MaterialTheme.typography.labelMedium, color = Color(0xFF4ADE80))
                            Text("هجوم ${config.enemyBaseAtk}", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFF7A59))
                        }
                        Text("الذكاء: ${config.difficulty.label} · ضعيف ضد: ${effectiveAgainst(config.enemyElement)}", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                    }
                }
            }

            // Stage rule or Boss quote
            if (config.stageRule.isNotBlank() || config.bossDefinition != null) {
                FantasyPanelCard(borderColor = RelicGold.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (config.bossDefinition != null) {
                            Text("\"${config.bossDefinition.loreQuote}\"", style = MaterialTheme.typography.bodyMedium, color = RelicGoldBright)
                            Text("المرحلة الثانية (${config.bossDefinition.phase2Name}): ${config.bossDefinition.phase2Desc}", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                        }
                        if (config.stageRule.isNotBlank()) {
                            Text(config.stageRule, style = MaterialTheme.typography.bodySmall, color = CelestialCyan)
                        }
                    }
                }
            }

            // Active Deck Preview
            FantasyPanelCard(borderColor = CelestialCyan.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("مجموعتك النشطة", style = MaterialTheme.typography.titleMedium, color = CelestialCyan)
                            Text("${deckCards.size} بطاقة · إجمالي القوة $deckPower", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                        }
                        GildedActionButton(
                            text = "تعديل",
                            icon = Icons.Filled.Style,
                            onClick = onEditDeck,
                            accentStart = Color(0xFF334155),
                            accentEnd = Color(0xFF1E293B),
                            textColor = AntiqueParchment,
                            modifier = Modifier.height(48.dp),
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(deckCards, key = { it.definition.id }) { card ->
                            FantasyCardTile(
                                card = card.definition,
                                attack = card.attack,
                                health = card.health,
                                level = card.level,
                                evolution = card.evolution,
                                compact = true,
                                modifier = Modifier.width(74.dp).height(106.dp),
                            )
                        }
                    }
                }
            }

            // Victory Rewards Preview
            FantasyPanelCard(borderColor = RelicGold.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("مكافآت النصر", style = MaterialTheme.typography.titleMedium, color = RelicGoldBright)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${config.coinReward} عملة", style = MaterialTheme.typography.labelLarge, color = RelicGold)
                        Text("${config.xpReward} خبرة", style = MaterialTheme.typography.labelLarge, color = Color(0xFF4ADE80))
                        Text("${config.gemReward} جوهرة", style = MaterialTheme.typography.labelLarge, color = CelestialCyan)
                    }
                    if (config.chestReward != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = config.chestReward.accentColor, modifier = Modifier.size(18.dp))
                            Text("مكافأة مضمونة: ${config.chestReward.displayName}", style = MaterialTheme.typography.labelLarge, color = config.chestReward.accentColor)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }

        Box(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            GildedActionButton(
                text = "ادخل المعركة",
                icon = Icons.Filled.PlayArrow,
                onClick = onEnterBattle,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                testTag = "prep_enter_battle_button",
            )
        }
    }

    if (showRules) {
        RulesGuideDialog(onDismiss = { showRules = false })
    }
}

private fun effectiveAgainst(enemyElement: com.example.data.model.Element): String {
    val counters = com.example.data.model.Element.entries.filter { it.strongAgainst(enemyElement) }
    return if (counters.isEmpty()) "أي عنصر" else counters.joinToString("، ") { it.displayName }
}
