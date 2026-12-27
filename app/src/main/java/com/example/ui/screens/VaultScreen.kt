package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ChestEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.model.CardRarity
import com.example.data.model.ChestOpenResult
import com.example.data.model.ChestType
import com.example.data.repository.GameRepository
import com.example.ui.components.CardRarityPill
import com.example.ui.components.FantasyCardTile
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.GildedActionButton
import com.example.ui.components.OrnateHeaderBar
import com.example.ui.components.TreasureChestArt
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import kotlinx.coroutines.delay

@Composable
fun VaultScreen(
    profile: PlayerProfileEntity,
    chests: List<ChestEntity>,
    chestOpenResult: ChestOpenResult?,
    repository: GameRepository,
    onOpenChest: (Long) -> Unit,
    onClearResult: () -> Unit,
    onBuyChest: (ChestType, Int) -> Unit,
) {
    var oddsSheetType by remember { mutableStateOf<ChestType?>(null) }
    val previewVault = if (LocalInspectionMode.current) painterResource(R.drawable.img_chest_vault_bg) else null

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = R.drawable.img_chest_vault_bg,
            contentDescription = "خلفية خزنة الكنوز",
            placeholder = previewVault,
            error = previewVault,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(ObsidianVoid.copy(alpha = 0.72f), ObsidianVoid.copy(alpha = 0.58f), ObsidianVoid.copy(alpha = 0.94f)),
                    ),
                ),
        )

        Column(modifier = Modifier.fillMaxSize()) {
            OrnateHeaderBar(
                title = "خزنة الكنوز",
                subtitle = "${chests.size} صندوق بالانتظار · فُتح ${profile.totalChestsOpened} · نظام ضمان عادل",
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Chest Inventory Section
                item {
                    Text("مخزون الصناديق", style = MaterialTheme.typography.titleMedium, color = RelicGoldBright)
                }
                if (chests.isEmpty()) {
                    item {
                        FantasyPanelCard(borderColor = RelicGold.copy(alpha = 0.4f), modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text("منصة الخزنة بانتظار كنوزك", style = MaterialTheme.typography.titleMedium, color = AntiqueParchment)
                                Text("انتصر في معارك الحملة والزعماء وصيد الكنوز لكسب الصناديق، أو استبدل الجواهر أدناه.", style = MaterialTheme.typography.bodySmall, color = MutedMist, textAlign = TextAlign.Center)
                            }
                        }
                    }
                } else {
                    items(chests, key = { it.chestId }) { entity ->
                        val type = ChestType.entries.firstOrNull { it.name == entity.chestTypeName } ?: ChestType.WOODEN
                        val pity = repository.getPityCount(profile, type)
                        FantasyPanelCard(
                            borderColor = type.accentColor,
                            onClick = { onOpenChest(entity.chestId) },
                            modifier = Modifier.fillMaxWidth().testTag("vault_chest_${entity.chestId}"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                TreasureChestArt(chestType = type, modifier = Modifier.size(68.dp), showRays = true)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(type.displayName, style = MaterialTheme.typography.titleMedium, color = type.accentColor)
                                    Text("${type.cardPulls} بطاقات · ${type.coinsMin}-${type.coinsMax} ذ · ${type.gemsMin}-${type.gemsMax} جوهرة", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                                    Text("الضمان: $pity/${type.pityThreshold} لبطاقة ${type.pityTargetRarity.displayName}+", style = MaterialTheme.typography.labelSmall, color = CelestialCyan)
                                }
                                GildedActionButton(
                                    text = "فتح",
                                    icon = Icons.Filled.LockOpen,
                                    onClick = { onOpenChest(entity.chestId) },
                                    accentStart = type.accentColor,
                                    accentEnd = type.primaryColor,
                                    textColor = ObsidianVoid,
                                    modifier = Modifier.height(48.dp),
                                )
                            }
                        }
                    }
                }

                // In-Game Gem Chest Exchange (strictly earned via gameplay, zero real money!)
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("استبدال جواهر اللعب (مجانية تماماً)", style = MaterialTheme.typography.titleMedium, color = CelestialCyan)
                    Text("استبدل الجواهر التي تكسبها من المعارك والزعماء والإنجازات.", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                }
                item {
                    val shopChests = listOf(
                        ChestType.SILVER to 25,
                        ChestType.GOLDEN to 55,
                        ChestType.CRYSTAL to 85,
                        ChestType.EPIC to 125,
                        ChestType.LEGENDARY to 190,
                        ChestType.MYTHIC to 290,
                        ChestType.ANCIENT_DRAGON to 420,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(shopChests) { (type, cost) ->
                            FantasyPanelCard(borderColor = type.accentColor.copy(alpha = 0.7f), modifier = Modifier.size(width = 148.dp, height = 196.dp)) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        IconButton(onClick = { oddsSheetType = type }) {
                                            Icon(Icons.Filled.Info, contentDescription = "نسب السقوط", tint = MutedMist, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    TreasureChestArt(chestType = type, modifier = Modifier.size(64.dp), showRays = true)
                                    Text(type.displayName.replace("صندوق ", ""), style = MaterialTheme.typography.titleSmall, color = AntiqueParchment, maxLines = 1)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (profile.gems >= cost) CelestialCyan else Color(0xFF334155))
                                            .clickable { onBuyChest(type, cost) },
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Filled.Diamond, contentDescription = null, tint = ObsidianVoid, modifier = Modifier.size(14.dp))
                                        Text(" $cost", style = MaterialTheme.typography.labelLarge, color = ObsidianVoid)
                                    }
                                }
                            }
                        }
                    }
                }

                // Transparent Rarity Odds & Pity Tracker for all 8 chest types
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("نسب السقوط ومتتبع الضمان", style = MaterialTheme.typography.titleMedium, color = RelicGold)
                }
                items(ChestType.entries) { type ->
                    val pity = repository.getPityCount(profile, type)
                    FantasyPanelCard(
                        borderColor = type.primaryColor.copy(alpha = 0.7f),
                        onClick = { oddsSheetType = type },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(type.displayName, style = MaterialTheme.typography.titleSmall, color = type.accentColor)
                                Text("الضمان: $pity/${type.pityThreshold} (${type.pityTargetRarity.displayName}+)", style = MaterialTheme.typography.labelSmall, color = CelestialCyan)
                            }
                            LinearProgressIndicator(
                                progress = { (pity.toFloat() / type.pityThreshold.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                color = type.accentColor,
                                trackColor = Color(0xFF1E293B),
                            )
                            Text("اضغط لعرض نسب السقوط الدقيقة لكل ندرة", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                        }
                    }
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        }

        // Interactive Dramatic Chest Opening Overlay!
        if (chestOpenResult != null) {
            ChestOpenRevealOverlay(
                result = chestOpenResult,
                onDismiss = onClearResult,
            )
        }
    }

    if (oddsSheetType != null) {
        val type = oddsSheetType!!
        AlertDialog(
            onDismissRequest = { oddsSheetType = null },
            containerColor = Color(0xFF111626),
            title = { Text("نسب ${type.displayName}", color = type.accentColor) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("مضمون بطاقة ${type.pityTargetRarity.displayName}+ خلال ${type.pityThreshold} فتحات. تزداد الفرصة +25% مع كل محاولة!", style = MaterialTheme.typography.bodySmall, color = CelestialCyan)
                    Spacer(Modifier.height(4.dp))
                    CardRarity.entries.forEach { r ->
                        val pct = type.rarityWeights[r] ?: 0f
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(r.displayName, style = MaterialTheme.typography.labelLarge, color = r.color)
                            Text(String.format(java.util.Locale.US, "%.2f%%", pct), style = MaterialTheme.typography.labelMedium, color = AntiqueParchment)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { oddsSheetType = null }) { Text("إغلاق", color = RelicGold) }
            },
        )
    }
}

@Composable
private fun ChestOpenRevealOverlay(
    result: ChestOpenResult,
    onDismiss: () -> Unit,
) {
    var stage by remember(result) { mutableStateOf(0) } // 0 = shaking, 1 = opening burst, 2 = card reveal
    var shake by remember { mutableStateOf(0f) }

    LaunchedEffect(result) {
        repeat(8) { i ->
            shake = if (i % 2 == 0) 1f else -1f
            delay(55)
        }
        shake = 0f
        stage = 1
        delay(550)
        stage = 2
    }

    val openProgress by animateFloatAsState(
        targetValue = if (stage >= 1) 1f else 0f,
        animationSpec = tween(420),
        label = "lid_open",
    )
    val chestScale by animateFloatAsState(
        targetValue = if (stage == 0) 1.05f else if (stage == 1) 1.18f else 0.72f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chest_scale",
    )
    val bestRarity = result.pulls.maxOfOrNull { it.card.rarity.tier } ?: 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(
                        if (bestRarity >= 6) Color(0xFFFF2E7A).copy(alpha = 0.45f) else result.chestType.accentColor.copy(alpha = 0.35f),
                        ObsidianVoid.copy(alpha = 0.96f),
                    ),
                ),
            )
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = when {
                    stage < 2 -> result.chestType.displayName
                    result.triggeredPity -> "مكافأة الضمان المضمونة!"
                    bestRarity >= 7 -> "اكتشاف أثر قديم!"
                    bestRarity >= 6 -> "اكتشاف خرافي!"
                    bestRarity >= 5 -> "سحب أسطوري!"
                    else -> "تم فتح الكنز!"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = if (bestRarity >= 6) Color(0xFFFF75A0) else result.chestType.accentColor,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            TreasureChestArt(
                chestType = result.chestType,
                openProgress = openProgress,
                shakePhase = shake,
                modifier = Modifier
                    .size(if (stage < 2) 190.dp else 110.dp)
                    .scale(chestScale),
            )

            if (stage >= 2) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("+${result.coins} ذ", style = MaterialTheme.typography.labelLarge, color = RelicGold)
                    Text("+${result.gems} جوهرة", style = MaterialTheme.typography.labelLarge, color = CelestialCyan)
                    Text("+${result.dust} غبار", style = MaterialTheme.typography.labelLarge, color = ArcaneAmethyst)
                    if (result.stones > 0) {
                        Text("+${result.stones} حجر", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFF75A0))
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(result.pulls) { _, pull ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            FantasyCardTile(
                                card = pull.card,
                                attack = pull.card.baseAttack,
                                health = pull.card.baseHealth,
                                compact = true,
                                modifier = Modifier.fillMaxWidth().height(126.dp),
                            )
                            CardRarityPill(pull.card.rarity)
                            Text(
                                text = if (pull.isNew) "جديدة!" else "+${pull.fragmentsAdded} شظية",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (pull.isNew) EmeraldVital else RelicGoldBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                GildedActionButton(
                    text = "استلام المكافآت",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "vault_collect_rewards_button",
                )
            } else {
                Spacer(Modifier.height(14.dp))
                Text("جاري كسر الختم القديم...", style = MaterialTheme.typography.bodyMedium, color = MutedMist)
            }
        }
    }
}
