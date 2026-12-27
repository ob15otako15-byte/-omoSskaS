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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.WorldCatalog
import com.example.data.local.StageProgressEntity
import com.example.data.model.StageDefinition
import com.example.data.model.StageType
import com.example.ui.components.ElementBadge
import com.example.ui.components.FantasyPanelCard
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
fun CampaignStagesScreen(
    regionId: Int,
    stageProgress: Map<String, StageProgressEntity>,
    onBack: () -> Unit,
    onSelectStage: (StageDefinition) -> Unit,
) {
    val region = WorldCatalog.regionById(regionId)
    val stages = WorldCatalog.stagesForRegion(regionId)
    val boss = WorldCatalog.bossById(region.bossId)

    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar(
            title = region.name,
            subtitle = "${region.subtitle} · 15 مرحلة",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Region Story Banner
            item {
                FantasyPanelCard(borderColor = region.themeColor.copy(alpha = 0.8f), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(region.themeColor.copy(alpha = 0.22f), Color.Transparent)))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            ElementBadge(region.dominantElement)
                            Text("قوة مقترحة ${region.recommendedPower}", style = MaterialTheme.typography.labelSmall, color = RelicGoldBright)
                        }
                        Text(region.loreIntro, style = MaterialTheme.typography.bodyMedium, color = AntiqueParchment)
                        if (boss != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.Whatshot, contentDescription = null, tint = CrimsonBlood, modifier = Modifier.size(16.dp))
                                Text("الزعيم: ${boss.name} (${boss.baseHp} صحة) · يسقط ${boss.rewardChest.displayName}", style = MaterialTheme.typography.labelSmall, color = RelicGold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            items(stages, key = { it.id }) { stage ->
                val prog = stageProgress[stage.id]
                val prevId = "r${regionId}_s${stage.indexInRegion - 1}"
                val unlocked = stage.indexInRegion == 1 || stageProgress[prevId]?.cleared == true || stage.indexInRegion <= 2
                val accent = when (stage.type) {
                    StageType.BOSS -> CrimsonBlood
                    StageType.MINI_BOSS -> Color(0xFFFF7A59)
                    StageType.SECRET -> ArcaneAmethyst
                    StageType.TREASURE -> RelicGoldBright
                    StageType.ELITE -> CelestialCyan
                    StageType.CHALLENGE -> Color(0xFFFBBF24)
                    StageType.NORMAL -> region.themeColor
                }

                FantasyPanelCard(
                    borderColor = if (unlocked) accent.copy(alpha = 0.72f) else Color(0xFF334155),
                    onClick = if (unlocked) ({ onSelectStage(stage) }) else null,
                    modifier = Modifier.fillMaxWidth().testTag("stage_card_${stage.id}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = if (unlocked) 0.22f else 0.08f))
                                .border(1.dp, accent.copy(alpha = if (unlocked) 0.8f else 0.25f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                !unlocked -> Icon(Icons.Filled.Lock, contentDescription = "مقفل", tint = MutedMist, modifier = Modifier.size(18.dp))
                                prog?.cleared == true -> Icon(Icons.Filled.CheckCircle, contentDescription = "مكتمل", tint = EmeraldVital, modifier = Modifier.size(20.dp))
                                else -> Text(stage.indexInRegion.toString(), style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(stage.title, style = MaterialTheme.typography.titleSmall, color = if (unlocked) AntiqueParchment else MutedMist, maxLines = 1)
                                Text(
                                    text = stage.type.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.sp,
                                    color = accent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(accent.copy(alpha = 0.16f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                )
                            }
                            Text(
                                text = "${stage.enemyName} · ${stage.enemyHp} صحة · ${stage.difficulty.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedMist,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("${stage.coinReward} ذ", style = MaterialTheme.typography.labelSmall, color = RelicGold)
                                Text("${stage.gemReward} جوهرة", style = MaterialTheme.typography.labelSmall, color = CelestialCyan)
                                if (stage.chestReward != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = stage.chestReward.accentColor, modifier = Modifier.size(12.dp))
                                        Text(stage.chestReward.displayName.replace("صندوق ", ""), style = MaterialTheme.typography.labelSmall, color = stage.chestReward.accentColor)
                                    }
                                }
                            }
                        }

                        // Star rating
                        Column(horizontalAlignment = Alignment.End) {
                            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                val earned = prog?.stars ?: 0
                                repeat(3) { idx ->
                                    Icon(
                                        Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = if (idx < earned) RelicGoldBright else Color(0xFF334155),
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}
