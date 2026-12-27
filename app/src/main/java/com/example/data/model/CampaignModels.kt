package com.example.data.model

import androidx.compose.ui.graphics.Color

data class BossDefinition(
    val id: String,
    val name: String,
    val title: String,
    val element: Element,
    val baseHp: Int,
    val baseAtk: Int,
    val ability: AbilityType,
    val phase2Name: String,
    val phase2Desc: String,
    val regionId: Int,
    val visualSeed: Int,
    val rewardChest: ChestType,
    val loreQuote: String,
)

data class RegionDefinition(
    val id: Int,
    val name: String,
    val subtitle: String,
    val themeColor: Color,
    val accentColor: Color,
    val dominantElement: Element,
    val mapX: Float, // Normalized 0..1 on panoramic map
    val mapY: Float, // Normalized 0..1 on panoramic map
    val sealNumber: Int?, // 1..7 for the Seven Ancient Seals
    val bossId: String,
    val loreIntro: String,
    val recommendedPower: Int,
)

data class StageDefinition(
    val id: String,
    val regionId: Int,
    val indexInRegion: Int, // 1..15
    val title: String,
    val type: StageType,
    val enemyName: String,
    val enemyElement: Element,
    val enemyHp: Int,
    val enemyAtk: Int,
    val difficulty: AiDifficulty,
    val coinReward: Int,
    val xpReward: Int,
    val gemReward: Int,
    val chestReward: ChestType?,
    val bossId: String? = null,
    val isSecret: Boolean = false,
    val stageRule: String = "",
)

data class LoreEntry(
    val id: String,
    val chapter: String,
    val title: String,
    val body: String,
    val isSecret: Boolean = false,
    val unlockCondition: String = "",
    val requiredRegionId: Int = 0,
    val requiredBossId: String? = null,
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardCoins: Int,
    val rewardGems: Int,
    val rewardChest: ChestType? = null,
    val rewardTitle: String? = null,
    val isSecret: Boolean = false,
)

data class DailyChallenge(
    val id: String,
    val title: String,
    val description: String,
    val modifierLabel: String,
    val enemyName: String,
    val enemyElement: Element,
    val enemyHp: Int,
    val enemyAtk: Int,
    val difficulty: AiDifficulty,
    val rewardCoins: Int,
    val rewardGems: Int,
    val rewardChest: ChestType,
    val dateKey: String,
)

data class MissionItem(
    val id: String,
    val title: String,
    val isWeekly: Boolean,
    val progress: Int,
    val target: Int,
    val rewardCoins: Int,
    val rewardGems: Int,
    val rewardDust: Int,
    val rewardChest: ChestType?,
    val claimed: Boolean,
)

data class ChestPullCard(
    val card: CardDefinition,
    val isNew: Boolean,
    val fragmentsAdded: Int,
    val pityTriggered: Boolean = false,
)

data class ChestOpenResult(
    val chestType: ChestType,
    val coins: Int,
    val gems: Int,
    val dust: Int,
    val stones: Int,
    val pulls: List<ChestPullCard>,
    val triggeredPity: Boolean,
)
