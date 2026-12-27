package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.SwipeLeft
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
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
import com.example.data.model.ChestPullCard
import com.example.data.model.CardRarity
import com.example.data.model.ChestOpenResult
import com.example.data.model.ChestType
import com.example.data.repository.GameRepository
import com.example.ui.components.CardBackTile
import com.example.ui.components.CardRarityPill
import com.example.ui.components.FantasyCardTile
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.GildedActionButton
import com.example.ui.components.NewCardRibbonBadge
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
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

        // Interactive Swipe-to-Open Pack & Starburst Reveal Overlay!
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
    // 0 = interactive swipe-to-tear foil pack, 1 = bursting open, 2 = card reveal grid
    var stage by remember(result) { mutableIntStateOf(0) }
    var tearProgress by remember(result) { mutableFloatStateOf(0f) }
    var shake by remember { mutableFloatStateOf(0f) }
    var enlargedPull by remember(result) { mutableStateOf<ChestPullCard?>(null) }

    val density = LocalDensity.current.density
    val infinite = rememberInfiniteTransition(label = "pack_fx")
    val burstPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "burst_phase",
    )
    val swipePulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "swipe_pulse",
    )

    // Trigger opening sequence once tear completes
    LaunchedEffect(tearProgress >= 0.85f) {
        if (stage == 0 && tearProgress >= 0.85f) {
            tearProgress = 1f
            repeat(6) { i ->
                shake = if (i % 2 == 0) 1f else -1f
                delay(45)
            }
            shake = 0f
            stage = 1
            delay(500)
            stage = 2
        }
    }

    val openProgress by animateFloatAsState(
        targetValue = if (stage >= 1) 1f else tearProgress * 0.25f,
        animationSpec = tween(380),
        label = "lid_open",
    )
    val chestScale by animateFloatAsState(
        targetValue = if (stage == 0) 1f + tearProgress * 0.08f else if (stage == 1) 1.18f else 0.72f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chest_scale",
    )
    val bestRarity = result.pulls.maxOfOrNull { it.card.rarity.tier } ?: 1
    val burstColor = when {
        bestRarity >= 7 -> CelestialCyan
        bestRarity >= 6 -> Color(0xFFFF75A0)
        else -> RelicGoldBright
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(
                        if (bestRarity >= 6) Color(0xFFFF2E7A).copy(alpha = 0.42f) else result.chestType.accentColor.copy(alpha = 0.34f),
                        ObsidianVoid.copy(alpha = 0.96f),
                    ),
                ),
            ),
    ) {
        // Golden Starburst Rays & Twinkling Particles Canvas behind reveal
        if (stage >= 1) {
            StarburstBackdropCanvas(
                phase = burstPhase,
                accentColor = burstColor,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = when {
                    stage == 0 -> result.chestType.displayName
                    stage == 1 -> "جارٍ فتح الحزمة..."
                    result.triggeredPity -> "مكافأة الضمان المضمونة!"
                    bestRarity >= 7 -> "اكتشاف أثر قديم!"
                    bestRarity >= 6 -> "اكتشاف خرافي!"
                    bestRarity >= 5 -> "سحب أسطوري!"
                    else -> "تم فتح الحزمة!"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = if (bestRarity >= 6) Color(0xFFFF75A0) else result.chestType.accentColor,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(10.dp))

            if (stage == 0) {
                // Interactive Sealed Foil Pack / Chest with Swipe-to-Tear Top Strip
                SealedFoilPackInteractive(
                    chestType = result.chestType,
                    tearProgress = tearProgress,
                    swipePulse = swipePulse,
                    shake = shake,
                    onTearDelta = { delta ->
                        tearProgress = (tearProgress + delta).coerceIn(0f, 1f)
                    },
                    onQuickOpen = { tearProgress = 1f },
                )
            } else {
                TreasureChestArt(
                    chestType = result.chestType,
                    openProgress = openProgress,
                    shakePhase = shake,
                    modifier = Modifier
                        .size(if (stage < 2) 190.dp else 94.dp)
                        .scale(chestScale),
                )
            }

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
                Text(
                    text = "اضغط على أي بطاقة لتكبيرها وعرض قدرتها",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedMist,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(result.pulls) { idx, pull ->
                        var flipped by remember(result, idx) { mutableStateOf(false) }
                        LaunchedEffect(result, idx) {
                            delay(160L + idx * 140L)
                            flipped = true
                        }
                        val rotY by animateFloatAsState(
                            targetValue = if (flipped) 0f else 180f,
                            animationSpec = spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMediumLow),
                            label = "card_flip_$idx",
                        )
                        val popScale by animateFloatAsState(
                            targetValue = if (flipped) 1f else 0.85f,
                            animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
                            label = "card_pop_$idx",
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.scale(popScale),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(138.dp)
                                    .graphicsLayer {
                                        rotationY = rotY
                                        cameraDistance = 12f * density
                                    }
                                    .clickable(enabled = flipped) { enlargedPull = pull },
                            ) {
                                if (rotY > 90f) {
                                    CardBackTile(
                                        accentColor = pull.card.rarity.color,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer { rotationY = 180f },
                                    )
                                } else {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        FantasyCardTile(
                                            card = pull.card,
                                            attack = pull.card.baseAttack,
                                            health = pull.card.baseHealth,
                                            compact = true,
                                            animateShimmer = pull.card.rarity.tier >= 5,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        if (pull.isNew) {
                                            NewCardRibbonBadge(
                                                text = "جديدة!",
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = (-2).dp, y = (-4).dp),
                                            )
                                        }
                                    }
                                }
                            }
                            CardRarityPill(pull.card.rarity)
                            Text(
                                text = if (pull.isNew) "بطاقة جديدة!" else "+${pull.fragmentsAdded} شظية",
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
            }
        }

        // Full-Screen Enlarged Card Reveal Popup when tapping any pulled card
        val focused = enlargedPull
        if (focused != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid.copy(alpha = 0.90f))
                    .clickable { enlargedPull = null },
                contentAlignment = Alignment.Center,
            ) {
                StarburstBackdropCanvas(
                    phase = burstPhase,
                    accentColor = focused.card.rarity.color,
                    modifier = Modifier.fillMaxSize(),
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Box {
                        FantasyCardTile(
                            card = focused.card,
                            attack = focused.card.baseAttack,
                            health = focused.card.baseHealth,
                            showAbilityStrip = true,
                            animateShimmer = true,
                            modifier = Modifier.width(248.dp).height(360.dp),
                        )
                        if (focused.isNew) {
                            NewCardRibbonBadge(
                                text = "جديدة!",
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-6).dp, y = (-10).dp)
                                    .scale(1.3f),
                            )
                        }
                    }
                    CardRarityPill(focused.card.rarity)
                    Text(
                        text = if (focused.isNew) "تمت إضافتها إلى ألبومك!" else "+${focused.fragmentsAdded} شظية للترقية",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (focused.isNew) EmeraldVital else RelicGoldBright,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "اضغط في أي مكان للإغلاق",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedMist,
                    )
                }
            }
        }
    }
}

/**
 * Interactive sealed foil card pack / chest with a glowing top tear strip.
 * Supports horizontal swipe-to-open gesture AND quick tap fallback.
 */
@Composable
private fun SealedFoilPackInteractive(
    chestType: ChestType,
    tearProgress: Float,
    swipePulse: Float,
    shake: Float,
    onTearDelta: (Float) -> Unit,
    onQuickOpen: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .width(224.dp)
                .height(270.dp)
                .graphicsLayer {
                    rotationZ = shake * 4f + tearProgress * 2.5f
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        onTearDelta(abs(dragAmount) / 380f)
                    }
                }
                .clickable(onClick = onQuickOpen),
        ) {
            // Main Foil Pack Body
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(232.dp)
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                chestType.accentColor,
                                chestType.primaryColor,
                                Color(0xFF0E1426),
                            ),
                        ),
                    )
                    .border(2.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 18.dp),
                ) {
                    TreasureChestArt(
                        chestType = chestType,
                        modifier = Modifier.size(120.dp),
                        showRays = true,
                    )
                    Text(
                        text = "${chestType.cardPulls} بطاقات",
                        style = MaterialTheme.typography.titleMedium,
                        color = AntiqueParchment,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            // Glowing Ripping Top Foil Tear Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        translationX = -tearProgress * 240f
                        translationY = -tearProgress * 46f
                        rotationZ = -tearProgress * 24f
                    }
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(chestType.accentColor, Color.White, chestType.accentColor),
                        ),
                    )
                    .border(2.dp, Color(0xFF0A0D18), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                // Perforated teeth lines
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = 12
                    val step = size.width / count
                    for (i in 1 until count) {
                        val x = i * step
                        drawLine(
                            color = Color(0x990A0D18),
                            start = Offset(x, size.height * 0.65f),
                            end = Offset(x, size.height),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.graphicsLayer { translationX = -swipePulse * 14f },
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwipeLeft,
                        contentDescription = null,
                        tint = ObsidianVoid,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "اسحب للفتح",
                        style = MaterialTheme.typography.labelLarge,
                        color = ObsidianVoid,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }

        // Visual progress bar of the tear
        Box(
            modifier = Modifier
                .width(200.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF1E293B)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(tearProgress.coerceIn(0.08f, 1f))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(chestType.accentColor, RelicGoldBright))),
            )
        }

        Text(
            text = "اسحب الشريط العلوي أو اضغط لفتح الحزمة",
            style = MaterialTheme.typography.bodySmall,
            color = AntiqueParchment,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Dramatic rotating golden starburst rays and twinkling 4-point star sparkles.
 */
@Composable
private fun StarburstBackdropCanvas(
    phase: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.44f
        val maxR = maxOf(size.width, size.height) * 0.85f
        val rays = 14
        val slice = (2.0 * PI) / rays
        for (i in 0 until rays) {
            val baseAngle = i * slice + phase * 2.0 * PI * 0.25
            val a1 = baseAngle - slice * 0.18
            val a2 = baseAngle + slice * 0.18
            val path = Path().apply {
                moveTo(cx, cy)
                lineTo(cx + cos(a1).toFloat() * maxR, cy + sin(a1).toFloat() * maxR)
                lineTo(cx + cos(a2).toFloat() * maxR, cy + sin(a2).toFloat() * maxR)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = maxR * 0.72f,
                ),
            )
        }

        // Twinkling 4-point star sparkles
        for (i in 0 until 18) {
            val sx = ((i * 53 + 17) % 100) / 100f * size.width
            val sy = ((i * 37 + 11) % 90) / 100f * size.height
            val pulse = 0.5f + 0.5f * sin(phase * 2.0 * PI * 2 + i * 1.1).toFloat()
            val starR = (4f + (i % 3) * 3f).dp.toPx() * (0.65f + pulse * 0.5f)
            val color = if (i % 2 == 0) RelicGoldBright else Color.White
            drawLine(color.copy(alpha = 0.75f * pulse), Offset(sx - starR, sy), Offset(sx + starR, sy), strokeWidth = 2.dp.toPx())
            drawLine(color.copy(alpha = 0.75f * pulse), Offset(sx, sy - starR), Offset(sx, sy + starR), strokeWidth = 2.dp.toPx())
        }
    }
}
