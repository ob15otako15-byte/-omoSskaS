package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PlayerProfileEntity
import com.example.data.model.CardRarity
import com.example.data.model.Element
import com.example.data.model.OwnedCardUi
import com.example.data.repository.GameRepository
import com.example.ui.components.FantasyCardTile
import com.example.ui.components.GildedActionButton
import com.example.ui.components.OrnateHeaderBar
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import com.example.ui.theme.SlateBorder

@Composable
fun CollectionScreen(
    profile: PlayerProfileEntity,
    allCards: List<OwnedCardUi>,
    onSelectCard: (String) -> Unit,
    onOpenDeckBuilder: () -> Unit,
    onOpenWorkshops: () -> Unit,
    onClaimMilestone: (Int) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var selectedRarity by remember { mutableStateOf<CardRarity?>(null) }
    var selectedElement by remember { mutableStateOf<Element?>(null) }
    var ownedOnly by remember { mutableStateOf(false) }

    val ownedCount = remember(allCards) { allCards.count { it.owned } }
    val claimedMilestones = GameRepository.csvToSet(profile.claimedMilestonesCsv)
    val nextMilestone = listOf(25, 50, 80, 110, 140, 156).firstOrNull { it.toString() !in claimedMilestones } ?: 156

    val filtered = remember(allCards, search, selectedRarity, selectedElement, ownedOnly) {
        allCards.filter { item ->
            val matchText = search.isBlank() || item.definition.name.contains(search, ignoreCase = true) ||
                item.definition.category.displayName.contains(search, ignoreCase = true)
            val matchRarity = selectedRarity == null || item.definition.rarity == selectedRarity
            val matchElement = selectedElement == null || item.definition.element == selectedElement
            val matchOwned = !ownedOnly || item.owned
            matchText && matchRarity && matchElement && matchOwned
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar(
            title = "مجموعة البطاقات",
            subtitle = "$ownedCount / ${allCards.size} مكتشفة · 10 فئات · 7 ندرات",
        )

        // Deck + Workshop Quick Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GildedActionButton(
                text = "منشئ المجموعات",
                icon = Icons.Filled.Style,
                onClick = onOpenDeckBuilder,
                modifier = Modifier.weight(1f).height(48.dp),
                testTag = "collection_deck_builder_button",
            )
            GildedActionButton(
                text = "الورشة",
                icon = Icons.Filled.Build,
                onClick = onOpenWorkshops,
                accentStart = CelestialCyan,
                accentEnd = Color(0xFF0284C7),
                modifier = Modifier.weight(1f).height(48.dp),
                testTag = "collection_workshop_button",
            )
        }

        // Collection Milestone Bar
        val canClaimMilestone = ownedCount >= nextMilestone && nextMilestone.toString() !in claimedMilestones
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF131A2D))
                .border(1.dp, if (canClaimMilestone) EmeraldVital else SlateBorder, RoundedCornerShape(12.dp))
                .clickable(enabled = canClaimMilestone) { onClaimMilestone(nextMilestone) }
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (canClaimMilestone) "استلم مكافأة الإنجاز: $nextMilestone بطاقة!" else "الإنجاز التالي: $ownedCount/$nextMilestone بطاقة",
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 11.sp,
                    color = if (canClaimMilestone) EmeraldVital else RelicGoldBright,
                )
                LinearProgressIndicator(
                    progress = { (ownedCount.toFloat() / nextMilestone).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    color = if (canClaimMilestone) EmeraldVital else RelicGold,
                    trackColor = Color(0xFF1E293B),
                )
            }
            if (canClaimMilestone) {
                Text("استلام", style = MaterialTheme.typography.labelLarge, color = EmeraldVital)
            }
        }

        // Search input
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("ابحث في 156 بطاقة أو فئة...", color = MutedMist, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = RelicGold) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AntiqueParchment,
                unfocusedTextColor = AntiqueParchment,
                focusedBorderColor = RelicGold,
                unfocusedBorderColor = SlateBorder,
                focusedContainerColor = Color(0xFF101627),
                unfocusedContainerColor = Color(0xFF101627),
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        )

        Spacer(Modifier.height(8.dp))

        // Filter Chips (Rarity + Owned toggle)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                FilterPill(
                    label = if (ownedOnly) "المملوكة ✓" else "كل البطاقات",
                    selected = ownedOnly,
                    color = EmeraldVital,
                    onClick = { ownedOnly = !ownedOnly },
                )
            }
            items(CardRarity.entries) { r ->
                FilterPill(
                    label = r.displayName,
                    selected = selectedRarity == r,
                    color = r.color,
                    onClick = { selectedRarity = if (selectedRarity == r) null else r },
                )
            }
            items(Element.entries) { e ->
                FilterPill(
                    label = e.displayName,
                    selected = selectedElement == e,
                    color = e.color,
                    onClick = { selectedElement = if (selectedElement == e) null else e },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // 3-Column Card Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(filtered, key = { it.definition.id }) { card ->
                FantasyCardTile(
                    card = card.definition,
                    attack = card.attack,
                    health = card.health,
                    level = card.level,
                    evolution = card.evolution,
                    owned = card.owned,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .clickable { onSelectCard(card.definition.id) }
                        .testTag("collection_card_${card.definition.id}"),
                )
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) color else Color(0xFF131A2D))
            .border(1.dp, color.copy(alpha = if (selected) 1f else 0.55f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = if (selected) ObsidianVoid else color,
            fontWeight = FontWeight.Bold,
        )
    }
}
