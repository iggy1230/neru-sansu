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

/** Question order inside the 9-question Practice mode ("れんしゅう"). */
enum class PracticeOrder(
    val id: String,
    val label: String,
    val shortHint: String,
) {
    ASC(id = "ASC", label = "じゅんばん", shortHint = "×1→×9"),
    DESC(id = "DESC", label = "さかさま", shortHint = "×9→×1"),
    SHUFFLE(id = "SHUFFLE", label = "バラバラ", shortHint = "ランダム");

    companion object {
        fun fromId(raw: String?): PracticeOrder =
            entries.firstOrNull { it.id == raw } ?: ASC
    }
}

/** Lightweight summary of a saved sibling Student ID profile for UI switching. */
data class StudentProfileSummary(
    val id: String,
    val name: String,
    val studentNumber: String,
    val totalStars: Int,
    val stampTotal: Int,
    val equippedAccessory: NeruAccessory,
    val equippedTitle: NeruTitle,
)

/** Visual silhouette kind for each monster in the battle stage. */
enum class EnemyKind {
    SLIME_MINT,
    SLIME_BERRY,
    SLIME_LEMON,
    SLIME_CORAL,
    BOSS_KING,
}

/** 3 battle difficulty tiers controlling per-question time limit, shrinkage, enemy HP, and scoring. */
enum class BattleDifficulty(
    val id: String,
    val label: String,
    val baseTimeMs: Long,
    val minTimeMs: Long,
    val stepPerCorrectMs: Long,
    val bossPenaltyMs: Long,
    val enemyHpScale: Float,
    val difficultyBonusRate: Float,
    val wrongPenalty: Int,
    val timeoutPenalty: Int,
) {
    EASY(
        id = "EASY",
        label = "やさしい",
        baseTimeMs = 10_000L,
        minTimeMs = 5_500L,
        stepPerCorrectMs = 200L,
        bossPenaltyMs = 1_500L,
        enemyHpScale = 0.85f,
        difficultyBonusRate = 0.0f,
        wrongPenalty = 30,
        timeoutPenalty = 45,
    ),
    NORMAL(
        id = "NORMAL",
        label = "ふつう",
        baseTimeMs = 7_500L,
        minTimeMs = 4_000L,
        stepPerCorrectMs = 180L,
        bossPenaltyMs = 1_200L,
        enemyHpScale = 1.0f,
        difficultyBonusRate = 0.15f,
        wrongPenalty = 50,
        timeoutPenalty = 70,
    ),
    HARD(
        id = "HARD",
        label = "むずかしい",
        baseTimeMs = 5_500L,
        minTimeMs = 2_800L,
        stepPerCorrectMs = 150L,
        bossPenaltyMs = 900L,
        enemyHpScale = 1.2f,
        difficultyBonusRate = 0.35f,
        wrongPenalty = 80,
        timeoutPenalty = 100,
    );

    companion object {
        fun fromId(raw: String?): BattleDifficulty =
            entries.firstOrNull { it.id == raw } ?: NORMAL
    }
}

/** Two-stage battle progression: defeat 4 minions first, then fight the giant boss mouse. */
enum class BattlePhase {
    MINIONS,
    BOSS,
}

/** Detailed, exact-sum score accounting shown on the result screen. */
data class ScoreBreakdown(
    val basePoints: Int = 0,
    val speedBonus: Int = 0,
    val comboBonus: Int = 0,
    val difficultyBonus: Int = 0,
    val defeatBonus: Int = 0,
    val specialBonus: Int = 0,
    val timeBonus: Int = 0,
    val wrongPenalty: Int = 0,
    val timeoutPenalty: Int = 0,
    val wrongCount: Int = 0,
    val timeoutCount: Int = 0,
    val totalAnswerTimeMs: Long = 0L,
) {
    val total: Int
        get() = (basePoints + speedBonus + comboBonus + difficultyBonus +
            defeatBonus + specialBonus + timeBonus - wrongPenalty - timeoutPenalty)
            .coerceAtLeast(0)

    fun averageAnswerSeconds(correctCount: Int): Float =
        if (correctCount <= 0) 0f else (totalAnswerTimeMs.toFloat() / correctCount) / 1000f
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

/** Cumulative accuracy stats for a single 1..9 x 1..9 cell. */
data class CellStat(
    val correct: Int = 0,
    val wrong: Int = 0,
) {
    val total: Int get() = correct + wrong
    val accuracy: Float get() = if (total == 0) 0f else correct.toFloat() / total.toFloat()
}

/** 5-tier mastery bucket for the 9x9 heatmap (matches docs/index.html 1:1). */
enum class CellMastery(val label: String) {
    UNTRIED("まだ"),
    NEEDS_WORK("にがて"),
    LEARNING("れんしゅう中"),
    GOOD("バッチリ"),
    MASTERED("はなまる");

    companion object {
        fun of(stat: CellStat?, isWeak: Boolean): CellMastery {
            val c = stat?.correct ?: 0
            val w = stat?.wrong ?: 0
            if (isWeak) return NEEDS_WORK
            if (c == 0 && w == 0) return UNTRIED
            val acc = if (c + w == 0) 0f else c.toFloat() / (c + w).toFloat()
            return when {
                w > 0 && acc < 0.6f -> NEEDS_WORK
                c >= 5 && acc >= 0.9f -> MASTERED
                c >= 3 && acc >= 0.8f -> GOOD
                else -> LEARNING
            }
        }
    }
}

/** Single entry stored in the device-local Top 10 leaderboard. */
data class RankingEntry(
    val id: String,
    val name: String,
    val score: Int,
    val correctCount: Int,
    val maxCombo: Int,
    val stars: Int,
    val tableLabel: String,
    val dateLabel: String,
    val titleLabel: String,
    val timestampMs: Long,
    val difficultyLabel: String = BattleDifficulty.NORMAL.label,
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
        val scoreDelta: Int = 0,
        val speedBonus: Int = 0,
        val comboBonus: Int = 0,
    ) : AnswerFeedback()

    data class Wrong(
        val left: Int,
        val right: Int,
        val correctAnswer: Int,
        val equationText: String,
        val triggerId: Long,
        val isTimeout: Boolean = false,
        val penalty: Int = 0,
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
    val newRewardsCount: Int = 0,
    val rankingPosition: Int? = null,
    val difficulty: BattleDifficulty = BattleDifficulty.NORMAL,
    val scoreBreakdown: ScoreBreakdown = ScoreBreakdown(),
)

/** Single source of truth for the entire Kuku Burst game UI. */
data class GameUiState(
    val screen: ScreenRoute = ScreenRoute.START,
    val mode: GameMode = GameMode.ALL_TABLES,
    val selectedTables: Set<Int> = setOf(2, 3, 4),
    val practiceTable: Int = 2,
    val practiceOrder: PracticeOrder = PracticeOrder.ASC,
    val practiceMultipliers: List<Int> = (1..9).toList(),
    val practiceIndex: Int = 0,
    val selectionWarning: Boolean = false,
    val isMuted: Boolean = false,
    val showKukuReading: Boolean = true,
    val voiceEnabled: Boolean = true,
    val bgmVolume: Float = 0.30f,
    val voiceVolume: Float = 1.0f,
    val bestScore: Int = 0,
    val survivalBestQuestions: Int = 0,
    val tableStars: Map<Int, Int> = emptyMap(),
    val weakQuestions: Map<String, Int> = emptyMap(),
    val cellStats: Map<String, CellStat> = emptyMap(),
    val weakQueue: List<QuizQuestion> = emptyList(),
    val weakTotalCount: Int = 0,
    val stampStreak: Int = 0,
    val stampTotal: Int = 0,
    val stampedToday: Boolean = false,
    val weekStamps: List<DayStampInfo> = emptyList(),
    val equippedAccessory: NeruAccessory = NeruAccessory.NONE,
    val equippedTitle: NeruTitle = NeruTitle.BEGINNER,
    val playerName: String = "",
    val studentNumber: String = "0001",
    val activeProfileId: String = "",
    val profiles: List<StudentProfileSummary> = emptyList(),
    val scoreRankings: List<RankingEntry> = emptyList(),
    val survivalRankings: List<RankingEntry> = emptyList(),
    val latestRankingId: String? = null,
    val isFullUnlocked: Boolean = AppEntitlements.DEV_FORCE_FULL_UNLOCK,
    val devSimulateFreeMode: Boolean = false,
    val difficulty: BattleDifficulty = BattleDifficulty.NORMAL,
    // Battle state
    val battlePhase: BattlePhase = BattlePhase.MINIONS,
    val minionsDefeated: Int = 0,
    val bossIntroTrigger: Long = 0L,
    val questionTimeLimitMs: Long = BattleDifficulty.NORMAL.baseTimeMs,
    val scoreBreakdown: ScoreBreakdown = ScoreBreakdown(),
    val lastScoreDelta: Int = 0,
    val lastScoreDeltaTrigger: Long = 0L,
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
    val isBossPhase: Boolean get() = battlePhase == BattlePhase.BOSS
    val isQuestionTimerEnabled: Boolean get() = !isPracticeLikeMode
    val hasFullAccess: Boolean get() = isFullUnlocked && !devSimulateFreeMode
    val hasStudentId: Boolean get() = playerName.isNotBlank()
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
    val questionTimeRemainingMs: Long
        get() = (questionTimeLimitMs - questionElapsedMs).coerceAtLeast(0L)
    val questionTimeFraction: Float
        get() = if (questionTimeLimitMs <= 0L) 0f
        else (questionTimeRemainingMs.toFloat() / questionTimeLimitMs.toFloat()).coerceIn(0f, 1f)
}
