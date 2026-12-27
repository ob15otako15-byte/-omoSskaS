package com.example.engine

import com.example.data.catalog.CardCatalog
import com.example.data.model.AbilityType
import com.example.data.model.AiDifficulty
import com.example.data.model.BattleConfig
import com.example.data.model.BattleState
import com.example.data.model.BattleUnit
import com.example.data.model.FloatingText
import com.example.data.model.HandCard
import com.example.data.model.OwnedCardUi
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Pure Kotlin strategic turn-based card battle engine.
 * Supports 3v3 tactical lanes, elemental advantages, all 15 card abilities,
 * status effects (Burn, Poison, Stun, Shield), Combos, Critical Hits,
 * Ultimate charge, multi-phase Boss battles, and smart multi-difficulty AI.
 */
object CombatEngine {
    private val idCounter = AtomicLong(1L)

    fun createInitialBattle(
        config: BattleConfig,
        deckCards: List<OwnedCardUi>,
        playerAccountLevel: Int,
        rng: Random = Random(System.nanoTime()),
    ): BattleState {
        val deck = deckCards.ifEmpty {
            CardCatalog.starterDeckIds().mapNotNull { CardCatalog.getById(it) }.map {
                OwnedCardUi(definition = it, owned = true, level = 1, evolution = 0)
            }
        }
        val handCards = deck.shuffled(rng).map { owned ->
            HandCard(
                instanceId = "hc_${idCounter.getAndIncrement()}",
                definition = owned.definition,
                level = owned.level,
                evolution = owned.evolution,
                attack = owned.attack + config.dungeonBuffAtk,
                health = owned.health + (config.dungeonBuffHp / 2),
                abilityValue = owned.definition.effectiveAbilityValue(owned.level, owned.evolution),
            )
        }
        val initialDraw = handCards.drop(4)
        val initialHand = handCards.take(4)

        val playerMaxHp = 110 + (playerAccountLevel - 1) * 14 + config.dungeonBuffHp
        val playerStartHp = (config.carryOverHp ?: playerMaxHp).coerceIn(1, playerMaxHp)

        // Seed 1 initial enemy vanguard unit for immediate tactical decision-making on Turn 1!
        val enemyStarter = spawnEnemyUnit(config, lane = 1, turn = 1, rng = rng)

        return BattleState(
            config = config,
            turnNumber = 1,
            isPlayerTurn = true,
            energy = 3,
            maxEnergy = 3,
            playerMaxHp = playerMaxHp,
            playerHp = playerStartHp,
            playerShield = config.dungeonBuffShield,
            playerUltimate = 15,
            enemyMaxHp = config.enemyMaxHp,
            enemyHp = config.enemyMaxHp,
            enemyShield = if (config.bossDefinition != null) (config.enemyMaxHp * 0.08f).roundToInt() else 0,
            enemyIntentLabel = describeIntent(config, 1, 1),
            enemyIntentValue = config.enemyBaseAtk,
            enemyLanes = listOf(null, enemyStarter, null),
            drawPile = initialDraw,
            hand = initialHand,
            combatLog = listOf(
                "بدأت المعركة: ${config.enemyName} (${config.enemyElement.displayName})",
                if (config.bossDefinition != null) "\"${config.bossDefinition.loreQuote}\"" else "اختر بطاقة ثم اضغط على مسار للإنزال!",
            ),
        )
    }

    fun selectHandCard(state: BattleState, instanceId: String): BattleState {
        if (!state.isPlayerTurn || state.isFinished) return state
        val next = if (state.selectedHandInstanceId == instanceId) null else instanceId
        return state.copy(selectedHandInstanceId = next)
    }

    fun playCardToLane(
        state: BattleState,
        handInstanceId: String,
        targetLane: Int,
        rng: Random = Random(System.nanoTime()),
    ): BattleState {
        if (!state.isPlayerTurn || state.isFinished || targetLane !in 0..2) return state
        val handCard = state.hand.firstOrNull { it.instanceId == handInstanceId } ?: return state
        if (state.energy < handCard.definition.cost) return state

        var s = state.copy(
            energy = state.energy - handCard.definition.cost,
            hand = state.hand.filterNot { it.instanceId == handInstanceId },
            discardPile = state.discardPile + handCard,
            selectedHandInstanceId = null,
            cardsPlayedThisTurn = state.cardsPlayedThisTurn + 1,
            playerUltimate = (state.playerUltimate + 10 + handCard.definition.cost * 3).coerceAtMost(100),
            floatingTexts = emptyList(),
        )
        val floats = mutableListOf<FloatingText>()
        val logs = s.combatLog.toMutableList()
        val isCombo = state.cardsPlayedThisTurn >= 1
        var comboCount = s.combosTriggered
        if (isCombo) {
            comboCount++
            logs.add("كومبو! ${handCard.definition.name} يضاعف الزخم القتالي!")
        }

        val unit = BattleUnit(
            instanceId = "u_${idCounter.getAndIncrement()}",
            cardId = handCard.definition.id,
            name = handCard.definition.name,
            category = handCard.definition.category,
            rarity = handCard.definition.rarity,
            element = handCard.definition.element,
            cost = handCard.definition.cost,
            attack = handCard.attack,
            maxHp = handCard.health,
            currentHp = handCard.health,
            ability = handCard.definition.ability,
            abilityValue = handCard.abilityValue,
            level = handCard.level,
            evolution = handCard.evolution,
            visualSeed = handCard.definition.visualSeed,
            isPlayer = true,
            lane = targetLane,
            critChance = if (handCard.definition.ability == AbilityType.CRIT_EDGE) (15 + handCard.abilityValue).coerceAtMost(75) else 14,
            lifestealPct = if (handCard.definition.ability == AbilityType.LIFESTEAL) handCard.abilityValue.coerceAtMost(65) else 0,
        )

        val playerLanes = s.playerLanes.toMutableList()
        val existingAlly = playerLanes[targetLane]
        if (existingAlly != null) {
            // Empowering an occupied lane merges vitality & +35% attack surge!
            val merged = existingAlly.copy(
                attack = existingAlly.attack + (unit.attack * 0.55f).roundToInt(),
                maxHp = existingAlly.maxHp + (unit.maxHp * 0.65f).roundToInt(),
                currentHp = (existingAlly.currentHp + (unit.maxHp * 0.65f).roundToInt()),
                shield = existingAlly.shield + 6,
                ability = unit.ability,
                abilityValue = unit.abilityValue,
                rarity = if (unit.rarity.tier > existingAlly.rarity.tier) unit.rarity else existingAlly.rarity,
                element = unit.element,
                name = unit.name,
                category = unit.category,
                visualSeed = unit.visualSeed,
            )
            playerLanes[targetLane] = merged
            logs.add("تعزيز المسار ${targetLane + 1} بواسطة ${unit.name}!")
            floats.add(FloatingText(idCounter.getAndIncrement(), "تعزيز!", "p$targetLane", isShield = true))
        } else {
            playerLanes[targetLane] = unit
            logs.add("تم إنزال ${unit.name} في المسار ${targetLane + 1}.")
        }
        s = s.copy(playerLanes = playerLanes, combosTriggered = comboCount)

        // Trigger entry ability!
        s = triggerAbility(s, unit, targetLane, isCombo, floats, logs, rng)
        s = checkBossPhase(s, floats, logs)
        s = checkVictory(s, logs)
        return s.copy(
            combatLog = logs.takeLast(14),
            floatingTexts = floats,
        )
    }

    private fun triggerAbility(
        initial: BattleState,
        unit: BattleUnit,
        lane: Int,
        isCombo: Boolean,
        floats: MutableList<FloatingText>,
        logs: MutableList<String>,
        rng: Random,
    ): BattleState {
        var s = initial
        val value = if (isCombo && unit.ability == AbilityType.COMBO_BLADE) unit.abilityValue * 2 else unit.abilityValue
        val enemyLanes = s.enemyLanes.toMutableList()
        val playerLanes = s.playerLanes.toMutableList()
        val enemy = enemyLanes[lane]

        when (unit.ability) {
            AbilityType.STRIKE -> {
                s = damageEnemyLaneOrHero(s, lane, value, unit.element, floats, logs, rng, isSkill = true)
            }
            AbilityType.SHIELD_WALL -> {
                val updatedUnit = playerLanes[lane]?.copy(shield = (playerLanes[lane]?.shield ?: 0) + value)
                playerLanes[lane] = updatedUnit
                s = s.copy(playerLanes = playerLanes, playerShield = s.playerShield + value)
                floats.add(FloatingText(idCounter.getAndIncrement(), "+$value درع", "player_hero", isShield = true))
                logs.add("${unit.name} يمنح +$value درعاً!")
            }
            AbilityType.HEAL_PULSE -> {
                val newHeroHp = (s.playerHp + value).coerceAtMost(s.playerMaxHp)
                for (i in 0..2) {
                    playerLanes[i]?.let {
                        playerLanes[i] = it.copy(currentHp = (it.currentHp + value / 2).coerceAtMost(it.maxHp))
                    }
                }
                s = s.copy(playerHp = newHeroHp, playerLanes = playerLanes)
                floats.add(FloatingText(idCounter.getAndIncrement(), "+$value صحة", "player_hero", isHeal = true))
                logs.add("${unit.name} يعالج البطل بمقدار +$value!")
            }
            AbilityType.BURN_AURA -> {
                if (enemy != null) {
                    enemyLanes[lane] = enemy.copy(burnTurns = 3, burnDamage = value)
                    s = s.copy(enemyLanes = enemyLanes)
                    floats.add(FloatingText(idCounter.getAndIncrement(), "حرق!", "e$lane", isStatus = true))
                } else {
                    s = s.copy(enemyBurnTurns = 3, enemyBurnDmg = value)
                    floats.add(FloatingText(idCounter.getAndIncrement(), "حرق!", "enemy_hero", isStatus = true))
                }
                logs.add("${unit.name} يشعل حرقاً ($value/دور).")
            }
            AbilityType.POISON_FANG -> {
                if (enemy != null) {
                    enemyLanes[lane] = enemy.copy(poisonTurns = 3, poisonDamage = value)
                    s = s.copy(enemyLanes = enemyLanes)
                    floats.add(FloatingText(idCounter.getAndIncrement(), "سم!", "e$lane", isStatus = true))
                } else {
                    s = s.copy(enemyPoisonTurns = 3, enemyPoisonDmg = value)
                    floats.add(FloatingText(idCounter.getAndIncrement(), "سم!", "enemy_hero", isStatus = true))
                }
                logs.add("${unit.name} يحقن سماً ($value/دور).")
            }
            AbilityType.FROST_STUN -> {
                if (enemy != null) {
                    enemyLanes[lane] = enemy.copy(stunnedTurns = 1)
                    s = s.copy(enemyLanes = enemyLanes)
                    floats.add(FloatingText(idCounter.getAndIncrement(), "شلل!", "e$lane", isStatus = true))
                    logs.add("${unit.name} يجمّد ${enemy.name}!")
                }
                s = damageEnemyLaneOrHero(s, lane, value, unit.element, floats, logs, rng, isSkill = true)
            }
            AbilityType.CLEAVE -> {
                var hitAny = false
                for (i in 0..2) {
                    if (s.enemyLanes[i] != null) {
                        hitAny = true
                        s = damageEnemyLaneOrHero(s, i, value, unit.element, floats, logs, rng, isSkill = true)
                    }
                }
                if (!hitAny) {
                    s = damageEnemyHero(s, value, unit.element, false, floats, logs)
                }
            }
            AbilityType.ENERGY_SURGE -> {
                val gain = value.coerceIn(1, 2)
                s = s.copy(energy = (s.energy + gain).coerceAtMost(10))
                floats.add(FloatingText(idCounter.getAndIncrement(), "+$gain طاقة", "player_hero", isShield = true))
                logs.add("${unit.name} يستعيد +$gain طاقة!")
            }
            AbilityType.COMBO_BLADE -> {
                s = damageEnemyLaneOrHero(s, lane, value, unit.element, floats, logs, rng, isSkill = true)
            }
            AbilityType.WAR_CRY -> {
                for (i in 0..2) {
                    playerLanes[i]?.let {
                        playerLanes[i] = it.copy(attack = it.attack + value)
                    }
                }
                s = s.copy(playerLanes = playerLanes)
                floats.add(FloatingText(idCounter.getAndIncrement(), "+$value هجوم", "p$lane", isCrit = true))
                logs.add("صرخة الحرب ترفع هجوم الحلفاء +$value!")
            }
            AbilityType.VOID_EXECUTE -> {
                val dmg = if (enemy != null && enemy.currentHp < enemy.maxHp * 0.45f) value * 2
                else if (enemy == null && s.enemyHp < s.enemyMaxHp * 0.45f) value * 2
                else value
                s = damageEnemyLaneOrHero(s, lane, dmg, unit.element, floats, logs, rng, isSkill = true)
            }
            AbilityType.WARD_BREAK -> {
                if (enemy != null) {
                    enemyLanes[lane] = enemy.copy(shield = 0)
                    s = s.copy(enemyLanes = enemyLanes)
                } else {
                    s = s.copy(enemyShield = 0)
                }
                floats.add(FloatingText(idCounter.getAndIncrement(), "كسر!", "enemy_hero", isStatus = true))
                s = damageEnemyLaneOrHero(s, lane, value, unit.element, floats, logs, rng, isSkill = true)
            }
            AbilityType.CATACLYSM -> {
                s = s.copy(playerUltimate = (s.playerUltimate + 22).coerceAtMost(100))
                s = damageEnemyHero(s, value, unit.element, true, floats, logs)
            }
            AbilityType.CRIT_EDGE, AbilityType.LIFESTEAL -> {
                logs.add("دخل ${unit.name} بقدرة ${unit.ability.title} جاهزة!")
            }
        }
        return s
    }

    fun activateUltimate(state: BattleState, rng: Random = Random(System.nanoTime())): BattleState {
        if (!state.isPlayerTurn || state.isFinished || state.playerUltimate < 100) return state
        var s = state.copy(
            playerUltimate = 0,
            ultimatesUsed = state.ultimatesUsed + 1,
            floatingTexts = emptyList(),
            shakeTrigger = System.nanoTime(),
        )
        val floats = mutableListOf<FloatingText>()
        val logs = s.combatLog.toMutableList()
        val ultDmg = 34 + s.playerLanes.filterNotNull().sumOf { it.attack / 2 }
        val ultHeal = 18
        logs.add("القدرة الخارقة: انفجار الختم يضرب الجميع بـ $ultDmg!")
        for (i in 0..2) {
            if (s.enemyLanes[i] != null) {
                s = damageEnemyUnit(s, i, ultDmg, s.config.enemyElement, isCrit = true, floats, logs)
            }
        }
        s = damageEnemyHero(s, ultDmg, s.config.enemyElement, isCrit = true, floats, logs)
        s = s.copy(
            playerHp = (s.playerHp + ultHeal).coerceAtMost(s.playerMaxHp),
            playerShield = s.playerShield + 14,
        )
        floats.add(FloatingText(idCounter.getAndIncrement(), "+$ultHeal صحة", "player_hero", isHeal = true))
        s = checkBossPhase(s, floats, logs)
        s = checkVictory(s, logs)
        return s.copy(combatLog = logs.takeLast(14), floatingTexts = floats)
    }

    fun resolveEndTurn(state: BattleState, rng: Random = Random(System.nanoTime())): BattleState {
        if (!state.isPlayerTurn || state.isFinished) return state
        var s = state.copy(floatingTexts = emptyList(), selectedHandInstanceId = null)
        val floats = mutableListOf<FloatingText>()
        val logs = s.combatLog.toMutableList()

        // 1. Player units attack opposite lane or Enemy Hero!
        for (lane in 0..2) {
            val attacker = s.playerLanes[lane] ?: continue
            if (attacker.stunnedTurns > 0) {
                val lanes = s.playerLanes.toMutableList()
                lanes[lane] = attacker.copy(stunnedTurns = attacker.stunnedTurns - 1)
                s = s.copy(playerLanes = lanes)
                logs.add("${attacker.name} مشلول ويفوّت الهجوم!")
                continue
            }
            val isCrit = rng.nextInt(100) < attacker.critChance
            val critMult = if (isCrit) 1.65f else 1.0f
            val baseDmg = (attacker.attack * critMult).roundToInt()
            val dealtBefore = s.totalDamageDealt
            s = damageEnemyLaneOrHero(s, lane, baseDmg, attacker.element, floats, logs, rng, isSkill = false, forcedCrit = isCrit)
            val dealt = s.totalDamageDealt - dealtBefore
            if (attacker.lifestealPct > 0 && dealt > 0) {
                val heal = (dealt * attacker.lifestealPct / 100f).roundToInt().coerceAtLeast(1)
                s = s.copy(playerHp = (s.playerHp + heal).coerceAtMost(s.playerMaxHp))
                floats.add(FloatingText(idCounter.getAndIncrement(), "+$heal", "player_hero", isHeal = true))
            }
            if (isCrit) s = s.copy(critsLanded = s.critsLanded + 1)
            s = checkBossPhase(s, floats, logs)
            s = checkVictory(s, logs)
            if (s.isFinished) return s.copy(combatLog = logs.takeLast(14), floatingTexts = floats)
        }

        // 2. Tick DoTs on Enemy Hero and Enemy Units
        s = tickEnemyStatuses(s, floats, logs)
        s = checkBossPhase(s, floats, logs)
        s = checkVictory(s, logs)
        if (s.isFinished) return s.copy(combatLog = logs.takeLast(14), floatingTexts = floats)

        // 3. Strategic Enemy AI Phase
        s = performEnemyTurn(s, floats, logs, rng)
        s = checkDefeat(s, logs)
        if (s.isFinished) return s.copy(combatLog = logs.takeLast(14), floatingTexts = floats)

        // 4. Advance Turn & Draw Cards
        val nextTurn = s.turnNumber + 1
        val nextMaxEnergy = (2 + nextTurn).coerceAtMost(8)
        val (drawn, remainingDraw, remainingDiscard) = drawCards(s.drawPile, s.discardPile, 2, s.hand.size, rng)

        val nextIntentVal = (s.config.enemyBaseAtk * (1f + nextTurn * 0.06f) * if (s.enemyPhase == 2) 1.25f else 1f).roundToInt()

        return s.copy(
            turnNumber = nextTurn,
            isPlayerTurn = true,
            maxEnergy = nextMaxEnergy,
            energy = nextMaxEnergy,
            cardsPlayedThisTurn = 0,
            drawPile = remainingDraw,
            discardPile = remainingDiscard,
            hand = s.hand + drawn,
            enemyIntentLabel = describeIntent(s.config, nextTurn, s.enemyPhase),
            enemyIntentValue = nextIntentVal,
            combatLog = logs.takeLast(14),
            floatingTexts = floats,
        )
    }

    private fun performEnemyTurn(
        initial: BattleState,
        floats: MutableList<FloatingText>,
        logs: MutableList<String>,
        rng: Random,
    ): BattleState {
        var s = initial
        // Enemy deploys unit based on AI difficulty & open lanes
        val openLanes = (0..2).filter { s.enemyLanes[it] == null }
        val shouldSpawn = openLanes.isNotEmpty() && (
            s.enemyLanes.all { it == null } ||
                (s.config.difficulty.ordinal >= AiDifficulty.TACTICIAN.ordinal && rng.nextFloat() < 0.72f) ||
                rng.nextFloat() < 0.45f
            )
        if (shouldSpawn) {
            // Strategic lane pick: counter player's strongest lane or guard open lane!
            val targetLane = when (s.config.difficulty) {
                AiDifficulty.NOVICE -> openLanes.random(rng)
                else -> {
                    val playerThreatLane = openLanes.maxByOrNull { s.playerLanes[it]?.attack ?: 0 }
                    playerThreatLane ?: openLanes.first()
                }
            }
            val spawned = spawnEnemyUnit(s.config, targetLane, s.turnNumber, rng)
            val lanes = s.enemyLanes.toMutableList()
            lanes[targetLane] = spawned
            s = s.copy(enemyLanes = lanes)
            logs.add("${s.config.enemyName} يستدعي ${spawned.name}!")
        }

        // Boss/Enemy direct skill every 3rd turn (or every 2nd in Phase 2)
        val skillInterval = if (s.enemyPhase == 2) 2 else 3
        if (s.turnNumber % skillInterval == 0) {
            val skillDmg = (s.config.enemyBaseAtk * if (s.enemyPhase == 2) 1.35f else 1.0f).roundToInt()
            if (s.config.bossDefinition?.ability == AbilityType.SHIELD_WALL) {
                val shd = skillDmg + 8
                s = s.copy(enemyShield = s.enemyShield + shd)
                floats.add(FloatingText(idCounter.getAndIncrement(), "+$shd درع", "enemy_hero", isShield = true))
                logs.add("${s.config.enemyName} يحصّن نفسه بدرع +$shd!")
            } else {
                s = damagePlayerHero(s, skillDmg, floats, logs)
                logs.add("${s.config.enemyName} يطلق موجة مظلمة بـ $skillDmg ضرراً!")
            }
        }

        // Enemy units attack opposite player unit or Player Hero
        for (lane in 0..2) {
            val foe = s.enemyLanes[lane] ?: continue
            if (foe.stunnedTurns > 0) {
                val lanes = s.enemyLanes.toMutableList()
                lanes[lane] = foe.copy(stunnedTurns = foe.stunnedTurns - 1)
                s = s.copy(enemyLanes = lanes)
                logs.add("${foe.name} يتعافى من الشلل.")
                continue
            }
            val defender = s.playerLanes[lane]
            if (defender != null) {
                val mult = foe.element.multiplierAgainst(defender.element)
                val dmg = (foe.attack * mult).roundToInt().coerceAtLeast(1)
                var remaining = dmg
                val shieldAbsorb = minOf(defender.shield, remaining)
                remaining -= shieldAbsorb
                val newHp = defender.currentHp - remaining
                val pLanes = s.playerLanes.toMutableList()
                if (newHp <= 0) {
                    pLanes[lane] = null
                    logs.add("${foe.name} يهزم ${defender.name}!")
                } else {
                    pLanes[lane] = defender.copy(currentHp = newHp, shield = defender.shield - shieldAbsorb)
                }
                s = s.copy(playerLanes = pLanes, shakeTrigger = System.nanoTime())
                floats.add(FloatingText(idCounter.getAndIncrement(), "-$dmg", "p$lane"))
            } else {
                s = damagePlayerHero(s, foe.attack, floats, logs)
            }
        }
        return s
    }

    private fun tickEnemyStatuses(
        initial: BattleState,
        floats: MutableList<FloatingText>,
        logs: MutableList<String>,
    ): BattleState {
        var s = initial
        if (s.enemyBurnTurns > 0) {
            s = damageEnemyHero(s, s.enemyBurnDmg, s.config.enemyElement, false, floats, logs)
            s = s.copy(enemyBurnTurns = s.enemyBurnTurns - 1)
            floats.add(FloatingText(idCounter.getAndIncrement(), "حرق -${s.enemyBurnDmg}", "enemy_hero", isStatus = true))
        }
        if (s.enemyPoisonTurns > 0) {
            s = damageEnemyHero(s, s.enemyPoisonDmg, s.config.enemyElement, false, floats, logs)
            s = s.copy(enemyPoisonTurns = s.enemyPoisonTurns - 1)
            floats.add(FloatingText(idCounter.getAndIncrement(), "سم -${s.enemyPoisonDmg}", "enemy_hero", isStatus = true))
        }
        for (i in 0..2) {
            val foe = s.enemyLanes[i] ?: continue
            var dot = 0
            var bT = foe.burnTurns
            var pT = foe.poisonTurns
            if (bT > 0) { dot += foe.burnDamage; bT-- }
            if (pT > 0) { dot += foe.poisonDamage; pT-- }
            if (dot > 0) {
                val lanes = s.enemyLanes.toMutableList()
                lanes[i] = foe.copy(burnTurns = bT, poisonTurns = pT)
                s = s.copy(enemyLanes = lanes)
                s = damageEnemyUnit(s, i, dot, foe.element, isCrit = false, floats, logs)
            }
        }
        return s
    }

    private fun damageEnemyLaneOrHero(
        state: BattleState,
        lane: Int,
        rawDmg: Int,
        attackerElement: com.example.data.model.Element,
        floats: MutableList<FloatingText>,
        logs: MutableList<String>,
        rng: Random,
        isSkill: Boolean,
        forcedCrit: Boolean = false,
    ): BattleState {
        val foe = state.enemyLanes[lane]
        val isCrit = forcedCrit || (isSkill && rng.nextInt(100) < 16)
        val dmg = if (isCrit && !forcedCrit) (rawDmg * 1.45f).roundToInt() else rawDmg
        return if (foe != null) {
            damageEnemyUnit(state, lane, dmg, attackerElement, isCrit, floats, logs)
        } else {
            damageEnemyHero(state, dmg, attackerElement, isCrit, floats, logs)
        }
    }

    private fun damageEnemyUnit(
        state: BattleState,
        lane: Int,
        rawDmg: Int,
        attackerElement: com.example.data.model.Element,
        isCrit: Boolean,
        floats: MutableList<FloatingText>,
        logs: MutableList<String>,
    ): BattleState {
        val foe = state.enemyLanes[lane] ?: return state
        val mult = attackerElement.multiplierAgainst(foe.element)
        val dmg = (rawDmg * mult).roundToInt().coerceAtLeast(1)
        val absorbed = minOf(foe.shield, dmg)
        val hpLoss = dmg - absorbed
        val newHp = foe.currentHp - hpLoss
        val lanes = state.enemyLanes.toMutableList()
        if (newHp <= 0) {
            lanes[lane] = null
            logs.add("تم القضاء على ${foe.name}!")
            // Overkill splash deals 35% to enemy hero!
            val overkill = (-newHp * 0.35f).roundToInt()
            var next = state.copy(
                enemyLanes = lanes,
                totalDamageDealt = state.totalDamageDealt + dmg,
                maxSingleHit = maxOf(state.maxSingleHit, dmg),
                playerUltimate = (state.playerUltimate + 8).coerceAtMost(100),
                shakeTrigger = System.nanoTime(),
            )
            floats.add(FloatingText(idCounter.getAndIncrement(), if (isCrit) "$dmg!" else "-$dmg", "e$lane", isCrit = isCrit))
            if (overkill > 0) {
                next = damageEnemyHero(next, overkill, attackerElement, false, floats, logs)
            }
            return next
        } else {
            lanes[lane] = foe.copy(currentHp = newHp, shield = foe.shield - absorbed)
            floats.add(FloatingText(idCounter.getAndIncrement(), if (isCrit) "$dmg!" else "-$dmg", "e$lane", isCrit = isCrit))
            return state.copy(
                enemyLanes = lanes,
                totalDamageDealt = state.totalDamageDealt + dmg,
                maxSingleHit = maxOf(state.maxSingleHit, dmg),
                shakeTrigger = System.nanoTime(),
            )
        }
    }

    private fun damageEnemyHero(
        state: BattleState,
        rawDmg: Int,
        attackerElement: com.example.data.model.Element,
        isCrit: Boolean,
        floats: MutableList<FloatingText>,
        logs: MutableList<String>,
    ): BattleState {
        val mult = attackerElement.multiplierAgainst(state.config.enemyElement)
        val dmg = (rawDmg * mult).roundToInt().coerceAtLeast(1)
        val absorbed = minOf(state.enemyShield, dmg)
        val hpLoss = dmg - absorbed
        floats.add(FloatingText(idCounter.getAndIncrement(), if (isCrit) "$dmg!" else "-$dmg", "enemy_hero", isCrit = isCrit))
        if (mult > 1.0f) logs.add("فعالية مضاعفة! ($dmg ضرر)")
        return state.copy(
            enemyShield = state.enemyShield - absorbed,
            enemyHp = (state.enemyHp - hpLoss).coerceAtLeast(0),
            totalDamageDealt = state.totalDamageDealt + dmg,
            maxSingleHit = maxOf(state.maxSingleHit, dmg),
            shakeTrigger = System.nanoTime(),
        )
    }

    private fun damagePlayerHero(
        state: BattleState,
        rawDmg: Int,
        floats: MutableList<FloatingText>,
        logs: MutableList<String>,
    ): BattleState {
        val absorbed = minOf(state.playerShield, rawDmg)
        val hpLoss = rawDmg - absorbed
        floats.add(FloatingText(idCounter.getAndIncrement(), "-$rawDmg", "player_hero"))
        return state.copy(
            playerShield = state.playerShield - absorbed,
            playerHp = (state.playerHp - hpLoss).coerceAtLeast(0),
            shakeTrigger = System.nanoTime(),
        )
    }

    private fun checkBossPhase(state: BattleState, floats: MutableList<FloatingText>, logs: MutableList<String>): BattleState {
        val boss = state.config.bossDefinition ?: return state
        if (state.enemyPhase == 1 && state.enemyHp > 0 && state.enemyHp <= state.enemyMaxHp / 2) {
            val shieldGain = (state.enemyMaxHp * 0.14f).roundToInt()
            logs.add("المرحلة الثانية: ${boss.phase2Name}! ${boss.phase2Desc}")
            floats.add(FloatingText(idCounter.getAndIncrement(), "المرحلة 2!", "enemy_hero", isCrit = true))
            return state.copy(
                enemyPhase = 2,
                enemyShield = state.enemyShield + shieldGain,
                phaseBannerText = "المرحلة الثانية: ${boss.phase2Name}",
            )
        }
        return state
    }

    private fun checkVictory(state: BattleState, logs: MutableList<String>): BattleState {
        if (state.enemyHp <= 0 && !state.isFinished) {
            logs.add("انتصار! تم هزيمة ${state.config.enemyName}!")
            return state.copy(isFinished = true, didWin = true)
        }
        return state
    }

    private fun checkDefeat(state: BattleState, logs: MutableList<String>): BattleState {
        if (state.playerHp <= 0 && !state.isFinished) {
            logs.add("هزيمة... طوّر بطاقاتك وحاول من جديد.")
            return state.copy(isFinished = true, didWin = false)
        }
        return state
    }

    private fun spawnEnemyUnit(config: BattleConfig, lane: Int, turn: Int, rng: Random): BattleUnit {
        val scale = config.difficulty.statScale * (1f + (turn - 1) * 0.04f)
        val pool = CardCatalog.allCards.filter { it.element == config.enemyElement }
            .ifEmpty { CardCatalog.allCards }
        val template = pool[rng.nextInt(pool.size)]
        val atk = (config.enemyBaseAtk * (0.75f + rng.nextFloat() * 0.45f) * scale).roundToInt().coerceAtLeast(4)
        val hp = ((config.enemyMaxHp * 0.22f) * (0.75f + rng.nextFloat() * 0.4f) * scale).roundToInt().coerceAtLeast(14)
        return BattleUnit(
            instanceId = "eu_${idCounter.getAndIncrement()}",
            cardId = template.id,
            name = template.name,
            category = template.category,
            rarity = template.rarity,
            element = config.enemyElement,
            cost = template.cost,
            attack = atk,
            maxHp = hp,
            currentHp = hp,
            ability = template.ability,
            abilityValue = 6,
            visualSeed = template.visualSeed + lane,
            isPlayer = false,
            lane = lane,
        )
    }

    private fun drawCards(
        draw: List<HandCard>,
        discard: List<HandCard>,
        count: Int,
        currentHandSize: Int,
        rng: Random,
    ): Triple<List<HandCard>, List<HandCard>, List<HandCard>> {
        val canDraw = (6 - currentHandSize).coerceAtLeast(0).coerceAtMost(count)
        var d = draw.toMutableList()
        var dis = discard.toMutableList()
        val drawn = mutableListOf<HandCard>()
        repeat(canDraw) {
            if (d.isEmpty() && dis.isNotEmpty()) {
                d = dis.shuffled(rng).toMutableList()
                dis.clear()
            }
            if (d.isNotEmpty()) {
                drawn.add(d.removeAt(0))
            }
        }
        return Triple(drawn, d, dis)
    }

    private fun describeIntent(config: BattleConfig, turn: Int, phase: Int): String {
        val skillInterval = if (phase == 2) 2 else 3
        return when {
            turn % skillInterval == 0 && config.bossDefinition?.ability == AbilityType.SHIELD_WALL -> "تحصين الدرع"
            turn % skillInterval == 0 -> "موجة مظلمة"
            else -> "استدعاء وهجوم"
        }
    }
}
