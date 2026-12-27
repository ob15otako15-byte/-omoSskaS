package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import com.example.ui.components.FantasyPanelCard
import com.example.ui.components.OrnateHeaderBar
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import kotlin.math.roundToInt

@Composable
fun WorldMapScreen(
    profile: PlayerProfileEntity,
    stageProgress: Map<String, StageProgressEntity>,
    onSelectRegion: (Int) -> Unit,
) {
    val regions = WorldCatalog.regions
    val previewMap = if (LocalInspectionMode.current) painterResource(R.drawable.img_world_map_bg) else null

    Column(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        OrnateHeaderBar(
            title = "خريطة العالم",
            subtitle = "10 أقاليم · 150 مواجهة · مفتوح ${profile.highestRegionUnlocked}/10",
        )

        // Interactive Panoramic Fantasy Map with glowing ley lines & 10 region nodes
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.5.dp, RelicGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
        ) {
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f)),
            )

            // Ley lines connecting sequential regions
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 0 until regions.lastIndex) {
                    val a = regions[i]
                    val b = regions[i + 1]
                    val unlocked = b.id <= profile.highestRegionUnlocked
                    drawLine(
                        color = if (unlocked) RelicGoldBright.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.25f),
                        start = Offset(a.mapX * size.width, a.mapY * size.height),
                        end = Offset(b.mapX * size.width, b.mapY * size.height),
                        strokeWidth = if (unlocked) 3.dp.toPx() else 1.6.dp.toPx(),
                        pathEffect = if (unlocked) null else PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                    )
                }
            }

            // Region Nodes (48dp touch targets)
            regions.forEach { region ->
                val unlocked = region.id <= profile.highestRegionUnlocked
                val clearedCount = stageProgress.values.count { it.regionId == region.id && it.cleared }
                val nodePx = 48.dp
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (region.mapX * mapW).roundToInt() - 24.dp.roundToPx(),
                                y = (region.mapY * mapH).roundToInt() - 24.dp.roundToPx(),
                            )
                        }
                        .size(nodePx)
                        .clickable(enabled = unlocked) { onSelectRegion(region.id) }
                        .testTag("map_region_node_${region.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (unlocked) 30.dp else 24.dp)
                            .clip(CircleShape)
                            .background(
                                if (unlocked) Brush.radialGradient(listOf(region.accentColor, region.themeColor))
                                else Brush.radialGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))),
                            )
                            .border(2.dp, if (clearedCount >= 15) RelicGoldBright else Color.White.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (unlocked) {
                            Text(
                                text = region.id.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianVoid,
                                fontWeight = FontWeight.Bold,
                            )
                        } else {
                            Icon(Icons.Filled.Lock, contentDescription = "مقفل", tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Scrollable Region List Cards
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(regions, key = { it.id }) { region ->
                val unlocked = region.id <= profile.highestRegionUnlocked
                val cleared = stageProgress.values.count { it.regionId == region.id && it.cleared }
                val stars = stageProgress.values.filter { it.regionId == region.id }.sumOf { it.stars }
                val boss = WorldCatalog.bossById(region.bossId)

                FantasyPanelCard(
                    borderColor = if (unlocked) region.themeColor.copy(alpha = 0.7f) else Color(0xFF334155),
                    onClick = if (unlocked) ({ onSelectRegion(region.id) }) else null,
                    modifier = Modifier.fillMaxWidth().testTag("region_card_${region.id}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (unlocked) Brush.linearGradient(listOf(region.themeColor, region.accentColor.copy(alpha = 0.6f)))
                                    else Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF1E293B))),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (unlocked) {
                                Text(region.id.toString(), style = MaterialTheme.typography.headlineMedium, color = ObsidianVoid)
                            } else {
                                Icon(Icons.Filled.Lock, contentDescription = "مقفل", tint = MutedMist)
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = region.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (unlocked) AntiqueParchment else MutedMist,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (region.sealNumber != null) {
                                    Text(
                                        text = "ختم ${region.sealNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 8.sp,
                                        color = RelicGoldBright,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(RelicGold.copy(alpha = 0.16f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }
                            Text(
                                text = if (unlocked) "الزعيم: ${boss?.name ?: region.subtitle}" else "أكمل المرحلة 10 أو الزعيم في الإقليم ${region.id - 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedMist,
                                maxLines = 1,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                ElementBadge(region.dominantElement)
                                Text("مكتمل $cleared/15", style = MaterialTheme.typography.labelSmall, color = region.accentColor)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Icon(Icons.Filled.Star, contentDescription = "نجوم", tint = RelicGold, modifier = Modifier.size(12.dp))
                                    Text("$stars/45", style = MaterialTheme.typography.labelSmall, color = RelicGold)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
