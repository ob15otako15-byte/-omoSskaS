package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerProfileEntity
import com.example.data.model.OwnedCardUi
import com.example.ui.components.CardBackTile
import com.example.ui.components.CardRarityPill
import com.example.ui.components.ElementBadge
import com.example.ui.components.FantasyCardTile
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.GildedActionButton
import com.example.ui.components.OrnateHeaderBar
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import kotlin.math.sin

@Composable
fun CardDetailScreen(
    card: OwnedCardUi,
    profile: PlayerProfileEntity,
    onBack: () -> Unit,
    onUpgrade: (String) -> Unit,
    onEvolve: (String) -> Unit,
    onCraft: (String) -> Unit,
    onMergeFragments: (String) -> Unit,
) {
    val def = card.definition
    val upgCoins = def.upgradeCoinCost(card.level)
    val upgFrags = def.upgradeFragmentCost(card.level)
    val evoStones = def.evolveStoneCost(card.evolution)
    val evoCoins = def.evolveCoinCost(card.evolution)
    val evoLvlReq = def.evolveLevelReq(card.evolution)

    // 3D entrance flip + interactive drag tilt
    val entranceFlip = remember(def.id) { Animatable(180f) }
    LaunchedEffect(def.id) {
        entranceFlip.animateTo(
            targetValue = 0f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        )
    }
    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var dragTiltY by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current.density

    val idleTransition = rememberInfiniteTransition(label = "detail_idle")
    val idlePhase by idleTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "idle_phase",
    )

    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar(
            title = def.name,
            subtitle = "${def.title} · ${def.category.displayName}",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val totalRotY = entranceFlip.value + dragTiltY + sin(idlePhase) * 3.5f
            val totalRotX = dragTiltX + sin(idlePhase * 0.7f) * 2.5f
            val normalizedRotY = ((totalRotY % 360f) + 360f) % 360f
            val showBack = normalizedRotY in 90f..270f

            Box(
                modifier = Modifier
                    .width(228.dp)
                    .height(332.dp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { dragTiltX = 0f; dragTiltY = 0f },
                            onDragCancel = { dragTiltX = 0f; dragTiltY = 0f },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragTiltY = (dragTiltY + dragAmount.x * 0.25f).coerceIn(-22f, 22f)
                                dragTiltX = (dragTiltX - dragAmount.y * 0.25f).coerceIn(-18f, 18f)
                            },
                        )
                    }
                    .graphicsLayer {
                        rotationY = totalRotY
                        rotationX = totalRotX
                        translationY = sin(idlePhase) * 5f
                        cameraDistance = 14f * density
                    },
            ) {
                if (showBack) {
                    CardBackTile(
                        accentColor = def.rarity.color,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f },
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        FantasyCardTile(
                            card = def,
                            attack = card.attack,
                            health = card.health,
                            level = card.level,
                            evolution = card.evolution,
                            owned = card.owned,
                            showAbilityStrip = true,
                            animateShimmer = true,
                            modifier = Modifier.fillMaxSize(),
                        )
                        // Interactive specular glare following 3D tilt angle
                        Canvas(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp))) {
                            val cx = size.width * (0.5f + (dragTiltY / 44f))
                            val cy = size.height * (0.4f - (dragTiltX / 44f))
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (dragTiltX != 0f || dragTiltY != 0f) 0.28f else 0.10f),
                                        Color.Transparent,
                                    ),
                                    center = Offset(cx, cy),
                                    radius = size.width * 0.85f,
                                ),
                            )
                        }
                    }
                }
            }

            Text(
                text = "اسحب البطاقة لتدويرها ثلاثي الأبعاد",
                style = MaterialTheme.typography.labelSmall,
                color = MutedMist,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                CardRarityPill(def.rarity)
                ElementBadge(def.element)
            }

            Text(
                text = "\"${def.description}\"",
                style = MaterialTheme.typography.bodyMedium,
                color = AntiqueParchment,
                textAlign = TextAlign.Center,
            )

            // Stats & Ability Panel
            FantasyPanelCard(borderColor = def.rarity.color.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        DetailMetric("التكلفة", def.cost.toString(), CelestialCyan)
                        DetailMetric("الهجوم", card.attack.toString(), Color(0xFFFF7A59))
                        DetailMetric("الصحة", card.health.toString(), EmeraldVital)
                        DetailMetric("القوة", card.power.toString(), RelicGoldBright)
                    }
                    Text("القدرة: ${def.ability.title}", style = MaterialTheme.typography.titleSmall, color = RelicGoldBright)
                    Text(def.abilitySummary(card.level, card.evolution), style = MaterialTheme.typography.bodySmall, color = AntiqueParchment)
                    Text("الأفضلية العنصرية: قوية ضد ${def.element.beatsLabel()} (+25% ضرر)", style = MaterialTheme.typography.bodySmall, color = def.element.accent)
                }
            }

            if (card.owned) {
                // Upgrade / Evolution / Merge Actions
                FantasyPanelCard(borderColor = RelicGold.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("المستوى ${card.level}/${def.rarity.maxLevel} · التطور ★${card.evolution}/${def.rarity.maxEvolution}", style = MaterialTheme.typography.labelLarge, color = RelicGoldBright)
                        Text("الشظايا: ${card.fragments} · النسخ المسحوبة: ${card.copiesPulled}", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                        GildedActionButton(
                            text = if (card.level >= def.rarity.maxLevel) "أقصى مستوى" else "ترقية ($upgCoins ذ · $upgFrags شظية)",
                            icon = Icons.Filled.ArrowUpward,
                            enabled = card.level < def.rarity.maxLevel && profile.coins >= upgCoins && card.fragments >= upgFrags,
                            onClick = { onUpgrade(def.id) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "detail_upgrade_button",
                        )
                        GildedActionButton(
                            text = if (card.evolution >= def.rarity.maxEvolution) "أقصى تطور" else "تطوير (م.$evoLvlReq · $evoStones حجر · $evoCoins ذ)",
                            icon = Icons.Filled.Star,
                            enabled = card.evolution < def.rarity.maxEvolution && card.level >= evoLvlReq && profile.evolutionStones >= evoStones && profile.coins >= evoCoins,
                            onClick = { onEvolve(def.id) },
                            accentStart = Color(0xFFFF75A0),
                            accentEnd = ArcaneAmethyst,
                            textColor = AntiqueParchment,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "detail_evolve_button",
                        )
                        if (card.fragments >= 5) {
                            GildedActionButton(
                                text = "دمج 5 شظايا ← غبار سحري",
                                icon = Icons.Filled.AutoAwesome,
                                onClick = { onMergeFragments(def.id) },
                                accentStart = Color(0xFF334155),
                                accentEnd = Color(0xFF1E293B),
                                textColor = CelestialCyan,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            } else {
                // Craft Unowned Card with Arcane Dust!
                FantasyPanelCard(borderColor = ArcaneAmethyst.copy(alpha = 0.7f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("بطاقة غير مكتشفة", style = MaterialTheme.typography.titleMedium, color = ArcaneAmethyst)
                        Text("احصل عليها من صناديق الكنوز أو اصنعها بالغبار السحري (${profile.arcaneDust}/${def.rarity.craftDustCost}).", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                        GildedActionButton(
                            text = "صناعة مقابل ${def.rarity.craftDustCost} غبار",
                            icon = Icons.Filled.AutoAwesome,
                            enabled = profile.arcaneDust >= def.rarity.craftDustCost,
                            onClick = { onCraft(def.id) },
                            accentStart = ArcaneAmethyst,
                            accentEnd = Color(0xFF5B21B6),
                            textColor = AntiqueParchment,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun DetailMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedMist)
    }
}
