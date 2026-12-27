package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.data.catalog.WorldCatalog
import com.example.data.local.StageProgressEntity
import com.example.data.model.StageDefinition
import com.example.data.model.StageType
import com.example.ui.components.ElementBadge
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import com.example.ui.theme.RelicGoldDeep
import kotlin.math.sin

/**
 * Handcrafted winding Saga Adventure Path for a region's 15 stages.
 * Replaces flat list cards with meandering curved roads, pulsing frontier beacon,
 * boss crowns, treasure chests, orbiting stars, and a sleek slide-up preview card.
 */
@Composable
fun CampaignStagesScreen(
    regionId: Int,
    stageProgress: Map<String, StageProgressEntity>,
    onBack: () -> Unit,
    onSelectStage: (StageDefinition) -> Unit,
) {
    val region = WorldCatalog.regionById(regionId)
    val stages = WorldCatalog.stagesForRegion(regionId)
    val totalStars = stageProgress.values.filter { it.regionId == regionId }.sumOf { it.stars }
    val scrollState = rememberScrollState()
    var selectedStage by remember { mutableStateOf<StageDefinition?>(null) }

    val infinite = rememberInfiniteTransition(label = "saga_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "node_pulse",
    )

    // Scroll gently to start near the active frontier stage
    val frontierIdx = stages.indexOfLast { s ->
        val prevId = "r${regionId}_s${s.indexInRegion - 1}"
        s.indexInRegion == 1 || stageProgress[prevId]?.cleared == true || s.indexInRegion <= 2
    }.coerceAtLeast(0)

    LaunchedEffect(regionId) {
        if (frontierIdx > 2) {
            scrollState.animateScrollTo(((frontierIdx - 2) * 112).coerceAtLeast(0))
        }
    }

    val previewBg = if (LocalInspectionMode.current) painterResource(R.drawable.img_world_map_bg) else null
    val rowHeightDp = 114.dp
    // Winding sinusoidal X-fractions (-0.30f..+0.30f from center)
    val nodeXFractions = remember(stages.size) {
        stages.indices.map { i ->
            (sin(i * 0.92f) * 0.28f)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        // Atmospheric realm-tinted map backdrop
        AsyncImage(
            model = R.drawable.img_world_map_bg,
            contentDescription = null,
            placeholder = previewBg,
            error = previewBg,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianVoid.copy(alpha = 0.82f),
                            region.themeColor.copy(alpha = 0.22f),
                            ObsidianVoid.copy(alpha = 0.86f),
                        ),
                    ),
                ),
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Compact floating realm header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xD90D1426))
                    .border(1.2.dp, region.accentColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("header_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = RelicGoldBright)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = region.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = RelicGoldBright,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                    Text(
                        text = "اضغط على أي مرحلة لبدء المواجهة",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MutedMist,
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF17213A))
                        .border(1.dp, RelicGold.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = RelicGoldBright, modifier = Modifier.size(14.dp))
                    Text("$totalStars/45", style = MaterialTheme.typography.labelMedium, color = RelicGoldBright, fontWeight = FontWeight.Bold)
                }
            }

            // Winding scrollable adventure path
            val totalHeight = rowHeightDp * stages.size + 140.dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(totalHeight),
                ) {
                    // Curved Golden / Dashed Road connecting all 15 stages
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rowPx = rowHeightDp.toPx()
                        val startY = 72.dp.toPx()
                        val cx = size.width / 2f

                        for (i in 0 until stages.lastIndex) {
                            val nextStage = stages[i + 1]
                            val nextCleared = stageProgress[nextStage.id]?.cleared == true
                            val prevCleared = stageProgress[stages[i].id]?.cleared == true
                            val roadLit = prevCleared || nextCleared || i == 0

                            val p1 = Offset(cx + nodeXFractions[i] * size.width, startY + i * rowPx)
                            val p2 = Offset(cx + nodeXFractions[i + 1] * size.width, startY + (i + 1) * rowPx)
                            val midY = (p1.y + p2.y) / 2f

                            val path = Path().apply {
                                moveTo(p1.x, p1.y)
                                cubicTo(p1.x, midY, p2.x, midY, p2.x, p2.y)
                            }
                            // Soft dark shadow under road
                            drawPath(
                                path = path,
                                color = Color.Black.copy(alpha = 0.55f),
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                            )
                            // Main golden or mist path
                            drawPath(
                                path = path,
                                color = if (roadLit) RelicGoldBright.copy(alpha = 0.9f) else Color(0xFF475569),
                                style = Stroke(
                                    width = if (roadLit) 6.dp.toPx() else 4.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = if (roadLit) null else PathEffect.dashPathEffect(floatArrayOf(16f, 14f)),
                                ),
                            )
                        }
                    }

                    // Individual Handcrafted Stage Medallion Nodes
                    stages.forEachIndexed { idx, stage ->
                        val prog = stageProgress[stage.id]
                        val prevId = "r${regionId}_s${stage.indexInRegion - 1}"
                        val unlocked = stage.indexInRegion == 1 || stageProgress[prevId]?.cleared == true || stage.indexInRegion <= 2
                        val cleared = prog?.cleared == true
                        val isFrontier = unlocked && !cleared && idx == frontierIdx
                        val isBoss = stage.type == StageType.BOSS || stage.type == StageType.MINI_BOSS
                        val isTreasure = stage.type == StageType.TREASURE || stage.chestReward != null

                        val nodeColor = when {
                            !unlocked -> Color(0xFF334155)
                            cleared -> EmeraldVital
                            stage.type == StageType.BOSS -> CrimsonBlood
                            stage.type == StageType.MINI_BOSS -> Color(0xFFFF7043)
                            stage.type == StageType.SECRET -> ArcaneAmethyst
                            stage.type == StageType.TREASURE -> RelicGoldBright
                            else -> region.accentColor
                        }
                        val nodeSize = if (isBoss) 74.dp else if (isFrontier) 68.dp else 58.dp
                        val yTop = 72.dp + rowHeightDp * idx - nodeSize / 2
                        val xBias = nodeXFractions[idx]

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = yTop),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        translationX = xBias * 290.dp.toPx()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                // Expanding pulsing halo ring for active frontier stage
                                if (isFrontier) {
                                    Canvas(modifier = Modifier.size(nodeSize + 30.dp)) {
                                        drawCircle(
                                            color = RelicGoldBright.copy(alpha = 0.55f * (1f - pulse * 0.5f)),
                                            radius = (nodeSize.toPx() / 2f) + (pulse * 14f).dp.toPx(),
                                            style = Stroke(width = 3.dp.toPx()),
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    // Medallion Button
                                    Box(
                                        modifier = Modifier
                                            .size(nodeSize)
                                            .shadow(if (unlocked) 10.dp else 2.dp, CircleShape)
                                            .clip(CircleShape)
                                            .background(
                                                if (unlocked) {
                                                    Brush.verticalGradient(
                                                        listOf(Color.White.copy(alpha = 0.85f), nodeColor, nodeColor.copy(alpha = 0.7f)),
                                                    )
                                                } else {
                                                    Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF1E293B)))
                                                },
                                            )
                                            .border(
                                                width = if (isBoss || isFrontier) 3.dp else 2.dp,
                                                color = if (isFrontier) Color.White else if (unlocked) RelicGoldBright else Color(0xFF64748B),
                                                shape = CircleShape,
                                            )
                                            .clickable(enabled = unlocked) { selectedStage = stage }
                                            .testTag("stage_card_${stage.id}"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        when {
                                            !unlocked -> Icon(Icons.Filled.Lock, contentDescription = "مقفل", tint = Color(0xFF94A3B8), modifier = Modifier.size(22.dp))
                                            isBoss -> Icon(Icons.Filled.Whatshot, contentDescription = "زعيم", tint = Color(0xFF1A070B), modifier = Modifier.size(32.dp))
                                            isTreasure && !cleared -> Icon(Icons.Filled.CardGiftcard, contentDescription = "كنز", tint = ObsidianVoid, modifier = Modifier.size(26.dp))
                                            else -> Text(
                                                text = stage.indexInRegion.toString(),
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = ObsidianVoid,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }
                                    }

                                    // 3 Golden Stars underneath cleared stages
                                    if (unlocked && cleared) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            val earned = prog?.stars ?: 0
                                            repeat(3) { sIdx ->
                                                Icon(
                                                    imageVector = Icons.Filled.Star,
                                                    contentDescription = null,
                                                    tint = if (sIdx < earned) RelicGoldBright else Color(0xFF334155),
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    } else if (isFrontier) {
                                        Text(
                                            text = "المرحلة التالية",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            color = ObsidianVoid,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(RelicGoldBright)
                                                .padding(horizontal = 7.dp, vertical = 1.dp),
                                        )
                                    } else if (isBoss) {
                                        Text(
                                            text = stage.type.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            color = AntiqueParchment,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(CrimsonBlood)
                                                .padding(horizontal = 7.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Slide-up Stage Preview Card when tapping any node
        val stage = selectedStage
        AnimatedVisibility(
            visible = stage != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable { selectedStage = null },
            )
        }
        AnimatedVisibility(
            visible = stage != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            if (stage != null) {
                val prog = stageProgress[stage.id]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .shadow(16.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xF81A243E), Color(0xFC0C1222))),
                        )
                        .border(2.dp, RelicGold.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "المرحلة ${stage.indexInRegion} · ${stage.title}",
                                style = MaterialTheme.typography.titleLarge,
                                color = RelicGoldBright,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "${stage.enemyName} · صحة ${stage.enemyHp} · ${stage.difficulty.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AntiqueParchment,
                            )
                        }
                        IconButton(onClick = { selectedStage = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = MutedMist)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ElementBadge(region.dominantElement)
                        RewardTag("${stage.coinReward} ذ", RelicGold)
                        RewardTag("${stage.gemReward} جوهرة", CelestialCyan)
                        if (stage.chestReward != null) {
                            RewardTag(stage.chestReward.displayName.replace("صندوق ", ""), stage.chestReward.accentColor)
                        }
                    }

                    if (prog?.cleared == true) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(3) { sIdx ->
                                Icon(
                                    Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = if (sIdx < prog.stars) RelicGoldBright else Color(0xFF334155),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    // Bold sculpted Start Battle Button
                    val btnShape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(btnShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFFF0A5), Color(0xFFF5B727), Color(0xFFC26D0E)),
                                ),
                            )
                            .border(1.8.dp, Color.White.copy(alpha = 0.85f), btnShape)
                            .clickable {
                                val target = stage
                                selectedStage = null
                                onSelectStage(target)
                            }
                            .testTag("stage_popup_play_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color(0xFF1A0F03), modifier = Modifier.size(26.dp))
                            Text(
                                text = "ابدأ المعركة",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF1A0F03),
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardTag(label: String, color: Color) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .border(0.8.dp, color.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
