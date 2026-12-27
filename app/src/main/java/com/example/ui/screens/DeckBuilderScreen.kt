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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DeckEntity
import com.example.data.local.PlayerProfileEntity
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
fun DeckBuilderScreen(
    profile: PlayerProfileEntity,
    decks: List<DeckEntity>,
    ownedCards: List<OwnedCardUi>,
    onBack: () -> Unit,
    onSaveDeck: (Int, String, List<String>) -> Unit,
    onSetActiveDeck: (Int) -> Unit,
) {
    var editingDeckId by remember { mutableIntStateOf(profile.activeDeckId) }
    val currentDeck = decks.firstOrNull { it.deckId == editingDeckId } ?: decks.firstOrNull()
    var selectedIds by remember(editingDeckId, currentDeck?.cardIdsCsv) {
        mutableStateOf(currentDeck?.let { GameRepository.csvToList(it.cardIdsCsv) }.orEmpty())
    }
    LaunchedEffect(profile.activeDeckId) {
        if (decks.none { it.deckId == editingDeckId }) editingDeckId = profile.activeDeckId
    }

    val ownedOnly = remember(ownedCards) { ownedCards.filter { it.owned }.sortedByDescending { it.power } }
    val selectedCardObjs = remember(selectedIds, ownedOnly) {
        val map = ownedOnly.associateBy { it.definition.id }
        selectedIds.mapNotNull { map[it] }
    }
    val totalPower = selectedCardObjs.sumOf { it.power }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar(
            title = "منشئ المجموعات",
            subtitle = "كوّن حتى 3 مجموعات قتال من 10 بطاقات",
            onBack = onBack,
        )

        // Deck Slot Tabs
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            (1..3).forEach { id ->
                val d = decks.firstOrNull { it.deckId == id }
                val active = profile.activeDeckId == id
                val selected = editingDeckId == id
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) Brush.horizontalGradient(listOf(RelicGoldBright, RelicGold))
                            else Brush.horizontalGradient(listOf(Color(0xFF172036), Color(0xFF10172A))),
                        )
                        .border(
                            width = if (active) 1.8.dp else 1.dp,
                            color = if (active) EmeraldVital else SlateBorder,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { editingDeckId = id },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = (d?.name ?: "مجموعة $id").take(14) + if (active) " ★" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) ObsidianVoid else AntiqueParchment,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // === PINNED VISUAL DECK TRAY (Dashed ornate TCG box showing actual cards!) ===
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF13223D), Color(0xFF0C1528))),
                ),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    color = if (selectedIds.size == 10) EmeraldVital else CelestialCyan.copy(alpha = 0.72f),
                    cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f),
                    ),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Header: count, power, mini energy curve, Equip & Save buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "${selectedIds.size} / 10 بطاقات",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selectedIds.size >= 4) EmeraldVital else RelicGoldBright,
                        )
                        Text(
                            text = "القوة الإجمالية: $totalPower",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = CelestialCyan,
                        )
                    }

                    // Mini Energy Curve Canvas (costs 1..5)
                    Canvas(modifier = Modifier.height(30.dp).weight(1f).padding(horizontal = 10.dp)) {
                        val counts = (1..5).map { cost -> selectedCardObjs.count { it.definition.cost == cost } }
                        val maxC = counts.maxOrNull()?.coerceAtLeast(1) ?: 1
                        val barW = (size.width / 5f) * 0.68f
                        val gap = size.width / 5f
                        counts.forEachIndexed { idx, cnt ->
                            val bh = (cnt.toFloat() / maxC) * (size.height - 4f)
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(CelestialCyan, Color(0xFF0284C7))),
                                topLeft = Offset(idx * gap + 4f, size.height - bh),
                                size = Size(barW, bh.coerceAtLeast(4f)),
                                cornerRadius = CornerRadius(3f),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GildedActionButton(
                            text = "اعتماد",
                            icon = Icons.Filled.Check,
                            onClick = { onSetActiveDeck(editingDeckId) },
                            accentStart = EmeraldVital,
                            accentEnd = Color(0xFF047857),
                            modifier = Modifier.height(40.dp),
                        )
                        GildedActionButton(
                            text = "حفظ",
                            icon = Icons.Filled.Save,
                            enabled = selectedIds.size >= 4,
                            onClick = { onSaveDeck(editingDeckId, currentDeck?.name ?: "مجموعة $editingDeckId", selectedIds) },
                            modifier = Modifier.height(40.dp),
                        )
                    }
                }

                // Live 10-slot visual card strip inside the pinned Deck Tray
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    modifier = Modifier.fillMaxWidth().height(92.dp),
                ) {
                    itemsIndexed((0 until 10).toList()) { _, slotIdx ->
                        val card = selectedCardObjs.getOrNull(slotIdx)
                        if (card != null) {
                            Box(
                                modifier = Modifier
                                    .width(66.dp)
                                    .height(92.dp)
                                    .clickable { selectedIds = selectedIds - card.definition.id },
                            ) {
                                FantasyCardTile(
                                    card = card.definition,
                                    attack = card.attack,
                                    health = card.health,
                                    level = card.level,
                                    evolution = card.evolution,
                                    compact = true,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 1.dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xE6DC2626))
                                        .border(1.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "إزالة",
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp),
                                    )
                                }
                            }
                        } else {
                            // Empty dashed deck slot
                            Box(
                                modifier = Modifier
                                    .width(66.dp)
                                    .height(92.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0A1222)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                                    drawRoundRect(
                                        color = Color(0xFF334155),
                                        cornerRadius = CornerRadius(8.dp.toPx()),
                                        style = Stroke(
                                            width = 1.2.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                                        ),
                                    )
                                }
                                Text(
                                    text = "${slotIdx + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF475569),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "بطاقاتك المملوكة — اضغط للإضافة أو الإزالة السريعة",
            style = MaterialTheme.typography.labelSmall,
            color = MutedMist,
            modifier = Modifier.padding(horizontal = 14.dp),
        )

        // Scrollable Card Pool Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(ownedOnly, key = { it.definition.id }) { card ->
                val inDeck = card.definition.id in selectedIds
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clickable {
                            selectedIds = if (inDeck) {
                                selectedIds - card.definition.id
                            } else if (selectedIds.size < 10) {
                                selectedIds + card.definition.id
                            } else {
                                selectedIds
                            }
                        },
                ) {
                    FantasyCardTile(
                        card = card.definition,
                        attack = card.attack,
                        health = card.health,
                        level = card.level,
                        evolution = card.evolution,
                        selected = inDeck,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (inDeck) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 26.dp)
                                .clip(RoundedCornerShape(50))
                                .background(EmeraldVital)
                                .border(1.dp, Color.White, RoundedCornerShape(50))
                                .padding(horizontal = 7.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = "في المجموعة ✓",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                color = ObsidianVoid,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}
