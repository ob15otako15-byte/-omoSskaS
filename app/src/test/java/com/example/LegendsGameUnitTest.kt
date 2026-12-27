package com.example

import com.example.data.catalog.CardCatalog
import com.example.data.catalog.WorldCatalog
import com.example.data.model.AiDifficulty
import com.example.data.model.BattleConfig
import com.example.data.model.CardCategory
import com.example.data.model.CardRarity
import com.example.data.model.ChestType
import com.example.data.model.Element
import com.example.data.model.GameMode
import com.example.data.model.OwnedCardUi
import com.example.engine.CombatEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LegendsGameUnitTest {
    @Test
    fun cardCatalog_hasAtLeast150UniqueCardsAcrossAllCategoriesAndRarities() {
        val cards = CardCatalog.allCards
        assertTrue("Expected >= 150 cards, got ${cards.size}", cards.size >= 150)
        assertEquals("Card IDs must be unique", cards.size, cards.map { it.id }.toSet().size)
        assertEquals(CardCategory.entries.size, cards.map { it.category }.toSet().size)
        assertEquals(CardRarity.entries.size, cards.map { it.rarity }.toSet().size)
    }

    @Test
    fun worldCatalog_has10Regions150Stages10Bosses() {
        assertEquals(10, WorldCatalog.regions.size)
        assertEquals(150, WorldCatalog.stages.size)
        assertEquals(10, WorldCatalog.bosses.size)
        assertEquals(150, WorldCatalog.stages.map { it.id }.toSet().size)
    }

    @Test
    fun chestWeights_sumTo100Percent() {
        ChestType.entries.forEach { chest ->
            val sum = chest.rarityWeights.values.sum()
            assertEquals("Chest ${chest.displayName} weights sum", 100f, sum, 0.25f)
        }
    }

    @Test
    fun combatEngine_deploysCardResolvesTurnAndTriggersBossPhase2() {
        val boss = WorldCatalog.bosses.first()
        val config = BattleConfig(
            mode = GameMode.CAMPAIGN,
            title = boss.name,
            subtitle = "Test",
            regionId = 1,
            bossDefinition = boss,
            enemyName = boss.name,
            enemyElement = Element.SHADOW,
            enemyMaxHp = 100,
            enemyBaseAtk = 10,
            difficulty = AiDifficulty.TACTICIAN,
            coinReward = 100,
            xpReward = 50,
            gemReward = 10,
            chestReward = ChestType.SILVER,
        )
        val deck = CardCatalog.starterDeckIds().mapNotNull { CardCatalog.getById(it) }.map {
            OwnedCardUi(it, owned = true, level = 3, evolution = 1)
        }
        val rng = Random(42L)
        var state = CombatEngine.createInitialBattle(config, deck, playerAccountLevel = 5, rng = rng)
        assertEquals(4, state.hand.size)
        val card = state.hand.first()
        val beforeEnergy = state.energy
        state = CombatEngine.playCardToLane(state, card.instanceId, 0, rng)
        assertTrue(state.energy <= beforeEnergy)
        assertTrue(state.playerLanes[0] != null)

        val afterTurn = CombatEngine.resolveEndTurn(state, rng)
        assertTrue(afterTurn.turnNumber >= 2 || afterTurn.isFinished)

        // Force boss below 50% HP and verify Phase 2 triggers!
        val lowBoss = afterTurn.copy(enemyHp = 40, enemyPhase = 1, isPlayerTurn = true, playerUltimate = 100)
        val afterUlt = CombatEngine.activateUltimate(lowBoss, rng)
        assertTrue(afterUlt.enemyPhase == 2 || afterUlt.isFinished)
    }
}
