package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.local.PlayerProfileEntity
import com.example.ui.components.RulesGuideDialog
import com.example.ui.components.formatCompact
import com.example.ui.theme.AntiqueParchment
import com.example.ui.theme.ArcaneAmethyst
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.MutedMist
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RelicGold
import com.example.ui.theme.RelicGoldBright
import com.example.ui.theme.RelicGoldDeep
import kotlin.math.PI
import kotlin.math.sin

/**
 * Handcrafted full-bleed cinematic Start Screen inspired by AAA mobile fantasy RPGs.
 * Leaves the illustrated knight, blazing sword, floating citadel, and dragon unobstructed,
 * with a clean whisper-thin top crest bar, sculpted golden PLAY button, and compact shortcuts.
 */
@Composable
fun MainMenuScreen(
    profile: PlayerProfileEntity,
    ownedCount: Int,
    chestCount: Int,
    deckPower: Int,
    onPlayCampaign: () -> Unit,
    onOpenModes: () -> Unit,
    onOpenDeckBuilder: () -> Unit,
    onOpenWorkshops: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenLore: () -> Unit,
    onOpenEncyclopedia: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVault: () -> Unit,
) {
    var showRules by remember { mutableStateOf(false) }
    var showSanctumDrawer by remember { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "title_atmosphere")
    val emberPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "ember_phase",
    )
    val kenBurns by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(16000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ken_burns",
    )
    val playPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "play_pulse",
    )

    val previewTitleBg = if (LocalInspectionMode.current) painterResource(R.drawable.img_title_citadel) else null

    Box(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        // Layer 1: Full-bleed painterly key art with slow cinematic breathing zoom
        AsyncImage(
            model = R.drawable.img_title_citadel,
            contentDescription = "خلفية قلعة أساطير مطلقة",
            placeholder = previewTitleBg,
            error = previewTitleBg,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = kenBurns
                    scaleY = kenBurns
                    translationY = -sin(emberPhase * 2 * PI).toFloat() * 8f
                },
        )

        // Layer 2: Soft atmospheric twilight scrim (preserves the bright citadel & knight!)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianVoid.copy(alpha = 0.56f),
                        0.28f to Color.Transparent,
                        0.58f to Color.Transparent,
                        0.78f to ObsidianVoid.copy(alpha = 0.62f),
                        1.0f to ObsidianVoid.copy(alpha = 0.94f),
                    ),
                ),
        )

        // Layer 3: Drifting warm amber embers rising through the sunbeams
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0..26) {
                val xSeed = ((i * 71 + 13) % 97) / 97f
                val sway = sin((emberPhase * 2 * PI) + i * 0.9).toFloat() * 14f
                val x = (xSeed * size.width) + sway
                val base = ((i * 37 + 7) % 100) / 100f
                val speed = 0.45f + (i % 4) * 0.18f
                val y = ((base - emberPhase * speed + 3f) % 1f) * size.height
                val alpha = 0.25f + 0.5f * sin(y / size.height * PI).toFloat().coerceAtLeast(0f)
                drawCircle(
                    color = if (i % 4 == 0) Color(0xFFFFF3C4).copy(alpha = alpha) else RelicGoldBright.copy(alpha = alpha * 0.85f),
                    radius = (1.3f + (i % 3) * 0.85f).dp.toPx(),
                    center = Offset(x, y),
                )
            }
        }

        // Layer 4: Minimal floating top bar (Profile crest + Currencies + Settings/? icons)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Sleek Player Crest Chip
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xA60B1020))
                    .border(1.dp, RelicGold.copy(alpha = 0.65f), RoundedCornerShape(50))
                    .clickable(onClick = onOpenProfile)
                    .padding(horizontal = 8.dp, vertical = 5.dp)
                    .testTag("hud_profile_chip"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(RelicGoldBright, RelicGoldDeep)))
                        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = profile.level.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = ObsidianVoid,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Column {
                    Text(
                        text = profile.playerName,
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 11.sp,
                        color = AntiqueParchment,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = "قوة $deckPower",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.5.sp,
                        color = CelestialCyan,
                        maxLines = 1,
                    )
                }
            }

            // Whisper-clean currencies + icons
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FloatingCoinChip(Icons.Filled.MonetizationOn, formatCompact(profile.coins), RelicGoldBright)
                FloatingCoinChip(Icons.Filled.Diamond, formatCompact(profile.gems), CelestialCyan)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xA60B1020))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable { showRules = true }
                        .testTag("menu_rules_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.HelpOutline, contentDescription = "القوانين", tint = CelestialCyan, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xA60B1020))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = "الإعدادات", tint = AntiqueParchment, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Layer 5: Sculpted Cinematic Title Emblem floating gracefully in lower-center sky
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Ornamental Diamond Crest Line
            Canvas(modifier = Modifier.width(140.dp).height(18.dp)) {
                val cy = size.height / 2f
                val cx = size.width / 2f
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, RelicGoldBright)),
                    start = Offset(0f, cy),
                    end = Offset(cx - 12.dp.toPx(), cy),
                    strokeWidth = 1.5.dp.toPx(),
                )
                drawLine(
                    brush = Brush.horizontalGradient(listOf(RelicGoldBright, Color.Transparent)),
                    start = Offset(cx + 12.dp.toPx(), cy),
                    end = Offset(size.width, cy),
                    strokeWidth = 1.5.dp.toPx(),
                )
                val diamond = Path().apply {
                    moveTo(cx, cy - 6.dp.toPx())
                    lineTo(cx + 6.dp.toPx(), cy)
                    lineTo(cx, cy + 6.dp.toPx())
                    lineTo(cx - 6.dp.toPx(), cy)
                    close()
                }
                drawPath(diamond, RelicGoldBright)
                drawPath(diamond, Color.White.copy(alpha = 0.7f), style = Stroke(1.dp.toPx()))
            }

            Text(
                text = "أساطير مطلقة",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 40.sp,
                    shadow = Shadow(
                        color = Color(0xE60A0D18),
                        offset = Offset(0f, 5f),
                        blurRadius = 18f,
                    ),
                ),
                color = Color(0xFFFFE599),
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )

            Text(
                text = "الأختام السبعة · $ownedCount بطاقة مكتشفة",
                style = MaterialTheme.typography.labelLarge.copy(
                    shadow = Shadow(color = Color.Black, offset = Offset(0f, 2f), blurRadius = 8f),
                ),
                color = AntiqueParchment.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(22.dp))

            // Commanding Tactile Hammered-Gold PLAY Button
            val playShape = RoundedCornerShape(18.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(60.dp)
                    .graphicsLayer {
                        val s = 1f + playPulse * 0.022f
                        scaleX = s
                        scaleY = s
                    }
                    .shadow(elevation = (10 + playPulse * 8).dp, shape = playShape, ambientColor = RelicGoldBright, spotColor = RelicGoldBright)
                    .clip(playShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFFFF0A5),
                                Color(0xFFF5B727),
                                Color(0xFFC26D0E),
                            ),
                        ),
                    )
                    .border(2.dp, Color(0xFFFFF8DC).copy(alpha = 0.9f), playShape)
                    .clickable(onClick = onPlayCampaign)
                    .testTag("menu_play_campaign_button"),
                contentAlignment = Alignment.Center,
            ) {
                // Gloss top bevel highlight
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                            ),
                        ),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFF1A0F03),
                        modifier = Modifier.size(30.dp),
                    )
                    Text(
                        text = "العب الآن",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF1A0F03),
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // 4 Minimal Iconic Glass Medallion Shortcuts (clean, airy, zero clutter!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StartIconPill(
                    label = "المجموعة",
                    icon = Icons.Filled.Style,
                    tint = RelicGoldBright,
                    onClick = onOpenDeckBuilder,
                )
                StartIconPill(
                    label = "الأوضاع",
                    icon = Icons.Filled.Explore,
                    tint = ArcaneAmethyst,
                    onClick = onOpenModes,
                    testTag = "menu_modes_button",
                )
                StartIconPill(
                    label = "الخزنة",
                    icon = Icons.Filled.CardGiftcard,
                    tint = CelestialCyan,
                    badgeCount = chestCount,
                    onClick = onOpenVault,
                    testTag = "menu_vault_button",
                )
                StartIconPill(
                    label = "المزيد",
                    icon = Icons.Filled.MoreHoriz,
                    tint = AntiqueParchment,
                    onClick = { showSanctumDrawer = true },
                )
            }
        }

        // Slide-up Sanctum Drawer for secondary modes (Workshop, Missions, Achievements, Lore, Codex, Profile)
        AnimatedVisibility(
            visible = showSanctumDrawer,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable { showSanctumDrawer = false },
            )
        }
        AnimatedVisibility(
            visible = showSanctumDrawer,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xF818223C), Color(0xFC0B1020))),
                    )
                    .border(1.5.dp, RelicGold.copy(alpha = 0.55f), RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "قاعة الأساطير",
                        style = MaterialTheme.typography.titleLarge,
                        color = RelicGoldBright,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(onClick = { showSanctumDrawer = false }) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = MutedMist)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DrawerActionTile("الورشة", Icons.Filled.Build, Color(0xFFFF8A65), { showSanctumDrawer = false; onOpenWorkshops() }, Modifier.weight(1f))
                    DrawerActionTile("المهام", Icons.Filled.TaskAlt, EmeraldVital, { showSanctumDrawer = false; onOpenMissions() }, Modifier.weight(1f))
                    DrawerActionTile("الإنجازات", Icons.Filled.EmojiEvents, RelicGoldBright, { showSanctumDrawer = false; onOpenAchievements() }, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DrawerActionTile("القصة", Icons.Filled.AutoStories, ArcaneAmethyst, { showSanctumDrawer = false; onOpenLore() }, Modifier.weight(1f))
                    DrawerActionTile("الموسوعة", Icons.Filled.MenuBook, CelestialCyan, { showSanctumDrawer = false; onOpenEncyclopedia() }, Modifier.weight(1f))
                    DrawerActionTile("الملف", Icons.Filled.Person, AntiqueParchment, { showSanctumDrawer = false; onOpenProfile() }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }

    if (showRules) {
        RulesGuideDialog(onDismiss = { showRules = false })
    }
}

@Composable
private fun FloatingCoinChip(icon: ImageVector, text: String, tint: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xA60B1020))
            .border(0.9.dp, tint.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 10.sp,
            color = AntiqueParchment,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StartIconPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    badgeCount: Int = 0,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xBF0F172A))
                    .border(1.4.dp, tint.copy(alpha = 0.72f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(23.dp))
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.coerceAtMost(99).toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = AntiqueParchment,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun DrawerActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF121A30))
            .border(1.dp, tint.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AntiqueParchment,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}
