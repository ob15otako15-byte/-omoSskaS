package com.example.data.model

import kotlin.math.roundToInt

data class CardDefinition(
    val id: String,
    val name: String,
    val title: String,
    val category: CardCategory,
    val rarity: CardRarity,
    val element: Element,
    val cost: Int,
    val baseAttack: Int,
    val baseHealth: Int,
    val ability: AbilityType,
    val abilityValue: Int,
    val description: String,
    val visualSeed: Int,
) {
    fun effectiveAttack(level: Int, evolution: Int): Int {
        val lvlBonus = 1f + (level - 1) * 0.11f
        val evoBonus = 1f + evolution * 0.28f
        return (baseAttack * lvlBonus * evoBonus).roundToInt().coerceAtLeast(1)
    }

    fun effectiveHealth(level: Int, evolution: Int): Int {
        val lvlBonus = 1f + (level - 1) * 0.12f
        val evoBonus = 1f + evolution * 0.30f
        return (baseHealth * lvlBonus * evoBonus).roundToInt().coerceAtLeast(1)
    }

    fun effectiveAbilityValue(level: Int, evolution: Int): Int {
        val scale = 1f + (level - 1) * 0.06f + evolution * 0.18f
        return (abilityValue * scale).roundToInt().coerceAtLeast(1)
    }

    fun upgradeCoinCost(currentLevel: Int): Int =
        (60 * currentLevel * rarity.tier * 0.72f).roundToInt().coerceAtLeast(50)

    fun upgradeFragmentCost(currentLevel: Int): Int =
        (4 + currentLevel * 2 + rarity.tier).coerceAtMost(40)

    fun evolveStoneCost(currentEvolution: Int): Int =
        1 + currentEvolution + (rarity.tier / 3)

    fun evolveCoinCost(currentEvolution: Int): Int =
        300 * (currentEvolution + 1) * rarity.tier

    fun evolveLevelReq(currentEvolution: Int): Int =
        3 + currentEvolution * 3

    fun abilitySummary(level: Int = 1, evolution: Int = 0): String {
        val v = effectiveAbilityValue(level, evolution)
        return when (ability) {
            AbilityType.STRIKE -> "يلحق $v ضرراً إضافياً عند اللعب."
            AbilityType.SHIELD_WALL -> "يمنح $v درعاً للبطل و+$v للوحدة."
            AbilityType.HEAL_PULSE -> "يعيد $v صحة للبطل ونصفها للحلفاء."
            AbilityType.BURN_AURA -> "يفرض حرقاً ($v/دور لمدة 3 أدوار)."
            AbilityType.POISON_FANG -> "يحقن سماً ($v/دور لمدة 3 أدوار)."
            AbilityType.FROST_STUN -> "يُشلّ الخصم ويلحق $v ضرراً."
            AbilityType.CRIT_EDGE -> "+${v.coerceAtMost(75)}% فرصة ضربة حرجة."
            AbilityType.LIFESTEAL -> "يمتص ${v.coerceAtMost(65)}% من الضرر كصحة."
            AbilityType.CLEAVE -> "يلحق $v ضرراً بجميع الأعداء."
            AbilityType.ENERGY_SURGE -> "يمنح +${v.coerceIn(1, 3)} طاقة فوراً."
            AbilityType.COMBO_BLADE -> "كومبو: +$v ضرر إضافي."
            AbilityType.WAR_CRY -> "يرفع هجوم الحلفاء بمقدار +$v."
            AbilityType.VOID_EXECUTE -> "ضرر مضاعف ضد من تحت 40% صحة (+$v)."
            AbilityType.WARD_BREAK -> "يحطم الدروع ويلحق $v ضرراً."
            AbilityType.CATACLYSM -> "انفجار $v ضرراً و+22% قدرة خارقة."
        }
    }
}

data class OwnedCardUi(
    val definition: CardDefinition,
    val owned: Boolean,
    val level: Int = 1,
    val evolution: Int = 0,
    val fragments: Int = 0,
    val copiesPulled: Int = 0,
) {
    val attack: Int get() = definition.effectiveAttack(level, evolution)
    val health: Int get() = definition.effectiveHealth(level, evolution)
    val power: Int get() = attack * 2 + health + definition.rarity.tier * 12
    val canUpgrade: Boolean
        get() = owned && level < definition.rarity.maxLevel &&
            fragments >= definition.upgradeFragmentCost(level)
    val canEvolve: Boolean
        get() = owned && evolution < definition.rarity.maxEvolution &&
            level >= definition.evolveLevelReq(evolution)
}
