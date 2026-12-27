package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val playerName: String = "Champion",
    val selectedTitle: String = "Deckbearer",
    val level: Int = 1,
    val xp: Int = 0,
    val coins: Int = 450,
    val gems: Int = 60,
    val arcaneDust: Int = 120,
    val evolutionStones: Int = 2,
    val activeDeckId: Int = 1,
    val highestRegionUnlocked: Int = 1,
    val pityCounterWooden: Int = 0,
    val pityCounterSilver: Int = 0,
    val pityCounterGolden: Int = 0,
    val pityCounterCrystal: Int = 0,
    val pityCounterEpic: Int = 0,
    val pityCounterLegendary: Int = 0,
    val pityCounterMythic: Int = 0,
    val pityCounterAncient: Int = 0,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val musicVolume: Float = 0.45f,
    val sfxVolume: Float = 0.75f,
    val fastCombat: Boolean = false,
    // Lifetime Stats
    val totalWins: Int = 0,
    val totalLosses: Int = 0,
    val totalDamageDealt: Int = 0,
    val maxSingleHit: Int = 0,
    val totalCrits: Int = 0,
    val totalCombos: Int = 0,
    val totalUltimates: Int = 0,
    val totalChestsOpened: Int = 0,
    val totalUpgrades: Int = 0,
    val totalEvolutions: Int = 0,
    val bestEndlessFloor: Int = 0,
    val bestSurvivalStreak: Int = 0,
    val towerFloor: Int = 1,
    val bossRushBest: Int = 0,
    val treasureHuntsWon: Int = 0,
    val dailyDateKey: String = "",
    val dailyWinsToday: Int = 0,
    val dailyChestsToday: Int = 0,
    val dailyUpgradesToday: Int = 0,
    val completedDailyIdsCsv: String = "",
    val claimedMissionIdsCsv: String = "",
    val claimedMilestonesCsv: String = "",
    val bossesDefeatedCsv: String = "",
    val unlockedTitlesCsv: String = "حامل المجموعة",
)

@Entity(tableName = "owned_cards")
data class OwnedCardEntity(
    @PrimaryKey val cardId: String,
    val level: Int = 1,
    val evolution: Int = 0,
    val fragments: Int = 0,
    val copiesPulled: Int = 1,
)

@Entity(tableName = "decks")
data class DeckEntity(
    @PrimaryKey val deckId: Int,
    val name: String,
    val cardIdsCsv: String,
)

@Entity(tableName = "stage_progress")
data class StageProgressEntity(
    @PrimaryKey val stageId: String,
    val regionId: Int,
    val cleared: Boolean = false,
    val stars: Int = 0,
    val clearCount: Int = 0,
)

@Entity(tableName = "chests")
data class ChestEntity(
    @PrimaryKey(autoGenerate = true) val chestId: Long = 0,
    val chestTypeName: String,
    val earnedTimestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "achievements")
data class AchievementStateEntity(
    @PrimaryKey val achievementId: String,
    val claimed: Boolean = false,
)
