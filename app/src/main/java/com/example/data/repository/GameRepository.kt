package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.catalog.CardCatalog
import com.example.data.catalog.WorldCatalog
import com.example.data.local.AchievementStateEntity
import com.example.data.local.ChestEntity
import com.example.data.local.DeckEntity
import com.example.data.local.GameDatabase
import com.example.data.local.OwnedCardEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.StageProgressEntity
import com.example.data.model.BattleConfig
import com.example.data.model.BattleResult
import com.example.data.model.CardRarity
import com.example.data.model.ChestOpenResult
import com.example.data.model.ChestPullCard
import com.example.data.model.ChestType
import com.example.data.model.GameMode
import com.example.data.model.MissionItem
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import kotlin.random.Random

class GameRepository(private val database: GameDatabase) {
    private val dao = database.gameDao()

    val profileFlow: Flow<PlayerProfileEntity?> = dao.observeProfile()
    val ownedCardsFlow: Flow<List<OwnedCardEntity>> = dao.observeOwnedCards()
    val decksFlow: Flow<List<DeckEntity>> = dao.observeDecks()
    val stageProgressFlow: Flow<List<StageProgressEntity>> = dao.observeStageProgress()
    val chestsFlow: Flow<List<ChestEntity>> = dao.observeChests()
    val achievementsFlow: Flow<List<AchievementStateEntity>> = dao.observeAchievements()

    suspend fun ensureInitialized() {
        database.withTransaction {
            val existing = dao.getProfileOnce()
            val today = LocalDate.now().toString()
            if (existing == null) {
                dao.upsertProfile(PlayerProfileEntity(dailyDateKey = today))
                val starters = CardCatalog.starterCollectionIds().map { id ->
                    OwnedCardEntity(cardId = id, level = 1, evolution = 0, fragments = 4, copiesPulled = 1)
                }
                dao.upsertOwnedCards(starters)
                val starterCsv = CardCatalog.starterDeckIds().joinToString(",")
                dao.upsertDecks(
                    listOf(
                        DeckEntity(1, "طليعة الفجر", starterCsv),
                        DeckEntity(2, "غضب التنانين", starterCsv),
                        DeckEntity(3, "حجاب الظلال", starterCsv),
                    ),
                )
                // Give 2 starter chests so player experiences the Vault immediately!
                dao.insertChest(ChestEntity(chestTypeName = ChestType.WOODEN.name))
                dao.insertChest(ChestEntity(chestTypeName = ChestType.SILVER.name))
            } else if (existing.dailyDateKey != today) {
                dao.upsertProfile(
                    existing.copy(
                        dailyDateKey = today,
                        dailyWinsToday = 0,
                        dailyChestsToday = 0,
                        dailyUpgradesToday = 0,
                        completedDailyIdsCsv = "",
                        claimedMissionIdsCsv = existing.claimedMissionIdsCsv
                            .split(",")
                            .filter { it.startsWith("wk_") }
                            .joinToString(","),
                    ),
                )
            }
        }
    }

    suspend fun saveDeck(deckId: Int, name: String, cardIds: List<String>) {
        val cleaned = cardIds.distinct().take(10)
        dao.upsertDeck(DeckEntity(deckId = deckId, name = name.ifBlank { "مجموعة $deckId" }, cardIdsCsv = cleaned.joinToString(",")))
    }

    suspend fun setActiveDeck(deckId: Int) {
        val p = dao.getProfileOnce() ?: return
        dao.upsertProfile(p.copy(activeDeckId = deckId))
    }

    suspend fun updateSettings(
        musicEnabled: Boolean? = null,
        sfxEnabled: Boolean? = null,
        musicVolume: Float? = null,
        sfxVolume: Float? = null,
        fastCombat: Boolean? = null,
        playerName: String? = null,
        selectedTitle: String? = null,
    ) {
        val p = dao.getProfileOnce() ?: return
        dao.upsertProfile(
            p.copy(
                musicEnabled = musicEnabled ?: p.musicEnabled,
                sfxEnabled = sfxEnabled ?: p.sfxEnabled,
                musicVolume = musicVolume ?: p.musicVolume,
                sfxVolume = sfxVolume ?: p.sfxVolume,
                fastCombat = fastCombat ?: p.fastCombat,
                playerName = playerName?.trim()?.take(18)?.ifBlank { p.playerName } ?: p.playerName,
                selectedTitle = selectedTitle ?: p.selectedTitle,
            ),
        )
    }

    suspend fun upgradeCard(cardId: String): Boolean = database.withTransaction {
        val p = dao.getProfileOnce() ?: return@withTransaction false
        val owned = dao.getOwnedCard(cardId) ?: return@withTransaction false
        val def = CardCatalog.getById(cardId) ?: return@withTransaction false
        if (owned.level >= def.rarity.maxLevel) return@withTransaction false
        val coinCost = def.upgradeCoinCost(owned.level)
        val fragCost = def.upgradeFragmentCost(owned.level)
        if (p.coins < coinCost || owned.fragments < fragCost) return@withTransaction false
        dao.upsertOwnedCard(owned.copy(level = owned.level + 1, fragments = owned.fragments - fragCost))
        dao.upsertProfile(
            p.copy(
                coins = p.coins - coinCost,
                totalUpgrades = p.totalUpgrades + 1,
                dailyUpgradesToday = p.dailyUpgradesToday + 1,
            ),
        )
        true
    }

    suspend fun evolveCard(cardId: String): Boolean = database.withTransaction {
        val p = dao.getProfileOnce() ?: return@withTransaction false
        val owned = dao.getOwnedCard(cardId) ?: return@withTransaction false
        val def = CardCatalog.getById(cardId) ?: return@withTransaction false
        if (owned.evolution >= def.rarity.maxEvolution) return@withTransaction false
        val lvlReq = def.evolveLevelReq(owned.evolution)
        val stoneCost = def.evolveStoneCost(owned.evolution)
        val coinCost = def.evolveCoinCost(owned.evolution)
        if (owned.level < lvlReq || p.evolutionStones < stoneCost || p.coins < coinCost) return@withTransaction false
        dao.upsertOwnedCard(owned.copy(evolution = owned.evolution + 1))
        dao.upsertProfile(
            p.copy(
                coins = p.coins - coinCost,
                evolutionStones = p.evolutionStones - stoneCost,
                totalEvolutions = p.totalEvolutions + 1,
            ),
        )
        true
    }

    suspend fun craftCard(cardId: String): Boolean = database.withTransaction {
        val p = dao.getProfileOnce() ?: return@withTransaction false
        val existing = dao.getOwnedCard(cardId)
        if (existing != null) return@withTransaction false
        val def = CardCatalog.getById(cardId) ?: return@withTransaction false
        if (p.arcaneDust < def.rarity.craftDustCost) return@withTransaction false
        dao.upsertOwnedCard(OwnedCardEntity(cardId = cardId, level = 1, evolution = 0, fragments = 0, copiesPulled = 1))
        dao.upsertProfile(p.copy(arcaneDust = p.arcaneDust - def.rarity.craftDustCost))
        true
    }

    suspend fun mergeFragmentsToDust(cardId: String, amount: Int = 5): Boolean = database.withTransaction {
        val p = dao.getProfileOnce() ?: return@withTransaction false
        val owned = dao.getOwnedCard(cardId) ?: return@withTransaction false
        val def = CardCatalog.getById(cardId) ?: return@withTransaction false
        if (owned.fragments < amount) return@withTransaction false
        val dustGain = amount * (2 + def.rarity.tier * 2)
        dao.upsertOwnedCard(owned.copy(fragments = owned.fragments - amount))
        dao.upsertProfile(p.copy(arcaneDust = p.arcaneDust + dustGain))
        true
    }

    suspend fun buyChestWithGems(chestType: ChestType, gemCost: Int): Boolean = database.withTransaction {
        val p = dao.getProfileOnce() ?: return@withTransaction false
        if (p.gems < gemCost) return@withTransaction false
        dao.upsertProfile(p.copy(gems = p.gems - gemCost))
        dao.insertChest(ChestEntity(chestTypeName = chestType.name))
        true
    }

    fun getPityCount(profile: PlayerProfileEntity, type: ChestType): Int = when (type) {
        ChestType.WOODEN -> profile.pityCounterWooden
        ChestType.SILVER -> profile.pityCounterSilver
        ChestType.GOLDEN -> profile.pityCounterGolden
        ChestType.CRYSTAL -> profile.pityCounterCrystal
        ChestType.EPIC -> profile.pityCounterEpic
        ChestType.LEGENDARY -> profile.pityCounterLegendary
        ChestType.MYTHIC -> profile.pityCounterMythic
        ChestType.ANCIENT_DRAGON -> profile.pityCounterAncient
    }

    private fun withPityCount(profile: PlayerProfileEntity, type: ChestType, value: Int): PlayerProfileEntity = when (type) {
        ChestType.WOODEN -> profile.copy(pityCounterWooden = value)
        ChestType.SILVER -> profile.copy(pityCounterSilver = value)
        ChestType.GOLDEN -> profile.copy(pityCounterGolden = value)
        ChestType.CRYSTAL -> profile.copy(pityCounterCrystal = value)
        ChestType.EPIC -> profile.copy(pityCounterEpic = value)
        ChestType.LEGENDARY -> profile.copy(pityCounterLegendary = value)
        ChestType.MYTHIC -> profile.copy(pityCounterMythic = value)
        ChestType.ANCIENT_DRAGON -> profile.copy(pityCounterAncient = value)
    }

    suspend fun openChest(chestId: Long): ChestOpenResult? = database.withTransaction {
        val chest = dao.getChest(chestId) ?: return@withTransaction null
        val profile = dao.getProfileOnce() ?: return@withTransaction null
        val chestType = ChestType.entries.firstOrNull { it.name == chest.chestTypeName } ?: ChestType.WOODEN
        val rng = Random(System.nanoTime())

        val currentPity = getPityCount(profile, chestType)
        val guaranteedPity = currentPity + 1 >= chestType.pityThreshold
        var hitTargetRarity = false
        var triggeredPity = false

        val ownedMap = dao.getOwnedCardsOnce().associateBy { it.cardId }.toMutableMap()
        val pulls = mutableListOf<ChestPullCard>()

        for (i in 0 until chestType.cardPulls) {
            val forceTarget = guaranteedPity && !hitTargetRarity && i == chestType.cardPulls - 1
            val rarity = if (forceTarget) {
                triggeredPity = true
                chestType.pityTargetRarity
            } else {
                rollRarity(chestType, currentPity, rng)
            }
            if (rarity.tier >= chestType.pityTargetRarity.tier) hitTargetRarity = true

            val pool = CardCatalog.byRarity(rarity)
            val chosen = if (pool.isNotEmpty()) {
                // Slightly favor unowned cards for exciting discovery
                val unowned = pool.filter { !ownedMap.containsKey(it.id) }
                if (unowned.isNotEmpty() && rng.nextFloat() < 0.65f) {
                    unowned[rng.nextInt(unowned.size)]
                } else {
                    pool[rng.nextInt(pool.size)]
                }
            } else {
                CardCatalog.allCards.random(rng)
            }

            val existing = ownedMap[chosen.id]
            if (existing == null) {
                val created = OwnedCardEntity(cardId = chosen.id, level = 1, evolution = 0, fragments = 0, copiesPulled = 1)
                ownedMap[chosen.id] = created
                dao.upsertOwnedCard(created)
                pulls.add(ChestPullCard(card = chosen, isNew = true, fragmentsAdded = 0, pityTriggered = forceTarget))
            } else {
                val frags = chosen.rarity.dupeFragments
                val updated = existing.copy(fragments = existing.fragments + frags, copiesPulled = existing.copiesPulled + 1)
                ownedMap[chosen.id] = updated
                dao.upsertOwnedCard(updated)
                pulls.add(ChestPullCard(card = chosen, isNew = false, fragmentsAdded = frags, pityTriggered = forceTarget))
            }
        }

        val coins = rng.nextInt(chestType.coinsMin, chestType.coinsMax + 1)
        val gems = rng.nextInt(chestType.gemsMin, chestType.gemsMax + 1)
        val dust = rng.nextInt(chestType.dustMin, chestType.dustMax + 1)
        val stones = if (rng.nextFloat() < chestType.stoneChance) {
            if (chestType.ordinal >= ChestType.LEGENDARY.ordinal) 2 else 1
        } else 0

        val nextPity = if (hitTargetRarity) 0 else currentPity + 1
        val updatedProfile = withPityCount(
            profile.copy(
                coins = profile.coins + coins,
                gems = profile.gems + gems,
                arcaneDust = profile.arcaneDust + dust,
                evolutionStones = profile.evolutionStones + stones,
                totalChestsOpened = profile.totalChestsOpened + 1,
                dailyChestsToday = profile.dailyChestsToday + 1,
            ),
            chestType,
            nextPity,
        )
        dao.upsertProfile(updatedProfile)
        dao.deleteChest(chestId)

        ChestOpenResult(
            chestType = chestType,
            coins = coins,
            gems = gems,
            dust = dust,
            stones = stones,
            pulls = pulls,
            triggeredPity = triggeredPity,
        )
    }

    private fun rollRarity(chestType: ChestType, pity: Int, rng: Random): CardRarity {
        // Progressive pity boost increases odds for target rarity and above!
        val boost = 1f + pity * 0.25f
        val adjusted = chestType.rarityWeights.map { (rarity, weight) ->
            val w = if (rarity.tier >= chestType.pityTargetRarity.tier) weight * boost else weight
            rarity to w
        }
        val total = adjusted.sumOf { it.second.toDouble() }.toFloat()
        var roll = rng.nextFloat() * total
        for ((rarity, w) in adjusted) {
            roll -= w
            if (roll <= 0f) return rarity
        }
        return adjusted.first().first
    }

    suspend fun recordBattleResult(
        config: BattleConfig,
        victory: Boolean,
        turns: Int,
        totalDamageDealt: Int,
        maxSingleHit: Int,
        crits: Int,
        combos: Int,
        ultimates: Int,
        remainingPlayerHp: Int,
    ): BattleResult = database.withTransaction {
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val isTraining = config.mode == GameMode.TRAINING_ARENA

        val coinsEarned = if (victory && !isTraining) config.coinReward else if (!isTraining) (config.coinReward * 0.2f).toInt() else 0
        val xpEarned = if (victory && !isTraining) config.xpReward else if (!isTraining) (config.xpReward * 0.25f).toInt() else 0
        val gemsEarned = if (victory && !isTraining) config.gemReward else 0
        val dustEarned = if (victory && !isTraining) (10 + config.regionId * 4 + if (config.bossDefinition != null) 45 else 0) else 0
        val stonesEarned = if (victory && !isTraining && (config.bossDefinition != null || (config.mode == GameMode.TREASURE_HUNT && Random.nextFloat() < 0.45f))) 1 else 0
        val chestEarned = if (victory && !isTraining) config.chestReward else null

        if (chestEarned != null) {
            dao.insertChest(ChestEntity(chestTypeName = chestEarned.name))
        }

        // Level up calculation
        var level = profile.level
        var xp = profile.xp + xpEarned
        var leveledUp = false
        while (xp >= xpNeededForLevel(level)) {
            xp -= xpNeededForLevel(level)
            level += 1
            leveledUp = true
        }

        val bonusLevelCoins = if (leveledUp) 120 else 0
        val bonusLevelGems = if (leveledUp) 12 else 0

        var unlockedRegion = profile.highestRegionUnlocked
        val bossesSet = csvToSet(profile.bossesDefeatedCsv).toMutableSet()
        var unlockedLoreTitle: String? = null

        if (victory && config.stageId != null) {
            val prev = dao.getStageProgress(config.stageId)
            val stars = if (turns <= 6) 3 else if (turns <= 10) 2 else 1
            dao.upsertStageProgress(
                StageProgressEntity(
                    stageId = config.stageId,
                    regionId = config.regionId,
                    cleared = true,
                    stars = maxOf(prev?.stars ?: 0, stars),
                    clearCount = (prev?.clearCount ?: 0) + 1,
                ),
            )
            // Unlock next region when stage 15 boss or 10 stages cleared!
            if (config.stageId.endsWith("_s15") || config.stageId.endsWith("_s10")) {
                unlockedRegion = maxOf(unlockedRegion, (config.regionId + 1).coerceAtMost(10))
            }
        }

        if (victory && config.bossDefinition != null && !isTraining) {
            val newlySlain = bossesSet.add(config.bossDefinition.id)
            if (newlySlain) {
                WorldCatalog.loreEntries.firstOrNull { it.requiredBossId == config.bossDefinition.id }?.let {
                    unlockedLoreTitle = it.title
                }
            }
        }

        val completedDailySet = csvToSet(profile.completedDailyIdsCsv).toMutableSet()
        if (victory && config.dailyChallengeId != null) {
            completedDailySet.add(config.dailyChallengeId)
        }

        val newProfile = profile.copy(
            level = level,
            xp = xp,
            coins = profile.coins + coinsEarned + bonusLevelCoins,
            gems = profile.gems + gemsEarned + bonusLevelGems,
            arcaneDust = profile.arcaneDust + dustEarned,
            evolutionStones = profile.evolutionStones + stonesEarned,
            highestRegionUnlocked = unlockedRegion,
            totalWins = profile.totalWins + if (victory && !isTraining) 1 else 0,
            totalLosses = profile.totalLosses + if (!victory && !isTraining) 1 else 0,
            totalDamageDealt = profile.totalDamageDealt + totalDamageDealt,
            maxSingleHit = maxOf(profile.maxSingleHit, maxSingleHit),
            totalCrits = profile.totalCrits + crits,
            totalCombos = profile.totalCombos + combos,
            totalUltimates = profile.totalUltimates + ultimates,
            bestEndlessFloor = if (victory && config.mode == GameMode.ENDLESS_DUNGEON) maxOf(profile.bestEndlessFloor, config.floorOrWave) else profile.bestEndlessFloor,
            bestSurvivalStreak = if (victory && config.mode == GameMode.SURVIVAL_ARENA) maxOf(profile.bestSurvivalStreak, config.floorOrWave) else profile.bestSurvivalStreak,
            towerFloor = if (victory && config.mode == GameMode.TOWER_OF_ETERNITY && config.floorOrWave >= profile.towerFloor) profile.towerFloor + 1 else profile.towerFloor,
            bossRushBest = if (victory && config.mode == GameMode.BOSS_RUSH) maxOf(profile.bossRushBest, config.floorOrWave) else profile.bossRushBest,
            treasureHuntsWon = profile.treasureHuntsWon + if (victory && config.mode == GameMode.TREASURE_HUNT) 1 else 0,
            dailyWinsToday = profile.dailyWinsToday + if (victory && !isTraining) 1 else 0,
            completedDailyIdsCsv = completedDailySet.joinToString(","),
            bossesDefeatedCsv = bossesSet.joinToString(","),
        )
        dao.upsertProfile(newProfile)

        val showDungeonPicker = victory && config.mode == GameMode.ENDLESS_DUNGEON && config.floorOrWave % 3 == 0

        BattleResult(
            victory = victory,
            config = config,
            turns = turns,
            totalDamageDealt = totalDamageDealt,
            maxSingleHit = maxSingleHit,
            critsLanded = crits,
            combosTriggered = combos,
            ultimatesUsed = ultimates,
            coinsEarned = coinsEarned + bonusLevelCoins,
            xpEarned = xpEarned,
            gemsEarned = gemsEarned + bonusLevelGems,
            dustEarned = dustEarned,
            stonesEarned = stonesEarned,
            chestEarned = chestEarned,
            leveledUp = leveledUp,
            newLevel = level,
            remainingPlayerHp = remainingPlayerHp,
            showDungeonRewardPicker = showDungeonPicker,
            unlockedLoreTitle = unlockedLoreTitle,
        )
    }

    suspend fun claimAchievement(id: String): Boolean = database.withTransaction {
        val profile = dao.getProfileOnce() ?: return@withTransaction false
        val def = WorldCatalog.achievements.firstOrNull { it.id == id } ?: return@withTransaction false
        val ownedCards = dao.getOwnedCardsOnce()
        val progress = computeAchievementProgress(id, profile, ownedCards)
        if (progress < def.target) return@withTransaction false
        dao.upsertAchievement(AchievementStateEntity(id, claimed = true))
        if (def.rewardChest != null) {
            dao.insertChest(ChestEntity(chestTypeName = def.rewardChest.name))
        }
        val titles = csvToSet(profile.unlockedTitlesCsv).toMutableSet()
        if (def.rewardTitle != null) titles.add(def.rewardTitle)
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + def.rewardCoins,
                gems = profile.gems + def.rewardGems,
                unlockedTitlesCsv = titles.joinToString(","),
            ),
        )
        true
    }

    fun computeAchievementProgress(
        id: String,
        profile: PlayerProfileEntity,
        ownedCards: List<OwnedCardEntity>,
    ): Int = when (id) {
        "ach_first_win", "ach_wins_10", "ach_wins_50" -> profile.totalWins
        "ach_boss_1", "ach_boss_5", "ach_boss_10" -> csvToSet(profile.bossesDefeatedCsv).size
        "ach_chest_5", "ach_chest_25" -> profile.totalChestsOpened
        "ach_cards_30", "ach_cards_75", "ach_cards_120" -> ownedCards.size
        "ach_upgrades_5" -> profile.totalUpgrades
        "ach_evolve_1" -> profile.totalEvolutions
        "ach_combos_10" -> profile.totalCombos
        "ach_crits_25" -> profile.totalCrits
        "ach_tower_10" -> profile.towerFloor - 1
        "ach_survival_5" -> profile.bestSurvivalStreak
        "ach_secret_ancient" -> ownedCards.count { CardCatalog.getById(it.cardId)?.rarity == CardRarity.ANCIENT }
        else -> 0
    }

    fun buildMissions(profile: PlayerProfileEntity): List<MissionItem> {
        val claimed = csvToSet(profile.claimedMissionIdsCsv)
        return listOf(
            MissionItem("d_win_3", "فُز في 3 معارك اليوم", false, profile.dailyWinsToday, 3, 150, 12, 25, ChestType.WOODEN, "d_win_3" in claimed),
            MissionItem("d_chest_1", "افتح صندوق كنز واحد", false, profile.dailyChestsToday, 1, 90, 8, 20, null, "d_chest_1" in claimed),
            MissionItem("d_upg_1", "طوّر بطاقة واحدة", false, profile.dailyUpgradesToday, 1, 100, 10, 30, null, "d_upg_1" in claimed),
            MissionItem("wk_wins_15", "أسبوعية: فُز في 15 معركة", true, profile.totalWins.coerceAtMost(15), 15, 450, 35, 100, ChestType.GOLDEN, "wk_wins_15" in claimed),
            MissionItem("wk_chests_5", "أسبوعية: افتح 5 صناديق", true, profile.totalChestsOpened.coerceAtMost(5), 5, 320, 25, 80, ChestType.SILVER, "wk_chests_5" in claimed),
            MissionItem("wk_boss_1", "أسبوعية: اهزم زعيماً رئيسياً", true, csvToSet(profile.bossesDefeatedCsv).size.coerceAtMost(1), 1, 500, 45, 120, ChestType.CRYSTAL, "wk_boss_1" in claimed),
        )
    }

    suspend fun claimMission(missionId: String): Boolean = database.withTransaction {
        val profile = dao.getProfileOnce() ?: return@withTransaction false
        val mission = buildMissions(profile).firstOrNull { it.id == missionId } ?: return@withTransaction false
        if (mission.claimed || mission.progress < mission.target) return@withTransaction false
        val claimed = csvToSet(profile.claimedMissionIdsCsv).toMutableSet()
        claimed.add(missionId)
        if (mission.rewardChest != null) {
            dao.insertChest(ChestEntity(chestTypeName = mission.rewardChest.name))
        }
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + mission.rewardCoins,
                gems = profile.gems + mission.rewardGems,
                arcaneDust = profile.arcaneDust + mission.rewardDust,
                claimedMissionIdsCsv = claimed.joinToString(","),
            ),
        )
        true
    }

    suspend fun claimCollectionMilestone(milestoneCount: Int): Boolean = database.withTransaction {
        val profile = dao.getProfileOnce() ?: return@withTransaction false
        val ownedCount = dao.getOwnedCardsOnce().size
        val claimed = csvToSet(profile.claimedMilestonesCsv).toMutableSet()
        val key = milestoneCount.toString()
        if (ownedCount < milestoneCount || key in claimed) return@withTransaction false
        val (gems, chest) = when (milestoneCount) {
            25 -> 25 to ChestType.SILVER
            50 -> 50 to ChestType.GOLDEN
            80 -> 90 to ChestType.CRYSTAL
            110 -> 140 to ChestType.LEGENDARY
            140 -> 220 to ChestType.MYTHIC
            156 -> 350 to ChestType.ANCIENT_DRAGON
            else -> return@withTransaction false
        }
        claimed.add(key)
        dao.insertChest(ChestEntity(chestTypeName = chest.name))
        dao.upsertProfile(
            profile.copy(
                gems = profile.gems + gems,
                claimedMilestonesCsv = claimed.joinToString(","),
            ),
        )
        true
    }

    suspend fun resetAllProgress() {
        database.withTransaction {
            dao.clearAchievements()
            dao.clearChests()
            dao.clearStages()
            dao.clearDecks()
            dao.clearCards()
            dao.clearProfile()
        }
        ensureInitialized()
    }

    companion object {
        fun xpNeededForLevel(level: Int): Int = 80 + (level - 1) * 45

        fun csvToSet(csv: String): Set<String> =
            csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

        fun csvToList(csv: String): List<String> =
            csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
