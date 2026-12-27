package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BattleState
import com.example.data.model.BattleUnit
import com.example.data.model.CardCategory
import com.example.data.model.CardRarity
import com.example.data.model.Element
import com.example.ui.components.CardEmblemArt
import com.example.ui.components.FantasyCardTile
import com.example.ui.components.RulesGuideDialog
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Handcrafted, tactile card-battle arena inspired by Hearthstone, Slay the Spire, and Legends of Runeterra.
 * Features a painted stone & gold tabletop board, flickering corner braziers, portrait health crests
 * with delayed damage-lag ghost bars, glowing mana crystals, carved 3v3 rune lanes, and a real
 * fanned card arc supporting drag-to-play upward with a live glowing targeting curve!
 */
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
    var showRules by remember { mutableStateOf(false) }
    var showRetreatConfirm by remember { mutableStateOf(false) }
    var shakeOffset by remember { mutableFloatStateOf(0f) }
    var impactFlash by remember { mutableFloatStateOf(0f) }

    // Drag-to-play physical gesture state
    var draggingCardId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var hoveredLane by remember { mutableIntStateOf(-1) }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val battlePulse = rememberInfiniteTransition(label = "battle_pulse")
    val unitBobPhase by battlePulse.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "unit_bob",
    )
    val flicker by battlePulse.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(680, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "torch_flicker",
    )
    val ultPulseScale by battlePulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ult_pulse",
    )

    LaunchedEffect(state.shakeTrigger) {
        if (state.shakeTrigger != 0L) {
            impactFlash = 0.50f
            shakeOffset = 11f
            delay(45)
            shakeOffset = -11f
            impactFlash = 0.28f
            delay(45)
            shakeOffset = 6f
            impactFlash = 0.14f
            delay(40)
            shakeOffset = -4f
            delay(35)
            shakeOffset = 0f
            impactFlash = 0f
        }
    }

    LaunchedEffect(state.phaseBannerText) {
        if (state.phaseBannerText != null) {
            delay(2000)
            onDismissPhaseBanner()
        }
    }

    val previewBoard = if (LocalInspectionMode.current) painterResource(R.drawable.img_arena_tabletop) else null
    val activeSelection = draggingCardId != null || state.selectedHandInstanceId != null

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(shakeOffset.roundToInt(), 0) },
    ) {
        val screenW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val screenH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Layer 1: Hand-painted stone & antique gold battle tabletop
        AsyncImage(
            model = R.drawable.img_arena_tabletop,
            contentDescription = "ساحة القتال الحجرية",
            placeholder = previewBoard,
            error = previewBoard,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Soft animated flickering torchlight glows at the 4 corners
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension * 0.42f
            val amber = Color(0xFFFFA726).copy(alpha = 0.14f * flicker)
            drawCircle(Brush.radialGradient(listOf(amber, Color.Transparent), Offset(0f, 0f), r), r, Offset(0f, 0f))
            drawCircle(Brush.radialGradient(listOf(amber, Color.Transparent), Offset(size.width, 0f), r), r, Offset(size.width, 0f))
            drawCircle(Brush.radialGradient(listOf(amber, Color.Transparent), Offset(0f, size.height), r), r, Offset(0f, size.height))
            drawCircle(Brush.radialGradient(listOf(amber, Color.Transparent), Offset(size.width, size.height), r), r, Offset(size.width, size.height))
        }

        // Subtle dark atmospheric wash so cards pop with razor clarity
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianVoid.copy(alpha = 0.56f),
                        0.22f to Color.Transparent,
                        0.66f to ObsidianVoid.copy(alpha = 0.25f),
                        0.86f to ObsidianVoid.copy(alpha = 0.72f),
                        1.0f to ObsidianVoid.copy(alpha = 0.92f),
                    ),
                ),
        )

        // Main Vertical Arena Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // === TOP: Handcrafted Enemy Portrait & Segmented Health Crest ===
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    HeroVitalBar(
                        name = state.config.enemyName + if (state.enemyPhase == 2) " ★2" else "",
                        hp = state.enemyHp,
                        maxHp = state.enemyMaxHp,
                        shield = state.enemyShield,
                        element = state.config.enemyElement,
                        category = if (state.config.bossDefinition != null) CardCategory.ANCIENT_GOD else CardCategory.SHADOW_CREATURE,
                        visualSeed = state.config.bossDefinition?.visualSeed ?: 77,
                        isEnemy = true,
                        intentText = state.enemyIntentLabel,
                        isHit = impactFlash > 0.1f,
                        modifier = Modifier.weight(1f),
                    )
                    // Minimal translucent utility buttons
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SmallHudIcon(Icons.Filled.HelpOutline, "القوانين", CelestialCyan) { showRules = true }
                        SmallHudIcon(Icons.Filled.History, "السجل", MutedMist) { showLog = true }
                        SmallHudIcon(Icons.Filled.Close, "انسحاب", CrimsonBlood) { showRetreatConfirm = true }
                    }
                }
                if (state.enemyBurnTurns > 0 || state.enemyPoisonTurns > 0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(start = 52.dp)) {
                        if (state.enemyBurnTurns > 0) StatusTag("حرق ${state.enemyBurnTurns}", Color(0xFFFF6B35))
                        if (state.enemyPoisonTurns > 0) StatusTag("سم ${state.enemyPoisonTurns}", EmeraldVital)
                    }
                }
            }

            // === CENTER: Carved 3v3 Tabletop Battlefield Lanes ===
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Enemy Units Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (lane in 0..2) {
                        BattleUnitSlot(
                            unit = state.enemyLanes[lane],
                            highlight = false,
                            isHoveredTarget = draggingCardId != null && hoveredLane == lane,
                            bobPhase = unitBobPhase + lane * 0.9f,
                            isEnemy = true,
                            onClick = {
                                if (state.selectedHandInstanceId != null) onPlayCardToLane(lane)
                            },
                            modifier = Modifier.weight(1f).height(118.dp),
                        )
                    }
                }

                // Clean Minimal Arcane Divider (Turn Pill + Pop-in Floating Numbers!)
                Box(
                    modifier = Modifier.fillMaxWidth().height(28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.floatingTexts.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            state.floatingTexts.take(3).forEachIndexed { idx, ft ->
                                val color = when {
                                    ft.isCrit -> RelicGoldBright
                                    ft.isHeal -> EmeraldVital
                                    ft.isShield -> CelestialCyan
                                    ft.isStatus -> ArcaneAmethyst
                                    else -> Color(0xFFFF6B6B)
                                }
                                Text(
                                    text = ft.text,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        shadow = Shadow(Color.Black, Offset(0f, 2f), 8f),
                                    ),
                                    color = color,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.graphicsLayer {
                                        translationY = -(sin(unitBobPhase + idx) * 2.5f)
                                    },
                                )
                            }
                        }
                    } else {
                        Text(
                            text = when {
                                draggingCardId != null -> "أفلت البطاقة على المسار المضيء"
                                state.selectedHandInstanceId != null -> "اختر مساراً أو اسحب للأعلى"
                                state.cardsPlayedThisTurn > 0 -> "كومبو ×${state.cardsPlayedThisTurn} · الدور ${state.turnNumber}"
                                else -> "الدور ${state.turnNumber}"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                shadow = Shadow(Color.Black, Offset(0f, 2f), 6f),
                            ),
                            color = if (activeSelection) RelicGoldBright else AntiqueParchment.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x990A0E1B))
                                .border(0.8.dp, if (activeSelection) RelicGoldBright else Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 3.dp),
                        )
                    }
                }

                // Player Units Row (Interactive Drop Zones!)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (lane in 0..2) {
                        val isHovered = draggingCardId != null && hoveredLane == lane
                        BattleUnitSlot(
                            unit = state.playerLanes[lane],
                            highlight = activeSelection,
                            isHoveredTarget = isHovered,
                            bobPhase = unitBobPhase + lane * 1.1f + 0.5f,
                            isEnemy = false,
                            onClick = { onPlayCardToLane(lane) },
                            modifier = Modifier
                                .weight(1f)
                                .height(118.dp)
                                .testTag("player_lane_$lane"),
                        )
                    }
                }
            }

            // === BOTTOM: Player Hero Health Crest + Mana Crystals + Fanned Hand + Thumb Controls ===
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Hero Portrait Health Bar + Ultimate Orb + Sculpted End Turn Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeroVitalBar(
                        name = "البطل",
                        hp = state.playerHp,
                        maxHp = state.playerMaxHp,
                        shield = state.playerShield,
                        element = Element.LIGHT,
                        category = CardCategory.WARRIOR,
                        visualSeed = 3,
                        isEnemy = false,
                        intentText = null,
                        isHit = false,
                        ultimatePercent = state.playerUltimate,
                        modifier = Modifier.weight(1f),
                    )

                    // Ultimate Orb Button
                    val ultReady = state.playerUltimate >= 100
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .scale(if (ultReady) ultPulseScale else 1f)
                            .shadow(if (ultReady) 10.dp else 2.dp, CircleShape, ambientColor = ArcaneAmethyst, spotColor = Color(0xFFFF4D8D))
                            .clip(CircleShape)
                            .background(
                                if (ultReady) Brush.radialGradient(listOf(Color(0xFFFF75A0), ArcaneAmethyst, Color(0xFF3B0764)))
                                else Brush.radialGradient(listOf(Color(0xFF28324B), Color(0xFF0F1629))),
                            )
                            .border(2.dp, if (ultReady) RelicGoldBright else Color(0xFF475569), CircleShape)
                            .clickable(enabled = ultReady && state.isPlayerTurn, onClick = onActivateUltimate)
                            .testTag("battle_ultimate_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "القدرة الخارقة",
                                tint = if (ultReady) Color.White else MutedMist,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (ultReady) "!" else "${state.playerUltimate}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                color = if (ultReady) RelicGoldBright else MutedMist,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    // Sculpted End Turn Pill
                    val turnReady = state.isPlayerTurn && !state.isAnimating
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (turnReady) Brush.verticalGradient(listOf(Color(0xFFFFE98A), Color(0xFFEAA61A), Color(0xFFB56508)))
                                else Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B))),
                            )
                            .border(1.8.dp, if (turnReady) Color.White.copy(alpha = 0.85f) else Color(0xFF475569), RoundedCornerShape(50))
                            .clickable(enabled = turnReady, onClick = onEndTurn)
                            .padding(horizontal = 14.dp)
                            .testTag("battle_end_turn_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (state.isAnimating) "..." else "إنهاء الدور",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (turnReady) Color(0xFF1A0F03) else MutedMist,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                // Glowing Hearthstone-style Energy Crystals Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = "طاقة", tint = CelestialCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    val totalCrystals = state.maxEnergy.coerceIn(1, 8)
                    for (i in 0 until totalCrystals) {
                        val lit = i < state.energy
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (lit) 16.dp else 13.dp)
                                .graphicsLayer { rotationZ = 45f }
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (lit) Brush.radialGradient(listOf(Color.White, CelestialCyan, Color(0xFF0284C7)))
                                    else Brush.radialGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))),
                                )
                                .border(
                                    width = if (lit) 1.4.dp else 1.dp,
                                    color = if (lit) Color.White else Color(0xFF475569),
                                    shape = RoundedCornerShape(3.dp),
                                ),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${state.energy}/${state.maxEnergy}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CelestialCyan,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                // === TRUE FANNED CARD ARC WITH DRAG-TO-PLAY UPWARD! ===
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    val count = state.hand.size
                    val cardW = 94.dp
                    val stepDp = when {
                        count <= 3 -> 96.dp
                        count == 4 -> 78.dp
                        else -> 64.dp
                    }

                    state.hand.forEachIndexed { idx, hc ->
                        val isSelected = state.selectedHandInstanceId == hc.instanceId
                        val isDragging = draggingCardId == hc.instanceId
                        val affordable = state.energy >= hc.definition.cost
                        val centerOffset = idx - (count - 1) / 2f
                        val fanAngle = if (isDragging || isSelected) 0f else centerOffset * 6.5f
                        val arcDropDp = if (isDragging) 0.dp else if (isSelected) (-24).dp else (abs(centerOffset) * abs(centerOffset) * 5.5f).dp
                        val baseX = (centerOffset * stepDp.value).dp

                        // Apply smooth visual spread in RTL
                        val signedX = if (isRtl) -baseX else baseX

                        Box(
                            modifier = Modifier
                                .offset(x = signedX, y = arcDropDp)
                                .zIndex(if (isDragging) 50f else if (isSelected) 20f else idx.toFloat())
                                .graphicsLayer {
                                    if (isDragging) {
                                        translationX = dragOffset.x
                                        translationY = dragOffset.y
                                        scaleX = 1.18f
                                        scaleY = 1.18f
                                        rotationZ = (dragOffset.x * 0.025f).coerceIn(-12f, 12f)
                                    } else {
                                        rotationZ = fanAngle
                                        val s = if (isSelected) 1.12f else 1f
                                        scaleX = s
                                        scaleY = s
                                    }
                                }
                                .width(cardW)
                                .height(134.dp)
                                .pointerInput(hc.instanceId, affordable, state.isPlayerTurn, state.isAnimating, isRtl) {
                                    if (affordable && state.isPlayerTurn && !state.isAnimating) {
                                        detectDragGestures(
                                            onDragStart = {
                                                draggingCardId = hc.instanceId
                                                dragOffset = Offset.Zero
                                                hoveredLane = 1
                                                onSelectCard(hc.instanceId)
                                            },
                                            onDragCancel = {
                                                draggingCardId = null
                                                dragOffset = Offset.Zero
                                                hoveredLane = -1
                                            },
                                            onDragEnd = {
                                                val draggedHigh = dragOffset.y < -110f
                                                val targetLane = hoveredLane.coerceIn(0, 2)
                                                draggingCardId = null
                                                dragOffset = Offset.Zero
                                                hoveredLane = -1
                                                if (draggedHigh) {
                                                    onPlayCardToLane(targetLane)
                                                }
                                            },
                                            onDrag = { change, amount ->
                                                change.consume()
                                                // Compensate horizontal drag delta when Compose mirrors RTL offset coordinates
                                                dragOffset += Offset(amount.x, amount.y)
                                                // Map card horizontal screen position to lane 0, 1, or 2
                                                val approxCardX = (screenW / 2f) + (if (isRtl) -signedX.toPx() else signedX.toPx()) + dragOffset.x
                                                val visualFraction = (approxCardX / screenW).coerceIn(0f, 0.999f)
                                                hoveredLane = if (isRtl) {
                                                    2 - (visualFraction * 3f).toInt().coerceIn(0, 2)
                                                } else {
                                                    (visualFraction * 3f).toInt().coerceIn(0, 2)
                                                }
                                            },
                                        )
                                    }
                                }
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
                                selected = isSelected || isDragging,
                                compact = true,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }

        // Dynamic Glowing Targeting Curve Arrow while dragging a card upward!
        if (draggingCardId != null && dragOffset.y < -45f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val start = Offset(size.width / 2f, size.height - 90.dp.toPx())
                val visualSlot = if (isRtl) (2 - hoveredLane.coerceIn(0, 2)) else hoveredLane.coerceIn(0, 2)
                val targetX = size.width * ((visualSlot + 0.5f) / 3f)
                val targetY = size.height * 0.54f
                val end = Offset(targetX, targetY)
                val ctrl = Offset((start.x + end.x) / 2f, minOf(start.y, end.y) - 65.dp.toPx())

                val arrowPath = Path().apply {
                    moveTo(start.x, start.y)
                    quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
                }
                drawPath(
                    path = arrowPath,
                    color = CelestialCyan.copy(alpha = 0.35f),
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
                )
                drawPath(
                    path = arrowPath,
                    color = RelicGoldBright,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                )
                drawCircle(RelicGoldBright, radius = 12.dp.toPx(), center = end)
                drawCircle(Color.White, radius = 6.dp.toPx(), center = end)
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
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, CrimsonBlood.copy(alpha = 0.94f), Color.Transparent)))
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.phaseBannerText.orEmpty(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = RelicGoldBright,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Dramatic Impact Flash
        if (impactFlash > 0f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(RelicGoldBright.copy(alpha = impactFlash * 0.45f), CrimsonBlood.copy(alpha = impactFlash * 0.35f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.42f),
                        radius = size.maxDimension * 0.65f,
                    ),
                )
            }
        }
    }

    if (showRules) {
        RulesGuideDialog(onDismiss = { showRules = false })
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

/**
 * Handcrafted RPG Hero / Boss Portrait Health Bar featuring:
 * - Overlapping painted portrait medallion
 * - Beveled health bar with delayed white/gold damage-lag ghost bar
 * - Shield aura crest when shield > 0
 * - Enemy intent pill
 */
@Composable
private fun HeroVitalBar(
    name: String,
    hp: Int,
    maxHp: Int,
    shield: Int,
    element: Element,
    category: CardCategory,
    visualSeed: Int,
    isEnemy: Boolean,
    intentText: String?,
    isHit: Boolean,
    modifier: Modifier = Modifier,
    ultimatePercent: Int = 0,
) {
    val targetFraction = (hp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val hpFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(220),
        label = "hp_real",
    )
    // Delayed trailing white/amber ghost bar when taking damage — pure AAA feel!
    val lagFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 720, delayMillis = 120),
        label = "hp_lag",
    )

    val barColorStart = if (isEnemy) Color(0xFFFF6B4A) else Color(0xFF4ADE80)
    val barColorEnd = if (isEnemy) CrimsonBlood else Color(0xFF047857)
    val ringColor = when {
        isHit -> Color.White
        !isEnemy && ultimatePercent >= 100 -> Color(0xFFFF75A0)
        isEnemy -> element.color
        else -> RelicGoldBright
    }

    Box(modifier = modifier.height(54.dp), contentAlignment = Alignment.CenterStart) {
        // Horizontal Beveled Health Track sitting behind the portrait edge
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 26.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        shadow = Shadow(Color.Black, Offset(0f, 2f), 6f),
                    ),
                    fontSize = 12.sp,
                    color = AntiqueParchment,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (!intentText.isNullOrBlank()) {
                    Text(
                        text = intentText,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = Color(0xFFFFD166),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xB31F120A))
                            .border(0.8.dp, Color(0xFFFFB142).copy(alpha = 0.7f), RoundedCornerShape(50))
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }

            // Thick glossy HP bar with ghost damage lag!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .shadow(4.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xE60B0E18))
                    .border(1.4.dp, ringColor.copy(alpha = 0.85f), RoundedCornerShape(50)),
            ) {
                // Delayed white/gold ghost bar
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(lagFraction)
                        .background(Color(0xFFFDE047).copy(alpha = 0.8f)),
                )
                // Active HP fill
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(hpFraction)
                        .background(Brush.horizontalGradient(listOf(barColorEnd, barColorStart))),
                )
                // Gloss top highlight
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .align(Alignment.TopCenter)
                        .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.30f), Color.Transparent))),
                )
                // Numeric HP readout centered clearly
                Text(
                    text = "$hp / $maxHp",
                    style = MaterialTheme.typography.labelMedium.copy(
                        shadow = Shadow(Color.Black, Offset(0f, 1f), 4f),
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }

        // Overlapping Circular Painted Portrait Medallion
        Box(modifier = Modifier.size(50.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .border(2.5.dp, ringColor, CircleShape)
                    .background(ObsidianVoid),
            ) {
                CardEmblemArt(
                    category = category,
                    element = element,
                    rarity = if (isEnemy) CardRarity.MYTHIC else CardRarity.LEGENDARY,
                    visualSeed = visualSeed,
                    animateAura = false,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (shield > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = 2.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(CelestialCyan, Color(0xFF0369A1))))
                        .border(1.4.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = shield.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallHudIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, modifier = Modifier.size(38.dp)) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xA60B1020))
                .border(1.dp, tint.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun BattleUnitSlot(
    unit: BattleUnit?,
    highlight: Boolean,
    isHoveredTarget: Boolean,
    bobPhase: Float,
    isEnemy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        isHoveredTarget -> RelicGoldBright
        highlight -> CelestialCyan
        unit != null -> unit.rarity.color
        else -> RelicGold.copy(alpha = 0.32f)
    }
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .graphicsLayer {
                if (unit != null) {
                    translationY = sin(bobPhase) * (if (isEnemy) -3.5f else 3.5f)
                }
                val s = if (isHoveredTarget) 1.06f else 1f
                scaleX = s
                scaleY = s
            }
            .clip(shape)
            .background(
                when {
                    unit != null -> Color(0xFF0E1426).copy(alpha = 0.90f)
                    isHoveredTarget -> RelicGoldBright.copy(alpha = 0.24f)
                    highlight -> CelestialCyan.copy(alpha = 0.14f)
                    else -> Color(0x55080C18)
                },
            )
            .border(
                width = if (isHoveredTarget) 3.dp else if (highlight) 2.dp else 1.2.dp,
                color = borderColor,
                shape = shape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (unit == null) {
            if (highlight || isHoveredTarget) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = "إنزال",
                    tint = if (isHoveredTarget) RelicGoldBright else CelestialCyan.copy(alpha = 0.8f),
                    modifier = Modifier.size(28.dp),
                )
            } else {
                // Carved stone rune diamond for empty lane slot
                Canvas(modifier = Modifier.size(26.dp)) {
                    val p = Path().apply {
                        moveTo(size.width / 2f, 0f)
                        lineTo(size.width, size.height / 2f)
                        lineTo(size.width / 2f, size.height)
                        lineTo(0f, size.height / 2f)
                        close()
                    }
                    drawPath(p, RelicGold.copy(alpha = 0.24f), style = Stroke(1.4.dp.toPx()))
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                CardEmblemArt(
                    category = unit.category,
                    element = unit.element,
                    rarity = unit.rarity,
                    visualSeed = unit.visualSeed,
                    modifier = Modifier.fillMaxSize(),
                    animateAura = false,
                )
                // Sleek top dark name gradient
                Text(
                    text = unit.name,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.5.sp,
                    color = AntiqueParchment,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color(0xD90A0E1B), Color.Transparent)))
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                )
                if (unit.stunnedTurns > 0) {
                    StatusTag("شلل", CelestialCyan, modifier = Modifier.align(Alignment.CenterStart).padding(3.dp))
                } else if (unit.burnTurns > 0) {
                    StatusTag("حرق", Color(0xFFFF6B35), modifier = Modifier.align(Alignment.CenterStart).padding(3.dp))
                } else if (unit.poisonTurns > 0) {
                    StatusTag("سم", EmeraldVital, modifier = Modifier.align(Alignment.CenterStart).padding(3.dp))
                }
                if (unit.shield > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 3.dp)
                            .clip(CircleShape)
                            .background(Color(0xE60284C7))
                            .border(1.dp, Color.White, CircleShape)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    ) {
                        Text("+${unit.shield}", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Bold Attack & Health corner circles matching redesigned TCG cards!
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    UnitStatDot(unit.attack.toString(), Color(0xFFEA580C), Color(0xFFFFB74D), Icons.Filled.FlashOn)
                    UnitStatDot(unit.currentHp.toString(), Color(0xFF16A34A), Color(0xFF86EFAC), Icons.Filled.Favorite)
                }
            }
        }
    }
}

@Composable
private fun UnitStatDot(
    value: String,
    bgColor: Color,
    rimColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(bgColor, Color(0xFF0A0D18))))
            .border(1.5.dp, rimColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = rimColor.copy(alpha = 0.25f), modifier = Modifier.size(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun StatusTag(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontSize = 8.sp,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.85f))
            .border(0.8.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 5.dp, vertical = 1.dp),
    )
}
