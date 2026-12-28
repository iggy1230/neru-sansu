package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Centralized game balancing constants and pure calculations for Kuku Burst.
 */
object GameEngine {
    const val ROUND_DURATION_SECONDS = 60
    const val PRACTICE_TOTAL_QUESTIONS = 9
    const val CORRECT_PER_LEVEL = 5
    const val CRITICAL_WINDOW_MS = 2800L
    const val WRONG_REVEAL_DELAY_MS = 850L
    const val PRACTICE_WRONG_REVEAL_MS = 1100L
    const val SPECIAL_MAX_GAUGE = 100
    const val MAX_INPUT_LENGTH = 2
    const val SURVIVAL_MAX_TIME_MS = 20_000L
    const val SURVIVAL_FAST_BONUS_MS = 2_500L
    const val SURVIVAL_SNACK_BONUS_MS = 8_000L
    const val SURVIVAL_SNACK_STREAK_REQUIRED = 5
    const val WEAK_MAX_QUEUE_SIZE = 9
    const val WEAK_MAX_COUNT = 9

    /** Creates the starting enemy squad: 4 patterned mice + 1 royal boss mouse. */
    fun createEnemySquad(): List<EnemyState> = listOf(
        EnemyState(
            id = "minion_0",
            name = "ミントチュー",
            emoji = "🐭",
            kind = EnemyKind.SLIME_MINT,
            maxHp = 55,
            hp = 55,
            slotIndex = 0,
        ),
        EnemyState(
            id = "minion_1",
            name = "ベリーチュー",
            emoji = "🐭",
            kind = EnemyKind.SLIME_BERRY,
            maxHp = 65,
            hp = 65,
            slotIndex = 1,
        ),
        EnemyState(
            id = "boss",
            name = "くくキング",
            emoji = "👑",
            kind = EnemyKind.BOSS_KING,
            maxHp = 220,
            hp = 220,
            isBoss = true,
            slotIndex = 2,
        ),
        EnemyState(
            id = "minion_2",
            name = "レモンチュー",
            emoji = "🐭",
            kind = EnemyKind.SLIME_LEMON,
            maxHp = 60,
            hp = 60,
            slotIndex = 3,
        ),
        EnemyState(
            id = "minion_3",
            name = "ミケチュー",
            emoji = "🐭",
            kind = EnemyKind.SLIME_CORAL,
            maxHp = 70,
            hp = 70,
            slotIndex = 4,
        ),
    )

    /** Creates a lighter squad tailored for the 9 sequential practice questions (×1..×9). */
    fun createPracticeSquad(): List<EnemyState> = listOf(
        EnemyState(
            id = "minion_0",
            name = "ミントチュー",
            emoji = "🐭",
            kind = EnemyKind.SLIME_MINT,
            maxHp = 24,
            hp = 24,
            slotIndex = 0,
        ),
        EnemyState(
            id = "minion_1",
            name = "ベリーチュー",
            emoji = "🐭",
            kind = EnemyKind.SLIME_BERRY,
            maxHp = 28,
            hp = 28,
            slotIndex = 1,
        ),
        EnemyState(
            id = "boss",
            name = "くくキング",
            emoji = "👑",
            kind = EnemyKind.BOSS_KING,
            maxHp = 150,
            hp = 150,
            isBoss = true,
            slotIndex = 2,
        ),
        EnemyState(
            id = "minion_2",
            name = "レモンチュー",
            emoji = "🐭",
            kind = EnemyKind.SLIME_LEMON,
            maxHp = 26,
            hp = 26,
            slotIndex = 3,
        ),
        EnemyState(
            id = "minion_3",
            name = "ミケチュー",
            emoji = "🐭",
            kind = EnemyKind.SLIME_CORAL,
            maxHp = 30,
            hp = 30,
            slotIndex = 4,
        ),
    )

    /** Selects the active attack target: front-row minions first, then the boss. */
    fun pickTargetEnemy(enemies: List<EnemyState>): EnemyState? {
        val aliveMinions = enemies.filter { it.isAlive && !it.isBoss }
        if (aliveMinions.isNotEmpty()) {
            return aliveMinions.minByOrNull { it.hp }
        }
        return enemies.firstOrNull { it.isAlive && it.isBoss }
    }

    /** Damage dealt on a normal or critical answer. Scales with combo and level. */
    fun computeAttackDamage(
        combo: Int,
        level: Int,
        isCritical: Boolean,
    ): Int {
        val base = 18 + (level - 1) * 5
        val comboBonus = min(combo - 1, 10) * 3
        val raw = base + comboBonus
        return if (isCritical) (raw * 1.65f).roundToInt() else raw
    }

    /** Points awarded for a single correct answer. */
    fun computeScoreGain(
        combo: Int,
        level: Int,
        isCritical: Boolean,
    ): Int {
        val base = 100 + (level - 1) * 20
        val comboBonus = min(combo - 1, 12) * 25
        val critBonus = if (isCritical) 80 else 0
        return base + comboBonus + critBonus
    }

    /** Special gauge gained on a correct answer (reaches 100 in ~4-5 answers). */
    fun computeGaugeGain(isCritical: Boolean): Int = if (isCritical) 28 else 22

    /** Massive AoE damage dealt by the special burst button. */
    fun computeSpecialDamage(level: Int): Int = 55 + (level - 1) * 14

    /** Evaluates 1..3 stars for the result screen. */
    fun computeStars(
        isCleared: Boolean,
        correctCount: Int,
        score: Int,
    ): Int = when {
        isCleared || score >= 2800 || correctCount >= 18 -> 3
        score >= 1300 || correctCount >= 9 -> 2
        else -> 1
    }

    /** Practice mode rewards completing all 9 sequential questions warmly. */
    fun computePracticeStars(
        maxCombo: Int,
        criticalCount: Int,
    ): Int = when {
        maxCombo >= 7 || criticalCount >= 4 -> 3
        maxCombo >= 3 || criticalCount >= 1 -> 2
        else -> 2
    }

    /** Weak-question review rewards completing the set cleanly. */
    fun computeWeakPracticeStars(
        totalCount: Int,
        maxCombo: Int,
        criticalCount: Int,
    ): Int = when {
        totalCount <= 0 -> 2
        maxCombo >= totalCount || criticalCount >= (totalCount + 1) / 2 -> 3
        else -> 2
    }

    /** Survival time drain rate ramps up gently every 8 questions answered. */
    fun computeSurvivalDrainMultiplier(correctCount: Int): Float =
        (1.0f + (correctCount / 8) * 0.12f).coerceAtMost(1.72f)

    /** Survival mode 1..3 star rating based on questions answered. */
    fun computeSurvivalStars(correctCount: Int): Int = when {
        correctCount >= 25 -> 3
        correctCount >= 12 -> 2
        else -> 1
    }

    /** Normalized horizontal positions (0..1) of the 5 mouse slots inside the stage. */
    fun slotXFraction(slotIndex: Int): Float = when (slotIndex) {
        0 -> 0.45f
        1 -> 0.56f
        2 -> 0.77f
        3 -> 0.69f
        else -> 0.88f
    }

    /** Normalized vertical positions (0..1) of the 5 mouse slots inside the stage. */
    fun slotYFraction(slotIndex: Int): Float = when (slotIndex) {
        2 -> 0.36f
        0 -> 0.70f
        1 -> 0.47f
        3 -> 0.74f
        else -> 0.58f
    }

    val BurstColors = listOf(
        Color(0xFFFFD43B),
        Color(0xFFFF6B6B),
        Color(0xFF4DABF7),
        Color(0xFF69DB7C),
        Color(0xFFFF922B),
        Color(0xFFE599F7),
    )
}
