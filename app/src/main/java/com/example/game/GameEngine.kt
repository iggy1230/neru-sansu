package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Centralized game balancing constants and pure calculations for Kuku Burst.
 */
object GameEngine {
    const val ROUND_DURATION_SECONDS = 90
    const val PRACTICE_TOTAL_QUESTIONS = 9
    const val CORRECT_PER_LEVEL = 5
    const val CRITICAL_WINDOW_MS = 2800L
    const val WRONG_REVEAL_DELAY_MS = 950L
    const val TIMEOUT_REVEAL_DELAY_MS = 950L
    const val PRACTICE_WRONG_REVEAL_MS = 1100L
    const val BOSS_INTRO_DELAY_MS = 650L
    const val SPECIAL_MAX_GAUGE = 100
    const val MAX_INPUT_LENGTH = 2
    const val SURVIVAL_MAX_TIME_MS = 20_000L
    const val SURVIVAL_FAST_BONUS_MS = 2_500L
    const val SURVIVAL_SNACK_BONUS_MS = 8_000L
    const val SURVIVAL_SNACK_STREAK_REQUIRED = 5
    const val WEAK_MAX_QUEUE_SIZE = 9
    const val WEAK_MAX_COUNT = 9
    const val MINIONS_PER_WAVE = 4
    const val MINION_DEFEAT_BONUS = 60
    const val BOSS_DEFEAT_BONUS = 300
    const val TIME_BONUS_PER_SECOND = 25

    /** Granular point components earned from a single correct answer. */
    data class AnswerScoreDetail(
        val basePoints: Int,
        val speedBonus: Int,
        val comboBonus: Int,
        val difficultyBonus: Int,
    ) {
        val total: Int get() = basePoints + speedBonus + comboBonus + difficultyBonus
    }

    /** Creates the Phase 1 wave: 4 patterned minions without the boss. */
    fun createMinionSquad(
        isPractice: Boolean = false,
        difficulty: BattleDifficulty = BattleDifficulty.NORMAL,
        hpScale: Float = 1.0f,
        idPrefix: String = "",
    ): List<EnemyState> {
        val scale = if (isPractice) 1.0f else difficulty.enemyHpScale * hpScale
        fun scaled(base: Int) = (base * scale).roundToInt().coerceAtLeast(18)
        val specs = if (isPractice) {
            listOf(
                Triple("minion_0", "ミントチュー", EnemyKind.SLIME_MINT) to 22,
                Triple("minion_1", "ベリーチュー", EnemyKind.SLIME_BERRY) to 24,
                Triple("minion_2", "レモンチュー", EnemyKind.SLIME_LEMON) to 26,
                Triple("minion_3", "ミケチュー", EnemyKind.SLIME_CORAL) to 28,
            )
        } else {
            listOf(
                Triple("minion_0", "ミントチュー", EnemyKind.SLIME_MINT) to 48,
                Triple("minion_1", "ベリーチュー", EnemyKind.SLIME_BERRY) to 54,
                Triple("minion_2", "レモンチュー", EnemyKind.SLIME_LEMON) to 58,
                Triple("minion_3", "ミケチュー", EnemyKind.SLIME_CORAL) to 64,
            )
        }
        return specs.mapIndexed { index, (meta, baseHp) ->
            val maxHp = scaled(baseHp)
            EnemyState(
                id = "${idPrefix}${meta.first}",
                name = meta.second,
                emoji = "🐭",
                kind = meta.third,
                maxHp = maxHp,
                hp = maxHp,
                isBoss = false,
                slotIndex = index,
            )
        }
    }

    /** Creates the Phase 2 giant boss mouse after all 4 minions are defeated. */
    fun createBossEnemy(
        isPractice: Boolean = false,
        difficulty: BattleDifficulty = BattleDifficulty.NORMAL,
        hpScale: Float = 1.0f,
        idPrefix: String = "",
    ): EnemyState {
        val baseHp = if (isPractice) 110 else 210
        val scale = if (isPractice) 1.0f else difficulty.enemyHpScale * hpScale
        val maxHp = (baseHp * scale).roundToInt().coerceAtLeast(80)
        return EnemyState(
            id = "${idPrefix}boss",
            name = "くくキング",
            emoji = "👑",
            kind = EnemyKind.BOSS_KING,
            maxHp = maxHp,
            hp = maxHp,
            isBoss = true,
            slotIndex = BOSS_SLOT_INDEX,
        )
    }

    const val BOSS_SLOT_INDEX = 4

    /** Computes the per-question answer time limit, shrinking progressively into late-game & boss phase. */
    fun computeQuestionTimeLimitMs(
        difficulty: BattleDifficulty,
        isBossPhase: Boolean,
        correctCount: Int,
        minionsDefeated: Int,
    ): Long {
        val progressShrink = correctCount * difficulty.stepPerCorrectMs
        val waveShrink = minionsDefeated * (difficulty.stepPerCorrectMs / 2)
        val bossShrink = if (isBossPhase) difficulty.bossPenaltyMs else 0L
        return (difficulty.baseTimeMs - progressShrink - waveShrink - bossShrink)
            .coerceAtLeast(difficulty.minTimeMs)
    }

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

    /** Fine-grained scoring for a single correct answer based on speed, streak, and difficulty. */
    fun computeDetailedScore(
        elapsedMs: Long,
        timeLimitMs: Long,
        isTimerEnabled: Boolean,
        combo: Int,
        difficulty: BattleDifficulty,
    ): AnswerScoreDetail {
        val basePoints = 100
        val speedRefMs = if (isTimerEnabled) timeLimitMs.coerceAtLeast(1000L) else (CRITICAL_WINDOW_MS * 2.2f).toLong()
        val speedRatio = ((speedRefMs - elapsedMs).toFloat() / speedRefMs.toFloat()).coerceIn(0f, 1f)
        val maxSpeedBonus = if (isTimerEnabled) 120f else 100f
        val speedBonus = (speedRatio * maxSpeedBonus).roundToInt()
        val comboBonus = if (combo >= 2) {
            ((combo - 1) * 18 + (combo / 5) * 25).coerceAtMost(280)
        } else {
            0
        }
        val subtotal = basePoints + speedBonus + comboBonus
        val difficultyBonus = if (isTimerEnabled) {
            (subtotal * difficulty.difficultyBonusRate).roundToInt()
        } else {
            0
        }
        return AnswerScoreDetail(
            basePoints = basePoints,
            speedBonus = speedBonus,
            comboBonus = comboBonus,
            difficultyBonus = difficultyBonus,
        )
    }

    /** Special gauge gained on a correct answer (reaches 100 in ~4-5 answers). */
    fun computeGaugeGain(isCritical: Boolean): Int = if (isCritical) 28 else 22

    /** Massive AoE damage dealt by the special burst button. */
    fun computeSpecialDamage(level: Int): Int = 55 + (level - 1) * 14

    /** Score bonus awarded for triggering the special burst. */
    fun computeSpecialBonus(level: Int): Int = 220 + level * 40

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

    /** Normalized horizontal positions (0..1) of 4 minions (0..3) and the giant boss (4). */
    fun slotXFraction(slotIndex: Int): Float = when (slotIndex) {
        0 -> 0.49f
        1 -> 0.72f
        2 -> 0.56f
        3 -> 0.83f
        else -> 0.71f // Big centered boss spotlight
    }

    /** Normalized vertical positions (0..1) of 4 minions (0..3) and the giant boss (4). */
    fun slotYFraction(slotIndex: Int): Float = when (slotIndex) {
        0 -> 0.51f
        1 -> 0.44f
        2 -> 0.75f
        3 -> 0.68f
        else -> 0.56f // Big centered boss spotlight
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
