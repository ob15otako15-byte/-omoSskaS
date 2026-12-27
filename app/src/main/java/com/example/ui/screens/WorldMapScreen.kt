package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.WorldCatalog
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.StageProgressEntity
import com.example.ui.components.ElementBadge
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import com.example.ui.theme.RelicGoldDeep
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Full-bleed panoramic World Map with glowing ley lines, pulsing frontier beacons,
 * and a sleek horizontal bottom realm selector card carousel.
 */
@Composable
fun WorldMapScreen(
    profile: PlayerProfileEntity,
    stageProgress: Map<String, StageProgressEntity>,
    onSelectRegion: (Int) -> Unit,
) {
    val regions = WorldCatalog.regions
    var focusedRegionId by remember(profile.highestRegionUnlocked) {
        mutableIntStateOf(profile.highestRegionUnlocked.coerceIn(1, regions.size))
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val previewMap = if (LocalInspectionMode.current) painterResource(R.drawable.img_world_map_bg) else null

    val infinite = rememberInfiniteTransition(label = "map_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "beacon_pulse",
    )

    Box(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        // Full-bleed interactive illustrated map
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val mapW = constraints.maxWidth.toFloat()
            val mapH = constraints.maxHeight.toFloat()

            AsyncImage(
                model = R.drawable.img_world_map_bg,
                contentDescription = "خريطة العالم الخيالية",
                placeholder = previewMap,
                error = previewMap,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Soft atmospheric vignette keeping center map bright
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to ObsidianVoid.copy(alpha = 0.72f),
                            0.18f to Color.Transparent,
                            0.62f to Color.Transparent,
                            0.80f to ObsidianVoid.copy(alpha = 0.78f),
                            1.0f to ObsidianVoid.copy(alpha = 0.96f),
                        ),
                    ),
            )

            // Glowing Ley Lines between the 10 realms (kept in upper 70% so carousel never blocks!)
            val usableH = mapH * 0.68f
            val topOffset = mapH * 0.08f
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 0 until regions.lastIndex) {
                    val a = regions[i]
                    val b = regions[i + 1]
                    val unlocked = b.id <= profile.highestRegionUnlocked
                    val pA = Offset(a.mapX * size.width, topOffset + a.mapY * usableH)
                    val pB = Offset(b.mapX * size.width, topOffset + b.mapY * usableH)
                    if (unlocked) {
                        drawLine(
                            color = RelicGoldBright.copy(alpha = 0.28f),
                            start = pA,
                            end = pB,
                            strokeWidth = 7.dp.toPx(),
                        )
                    }
                    drawLine(
                        color = if (unlocked) RelicGoldBright else Color.White.copy(alpha = 0.32f),
                        start = pA,
                        end = pB,
                        strokeWidth = if (unlocked) 2.6.dp.toPx() else 1.5.dp.toPx(),
                        pathEffect = if (unlocked) null else PathEffect.dashPathEffect(floatArrayOf(12f, 9f)),
                    )
                }
            }

            // Realm Beacon Nodes
            regions.forEachIndexed { idx, region ->
                val unlocked = region.id <= profile.highestRegionUnlocked
                val clearedCount = stageProgress.values.count { it.regionId == region.id && it.cleared }
                val isFocused = region.id == focusedRegionId
                val isFrontier = region.id == profile.highestRegionUnlocked

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (region.mapX * mapW).roundToInt() - 28.dp.roundToPx(),
                                y = (topOffset + region.mapY * usableH).roundToInt() - 28.dp.roundToPx(),
                            )
                        }
                        .size(56.dp)
                        .clickable {
                            focusedRegionId = region.id
                            scope.launch { listState.animateScrollToItem(idx) }
                        }
                        .testTag("map_region_node_${region.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    // Expanding pulsing aura ring on frontier / focused node
                    if (unlocked && (isFrontier || isFocused)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = (if (isFocused) RelicGoldBright else region.accentColor).copy(alpha = 0.55f * (1f - pulse * 0.6f)),
                                radius = (17f + pulse * 10f).dp.toPx(),
                                style = Stroke(width = 2.dp.toPx()),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(if (isFocused) 38.dp else if (unlocked) 32.dp else 26.dp)
                            .shadow(if (isFocused) 10.dp else 3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                when {
                                    clearedCount >= 15 -> Brush.radialGradient(listOf(Color(0xFF86EFAC), EmeraldVital))
                                    unlocked -> Brush.radialGradient(listOf(Color.White, region.accentColor, region.themeColor))
                                    else -> Brush.radialGradient(listOf(Color(0xFF475569), Color(0xFF1E293B)))
                                },
                            )
                            .border(
                                width = if (isFocused) 2.5.dp else 1.8.dp,
                                color = if (isFocused) Color.White else RelicGoldBright.copy(alpha = if (unlocked) 0.9f else 0.3f),
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (unlocked) {
                            Text(
                                text = region.id.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = ObsidianVoid,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        } else {
                            Icon(Icons.Filled.Lock, contentDescription = "مقفل", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }
        }

        // Floating Minimal Top Title Pill
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "خريطة العوالم",
                style = MaterialTheme.typography.headlineMedium.copy(
                    shadow = Shadow(color = Color.Black, offset = Offset(0f, 3f), blurRadius = 10f),
                ),
                color = RelicGoldBright,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "${profile.highestRegionUnlocked} / 10 أقاليم مفتوحة",
                style = MaterialTheme.typography.labelSmall,
                color = AntiqueParchment,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xB30B1020))
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            )
        }

        // Bottom Horizontal Realm Carousel Card Deck
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            items(regions, key = { it.id }) { region ->
                val unlocked = region.id <= profile.highestRegionUnlocked
                val cleared = stageProgress.values.count { it.regionId == region.id && it.cleared }
                val stars = stageProgress.values.filter { it.regionId == region.id }.sumOf { it.stars }
                val boss = WorldCatalog.bossById(region.bossId)
                val isFocused = region.id == focusedRegionId
                val shape = RoundedCornerShape(20.dp)

                Column(
                    modifier = Modifier
                        .width(276.dp)
                        .shadow(if (isFocused) 12.dp else 4.dp, shape)
                        .clip(shape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xF2151E35),
                                    Color(0xFC0B1020),
                                ),
                            ),
                        )
                        .border(
                            width = if (isFocused) 2.dp else 1.dp,
                            color = if (unlocked) region.accentColor.copy(alpha = if (isFocused) 1f else 0.55f) else Color(0xFF334155),
                            shape = shape,
                        )
                        .clickable {
                            focusedRegionId = region.id
                            if (unlocked) onSelectRegion(region.id)
                        }
                        .padding(14.dp)
                        .testTag("region_card_${region.id}"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${region.id}. ${region.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (unlocked) AntiqueParchment else MutedMist,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (unlocked) (boss?.name ?: region.subtitle) else "افتح الإقليم ${region.id - 1} أولاً",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (unlocked) region.accentColor else MutedMist,
                                maxLines = 1,
                            )
                        }
                        ElementBadge(region.dominantElement)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$cleared / 15",
                                style = MaterialTheme.typography.labelLarge,
                                color = AntiqueParchment,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = RelicGoldBright, modifier = Modifier.size(15.dp))
                                Text("$stars/45", style = MaterialTheme.typography.labelMedium, color = RelicGoldBright)
                            }
                        }

                        // Compact Play / Lock pill button
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (unlocked) Brush.horizontalGradient(listOf(RelicGoldBright, RelicGoldDeep))
                                    else Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B))),
                                )
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (unlocked) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = ObsidianVoid, modifier = Modifier.size(15.dp))
                                    Text("دخول", style = MaterialTheme.typography.labelLarge, color = ObsidianVoid, fontWeight = FontWeight.ExtraBold)
                                } else {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = MutedMist, modifier = Modifier.size(13.dp))
                                    Text("مقفل", style = MaterialTheme.typography.labelSmall, color = MutedMist)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
