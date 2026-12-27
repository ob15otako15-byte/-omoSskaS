package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AbilityType
import com.example.data.model.CardCategory
import com.example.data.model.CardDefinition
import com.example.data.model.CardRarity
import com.example.data.model.Element
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Maps every CardCategory to a rich pre-bundled fantasy character illustration.
 */
@DrawableRes
fun categoryPortraitRes(category: CardCategory): Int = when (category) {
    CardCategory.DRAGON, CardCategory.BEAST -> R.drawable.img_char_dragon
    CardCategory.WARRIOR, CardCategory.GUARDIAN, CardCategory.LEGENDARY_HERO -> R.drawable.img_char_warrior
    CardCategory.MAGE, CardCategory.ELEMENTAL -> R.drawable.img_char_mage
    CardCategory.ASSASSIN, CardCategory.SHADOW_CREATURE -> R.drawable.img_char_assassin
    CardCategory.ANCIENT_GOD -> R.drawable.img_char_ancient_god
}

fun abilityIconFor(ability: AbilityType): ImageVector = when (ability) {
    AbilityType.STRIKE -> Icons.Filled.FlashOn
    AbilityType.SHIELD_WALL -> Icons.Filled.Shield
    AbilityType.HEAL_PULSE -> Icons.Filled.Favorite
    AbilityType.BURN_AURA -> Icons.Filled.LocalFireDepartment
    AbilityType.POISON_FANG -> Icons.Filled.Science
    AbilityType.FROST_STUN -> Icons.Filled.AcUnit
    AbilityType.CRIT_EDGE -> Icons.Filled.Star
    AbilityType.LIFESTEAL -> Icons.Filled.WaterDrop
    AbilityType.CLEAVE -> Icons.Filled.Whatshot
    AbilityType.ENERGY_SURGE -> Icons.Filled.Bolt
    AbilityType.COMBO_BLADE -> Icons.Filled.AutoAwesome
    AbilityType.WAR_CRY -> Icons.Filled.Whatshot
    AbilityType.VOID_EXECUTE -> Icons.Filled.GppBad
    AbilityType.WARD_BREAK -> Icons.Filled.GppBad
    AbilityType.CATACLYSM -> Icons.Filled.AutoAwesome
}

private fun isMirroredCategory(category: CardCategory): Boolean = when (category) {
    CardCategory.BEAST, CardCategory.GUARDIAN, CardCategory.ELEMENTAL, CardCategory.SHADOW_CREATURE -> true
    else -> false
}

/**
 * Renders illustrated 2.5D character art layered with elemental rim lighting,
 * animated breathing motion, holographic foil shimmer, and orbiting arcane runes.
 */
@Composable
fun CardEmblemArt(
    category: CardCategory,
    element: Element,
    rarity: CardRarity,
    visualSeed: Int,
    modifier: Modifier = Modifier,
    animateAura: Boolean = rarity.tier >= 5,
    contentDescription: String? = null,
) {
    val phase = if (animateAura) {
        val transition = rememberInfiniteTransition(label = "card_aura")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
            label = "aura_phase",
        )
        p
    } else 0.3f

    val breatheScale = if (animateAura) {
        1.07f + 0.035f * sin(phase * 2.0 * PI).toFloat()
    } else {
        1.05f + (visualSeed.mod(5)) * 0.015f
    }

    val mirror = isMirroredCategory(category) || (visualSeed.mod(4) == 3 && category != CardCategory.ANCIENT_GOD)
    val portraitRes = categoryPortraitRes(category)
    val previewPainter = if (LocalInspectionMode.current) painterResource(portraitRes) else null

    Box(modifier = modifier.clip(RoundedCornerShape(6.dp))) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(element.color.copy(alpha = 0.55f), ObsidianVoid, rarity.color.copy(alpha = 0.38f)),
                    ),
                ),
        )

        AsyncImage(
            model = portraitRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alignment = when (visualSeed.mod(3)) {
                0 -> Alignment.TopCenter
                1 -> Alignment.Center
                else -> Alignment.BottomCenter
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (mirror) -breatheScale else breatheScale
                    scaleY = breatheScale
                    if (animateAura) {
                        translationY = sin(phase * 2.0 * PI).toFloat() * 3f
                    }
                },
        )

        // Elemental rim-lighting vignette for vivid pop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            element.color.copy(alpha = 0.22f),
                            Color.Transparent,
                            Color.Transparent,
                            ObsidianVoid.copy(alpha = 0.42f),
                            rarity.color.copy(alpha = 0.28f),
                        ),
                    ),
                ),
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.44f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(element.accent.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(cx, cy * 0.65f),
                    radius = r * 1.55f,
                ),
                center = Offset(cx, cy * 0.65f),
                radius = r * 1.55f,
            )

            if (rarity.tier >= 4) {
                drawCircle(
                    color = rarity.borderGlow.copy(alpha = 0.30f + 0.16f * sin(phase * 2 * PI).toFloat()),
                    radius = r * 0.90f,
                    center = Offset(cx, cy * 0.85f),
                    style = Stroke(width = 1.6.dp.toPx()),
                )
                if (rarity.tier >= 6) {
                    val orbs = if (rarity == CardRarity.ANCIENT) 6 else 4
                    for (i in 0 until orbs) {
                        val ang = (phase * 2 * PI) + (i * 2 * PI / orbs)
                        val ox = cx + cos(ang).toFloat() * r * 0.90f
                        val oy = cy * 0.85f + sin(ang).toFloat() * r * 0.90f
                        drawCircle(
                            color = if (i % 2 == 0) rarity.color else element.accent,
                            radius = 2.6.dp.toPx(),
                            center = Offset(ox, oy),
                        )
                    }
                }
            }

            val particleCount = if (animateAura) 10 + rarity.tier * 2 else 4 + rarity.tier
            for (i in 0 until particleCount) {
                val s = visualSeed * 17 + i * 31
                val px = ((s.mod(97) + 97).mod(97) / 97f) * w
                val pyBase = (((s * 3).mod(89) + 89).mod(89) / 89f) * h
                val py = if (animateAura) (pyBase - phase * h * 0.42f + h) % h else pyBase
                drawCircle(
                    color = if (i % 2 == 0) element.accent.copy(alpha = 0.78f) else rarity.borderGlow.copy(alpha = 0.65f),
                    radius = (1.1f + (i % 3) * 0.7f).dp.toPx(),
                    center = Offset(px, py),
                )
            }

            if (animateAura && rarity.tier >= 3) {
                val sweep = (phase * 1.8f - 0.4f) * (w + h)
                val band = w * 0.28f
                val path = Path().apply {
                    moveTo(sweep - band, 0f)
                    lineTo(sweep, 0f)
                    lineTo(sweep - h * 0.65f, h)
                    lineTo(sweep - h * 0.65f - band, h)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.16f + (rarity.tier * 0.02f)),
                            rarity.borderGlow.copy(alpha = 0.18f),
                            Color.Transparent,
                        ),
                        start = Offset(sweep - band, 0f),
                        end = Offset(sweep, h * 0.4f),
                    ),
                )
            }
        }
    }
}

/**
 * High-impact ornate TCG card frame featuring:
 * - Thick double-bordered patterned frame colored by rarity & element
 * - Carved geometric corner filigree inspired by classic fantasy TCGs
 * - Full-bleed high-contrast hero art
 * - Top title ribbon plate & gold star row (non-compact)
 * - Bold overflowing corner medallions: Cost (cyan), Element (gem), Attack (crimson), Health (emerald)
 * - Optional recessed Ability Icon + Effect Box (`showAbilityStrip = true`) for Detail & Enlarged Reveal
 */
@Composable
fun FantasyCardTile(
    card: CardDefinition,
    attack: Int,
    health: Int,
    level: Int = 1,
    evolution: Int = 0,
    owned: Boolean = true,
    selected: Boolean = false,
    compact: Boolean = false,
    showAbilityStrip: Boolean = false,
    animateShimmer: Boolean = owned && card.rarity.tier >= 5 && !compact,
    modifier: Modifier = Modifier,
) {
    val framePrimary = when {
        selected -> Color(0xFFFDE047)
        !owned -> Color(0xFF334155)
        else -> card.rarity.color
    }
    val frameAccent = when {
        selected -> Color.White
        !owned -> Color(0xFF475569)
        else -> card.element.color
    }
    val outerCorner = if (compact) 11.dp else if (showAbilityStrip) 18.dp else 14.dp
    val shape = RoundedCornerShape(outerCorner)
    val badgeOverflow = if (compact) 3.dp else if (showAbilityStrip) 7.dp else 4.dp

    val glowAlpha = if (animateShimmer) {
        val transition = rememberInfiniteTransition(label = "border_glow")
        val a by transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.62f,
            animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "glow_alpha",
        )
        a
    } else 0.28f

    Box(
        modifier = modifier
            .then(
                if (owned && card.rarity.tier >= 4) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = card.rarity.borderGlow.copy(alpha = glowAlpha),
                            topLeft = Offset(-3.dp.toPx(), -3.dp.toPx()),
                            size = Size(size.width + 6.dp.toPx(), size.height + 6.dp.toPx()),
                            cornerRadius = CornerRadius(outerCorner.toPx() + 3.dp.toPx()),
                        )
                    }
                } else Modifier,
            ),
    ) {
        // Card Body with ornate double frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(badgeOverflow)
                .shadow(elevation = if (showAbilityStrip) 12.dp else 4.dp, shape = shape)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            framePrimary.copy(alpha = 0.92f),
                            frameAccent.copy(alpha = 0.58f),
                            framePrimary.copy(alpha = 0.88f),
                        ),
                    ),
                )
                .border(
                    width = if (selected) 2.5.dp else if (showAbilityStrip) 2.dp else 1.5.dp,
                    color = if (selected) Color.White else Color(0xFF0A0D18),
                    shape = shape,
                ),
        ) {
            // Carved geometric filigree frame pattern on Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val inset = if (compact) 2.dp.toPx() else 3.5.dp.toPx()
                val notch = if (compact) 5.dp.toPx() else 9.dp.toPx()
                // Inner golden/dark bevel line
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2, size.height - inset * 2),
                    cornerRadius = CornerRadius((outerCorner.toPx() - inset).coerceAtLeast(4f)),
                    style = Stroke(width = 1.dp.toPx()),
                )
                // Geometric corner brackets (classic fantasy TCG border motif)
                val bracketColor = Color(0xFF0B0F1C).copy(alpha = 0.55f)
                val bw = if (compact) 1.5.dp.toPx() else 2.2.dp.toPx()
                drawLine(bracketColor, Offset(notch, inset), Offset(size.width - notch, inset), strokeWidth = bw)
                drawLine(bracketColor, Offset(notch, size.height - inset), Offset(size.width - notch, size.height - inset), strokeWidth = bw)
                if (!compact) {
                    val step = size.height / 7f
                    for (i in 1..6) {
                        val y = i * step
                        drawLine(bracketColor, Offset(0f, y), Offset(inset + 2.dp.toPx(), y), strokeWidth = bw)
                        drawLine(bracketColor, Offset(size.width - inset - 2.dp.toPx(), y), Offset(size.width, y), strokeWidth = bw)
                    }
                }
            }

            // Inner artwork & text panel inset inside thick ornate border
            val frameThickness = if (compact) 2.5.dp else if (showAbilityStrip) 6.dp else 4.dp
            val innerShape = RoundedCornerShape((outerCorner - 3.dp).coerceAtLeast(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(frameThickness)
                    .clip(innerShape)
                    .background(ObsidianVoid)
                    .border(1.dp, Color(0xFF0A0D18), innerShape),
            ) {
                // Layer 1: Full-bleed character art occupying maximum visual real estate!
                CardEmblemArt(
                    category = card.category,
                    element = card.element,
                    rarity = card.rarity,
                    visualSeed = card.visualSeed,
                    modifier = Modifier.fillMaxSize(),
                    animateAura = animateShimmer,
                    contentDescription = card.name,
                )

                if (!owned) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.62f)),
                    )
                }

                // Layer 2: Top Title Ribbon Plate (non-compact cards)
                if (!compact) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(
                                top = if (showAbilityStrip) 6.dp else 3.dp,
                                start = if (showAbilityStrip) 28.dp else 18.dp,
                                end = if (showAbilityStrip) 28.dp else 18.dp,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(if (showAbilityStrip) 8.dp else 5.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xE80A0E1B),
                                            Color(0xF51A223B),
                                            Color(0xE80A0E1B),
                                        ),
                                    ),
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (owned) framePrimary.copy(alpha = 0.9f) else Color(0xFF475569),
                                    shape = RoundedCornerShape(if (showAbilityStrip) 8.dp else 5.dp),
                                )
                                .padding(horizontal = 4.dp, vertical = if (showAbilityStrip) 3.dp else 1.5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = card.name,
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = if (showAbilityStrip) 12.sp else 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (owned) AntiqueParchment else Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }

                        // Rarity / Evolution gold stars row directly under title banner
                        val starsToShow = if (evolution > 0) evolution.coerceAtMost(5) else if (showAbilityStrip) card.rarity.tier.coerceAtMost(5) else 0
                        if (starsToShow > 0) {
                            Row(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                horizontalArrangement = Arrangement.spacedBy(1.dp),
                            ) {
                                repeat(starsToShow) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = if (evolution > 0) RelicGoldBright else card.rarity.color,
                                        modifier = Modifier.size(if (showAbilityStrip) 11.dp else 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Layer 3: Bottom Plate (Name for compact, or Ability Card Box for detail/enlarged)
                if (showAbilityStrip) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0xEE0B1020),
                                        Color(0xFF0A0E1C),
                                    ),
                                ),
                            )
                            .padding(start = 10.dp, end = 10.dp, top = 16.dp, bottom = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        // Category & Rarity micro pill
                        Text(
                            text = "${card.rarity.displayName} · ${card.category.shortCode} · م.$level",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = card.rarity.color,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        // Recessed Ability Box with icon + short description
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xE0141C32))
                                .border(1.dp, card.element.color.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 7.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(card.element.color.copy(alpha = 0.25f))
                                    .border(1.dp, card.element.accent, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = abilityIconFor(card.ability),
                                    contentDescription = card.ability.title,
                                    tint = card.element.accent,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = card.ability.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = RelicGoldBright,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                Text(
                                    text = card.abilitySummary(level, evolution),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.5.sp,
                                    color = AntiqueParchment,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 11.sp,
                                )
                            }
                        }
                    }
                } else {
                    // Sleek semi-transparent bottom strip so full-bleed art shines through!
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0xCC090D1A), Color(0xF2080B16)),
                                ),
                            )
                            .padding(
                                start = if (compact) 12.dp else 18.dp,
                                end = if (compact) 12.dp else 18.dp,
                                top = 12.dp,
                                bottom = if (compact) 3.dp else 4.dp,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (compact) {
                            Text(
                                text = card.name,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (owned) AntiqueParchment else Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = abilityIconFor(card.ability),
                                    contentDescription = null,
                                    tint = card.element.accent,
                                    modifier = Modifier.size(10.dp),
                                )
                                Text(
                                    text = "${card.rarity.displayName} · م.$level",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.sp,
                                    color = card.rarity.color,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // === FRAME-BREAKING CORNER MEDALLIONS ===
        val costSize = if (compact) 21.dp else if (showAbilityStrip) 38.dp else 26.dp
        val statSize = if (compact) 22.dp else if (showAbilityStrip) 40.dp else 28.dp
        val elemSize = if (compact) 16.dp else if (showAbilityStrip) 30.dp else 21.dp

        // Top-Start: Glowing Energy Cost Gem (Cyan)
        CornerMedallion(
            value = card.cost.toString(),
            outerColor = CelestialCyan,
            innerStart = Color(0xFF0284C7),
            innerEnd = Color(0xFF061B33),
            textColor = Color.White,
            size = costSize,
            fontSizeSp = if (compact) 10f else if (showAbilityStrip) 18f else 12f,
            modifier = Modifier.align(Alignment.TopStart),
        )

        // Top-End: Element Jewel Emblem
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(elemSize)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.85f), card.element.accent, card.element.color),
                    ),
                )
                .border(1.8.dp, Color(0xFF090D18), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!compact) {
                Icon(
                    imageVector = abilityIconFor(card.ability),
                    contentDescription = card.element.displayName,
                    tint = Color(0xFF0B0F1C),
                    modifier = Modifier.size(if (showAbilityStrip) 16.dp else 11.dp),
                )
            }
        }

        // Bottom-Start: Bold Attack Medallion (Crimson / Orange)
        CornerMedallion(
            value = attack.toString(),
            outerColor = Color(0xFFFFB74D),
            innerStart = Color(0xFFEA580C),
            innerEnd = Color(0xFF7C1D1D),
            textColor = Color.White,
            size = statSize,
            fontSizeSp = if (compact) 9.5f else if (showAbilityStrip) 16f else 11.5f,
            icon = if (showAbilityStrip) Icons.Filled.FlashOn else null,
            modifier = Modifier.align(Alignment.BottomStart),
        )

        // Bottom-End: Bold Health Medallion (Emerald Green)
        CornerMedallion(
            value = health.toString(),
            outerColor = Color(0xFF86EFAC),
            innerStart = Color(0xFF16A34A),
            innerEnd = Color(0xFF064E3B),
            textColor = Color.White,
            size = statSize,
            fontSizeSp = if (compact) 9.5f else if (showAbilityStrip) 16f else 11.5f,
            icon = if (showAbilityStrip) Icons.Filled.Favorite else null,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
    }
}

@Composable
private fun CornerMedallion(
    value: String,
    outerColor: Color,
    innerStart: Color,
    innerEnd: Color,
    textColor: Color,
    size: Dp,
    fontSizeSp: Float,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(innerStart, innerEnd)))
            .border(1.8.dp, outerColor, CircleShape)
            .border(0.9.dp, Color(0xAA0A0D18), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = outerColor.copy(alpha = 0.28f),
                modifier = Modifier.size(size * 0.62f),
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontSize = fontSizeSp.sp,
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Numbered binder placeholder slot shown for undiscovered cards in the Collector Album,
 * creating the satisfying numbered-slot progression loop.
 */
@Composable
fun BinderEmptySlot(
    slotNumber: Int,
    cardName: String,
    rarity: CardRarity,
    elementColor: Color,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF141C2E), Color(0xFF0B1120)),
                ),
            )
            .border(1.2.dp, elementColor.copy(alpha = 0.35f), shape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            drawRoundRect(
                color = rarity.color.copy(alpha = 0.28f),
                cornerRadius = CornerRadius(8.dp.toPx()),
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(rarity.color.copy(alpha = 0.7f)),
                )
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "غير مكتشفة",
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(13.dp),
                )
            }

            Text(
                text = "$slotNumber",
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF475569),
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = cardName,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.sp,
                    color = Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = rarity.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 7.5.sp,
                    color = rarity.color.copy(alpha = 0.75f),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Ornate gilded card back shown before 3D card-flip reveals in Treasure Chests.
 */
@Composable
fun CardBackTile(
    accentColor: Color = RelicGold,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.radialGradient(listOf(Color(0xFF281D45), Color(0xFF0E1325), Color(0xFF070A14))),
            )
            .border(2.dp, accentColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            drawRoundRect(
                color = accentColor.copy(alpha = 0.45f),
                style = Stroke(width = 1.4.dp.toPx()),
                cornerRadius = CornerRadius(8.dp.toPx()),
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.25f),
                radius = minOf(size.width, size.height) * 0.36f,
                style = Stroke(width = 1.8.dp.toPx()),
            )
        }
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = "ظهر البطاقة",
            tint = accentColor,
            modifier = Modifier.size(30.dp),
        )
    }
}

@Composable
fun CardRarityPill(rarity: CardRarity, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(rarity.color.copy(alpha = 0.22f))
            .border(1.dp, rarity.color.copy(alpha = 0.9f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = rarity.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = rarity.color,
            fontWeight = FontWeight.Bold,
        )
    }
}

/**
 * Bold slanted comic starburst ribbon stamped on newly discovered cards.
 */
@Composable
fun NewCardRibbonBadge(
    text: String = "جديدة!",
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = -10f }
            .shadow(6.dp, RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF10B981), Color(0xFFFDE047)),
                ),
            )
            .border(1.5.dp, Color.White, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0A0F1C),
        )
    }
}
