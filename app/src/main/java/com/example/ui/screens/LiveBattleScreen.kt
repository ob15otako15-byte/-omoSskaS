package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Whatshot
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BattleState
import com.example.data.model.BattleUnit
import com.example.data.model.CardCategory
import com.example.data.model.CardRarity
import com.example.ui.components.CardEmblemArt
import com.example.ui.components.ElementBadge
import com.example.ui.components.FantasyCardTile
import com.example.ui.components.GildedActionButton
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
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun LiveBattleScreen(
    state: BattleState,
    onSelectCard: (String) -> Unit,
    onPlayCardToLane: (Int) -> Unit,
    onQuickPlayCard: (String) -> Unit,
    onEndTurn: () -> Unit,
    onActivateUltimate: () -> Unit,
    onDismissPhaseBanner: () -> Unit,
    onRetreat: () -> Unit,
) {
    var showLog by remember { mutableStateOf(false) }
    var showRetreatConfirm by remember { mutableStateOf(false) }
    var shakeOffset by remember { mutableStateOf(0f) }

    LaunchedEffect(state.shakeTrigger) {
        if (state.shakeTrigger != 0L) {
            shakeOffset = 8f
            delay(50)
            shakeOffset = -8f
            delay(50)
            shakeOffset = 4f
            delay(45)
            shakeOffset = 0f
        }
    }

    LaunchedEffect(state.phaseBannerText) {
        if (state.phaseBannerText != null) {
            delay(2000)
            onDismissPhaseBanner()
        }
    }

    val enemyHpFraction by animateFloatAsState(
        targetValue = (state.enemyHp.toFloat() / state.enemyMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(280),
        label = "enemy_hp",
    )
    val playerHpFraction by animateFloatAsState(
        targetValue = (state.playerHp.toFloat() / state.playerMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(280),
        label = "player_hp",
    )
    val previewArena = if (LocalInspectionMode.current) painterResource(R.drawable.img_battle_arena_bg) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(shakeOffset.roundToInt(), 0) },
    ) {
        // Dark coliseum battle backdrop
        AsyncImage(
            model = R.drawable.img_battle_arena_bg,
            contentDescription = "ساحة القتال الخيالية",
            placeholder = previewArena,
            error = previewArena,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianVoid.copy(alpha = 0.72f),
                            ObsidianVoid.copy(alpha = 0.42f),
                            ObsidianVoid.copy(alpha = 0.85f),
                            ObsidianVoid.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // === TOP: Enemy / Boss HUD ===
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF101425).copy(alpha = 0.9f))
                    .border(1.2.dp, if (state.enemyPhase == 2) CrimsonBlood else state.config.enemyElement.color.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.5.dp, state.config.enemyElement.color, RoundedCornerShape(10.dp)),
                        ) {
                            CardEmblemArt(
                                category = if (state.config.bossDefinition != null) CardCategory.ANCIENT_GOD else CardCategory.SHADOW_CREATURE,
                                element = state.config.enemyElement,
                                rarity = if (state.enemyPhase == 2) CardRarity.MYTHIC else CardRarity.EPIC,
                                visualSeed = state.config.bossDefinition?.visualSeed ?: 77,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(state.config.enemyName, style = MaterialTheme.typography.titleSmall, color = AntiqueParchment, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (state.enemyPhase == 2) {
                                    Text("P2", style = MaterialTheme.typography.labelSmall, color = CrimsonBlood, fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                ElementBadge(state.config.enemyElement)
                                Text("النية: ${state.enemyIntentLabel}", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = Color(0xFFFFB142), maxLines = 1)
                            }
                        }
                    }
                    Row {
                        IconButton(onClick = { showLog = true }) {
                            Icon(Icons.Filled.History, contentDescription = "سجل المعركة", tint = MutedMist)
                        }
                        IconButton(onClick = { showRetreatConfirm = true }) {
                            Icon(Icons.Filled.Close, contentDescription = "انسحاب", tint = CrimsonBlood)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(
                        progress = { enemyHpFraction },
                        modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(50)),
                        color = if (state.enemyPhase == 2) CrimsonBlood else Color(0xFFFF6B4A),
                        trackColor = Color(0xFF28192A),
                    )
                    Text("${state.enemyHp}/${state.enemyMaxHp}", style = MaterialTheme.typography.labelSmall, color = AntiqueParchment)
                    if (state.enemyShield > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Filled.Shield, contentDescription = "درع العدو", tint = CelestialCyan, modifier = Modifier.size(12.dp))
                            Text("${state.enemyShield}", style = MaterialTheme.typography.labelSmall, color = CelestialCyan)
                        }
                    }
                }
                if (state.enemyBurnTurns > 0 || state.enemyPoisonTurns > 0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (state.enemyBurnTurns > 0) StatusTag("حرق ${state.enemyBurnTurns}", Color(0xFFFF6B35))
                        if (state.enemyPoisonTurns > 0) StatusTag("سم ${state.enemyPoisonTurns}", Color(0xFF4ADE80))
                    }
                }
            }

            // Floating Combat Numbers Strip
            if (state.floatingTexts.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    state.floatingTexts.take(4).forEach { ft ->
                        val color = when {
                            ft.isCrit -> RelicGoldBright
                            ft.isHeal -> EmeraldVital
                            ft.isShield -> CelestialCyan
                            ft.isStatus -> ArcaneAmethyst
                            else -> CrimsonBlood
                        }
                        Text(
                            text = ft.text,
                            style = MaterialTheme.typography.labelLarge,
                            color = color,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp),
                        )
                    }
                }
            }

            // === CENTER: 3v3 Tactical Battlefield Lanes ===
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Enemy Units Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (lane in 0..2) {
                        BattleUnitSlot(
                            unit = state.enemyLanes[lane],
                            label = "عدو ${lane + 1}",
                            highlightDeploy = false,
                            onClick = {
                                if (state.selectedHandInstanceId != null) onPlayCardToLane(lane)
                            },
                            modifier = Modifier.weight(1f).height(112.dp),
                        )
                    }
                }

                // Turn / VS Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "الدور ${state.turnNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = RelicGoldBright,
                    )
                    Text(
                        text = when {
                            state.selectedHandInstanceId != null -> "اضغط مساراً للإنزال"
                            state.cardsPlayedThisTurn > 0 -> "كومبو جاهز (${state.cardsPlayedThisTurn})"
                            else -> "اختر بطاقة أو اضغط مرتين"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.selectedHandInstanceId != null) CelestialCyan else MutedMist,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "المتبقي ${state.drawPile.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedMist,
                    )
                }

                // Player Units Row (Tappable deployment slots!)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (lane in 0..2) {
                        BattleUnitSlot(
                            unit = state.playerLanes[lane],
                            label = "مسار ${lane + 1}",
                            highlightDeploy = state.selectedHandInstanceId != null,
                            onClick = { onPlayCardToLane(lane) },
                            modifier = Modifier.weight(1f).height(112.dp).testTag("player_lane_$lane"),
                        )
                    }
                }
            }

            // === BOTTOM: Player Hero HUD + Hand + Controls ===
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Hero HP, Energy & Ultimate Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0E1426).copy(alpha = 0.92f))
                        .border(1.dp, RelicGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = EmeraldVital, modifier = Modifier.size(14.dp))
                            Text("${state.playerHp}/${state.playerMaxHp}", style = MaterialTheme.typography.labelMedium, color = AntiqueParchment)
                            if (state.playerShield > 0) {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = CelestialCyan, modifier = Modifier.size(14.dp))
                                Text("${state.playerShield}", style = MaterialTheme.typography.labelMedium, color = CelestialCyan)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { playerHpFraction },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = EmeraldVital,
                            trackColor = Color(0xFF142A24),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    // Energy Crystal Orb
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF0B253A))
                            .border(1.2.dp, CelestialCyan, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = "طاقة", tint = CelestialCyan, modifier = Modifier.size(15.dp))
                        Text("${state.energy}/${state.maxEnergy}", style = MaterialTheme.typography.labelLarge, color = CelestialCyan)
                    }
                }

                // Player Hand Row
                LazyRow(
                    modifier = Modifier.fillMaxWidth().height(142.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(state.hand, key = { it.instanceId }) { hc ->
                        val isSelected = state.selectedHandInstanceId == hc.instanceId
                        val affordable = state.energy >= hc.definition.cost
                        Box(
                            modifier = Modifier
                                .offset(y = if (isSelected) (-8).dp else 0.dp)
                                .width(96.dp)
                                .height(134.dp)
                                .clickable {
                                    if (isSelected) onQuickPlayCard(hc.instanceId) else onSelectCard(hc.instanceId)
                                }
                                .testTag("hand_card_${hc.definition.id}"),
                        ) {
                            FantasyCardTile(
                                card = hc.definition,
                                attack = hc.attack,
                                health = hc.health,
                                level = hc.level,
                                evolution = hc.evolution,
                                owned = affordable,
                                selected = isSelected,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }

                // Action Buttons Row: Ultimate + Quick Play + End Turn
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val ultReady = state.playerUltimate >= 100
                    GildedActionButton(
                        text = if (ultReady) "الخارقة!" else "خارقة ${state.playerUltimate}%",
                        icon = Icons.Filled.AutoAwesome,
                        enabled = ultReady && state.isPlayerTurn,
                        onClick = onActivateUltimate,
                        accentStart = if (ultReady) ArcaneAmethyst else Color(0xFF334155),
                        accentEnd = if (ultReady) Color(0xFFFF4D8D) else Color(0xFF1E293B),
                        textColor = AntiqueParchment,
                        modifier = Modifier.weight(1f),
                        testTag = "battle_ultimate_button",
                    )
                    GildedActionButton(
                        text = if (state.isAnimating) "جاري التنفيذ..." else "إنهاء الدور",
                        icon = Icons.Filled.Whatshot,
                        enabled = state.isPlayerTurn && !state.isAnimating,
                        onClick = onEndTurn,
                        modifier = Modifier.weight(1.2f),
                        testTag = "battle_end_turn_button",
                    )
                }
            }
        }

        // Boss Phase 2 Dramatic Banner
        AnimatedVisibility(
            visible = state.phaseBannerText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, CrimsonBlood.copy(alpha = 0.92f), Color.Transparent)))
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.phaseBannerText.orEmpty(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = RelicGoldBright,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }

    if (showLog) {
        AlertDialog(
            onDismissRequest = { showLog = false },
            containerColor = Color(0xFF111626),
            title = { Text("سجل المعركة", color = RelicGoldBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.combatLog.reversed().forEach { line ->
                        Text("• $line", style = MaterialTheme.typography.bodySmall, color = AntiqueParchment)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLog = false }) { Text("إغلاق", color = RelicGold) }
            },
        )
    }

    if (showRetreatConfirm) {
        AlertDialog(
            onDismissRequest = { showRetreatConfirm = false },
            containerColor = Color(0xFF111626),
            title = { Text("الانسحاب من المعركة؟", color = CrimsonBlood) },
            text = { Text("ستفقد هذه المواجهة وتعود للشاشة السابقة.", color = AntiqueParchment) },
            confirmButton = {
                TextButton(onClick = { showRetreatConfirm = false; onRetreat() }) {
                    Text("انسحاب", color = CrimsonBlood)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRetreatConfirm = false }) { Text("ابقَ", color = RelicGold) }
            },
        )
    }
}

@Composable
private fun BattleUnitSlot(
    unit: BattleUnit?,
    label: String,
    highlightDeploy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        highlightDeploy -> CelestialCyan
        unit != null -> unit.rarity.color
        else -> SlateBorder.copy(alpha = 0.6f)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (unit != null) Color(0xFF12182C).copy(alpha = 0.92f)
                else if (highlightDeploy) CelestialCyan.copy(alpha = 0.14f)
                else Color(0xFF0A0F1D).copy(alpha = 0.55f),
            )
            .border(if (highlightDeploy) 2.dp else 1.2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (unit == null) {
            Text(
                text = if (highlightDeploy) "أنزل" else label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlightDeploy) CelestialCyan else MutedMist.copy(alpha = 0.5f),
                fontWeight = FontWeight.Bold,
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    CardEmblemArt(
                        category = unit.category,
                        element = unit.element,
                        rarity = unit.rarity,
                        visualSeed = unit.visualSeed,
                        modifier = Modifier.fillMaxSize(),
                        animateAura = false,
                    )
                    // Element dot
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(unit.element.color)
                            .align(Alignment.TopEnd),
                    )
                    if (unit.stunnedTurns > 0) {
                        StatusTag("شلل", CelestialCyan, modifier = Modifier.align(Alignment.TopStart).padding(3.dp))
                    } else if (unit.burnTurns > 0) {
                        StatusTag("حرق", Color(0xFFFF6B35), modifier = Modifier.align(Alignment.TopStart).padding(3.dp))
                    } else if (unit.poisonTurns > 0) {
                        StatusTag("سم", EmeraldVital, modifier = Modifier.align(Alignment.TopStart).padding(3.dp))
                    }
                    if (unit.shield > 0) {
                        Text(
                            text = "+${unit.shield}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.sp,
                            color = CelestialCyan,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Black.copy(alpha = 0.7f))
                                .padding(horizontal = 3.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0C101E))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                ) {
                    Text(unit.name, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, color = AntiqueParchment, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("⚔${unit.attack}", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = Color(0xFFFF7A59), fontWeight = FontWeight.Bold)
                        Text("♥${unit.currentHp}", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = EmeraldVital, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusTag(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontSize = 8.sp,
        color = color,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.2f))
            .border(0.6.dp, color.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp),
    )
}
