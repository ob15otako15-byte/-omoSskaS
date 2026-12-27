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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerProfileEntity
import com.example.data.model.OwnedCardUi
import com.example.ui.components.FantasyCardTile
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.GildedActionButton
import com.example.ui.components.OrnateHeaderBar
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import com.example.ui.theme.SlateBorder

@Composable
fun WorkshopsScreen(
    profile: PlayerProfileEntity,
    allCards: List<OwnedCardUi>,
    onBack: () -> Unit,
    onUpgrade: (String) -> Unit,
    onEvolve: (String) -> Unit,
    onSelectCard: (String) -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) } // 0 = Upgrade, 1 = Evolution
    val owned = remember(allCards) { allCards.filter { it.owned } }
    val upgradeList = remember(owned) { owned.sortedByDescending { if (it.canUpgrade) 10000 + it.power else it.power } }
    val evolveList = remember(owned) { owned.sortedByDescending { if (it.canEvolve) 10000 + it.power else it.power } }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar(
            title = "ورش الحدادة",
            subtitle = "الذهب: ${profile.coins} · أحجار التطور: ${profile.evolutionStones}",
            onBack = onBack,
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("مسبك الترقية", "مذبح التطور").forEachIndexed { idx, label ->
                val selected = tab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) if (idx == 0) RelicGold else ArcaneAmethyst else Color(0xFF131A2D))
                        .border(1.dp, if (selected) Color.White.copy(alpha = 0.4f) else SlateBorder, RoundedCornerShape(12.dp))
                        .clickable { tab = idx },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) ObsidianVoid else AntiqueParchment, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val data = if (tab == 0) upgradeList else evolveList
            items(data, key = { it.definition.id }) { card ->
                val def = card.definition
                if (tab == 0) {
                    val cCost = def.upgradeCoinCost(card.level)
                    val fCost = def.upgradeFragmentCost(card.level)
                    val ready = card.level < def.rarity.maxLevel && profile.coins >= cCost && card.fragments >= fCost
                    FantasyPanelCard(borderColor = if (ready) EmeraldVital else SlateBorder, onClick = { onSelectCard(def.id) }, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FantasyCardTile(def, card.attack, card.health, card.level, card.evolution, compact = true, modifier = Modifier.width(62.dp).height(86.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(def.name, style = MaterialTheme.typography.titleSmall, color = AntiqueParchment)
                                Text("م.${card.level} ← ${card.level + 1} · شظايا: ${card.fragments}/$fCost", style = MaterialTheme.typography.bodySmall, color = if (card.fragments >= fCost) EmeraldVital else MutedMist)
                                Text("هجوم ${card.attack}←${def.effectiveAttack(card.level + 1, card.evolution)} · صحة ${card.health}←${def.effectiveHealth(card.level + 1, card.evolution)}", style = MaterialTheme.typography.labelSmall, color = RelicGoldBright)
                            }
                            GildedActionButton(
                                text = "$cCost ذ",
                                icon = Icons.Filled.ArrowUpward,
                                enabled = ready,
                                onClick = { onUpgrade(def.id) },
                                modifier = Modifier.height(44.dp),
                            )
                        }
                    }
                } else {
                    val reqLvl = def.evolveLevelReq(card.evolution)
                    val stCost = def.evolveStoneCost(card.evolution)
                    val cCost = def.evolveCoinCost(card.evolution)
                    val ready = card.evolution < def.rarity.maxEvolution && card.level >= reqLvl && profile.evolutionStones >= stCost && profile.coins >= cCost
                    FantasyPanelCard(borderColor = if (ready) Color(0xFFFF75A0) else SlateBorder, onClick = { onSelectCard(def.id) }, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FantasyCardTile(def, card.attack, card.health, card.level, card.evolution, compact = true, modifier = Modifier.width(62.dp).height(86.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(def.name, style = MaterialTheme.typography.titleSmall, color = AntiqueParchment)
                                Text("★${card.evolution} ← ★${card.evolution + 1} · يتطلب م.$reqLvl (لديك ${card.level})", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                                Text("$stCost حجر · $cCost ذ", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF75A0))
                            }
                            GildedActionButton(
                                text = "تطوير",
                                icon = Icons.Filled.Star,
                                enabled = ready,
                                onClick = { onEvolve(def.id) },
                                accentStart = Color(0xFFFF75A0),
                                accentEnd = ArcaneAmethyst,
                                textColor = AntiqueParchment,
                                modifier = Modifier.height(44.dp),
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}
