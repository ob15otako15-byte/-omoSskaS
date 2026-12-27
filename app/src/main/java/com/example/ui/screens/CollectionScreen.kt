package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.BinderEmptySlot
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

    val catalogNumbers = remember(allCards) {
        allCards.mapIndexed { idx, card -> card.definition.id to (idx + 1) }.toMap()
    }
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
            title = "ألبوم البطاقات",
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

        // Binder Milestone Progress Bar pointing to a Reward Pack badge
        val canClaimMilestone = ownedCount >= nextMilestone && nextMilestone.toString() !in claimedMilestones
        val progress = (ownedCount.toFloat() / nextMilestone).coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF17223B), Color(0xFF0F172A))),
                )
                .border(
                    width = if (canClaimMilestone) 2.dp else 1.2.dp,
                    color = if (canClaimMilestone) EmeraldVital else RelicGold.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                )
                .clickable(enabled = canClaimMilestone) { onClaimMilestone(nextMilestone) }
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (canClaimMilestone) "مكافأة الإنجاز جاهزة!" else "تقدّم الألبوم نحو الحزمة",
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 11.sp,
                            color = if (canClaimMilestone) EmeraldVital else RelicGoldBright,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "$ownedCount / $nextMilestone",
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 11.sp,
                            color = AntiqueParchment,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    // Thick glossy collector bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF0B1120))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(50)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        if (canClaimMilestone) {
                                            listOf(EmeraldVital, Color(0xFFFDE047))
                                        } else {
                                            listOf(Color(0xFF0284C7), CelestialCyan, RelicGoldBright)
                                        },
                                    ),
                                ),
                        )
                    }
                }

                // Reward Pack Icon Medallion at end of bar
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(if (canClaimMilestone) 8.dp else 2.dp, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.verticalGradient(
                                if (canClaimMilestone) {
                                    listOf(EmeraldVital, Color(0xFF047857))
                                } else {
                                    listOf(RelicGoldBright, Color(0xFFB45309))
                                },
                            ),
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = "حزمة مكافأة",
                        tint = ObsidianVoid,
                        modifier = Modifier.size(22.dp),
                    )
                }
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

        Spacer(Modifier.height(6.dp))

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

        // Collector Binder Album Page with Metallic Ring Spine
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
                .padding(bottom = 6.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF12233E), Color(0xFF0D1A2E), Color(0xFF091322)),
                    ),
                )
                .border(1.8.dp, Color(0xFF1E3A5F), RoundedCornerShape(16.dp)),
        ) {
            // Binder Ring Spine along the start edge
            BinderRingSpine(
                modifier = Modifier
                    .width(20.dp)
                    .fillMaxHeight(),
            )

            // 3-Column Card Binder Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 6.dp, end = 8.dp, top = 10.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f).fillMaxHeight(),
            ) {
                items(filtered, key = { it.definition.id }) { card ->
                    val slotNo = catalogNumbers[card.definition.id] ?: 1
                    if (card.owned) {
                        FantasyCardTile(
                            card = card.definition,
                            attack = card.attack,
                            health = card.health,
                            level = card.level,
                            evolution = card.evolution,
                            owned = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                                .clickable { onSelectCard(card.definition.id) }
                                .testTag("collection_card_${card.definition.id}"),
                        )
                    } else {
                        BinderEmptySlot(
                            slotNumber = slotNo,
                            cardName = card.definition.name,
                            rarity = card.definition.rarity,
                            elementColor = card.definition.element.color,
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
    }
}

@Composable
private fun BinderRingSpine(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.background(
            Brush.horizontalGradient(
                listOf(Color(0xFF0A1424), Color(0xFF132642), Color(0xFF0A1424)),
            ),
        ),
    ) {
        val ringCount = 6
        val spacing = size.height / (ringCount + 0.6f)
        for (i in 0 until ringCount) {
            val cy = spacing * (i + 0.8f)
            // Punch hole
            drawCircle(
                color = Color(0xFF040812),
                radius = 4.dp.toPx(),
                center = Offset(size.width * 0.55f, cy),
            )
            // Metallic binder ring crossing into the album page
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFF475569)),
                ),
                topLeft = Offset(size.width * 0.05f, cy - 2.6.dp.toPx()),
                size = Size(size.width * 0.9f, 5.2.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx()),
            )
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
