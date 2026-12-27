package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CardCategory
import com.example.data.model.CardRarity
import com.example.data.model.Element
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
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Illustrated visual guide explaining the Elemental Advantage cycle (+25% / -15%).
 */
@Composable
fun ElementalTriangleDiagram(modifier: Modifier = Modifier) {
    FantasyPanelCard(borderColor = RelicGold.copy(alpha = 0.65f), modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("مثلث الأفضلية العنصرية", style = MaterialTheme.typography.titleMedium, color = RelicGoldBright)
            Text(
                "العنصر القوي يُلحق ضرراً إضافياً بنسبة +25%، والضعيف يقل ضرره بنسبة -15%.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedMist,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0A0F1F))
                    .border(1.dp, SlateBorder, RoundedCornerShape(14.dp)),
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val top = Offset(cx, 38.dp.toPx())
                    val left = Offset(cx - 88.dp.toPx(), size.height - 38.dp.toPx())
                    val right = Offset(cx + 88.dp.toPx(), size.height - 38.dp.toPx())

                    drawCircle(
                        brush = Brush.radialGradient(listOf(RelicGold.copy(alpha = 0.12f), Color.Transparent), Offset(cx, cy), 80.dp.toPx()),
                        radius = 80.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                    // Draw directional advantage arrows: Fire -> Nature -> Ice -> Fire
                    drawArrowLine(top, right, Element.FIRE.color)
                    drawArrowLine(right, left, Element.NATURE.color)
                    drawArrowLine(left, top, Element.ICE.color)
                }

                // Top: Fire
                DiagramElementNode(Element.FIRE, Modifier.align(Alignment.TopCenter).padding(top = 10.dp))
                // Bottom-end: Nature
                DiagramElementNode(Element.NATURE, Modifier.align(Alignment.BottomCenter).padding(start = 176.dp, bottom = 10.dp))
                // Bottom-start: Ice
                DiagramElementNode(Element.ICE, Modifier.align(Alignment.BottomCenter).padding(end = 176.dp, bottom = 10.dp))

                Text(
                    "+25%",
                    style = MaterialTheme.typography.labelLarge,
                    color = RelicGoldBright,
                    modifier = Modifier.align(Alignment.Center).padding(top = 24.dp),
                )
            }

            // Light vs Shadow + Arcane pair legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ElementBadge(Element.LIGHT)
                    Text("⇄", color = RelicGoldBright, fontWeight = FontWeight.Bold)
                    ElementBadge(Element.SHADOW)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ElementBadge(Element.ARCANE)
                    Text("→", color = CelestialCyan, fontWeight = FontWeight.Bold)
                    ElementBadge(Element.FIRE)
                    Text("/", color = MutedMist)
                    ElementBadge(Element.SHADOW)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawArrowLine(
    from: Offset,
    to: Offset,
    color: Color,
) {
    val angle = atan2((to.y - from.y).toDouble(), (to.x - from.x).toDouble())
    val trim = 32.dp.toPx()
    val start = Offset(from.x + (cos(angle) * trim).toFloat(), from.y + (sin(angle) * trim).toFloat())
    val end = Offset(to.x - (cos(angle) * trim).toFloat(), to.y - (sin(angle) * trim).toFloat())
    drawLine(color = color.copy(alpha = 0.85f), start = start, end = end, strokeWidth = 3.dp.toPx())
    val head = 9.dp.toPx()
    val path = Path().apply {
        moveTo(end.x, end.y)
        lineTo(end.x - (head * cos(angle - PI / 6)).toFloat(), end.y - (head * sin(angle - PI / 6)).toFloat())
        lineTo(end.x - (head * cos(angle + PI / 6)).toFloat(), end.y - (head * sin(angle + PI / 6)).toFloat())
        close()
    }
    drawPath(path, color = color)
}

@Composable
private fun DiagramElementNode(element: Element, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF141B30))
            .border(1.5.dp, element.color, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(element.color),
        )
        Text(element.displayName, style = MaterialTheme.typography.labelSmall, color = element.accent, fontWeight = FontWeight.Bold)
    }
}

/**
 * Illustrated visual diagram of the 3-lane battlefield, energy, combos, and ultimates.
 */
@Composable
fun BattleLanesDiagram(modifier: Modifier = Modifier) {
    FantasyPanelCard(borderColor = CelestialCyan.copy(alpha = 0.65f), modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("قواعد ساحة القتال (3 مسارات)", style = MaterialTheme.typography.titleMedium, color = CelestialCyan)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0A0F1F))
                    .border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
                    .padding(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("صحة العدو / الزعيم (مرحلتان)", style = MaterialTheme.typography.labelSmall, color = CrimsonBlood, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("عدو 1", "عدو 2", "عدو 3").forEach { lbl ->
                            LaneMiniDiagramBox(lbl, CrimsonBlood, Modifier.weight(1f))
                        }
                    }
                    Text("⇅ كل وحدة تهاجم المسار المقابل أو بطل العدو مباشرة إذا كان فارغاً ⇅", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = RelicGoldBright, textAlign = TextAlign.Center)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("مسار 1", "مسار 2", "مسار 3").forEach { lbl ->
                            LaneMiniDiagramBox(lbl, EmeraldVital, Modifier.weight(1f))
                        }
                    }
                }
            }
            RuleStepRow(Icons.Filled.Bolt, CelestialCyan, "الطاقة", "تزداد كل دور — أنفقها لإنزال البطاقات من يدك إلى المسارات.")
            RuleStepRow(Icons.Filled.Whatshot, Color(0xFFFF7A59), "الكومبو", "إنزال بطاقتين أو أكثر في نفس الدور يفعّل ضرر كومبو إضافي!")
            RuleStepRow(Icons.Filled.AutoAwesome, ArcaneAmethyst, "القدرة الخارقة", "تُشحن مع كل ضربة وتُطلق ضربة ساحقة عند 100%.")
            RuleStepRow(Icons.Filled.Shield, EmeraldVital, "الدروع والحالات", "الدرع يمتص الضرر، والحرق والسم يضربان العدو في كل دور.")
            RuleStepRow(Icons.Filled.CardGiftcard, RelicGoldBright, "ضمان الصناديق", "كل صندوق يضمن بطاقة عالية الندرة تلقائياً بعد عدد محدد من الفتحات.")
        }
    }
}

@Composable
private fun LaneMiniDiagramBox(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RuleStepRow(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, title: String, desc: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(tint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = AntiqueParchment)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MutedMist)
        }
    }
}

/**
 * Visual showcase of all 7 card rarity tiers with real illustrated character thumbnails.
 */
@Composable
fun RarityTiersShowcase(modifier: Modifier = Modifier) {
    val tierSamples = listOf(
        CardRarity.COMMON to CardCategory.WARRIOR,
        CardRarity.UNCOMMON to CardCategory.BEAST,
        CardRarity.RARE to CardCategory.ASSASSIN,
        CardRarity.EPIC to CardCategory.MAGE,
        CardRarity.LEGENDARY to CardCategory.DRAGON,
        CardRarity.MYTHIC to CardCategory.LEGENDARY_HERO,
        CardRarity.ANCIENT to CardCategory.ANCIENT_GOD,
    )
    FantasyPanelCard(borderColor = ArcaneAmethyst.copy(alpha = 0.65f), modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("طبقات وندرة البطاقات الـ 7", style = MaterialTheme.typography.titleMedium, color = ArcaneAmethyst)
            Text("كلما ارتفعت الطبقة زادت القوة والهالة الضوئية والحد الأقصى للمستوى والنجوم.", style = MaterialTheme.typography.bodySmall, color = MutedMist)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tierSamples) { (rarity, category) ->
                    val element = when (rarity) {
                        CardRarity.COMMON -> Element.NATURE
                        CardRarity.UNCOMMON -> Element.ICE
                        CardRarity.RARE -> Element.SHADOW
                        CardRarity.EPIC -> Element.ARCANE
                        CardRarity.LEGENDARY -> Element.FIRE
                        CardRarity.MYTHIC -> Element.LIGHT
                        CardRarity.ANCIENT -> Element.ARCANE
                    }
                    Column(
                        modifier = Modifier
                            .width(86.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0E1324))
                            .border(1.6.dp, rarity.color, RoundedCornerShape(12.dp))
                            .padding(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CardEmblemArt(
                            category = category,
                            element = element,
                            rarity = rarity,
                            visualSeed = rarity.tier * 13,
                            animateAura = rarity.tier >= 5,
                            modifier = Modifier.fillMaxWidth().height(74.dp).clip(RoundedCornerShape(8.dp)),
                        )
                        Text(rarity.displayName, style = MaterialTheme.typography.labelSmall, color = rarity.color, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("م.${rarity.maxLevel} · ★${rarity.maxEvolution}", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = AntiqueParchment)
                    }
                }
            }
        }
    }
}

/**
 * Full-screen scrollable illustrated Rules Guide dialog accessible from Menu, Prep, and Live Battle.
 */
@Composable
fun RulesGuideDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = ObsidianVoid,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 24.dp)
                .border(1.5.dp, RelicGold.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF10162A))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("دليل القوانين والطبقات", style = MaterialTheme.typography.headlineMedium, color = RelicGoldBright)
                        Text("شرح مصوّر وسريع للقتال والعناصر والندرة", style = MaterialTheme.typography.bodySmall, color = MutedMist)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = RelicGold)
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BattleLanesDiagram()
                    ElementalTriangleDiagram()
                    RarityTiersShowcase()
                    Spacer(Modifier.height(4.dp))
                }
                Box(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    GildedActionButton(
                        text = "فهمت — العودة للعبة",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
