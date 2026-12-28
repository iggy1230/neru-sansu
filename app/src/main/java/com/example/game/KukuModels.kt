package com.example.game

import androidx.compose.ui.graphics.Color

/** Top-level screen destinations. */
enum class ScreenRoute {
    START,
    BATTLE,
    RESULT,
}

/** Question pool selection mode. */
enum class GameMode {
    ALL_TABLES,
    SELECTED_TABLES,
    PRACTICE_ORDER,
    SURVIVAL,
    WEAK_PRACTICE,
}

/** Visual silhouette kind for each monster in the battle stage. */
enum class EnemyKind {
    SLIME_MINT,
    SLIME_BERRY,
    SLIME_LEMON,
    SLIME_CORAL,
    BOSS_KING,
}

/** Single multiplication quiz item. */
data class QuizQuestion(
    val left: Int,
    val right: Int,
    val askedAtMs: Long = 0L,
) {
    val answer: Int get() = left * right
    val key: String get() = "${left}x$right"
}

/** Equation missed during a single round, displayed on the result screen. */
data class WrongEquation(
    val left: Int,
    val right: Int,
    val answer: Int,
) {
    val key: String get() = "${left}x$right"
}

/** Single day slot on the Mon–Sun daily paw stamp card. */
data class DayStampInfo(
    val dateKey: String,
    val dayLabel: String,
    val isStamped: Boolean,
    val isToday: Boolean,
)

/** Live state for an enemy on the battlefield. */
data class EnemyState(
    val id: String,
    val name: String,
    val emoji: String,
    val kind: EnemyKind,
    val maxHp: Int,
    val hp: Int,
    val isBoss: Boolean = false,
    val slotIndex: Int = 0,
    val hitTrigger: Int = 0,
    val defeatedAtMs: Long = 0L,
) {
    val isAlive: Boolean get() = hp > 0
    val hpFraction: Float get() = if (maxHp <= 0) 0f else (hp.toFloat() / maxHp).coerceIn(0f, 1f)
}

/** Floating damage or status text popup over enemies. */
data class DamagePopup(
    val id: Long,
    val text: String,
    val subText: String? = null,
    val slotIndex: Int,
    val isCritical: Boolean = false,
    val isSpecial: Boolean = false,
    val createdAtMs: Long,
)

/** Burst particle emitted on hits, defeats, and special attacks. */
data class BurstParticle(
    val id: Long,
    val originXFraction: Float,
    val originYFraction: Float,
    val velocityX: Float,
    val velocityY: Float,
    val sizeDp: Float,
    val color: Color,
    val isStar: Boolean,
    val createdAtMs: Long,
    val lifeMs: Long = 650L,
)

/** Short-lived answer feedback banner state. */
sealed class AnswerFeedback {
    data object None : AnswerFeedback()
    data class Correct(
        val damage: Int,
        val isCritical: Boolean,
        val leveledUp: Boolean,
        val triggerId: Long,
        val left: Int,
        val right: Int,
        val answer: Int,
    ) : AnswerFeedback()

    data class Wrong(
        val left: Int,
        val right: Int,
        val correctAnswer: Int,
        val equationText: String,
        val triggerId: Long,
    ) : AnswerFeedback()

    data class SpecialBurst(
        val totalDamage: Int,
        val triggerId: Long,
    ) : AnswerFeedback()

    data class EatSnack(
        val healMs: Long,
        val triggerId: Long,
    ) : AnswerFeedback()
}

/** Snapshot displayed on the result screen. */
data class GameResult(
    val isCleared: Boolean,
    val score: Int,
    val bestScore: Int,
    val correctCount: Int,
    val maxCombo: Int,
    val level: Int,
    val criticalCount: Int,
    val stars: Int,
    val elapsedSeconds: Int,
    val isPractice: Boolean = false,
    val practiceTable: Int? = null,
    val isSurvival: Boolean = false,
    val survivalBestQuestions: Int = 0,
    val isNewRecord: Boolean = false,
    val isWeakPractice: Boolean = false,
    val wrongEquations: List<WrongEquation> = emptyList(),
    val weakClearedCount: Int = 0,
    val remainingWeakCount: Int = 0,
    val earnedTableStar: Boolean = false,
    val updatedTable: Int? = null,
    val updatedTableStars: Int = 0,
    val earnedDailyStamp: Boolean = false,
    val dailyStampStreak: Int = 0,
)

/** Single source of truth for the entire Kuku Burst game UI. */
data class GameUiState(
    val screen: ScreenRoute = ScreenRoute.START,
    val mode: GameMode = GameMode.ALL_TABLES,
    val selectedTables: Set<Int> = setOf(2, 3, 4),
    val practiceTable: Int = 2,
    val practiceIndex: Int = 0,
    val selectionWarning: Boolean = false,
    val isMuted: Boolean = false,
    val showKukuReading: Boolean = true,
    val voiceEnabled: Boolean = true,
    val bestScore: Int = 0,
    val survivalBestQuestions: Int = 0,
    val tableStars: Map<Int, Int> = emptyMap(),
    val weakQuestions: Map<String, Int> = emptyMap(),
    val weakQueue: List<QuizQuestion> = emptyList(),
    val weakTotalCount: Int = 0,
    val stampStreak: Int = 0,
    val stampTotal: Int = 0,
    val stampedToday: Boolean = false,
    val weekStamps: List<DayStampInfo> = emptyList(),
    // Battle state
    val remainingSeconds: Int = GameEngine.ROUND_DURATION_SECONDS,
    val survivalTimeMs: Long = GameEngine.SURVIVAL_MAX_TIME_MS,
    val survivalSnackStreak: Int = 0,
    val survivalSnackReady: Boolean = false,
    val survivalWave: Int = 1,
    val survivalTimeBonusMs: Long = 0L,
    val survivalTimeBonusTrigger: Long = 0L,
    val score: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val correctCount: Int = 0,
    val criticalCount: Int = 0,
    val level: Int = 1,
    val specialGauge: Int = 0, // 0..100
    val enemies: List<EnemyState> = emptyList(),
    val currentQuestion: QuizQuestion = QuizQuestion(2, 3),
    val inputText: String = "",
    val isInputLocked: Boolean = false,
    val questionElapsedMs: Long = 0L,
    val feedback: AnswerFeedback = AnswerFeedback.None,
    val popups: List<DamagePopup> = emptyList(),
    val particles: List<BurstParticle> = emptyList(),
    val shakeTrigger: Int = 0,
    val flashTrigger: Int = 0,
    val isSpecialFlash: Boolean = false,
    val targetEnemyId: String? = null,
    val result: GameResult? = null,
) {
    val isPracticeMode: Boolean get() = mode == GameMode.PRACTICE_ORDER
    val isWeakPracticeMode: Boolean get() = mode == GameMode.WEAK_PRACTICE
    val isPracticeLikeMode: Boolean get() = isPracticeMode || isWeakPracticeMode
    val isSurvivalMode: Boolean get() = mode == GameMode.SURVIVAL
    val weakQuestionCount: Int get() = weakQuestions.size
    val totalTableStars: Int get() = (1..9).sumOf { (tableStars[it] ?: 0).coerceIn(0, 3) }
    val activeTables: List<Int>
        get() = when (mode) {
            GameMode.ALL_TABLES, GameMode.SURVIVAL, GameMode.WEAK_PRACTICE -> (1..9).toList()
            GameMode.SELECTED_TABLES -> selectedTables.sorted()
            GameMode.PRACTICE_ORDER -> listOf(practiceTable)
        }

    val isSpecialReady: Boolean get() = specialGauge >= GameEngine.SPECIAL_MAX_GAUGE
    val levelProgress: Float
        get() = (correctCount % GameEngine.CORRECT_PER_LEVEL).toFloat() / GameEngine.CORRECT_PER_LEVEL
    val bossEnemy: EnemyState? get() = enemies.firstOrNull { it.isBoss }
    val aliveCount: Int get() = enemies.count { it.isAlive }
    val sessionStepTotal: Int
        get() = if (isWeakPracticeMode) {
            weakTotalCount.coerceAtLeast(1)
        } else {
            GameEngine.PRACTICE_TOTAL_QUESTIONS
        }
    val practiceRemaining: Int get() = (sessionStepTotal - practiceIndex).coerceAtLeast(0)
    val survivalTimeFraction: Float
        get() = (survivalTimeMs.toFloat() / GameEngine.SURVIVAL_MAX_TIME_MS).coerceIn(0f, 1f)
    val survivalQuestionNumber: Int get() = correctCount + 1
    val survivalRemainingForSnack: Int
        get() = (GameEngine.SURVIVAL_SNACK_STREAK_REQUIRED - survivalSnackStreak).coerceAtLeast(0)
    val criticalProgress: Float
        get() = (1f - questionElapsedMs.toFloat() / GameEngine.CRITICAL_WINDOW_MS).coerceIn(0f, 1f)
}
