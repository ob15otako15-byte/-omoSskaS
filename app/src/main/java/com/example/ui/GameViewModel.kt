package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.CardCatalog
import com.example.data.catalog.WorldCatalog
import com.example.data.local.AchievementStateEntity
import com.example.data.local.ChestEntity
import com.example.data.local.DeckEntity
import com.example.data.local.GameDatabase
import com.example.data.local.OwnedCardEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.StageProgressEntity
import com.example.data.model.AiDifficulty
import com.example.data.model.BattleConfig
import com.example.data.model.BattleResult
import com.example.data.model.BattleState
import com.example.data.model.ChestOpenResult
import com.example.data.model.ChestType
import com.example.data.model.DailyChallenge
import com.example.data.model.DungeonBuff
import com.example.data.model.Element
import com.example.data.model.GameMode
import com.example.data.model.MissionItem
import com.example.data.model.OwnedCardUi
import com.example.data.model.StageDefinition
import com.example.data.repository.GameRepository
import com.example.engine.AudioEngine
import com.example.engine.CombatEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EndlessRunState(
    val floor: Int = 1,
    val carryOverHp: Int? = null,
    val bonusAtk: Int = 0,
    val bonusHp: Int = 0,
    val bonusShield: Int = 0,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val database = GameDatabase.getInstance(application)
    val repository = GameRepository(database)
    val audio = AudioEngine()

    val profile: StateFlow<PlayerProfileEntity> = repository.profileFlow
        .combine(MutableStateFlow(Unit)) { p, _ -> p ?: PlayerProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerProfileEntity())

    val ownedCardsMap: StateFlow<Map<String, OwnedCardEntity>> = repository.ownedCardsFlow
        .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.cardId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val allCardsUi: StateFlow<List<OwnedCardUi>> = ownedCardsMap
        .combine(MutableStateFlow(CardCatalog.allCards)) { ownedMap, catalog ->
            catalog.map { def ->
                val e = ownedMap[def.id]
                if (e != null) {
                    OwnedCardUi(def, owned = true, level = e.level, evolution = e.evolution, fragments = e.fragments, copiesPulled = e.copiesPulled)
                } else {
                    OwnedCardUi(def, owned = false)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val decks: StateFlow<List<DeckEntity>> = repository.decksFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val stageProgressMap: StateFlow<Map<String, StageProgressEntity>> = repository.stageProgressFlow
        .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.stageId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val chests: StateFlow<List<ChestEntity>> = repository.chestsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val achievementStates: StateFlow<Map<String, AchievementStateEntity>> = repository.achievementsFlow
        .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.achievementId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val _selectedRegionId = MutableStateFlow(1)
    val selectedRegionId: StateFlow<Int> = _selectedRegionId.asStateFlow()

    private val _selectedCardId = MutableStateFlow("war_01")
    val selectedCardId: StateFlow<String> = _selectedCardId.asStateFlow()

    private val _pendingBattleConfig = MutableStateFlow<BattleConfig?>(null)
    val pendingBattleConfig: StateFlow<BattleConfig?> = _pendingBattleConfig.asStateFlow()

    private val _battleState = MutableStateFlow<BattleState?>(null)
    val battleState: StateFlow<BattleState?> = _battleState.asStateFlow()

    private val _battleResult = MutableStateFlow<BattleResult?>(null)
    val battleResult: StateFlow<BattleResult?> = _battleResult.asStateFlow()

    private val _chestOpenResult = MutableStateFlow<ChestOpenResult?>(null)
    val chestOpenResult: StateFlow<ChestOpenResult?> = _chestOpenResult.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _endlessRun = MutableStateFlow(EndlessRunState())
    val endlessRun: StateFlow<EndlessRunState> = _endlessRun.asStateFlow()

    private val _survivalStreak = MutableStateFlow(0)
    val survivalStreak: StateFlow<Int> = _survivalStreak.asStateFlow()
    private val _survivalHp = MutableStateFlow<Int?>(null)

    private val _bossRushIndex = MutableStateFlow(0)

    val dailyChallenges: List<DailyChallenge> = WorldCatalog.generateDailyChallenges()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            repository.profileFlow.collect { p ->
                if (p != null) {
                    audio.updateSettings(p.musicEnabled, p.sfxEnabled, p.musicVolume, p.sfxVolume)
                }
            }
        }
    }

    fun selectRegion(regionId: Int) {
        _selectedRegionId.value = regionId
        audio.playTap()
    }

    fun selectCard(cardId: String) {
        _selectedCardId.value = cardId
        audio.playCardSelect()
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun getActiveDeckCards(): List<OwnedCardUi> {
        val activeDeck = decks.value.firstOrNull { it.deckId == profile.value.activeDeckId }
            ?: decks.value.firstOrNull()
        val ids = activeDeck?.let { GameRepository.csvToList(it.cardIdsCsv) }.orEmpty()
        val map = allCardsUi.value.associateBy { it.definition.id }
        val resolved = ids.mapNotNull { map[it] }.filter { it.owned }
        return if (resolved.size >= 4) resolved else allCardsUi.value.filter { it.owned }.take(10)
    }

    fun activeDeckPower(): Int = getActiveDeckCards().sumOf { it.power }

    fun prepareStageBattle(stage: StageDefinition) {
        val boss = stage.bossId?.let { WorldCatalog.bossById(it) }
        _pendingBattleConfig.value = BattleConfig(
            mode = GameMode.CAMPAIGN,
            title = stage.title,
            subtitle = WorldCatalog.regionById(stage.regionId).name,
            stageId = stage.id,
            regionId = stage.regionId,
            bossDefinition = boss,
            enemyName = stage.enemyName,
            enemyElement = stage.enemyElement,
            enemyMaxHp = stage.enemyHp,
            enemyBaseAtk = stage.enemyAtk,
            difficulty = stage.difficulty,
            coinReward = stage.coinReward,
            xpReward = stage.xpReward,
            gemReward = stage.gemReward,
            chestReward = stage.chestReward,
            stageRule = stage.stageRule,
        )
        audio.playTap()
    }

    fun prepareEndlessBattle(reset: Boolean = false) {
        if (reset) _endlessRun.value = EndlessRunState()
        val run = _endlessRun.value
        val f = run.floor
        val elem = Element.entries[f % Element.entries.size]
        _pendingBattleConfig.value = BattleConfig(
            mode = GameMode.ENDLESS_DUNGEON,
            title = "طابق الزنزانة $f",
            subtitle = "الزنزانة اللانهائية",
            regionId = ((f - 1) / 3 + 1).coerceAtMost(10),
            enemyName = "حارس السرداب م.$f",
            enemyElement = elem,
            enemyMaxHp = 70 + f * 32,
            enemyBaseAtk = 8 + f * 3,
            difficulty = if (f >= 8) AiDifficulty.MYTHIC_MIND else if (f >= 4) AiDifficulty.WARLORD else AiDifficulty.TACTICIAN,
            coinReward = 65 + f * 24,
            xpReward = 40 + f * 14,
            gemReward = if (f % 3 == 0) 15 else 3,
            chestReward = when {
                f % 9 == 0 -> ChestType.LEGENDARY
                f % 6 == 0 -> ChestType.CRYSTAL
                f % 3 == 0 -> ChestType.GOLDEN
                else -> ChestType.WOODEN
            },
            floorOrWave = f,
            carryOverHp = run.carryOverHp,
            dungeonBuffAtk = run.bonusAtk,
            dungeonBuffHp = run.bonusHp,
            dungeonBuffShield = run.bonusShield,
            stageRule = if (f % 3 == 0) "طابق مميز: اختر ميزة من 3 بعد الفوز!" else "تنتقل صحتك معك بين الطوابق.",
        )
    }

    fun applyDungeonBuff(buff: DungeonBuff) {
        val current = _endlessRun.value
        val maxHp = 110 + (profile.value.level - 1) * 14 + current.bonusHp + buff.hpBonus
        val baseHp = current.carryOverHp ?: maxHp
        val healed = (baseHp + (maxHp * buff.healPct).toInt()).coerceAtMost(maxHp)
        _endlessRun.value = current.copy(
            floor = current.floor + 1,
            carryOverHp = healed,
            bonusAtk = current.bonusAtk + buff.atkBonus,
            bonusHp = current.bonusHp + buff.hpBonus,
            bonusShield = current.bonusShield + buff.startShield,
        )
        showToast("تم تفعيل الميزة: ${buff.title}!")
    }

    fun prepareSurvivalBattle(reset: Boolean = false) {
        if (reset) {
            _survivalStreak.value = 0
            _survivalHp.value = null
        }
        val wave = _survivalStreak.value + 1
        val elem = Element.entries[(wave * 2) % Element.entries.size]
        _pendingBattleConfig.value = BattleConfig(
            mode = GameMode.SURVIVAL_ARENA,
            title = "موجة البقاء $wave",
            subtitle = "السلسلة: ${_survivalStreak.value}",
            regionId = ((wave - 1) / 2 + 1).coerceAtMost(10),
            enemyName = "منافس الساحة #$wave",
            enemyElement = elem,
            enemyMaxHp = 65 + wave * 28,
            enemyBaseAtk = 8 + wave * 3,
            difficulty = if (wave >= 6) AiDifficulty.WARLORD else AiDifficulty.TACTICIAN,
            coinReward = 60 + wave * 22,
            xpReward = 35 + wave * 12,
            gemReward = 4 + wave,
            chestReward = if (wave % 4 == 0) ChestType.GOLDEN else if (wave % 2 == 0) ChestType.SILVER else null,
            floorOrWave = wave,
            carryOverHp = _survivalHp.value,
            stageRule = "حياة واحدة! تنتقل صحتك المتبقية للموجة التالية.",
        )
    }

    fun prepareDailyChallenge(challenge: DailyChallenge) {
        _pendingBattleConfig.value = BattleConfig(
            mode = GameMode.DAILY_CHALLENGE,
            title = challenge.title,
            subtitle = "يومي · ${challenge.dateKey}",
            regionId = 3,
            enemyName = challenge.enemyName,
            enemyElement = challenge.enemyElement,
            enemyMaxHp = challenge.enemyHp,
            enemyBaseAtk = challenge.enemyAtk,
            difficulty = challenge.difficulty,
            coinReward = challenge.rewardCoins,
            xpReward = 80,
            gemReward = challenge.rewardGems,
            chestReward = challenge.rewardChest,
            dailyChallengeId = challenge.id,
            stageRule = challenge.modifierLabel,
        )
    }

    fun prepareBossRush(bossIndex: Int = _bossRushIndex.value) {
        val clamped = bossIndex.coerceIn(0, WorldCatalog.bosses.lastIndex)
        _bossRushIndex.value = clamped
        val boss = WorldCatalog.bosses[clamped]
        _pendingBattleConfig.value = BattleConfig(
            mode = GameMode.BOSS_RUSH,
            title = boss.name,
            subtitle = "هجوم الزعماء ${clamped + 1}/10",
            regionId = boss.regionId,
            bossDefinition = boss,
            enemyName = boss.name,
            enemyElement = boss.element,
            enemyMaxHp = boss.baseHp,
            enemyBaseAtk = boss.baseAtk,
            difficulty = if (clamped >= 6) AiDifficulty.MYTHIC_MIND else AiDifficulty.WARLORD,
            coinReward = 180 + clamped * 60,
            xpReward = 110 + clamped * 35,
            gemReward = 20 + clamped * 5,
            chestReward = boss.rewardChest,
            floorOrWave = clamped + 1,
            stageRule = "زعماء رئيسيون متتالون · المرحلة الثانية عند 50% صحة!",
        )
    }

    fun prepareTowerBattle() {
        val floor = profile.value.towerFloor
        val elem = Element.entries[floor % Element.entries.size]
        val isBossFloor = floor % 5 == 0
        val boss = if (isBossFloor) WorldCatalog.bosses[((floor / 5) - 1) % WorldCatalog.bosses.size] else null
        _pendingBattleConfig.value = BattleConfig(
            mode = GameMode.TOWER_OF_ETERNITY,
            title = "طابق البرج $floor",
            subtitle = if (isBossFloor) "طابق حارس" else "برج الخلود",
            regionId = ((floor - 1) / 3 + 1).coerceAtMost(10),
            bossDefinition = boss,
            enemyName = boss?.name ?: "حارس الخلود ط$floor",
            enemyElement = boss?.element ?: elem,
            enemyMaxHp = boss?.baseHp ?: (80 + floor * 38),
            enemyBaseAtk = boss?.baseAtk ?: (9 + floor * 3),
            difficulty = if (floor >= 8) AiDifficulty.MYTHIC_MIND else if (floor >= 4) AiDifficulty.WARLORD else AiDifficulty.TACTICIAN,
            coinReward = 90 + floor * 30,
            xpReward = 60 + floor * 18,
            gemReward = if (isBossFloor) 30 else 6,
            chestReward = when {
                floor % 10 == 0 -> ChestType.MYTHIC
                isBossFloor -> ChestType.EPIC
                floor % 2 == 0 -> ChestType.GOLDEN
                else -> ChestType.SILVER
            },
            floorOrWave = floor,
            stageRule = if (isBossFloor) "طابق زعيم: صندوق خرافي/ملحمي ضخم!" else "كل طابق مفتوح يفتح التالي للأبد.",
        )
    }

    fun prepareTreasureHunt(tier: Int) {
        val (title, chest, hp, atk, diff) = when (tier) {
            1 -> listOf("قافلة اللصوص", ChestType.SILVER, 85, 10, AiDifficulty.NOVICE)
            2 -> listOf("الخزنة المذهّبة", ChestType.GOLDEN, 155, 16, AiDifficulty.TACTICIAN)
            3 -> listOf("خزنة البلور", ChestType.CRYSTAL, 240, 22, AiDifficulty.WARLORD)
            else -> listOf("كنز التنين", ChestType.LEGENDARY, 380, 30, AiDifficulty.MYTHIC_MIND)
        }
        val elem = Element.entries[(tier * 2) % Element.entries.size]
        _pendingBattleConfig.value = BattleConfig(
            mode = GameMode.TREASURE_HUNT,
            title = title as String,
            subtitle = "صيد الكنوز — المستوى $tier",
            regionId = tier * 2,
            enemyName = "حارس $title",
            enemyElement = elem,
            enemyMaxHp = hp as Int,
            enemyBaseAtk = atk as Int,
            difficulty = diff as AiDifficulty,
            coinReward = 140 * tier,
            xpReward = 55 * tier,
            gemReward = 10 * tier,
            chestReward = chest as ChestType,
            stageRule = "فرصة مرتفعة للحصول على أحجار التطور!",
        )
    }

    fun prepareTrainingBattle(difficulty: AiDifficulty, element: Element) {
        _pendingBattleConfig.value = BattleConfig(
            mode = GameMode.TRAINING_ARENA,
            title = "نزال تدريبي",
            subtitle = "${difficulty.label} · ${element.displayName}",
            regionId = 1,
            enemyName = "دمية ${element.displayName}",
            enemyElement = element,
            enemyMaxHp = 180,
            enemyBaseAtk = 14,
            difficulty = difficulty,
            coinReward = 0,
            xpReward = 0,
            gemReward = 0,
            chestReward = null,
            stageRule = "وضع تجريبي — لا مكافآت، لتجربة خططك بأمان!",
        )
    }

    fun startPendingBattle() {
        val config = _pendingBattleConfig.value ?: return
        _battleResult.value = null
        _battleState.value = CombatEngine.createInitialBattle(
            config = config,
            deckCards = getActiveDeckCards(),
            playerAccountLevel = profile.value.level,
        )
        audio.startMusic(battleMode = true)
        audio.playCardDeploy()
    }

    fun selectBattleHandCard(instanceId: String) {
        val current = _battleState.value ?: return
        _battleState.value = CombatEngine.selectHandCard(current, instanceId)
        audio.playCardSelect()
    }

    fun playSelectedCardToLane(lane: Int) {
        val current = _battleState.value ?: return
        val selectedId = current.selectedHandInstanceId ?: return
        val next = CombatEngine.playCardToLane(current, selectedId, lane)
        _battleState.value = next
        if (next.totalDamageDealt > current.totalDamageDealt) audio.playHit() else audio.playCardDeploy()
        if (next.isFinished) finishBattle(next)
    }

    fun quickPlayCard(instanceId: String) {
        val current = _battleState.value ?: return
        val card = current.hand.firstOrNull { it.instanceId == instanceId } ?: return
        if (current.energy < card.definition.cost) {
            showToast("الطاقة غير كافية (${current.energy}/${card.definition.cost})")
            return
        }
        // Auto-select smartest open lane (or enemy threat lane)
        val open = (0..2).filter { current.playerLanes[it] == null }
        val lane = if (open.isNotEmpty()) {
            open.maxByOrNull { current.enemyLanes[it]?.attack ?: 0 } ?: open.first()
        } else {
            (0..2).minByOrNull { current.playerLanes[it]?.currentHp ?: 999 } ?: 0
        }
        val next = CombatEngine.playCardToLane(current, instanceId, lane)
        _battleState.value = next
        if (next.totalDamageDealt > current.totalDamageDealt) audio.playHit() else audio.playCardDeploy()
        if (next.isFinished) finishBattle(next)
    }

    fun triggerUltimate() {
        val current = _battleState.value ?: return
        val next = CombatEngine.activateUltimate(current)
        _battleState.value = next
        audio.playLegendaryReveal()
        if (next.isFinished) finishBattle(next)
    }

    fun endBattleTurn() {
        val current = _battleState.value ?: return
        if (!current.isPlayerTurn || current.isFinished) return
        val delayMs = if (profile.value.fastCombat) 160L else 360L
        viewModelScope.launch {
            _battleState.value = current.copy(isAnimating = true)
            delay(delayMs)
            val next = CombatEngine.resolveEndTurn(current)
            _battleState.value = next.copy(isAnimating = false)
            if (next.critsLanded > current.critsLanded) audio.playCrit() else audio.playHit()
            if (next.isFinished) finishBattle(next)
        }
    }

    private fun finishBattle(finalState: BattleState) {
        viewModelScope.launch {
            val result = repository.recordBattleResult(
                config = finalState.config,
                victory = finalState.didWin,
                turns = finalState.turnNumber,
                totalDamageDealt = finalState.totalDamageDealt,
                maxSingleHit = finalState.maxSingleHit,
                crits = finalState.critsLanded,
                combos = finalState.combosTriggered,
                ultimates = finalState.ultimatesUsed,
                remainingPlayerHp = finalState.playerHp,
            )
            if (finalState.config.mode == GameMode.ENDLESS_DUNGEON) {
                if (finalState.didWin) {
                    if (!result.showDungeonRewardPicker) {
                        _endlessRun.value = _endlessRun.value.copy(
                            floor = _endlessRun.value.floor + 1,
                            carryOverHp = finalState.playerHp,
                        )
                    } else {
                        _endlessRun.value = _endlessRun.value.copy(carryOverHp = finalState.playerHp)
                    }
                } else {
                    _endlessRun.value = EndlessRunState()
                }
            } else if (finalState.config.mode == GameMode.SURVIVAL_ARENA) {
                if (finalState.didWin) {
                    _survivalStreak.value += 1
                    _survivalHp.value = finalState.playerHp
                } else {
                    _survivalStreak.value = 0
                    _survivalHp.value = null
                }
            } else if (finalState.config.mode == GameMode.BOSS_RUSH && finalState.didWin) {
                _bossRushIndex.value = (_bossRushIndex.value + 1).coerceAtMost(WorldCatalog.bosses.lastIndex)
            }
            _battleResult.value = result
            audio.startMusic(battleMode = false)
            if (finalState.didWin) audio.playVictory() else audio.playDefeat()
        }
    }

    fun dismissPhaseBanner() {
        _battleState.value = _battleState.value?.copy(phaseBannerText = null)
    }

    fun retreatFromBattle() {
        _battleState.value = null
        audio.startMusic(battleMode = false)
        audio.playTap()
    }

    fun openChest(chestId: Long) {
        viewModelScope.launch {
            audio.playChestShake()
            val result = repository.openChest(chestId)
            if (result != null) {
                _chestOpenResult.value = result
                val hasHigh = result.pulls.any { it.card.rarity.tier >= 5 }
                if (hasHigh) audio.playLegendaryReveal() else audio.playChestOpen()
            }
        }
    }

    fun clearChestResult() {
        _chestOpenResult.value = null
    }

    fun buyChest(type: ChestType, gemCost: Int) {
        viewModelScope.launch {
            val ok = repository.buyChestWithGems(type, gemCost)
            if (ok) {
                audio.playChestOpen()
                showToast("تم إضافة ${type.displayName} إلى الخزنة!")
            } else {
                showToast("الجواهر غير كافية!")
            }
        }
    }

    fun upgradeCard(cardId: String) {
        viewModelScope.launch {
            val ok = repository.upgradeCard(cardId)
            if (ok) {
                audio.playHeal()
                showToast("تم تطوير البطاقة!")
            } else {
                showToast("تحتاج عملات أو شظايا إضافية.")
            }
        }
    }

    fun evolveCard(cardId: String) {
        viewModelScope.launch {
            val ok = repository.evolveCard(cardId)
            if (ok) {
                audio.playLegendaryReveal()
                showToast("تم الارتقاء بالبطاقة!")
            } else {
                showToast("تحقق من المستوى أو الأحجار أو العملات.")
            }
        }
    }

    fun craftCard(cardId: String) {
        viewModelScope.launch {
            val ok = repository.craftCard(cardId)
            if (ok) {
                audio.playLegendaryReveal()
                showToast("تم صنع البطاقة!")
            } else {
                showToast("غبار السحر غير كافٍ.")
            }
        }
    }

    fun mergeFragments(cardId: String) {
        viewModelScope.launch {
            val ok = repository.mergeFragmentsToDust(cardId, 5)
            if (ok) {
                audio.playTap()
                showToast("تم تحويل 5 شظايا إلى غبار سحري!")
            } else {
                showToast("تحتاج 5 شظايا على الأقل.")
            }
        }
    }

    fun saveDeck(deckId: Int, name: String, cardIds: List<String>) {
        viewModelScope.launch {
            repository.saveDeck(deckId, name, cardIds)
            audio.playTap()
            showToast("تم حفظ المجموعة!")
        }
    }

    fun setActiveDeck(deckId: Int) {
        viewModelScope.launch {
            repository.setActiveDeck(deckId)
            audio.playTap()
        }
    }

    fun claimAchievement(id: String) {
        viewModelScope.launch {
            val ok = repository.claimAchievement(id)
            if (ok) {
                audio.playVictory()
                showToast("تم استلام مكافأة الإنجاز!")
            }
        }
    }

    fun claimMission(id: String) {
        viewModelScope.launch {
            val ok = repository.claimMission(id)
            if (ok) {
                audio.playChestOpen()
                showToast("تم استلام مكافأة المهمة!")
            }
        }
    }

    fun claimCollectionMilestone(count: Int) {
        viewModelScope.launch {
            val ok = repository.claimCollectionMilestone(count)
            if (ok) {
                audio.playLegendaryReveal()
                showToast("تم استلام صندوق الإنجاز!")
            }
        }
    }

    fun buildMissions(): List<MissionItem> = repository.buildMissions(profile.value)

    fun updateSettings(
        musicEnabled: Boolean? = null,
        sfxEnabled: Boolean? = null,
        musicVolume: Float? = null,
        sfxVolume: Float? = null,
        fastCombat: Boolean? = null,
        playerName: String? = null,
        selectedTitle: String? = null,
    ) {
        viewModelScope.launch {
            repository.updateSettings(musicEnabled, sfxEnabled, musicVolume, sfxVolume, fastCombat, playerName, selectedTitle)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _endlessRun.value = EndlessRunState()
            _survivalStreak.value = 0
            _survivalHp.value = null
            _bossRushIndex.value = 0
            showToast("تمت إعادة ضبط التقدم.")
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
