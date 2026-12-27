package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CardCategory
import com.example.data.model.CardDefinition
import com.example.data.model.CardRarity
import com.example.data.model.Element
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders rich procedural fantasy card artwork unique to every card's
 * category, element, rarity, and visualSeed — with animated borders &
 * shimmering aura effects on Legendary, Mythic, and Ancient tiers!
 */
@Composable
fun CardEmblemArt(
    category: CardCategory,
    element: Element,
    rarity: CardRarity,
    visualSeed: Int,
    modifier: Modifier = Modifier,
    animateAura: Boolean = rarity.tier >= 5,
) {
    val phase = if (animateAura) {
        val transition = rememberInfiniteTransition(label = "card_aura")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
            label = "aura_phase",
        )
        p
    } else 0.3f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.42f

        // Layered atmospheric backdrop driven by element & rarity
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    element.color.copy(alpha = 0.28f + rarity.tier * 0.03f),
                    Color(0xFF0E1324),
                    rarity.color.copy(alpha = 0.22f),
                ),
            ),
        )

        // Subtle seed-rotated radial spotlight
        val spotX = cx + cos((visualSeed * 1.13).toDouble()).toFloat() * w * 0.14f
        val spotY = cy - h * 0.12f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(element.accent.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(spotX, spotY),
                radius = r * 1.55f,
            ),
            center = Offset(spotX, spotY),
            radius = r * 1.55f,
        )

        // Arcane ring behind silhouette for Epic+ cards
        if (rarity.tier >= 4) {
            drawCircle(
                color = rarity.borderGlow.copy(alpha = 0.32f + 0.15f * sin(phase * 2 * PI).toFloat()),
                radius = r * 0.94f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx()),
            )
            // Orbiting glyph pips for Mythic / Ancient
            if (rarity.tier >= 6) {
                val orbs = if (rarity == CardRarity.ANCIENT) 6 else 4
                for (i in 0 until orbs) {
                    val ang = (phase * 2 * PI) + (i * 2 * PI / orbs)
                    val ox = cx + cos(ang).toFloat() * r * 0.94f
                    val oy = cy + sin(ang).toFloat() * r * 0.94f
                    drawCircle(
                        color = if (i % 2 == 0) rarity.color else element.accent,
                        radius = 2.6.dp.toPx(),
                        center = Offset(ox, oy),
                    )
                }
            }
        }

        // Ambient star/ember particles seeded uniquely per card
        val particleCount = 6 + rarity.tier * 2
        for (i in 0 until particleCount) {
            val s = visualSeed * 17 + i * 31
            val px = ((s % 97) / 97f) * w
            val pyBase = (((s * 3) % 89) / 89f) * h
            val py = if (animateAura) (pyBase - phase * h * 0.25f + h) % h else pyBase
            drawCircle(
                color = if (i % 3 == 0) rarity.borderGlow.copy(alpha = 0.65f) else element.accent.copy(alpha = 0.45f),
                radius = (1.2f + (i % 3) * 0.7f).dp.toPx(),
                center = Offset(px, py),
            )
        }

        // Distinctive hero silhouette per CardCategory
        drawCategorySilhouette(
            category = category,
            cx = cx,
            cy = cy,
            r = r,
            primary = element.accent,
            secondary = rarity.color,
            seed = visualSeed,
        )
    }
}

private fun DrawScope.drawCategorySilhouette(
    category: CardCategory,
    cx: Float,
    cy: Float,
    r: Float,
    primary: Color,
    secondary: Color,
    seed: Int,
) {
    val fillBrush = Brush.linearGradient(
        colors = listOf(Color.White.copy(alpha = 0.92f), primary, secondary.copy(alpha = 0.85f)),
        start = Offset(cx - r, cy - r),
        end = Offset(cx + r, cy + r),
    )
    val darkStroke = Color(0xFF0A0D18).copy(alpha = 0.65f)
    when (category) {
        CardCategory.DRAGON -> {
            // Sweeping dragon wings + horned crest
            val wings = Path().apply {
                moveTo(cx, cy - r * 0.1f)
                cubicTo(cx - r * 0.6f, cy - r * 0.85f, cx - r * 1.05f, cy - r * 0.45f, cx - r * 0.95f, cy + r * 0.2f)
                lineTo(cx - r * 0.35f, cy + r * 0.05f)
                lineTo(cx, cy + r * 0.68f)
                lineTo(cx + r * 0.35f, cy + r * 0.05f)
                lineTo(cx + r * 0.95f, cy + r * 0.2f)
                cubicTo(cx + r * 1.05f, cy - r * 0.45f, cx + r * 0.6f, cy - r * 0.85f, cx, cy - r * 0.1f)
                close()
            }
            drawPath(wings, brush = fillBrush)
            drawPath(wings, color = darkStroke, style = Stroke(2f))
            // Head crown diamond
            val crest = Path().apply {
                moveTo(cx, cy - r * 0.72f)
                lineTo(cx + r * 0.22f, cy - r * 0.2f)
                lineTo(cx, cy + r * 0.1f)
                lineTo(cx - r * 0.22f, cy - r * 0.2f)
                close()
            }
            drawPath(crest, color = Color.White.copy(alpha = 0.92f))
        }
        CardCategory.WARRIOR -> {
            // Bold vertical greatsword + flanking wings
            val blade = Path().apply {
                moveTo(cx, cy - r * 0.82f)
                lineTo(cx + r * 0.16f, cy + r * 0.2f)
                lineTo(cx, cy + r * 0.4f)
                lineTo(cx - r * 0.16f, cy + r * 0.2f)
                close()
            }
            drawPath(blade, brush = fillBrush)
            drawPath(blade, color = darkStroke, style = Stroke(2f))
            drawLine(secondary, Offset(cx - r * 0.46f, cy + r * 0.25f), Offset(cx + r * 0.46f, cy + r * 0.25f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(cx, cy + r * 0.25f), Offset(cx, cy + r * 0.72f), strokeWidth = r * 0.13f, cap = StrokeCap.Round)
            drawCircle(primary, radius = r * 0.12f, center = Offset(cx, cy + r * 0.74f))
        }
        CardCategory.GUARDIAN -> {
            // Heavy kite shield with radiant cross
            val shield = Path().apply {
                moveTo(cx, cy - r * 0.75f)
                lineTo(cx + r * 0.68f, cy - r * 0.42f)
                quadraticTo(cx + r * 0.62f, cy + r * 0.35f, cx, cy + r * 0.82f)
                quadraticTo(cx - r * 0.62f, cy + r * 0.35f, cx - r * 0.68f, cy - r * 0.42f)
                close()
            }
            drawPath(shield, brush = fillBrush)
            drawPath(shield, color = darkStroke, style = Stroke(3f))
            drawLine(ObsidianVoid.copy(alpha = 0.55f), Offset(cx, cy - r * 0.52f), Offset(cx, cy + r * 0.55f), strokeWidth = r * 0.12f)
            drawLine(ObsidianVoid.copy(alpha = 0.55f), Offset(cx - r * 0.42f, cy - r * 0.08f), Offset(cx + r * 0.42f, cy - r * 0.08f), strokeWidth = r * 0.12f)
        }
        CardCategory.MAGE -> {
            // Hexagram star + glowing staff core
            val star = Path()
            for (i in 0..5) {
                val a = -PI / 2 + i * PI / 3 + (seed % 3) * 0.1
                val px = cx + cos(a).toFloat() * r * 0.72f
                val py = cy + sin(a).toFloat() * r * 0.72f
                if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
            }
            star.close()
            drawPath(star, color = primary.copy(alpha = 0.35f))
            drawPath(star, brush = fillBrush, style = Stroke(width = r * 0.11f))
            drawCircle(Color.White.copy(alpha = 0.95f), radius = r * 0.28f, center = Offset(cx, cy))
            drawCircle(secondary, radius = r * 0.16f, center = Offset(cx, cy))
        }
        CardCategory.ASSASSIN -> {
            // Crossed curved twin daggers
            val d1 = Path().apply {
                moveTo(cx - r * 0.72f, cy - r * 0.65f)
                quadraticTo(cx + r * 0.1f, cy - r * 0.15f, cx + r * 0.62f, cy + r * 0.65f)
                lineTo(cx + r * 0.32f, cy + r * 0.55f)
                quadraticTo(cx - r * 0.15f, cy + r * 0.1f, cx - r * 0.72f, cy - r * 0.65f)
                close()
            }
            val d2 = Path().apply {
                moveTo(cx + r * 0.72f, cy - r * 0.65f)
                quadraticTo(cx - r * 0.1f, cy - r * 0.15f, cx - r * 0.62f, cy + r * 0.65f)
                lineTo(cx - r * 0.32f, cy + r * 0.55f)
                quadraticTo(cx + r * 0.15f, cy + r * 0.1f, cx + r * 0.72f, cy - r * 0.65f)
                close()
            }
            drawPath(d1, brush = fillBrush)
            drawPath(d2, brush = fillBrush)
        }
        CardCategory.BEAST -> {
            // Three sweeping claw marks / fang emblem
            for (k in -1..1) {
                val ox = k * r * 0.34f
                val claw = Path().apply {
                    moveTo(cx + ox - r * 0.16f, cy - r * 0.68f)
                    quadraticTo(cx + ox + r * 0.24f, cy, cx + ox - r * 0.08f, cy + r * 0.68f)
                    quadraticTo(cx + ox + r * 0.02f, cy, cx + ox - r * 0.16f, cy - r * 0.68f)
                    close()
                }
                drawPath(claw, brush = fillBrush)
            }
        }
        CardCategory.ELEMENTAL -> {
            // Swirling elemental core with orbiting crescents
            drawCircle(brush = fillBrush, radius = r * 0.44f, center = Offset(cx, cy))
            drawArc(
                color = Color.White.copy(alpha = 0.85f),
                startAngle = (seed * 27f) % 360f,
                sweepAngle = 140f,
                useCenter = false,
                style = Stroke(width = r * 0.11f, cap = StrokeCap.Round),
                topLeft = Offset(cx - r * 0.72f, cy - r * 0.72f),
                size = androidx.compose.ui.geometry.Size(r * 1.44f, r * 1.44f),
            )
            drawArc(
                color = secondary,
                startAngle = ((seed * 27f) + 180f) % 360f,
                sweepAngle = 120f,
                useCenter = false,
                style = Stroke(width = r * 0.09f, cap = StrokeCap.Round),
                topLeft = Offset(cx - r * 0.78f, cy - r * 0.78f),
                size = androidx.compose.ui.geometry.Size(r * 1.56f, r * 1.56f),
            )
        }
        CardCategory.SHADOW_CREATURE -> {
            // Crescent eclipse + horned wraith mask
            val mask = Path().apply {
                moveTo(cx - r * 0.65f, cy - r * 0.72f)
                lineTo(cx - r * 0.2f, cy - r * 0.22f)
                lineTo(cx + r * 0.2f, cy - r * 0.22f)
                lineTo(cx + r * 0.65f, cy - r * 0.72f)
                lineTo(cx + r * 0.48f, cy + r * 0.22f)
                lineTo(cx, cy + r * 0.74f)
                lineTo(cx - r * 0.48f, cy + r * 0.22f)
                close()
            }
            drawPath(mask, brush = fillBrush)
            drawCircle(ObsidianVoid, radius = r * 0.12f, center = Offset(cx - r * 0.2f, cy + r * 0.02f))
            drawCircle(ObsidianVoid, radius = r * 0.12f, center = Offset(cx + r * 0.2f, cy + r * 0.02f))
        }
        CardCategory.LEGENDARY_HERO -> {
            // Radiant crown above crossed sword rays
            val crown = Path().apply {
                moveTo(cx - r * 0.68f, cy + r * 0.34f)
                lineTo(cx - r * 0.75f, cy - r * 0.35f)
                lineTo(cx - r * 0.32f, cy - r * 0.02f)
                lineTo(cx, cy - r * 0.68f)
                lineTo(cx + r * 0.32f, cy - r * 0.02f)
                lineTo(cx + r * 0.75f, cy - r * 0.35f)
                lineTo(cx + r * 0.68f, cy + r * 0.34f)
                close()
            }
            drawPath(crown, brush = fillBrush)
            drawPath(crown, color = darkStroke, style = Stroke(2f))
            drawCircle(Color.White, radius = r * 0.13f, center = Offset(cx, cy + r * 0.05f))
        }
        CardCategory.ANCIENT_GOD -> {
            // Sunburst halo + divine eye diamond
            for (i in 0 until 8) {
                val a = i * PI / 4
                val sx = cx + cos(a).toFloat() * r * 0.48f
                val sy = cy + sin(a).toFloat() * r * 0.48f
                val ex = cx + cos(a).toFloat() * r * 0.88f
                val ey = cy + sin(a).toFloat() * r * 0.88f
                drawLine(primary, Offset(sx, sy), Offset(ex, ey), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
            }
            val eye = Path().apply {
                moveTo(cx, cy - r * 0.55f)
                lineTo(cx + r * 0.45f, cy)
                lineTo(cx, cy + r * 0.55f)
                lineTo(cx - r * 0.45f, cy)
                close()
            }
            drawPath(eye, brush = fillBrush)
            drawCircle(ObsidianVoid, radius = r * 0.15f, center = Offset(cx, cy))
            drawCircle(CelestialCyan, radius = r * 0.08f, center = Offset(cx, cy))
        }
    }
}

/**
 * Full ornate collectible fantasy card frame used in Collection, Hand, and Reveals.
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
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        selected -> Color.White
        !owned -> Color(0xFF334155)
        else -> card.rarity.color
    }
    val shape = RoundedCornerShape(if (compact) 10.dp else 14.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A2238), Color(0xFF0C101E)),
                ),
            )
            .border(
                width = if (selected || card.rarity.tier >= 5) 2.dp else 1.2.dp,
                color = borderColor,
                shape = shape,
            )
            .then(
                if (owned && card.rarity.tier >= 5) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = card.rarity.borderGlow.copy(alpha = 0.25f),
                            size = size,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()),
                        )
                    }
                } else Modifier,
            ),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Artwork region
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                CardEmblemArt(
                    category = card.category,
                    element = card.element,
                    rarity = card.rarity,
                    visualSeed = card.visualSeed,
                    modifier = Modifier.fillMaxSize(),
                    animateAura = owned && card.rarity.tier >= 5 && !compact,
                )
                // Dim overlay for unowned cards
                if (!owned) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.58f)),
                    )
                }
                // Energy cost gem (top-left)
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(if (compact) 20.dp else 24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0B1120).copy(alpha = 0.9f))
                        .border(1.2.dp, CelestialCyan, CircleShape)
                        .align(Alignment.TopStart),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = card.cost.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = if (compact) 10.sp else 12.sp,
                        color = CelestialCyan,
                    )
                }
                // Element pill (top-right)
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(if (compact) 12.dp else 14.dp)
                        .clip(CircleShape)
                        .background(card.element.color)
                        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        .align(Alignment.TopEnd),
                )
                // Evolution stars (bottom-left over art)
                if (evolution > 0) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        repeat(evolution.coerceAtMost(5)) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "نجمة تطور",
                                tint = RelicGold,
                                modifier = Modifier.size(if (compact) 9.dp else 11.dp),
                            )
                        }
                    }
                }
                // Level tag
                if (owned && !compact) {
                    Text(
                        text = "م.$level",
                        style = MaterialTheme.typography.labelSmall,
                        color = AntiqueParchment,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(3.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }
            // Nameplate + Stats footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0E1322))
                    .padding(horizontal = if (compact) 4.dp else 6.dp, vertical = if (compact) 3.dp else 5.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = card.name,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = if (compact) 9.sp else 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (owned) AntiqueParchment else Color(0xFF94A3B8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!compact) {
                    Text(
                        text = "${card.rarity.displayName} · ${card.element.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        color = card.rarity.color,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compact) 14.dp else 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatMiniChip(value = attack.toString(), color = Color(0xFFFF7A59), isAttack = true, compact = compact)
                    StatMiniChip(value = health.toString(), color = Color(0xFF4ADE80), isAttack = false, compact = compact)
                }
            }
        }
    }
}

@Composable
private fun StatMiniChip(value: String, color: Color, isAttack: Boolean, compact: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(
            imageVector = if (isAttack) Icons.Filled.Shield else Icons.Filled.Favorite,
            contentDescription = if (isAttack) "هجوم" else "صحة",
            tint = color,
            modifier = Modifier.size(if (compact) 9.dp else 11.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontSize = if (compact) 9.sp else 11.sp,
            color = color,
        )
    }
}

@Composable
fun CardRarityPill(rarity: CardRarity, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(rarity.color.copy(alpha = 0.18f))
            .border(1.dp, rarity.color.copy(alpha = 0.8f), RoundedCornerShape(50))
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
