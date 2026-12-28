package com.example.game

import androidx.compose.ui.graphics.Color

/**
 * Unlockable dress-up accessories drawn as crisp proportional vector overlays on Neru-sensei.
 * IDs match the Web version in docs/index.html 1:1.
 */
enum class NeruAccessory(
    val id: String,
    val label: String,
    val conditionText: String,
    val accentColor: Color,
) {
    NONE(
        id = "NONE",
        label = "なし",
        conditionText = "いつものネル先生",
        accentColor = Color(0xFF94A3B8),
    ),
    RIBBON(
        id = "RIBBON",
        label = "ぴんくリボン",
        conditionText = "スタンプ 1こ",
        accentColor = Color(0xFFEC4899),
    ),
    GLASSES(
        id = "GLASSES",
        label = "せんせいメガネ",
        conditionText = "段の★ 3こ",
        accentColor = Color(0xFFF59E0B),
    ),
    SPROUT(
        id = "SPROUT",
        label = "わかばマーク",
        conditionText = "れんぞく 2日",
        accentColor = Color(0xFF10B981),
    ),
    STAR_SHADES(
        id = "STAR_SHADES",
        label = "スターサングラス",
        conditionText = "スコア1500 / サバイバル10もん",
        accentColor = Color(0xFFFF6B6B),
    ),
    CROWN(
        id = "CROWN",
        label = "おうかん",
        conditionText = "段の★ 12こ",
        accentColor = Color(0xFFFFC800),
    ),
    MASTER_HAT(
        id = "MASTER_HAT",
        label = "まほうのぼうし",
        conditionText = "ぜんぶの段 ★3マスター",
        accentColor = Color(0xFF8B5CF6),
    );

    fun isUnlocked(
        stampTotal: Int,
        stampStreak: Int,
        totalTableStars: Int,
        bestScore: Int,
        survivalBestQuestions: Int,
    ): Boolean = when (this) {
        NONE -> true
        RIBBON -> stampTotal >= 1
        GLASSES -> totalTableStars >= 3
        SPROUT -> stampStreak >= 2
        STAR_SHADES -> bestScore >= 1500 || survivalBestQuestions >= 10
        CROWN -> totalTableStars >= 12
        MASTER_HAT -> totalTableStars >= 27
    }

    fun isUnlocked(state: GameUiState): Boolean = isUnlocked(
        stampTotal = state.stampTotal,
        stampStreak = state.stampStreak,
        totalTableStars = state.totalTableStars,
        bestScore = state.bestScore,
        survivalBestQuestions = state.survivalBestQuestions,
    )

    companion object {
        fun fromId(raw: String?): NeruAccessory =
            entries.firstOrNull { it.id == raw } ?: NONE
    }
}

/**
 * Unlockable player titles ("しょうごう") displayed beneath Neru-sensei on the Start screen.
 * IDs match the Web version in docs/index.html 1:1.
 */
enum class NeruTitle(
    val id: String,
    val label: String,
    val conditionText: String,
    val badgeBg: Color,
    val badgeBorder: Color,
) {
    BEGINNER(
        id = "BEGINNER",
        label = "みならいネコ",
        conditionText = "はじめからつかえるよ",
        badgeBg = Color(0xFFE0F2FE),
        badgeBorder = Color(0xFF0284C7),
    ),
    DAILY(
        id = "DAILY",
        label = "コツコツ名人",
        conditionText = "スタンプ 3こ",
        badgeBg = Color(0xFFFFE4E6),
        badgeBorder = Color(0xFFE11D48),
    ),
    STAR_HUNTER(
        id = "STAR_HUNTER",
        label = "ほしあつめ",
        conditionText = "段の★ 9こ",
        badgeBg = Color(0xFFFEF3C7),
        badgeBorder = Color(0xFFD97706),
    ),
    COMBO(
        id = "COMBO",
        label = "スピードにゃんこ",
        conditionText = "スコア2000 / サバイバル12もん",
        badgeBg = Color(0xFFDCFCE7),
        badgeBorder = Color(0xFF059669),
    ),
    STREAK(
        id = "STREAK",
        label = "まいにちマスター",
        conditionText = "れんぞく 5日",
        badgeBg = Color(0xFFF3E8FF),
        badgeBorder = Color(0xFF7C3AED),
    ),
    KING(
        id = "KING",
        label = "くくマスター",
        conditionText = "ぜんぶの段 ★3マスター",
        badgeBg = Color(0xFFFEF08A),
        badgeBorder = Color(0xFFB45309),
    );

    fun isUnlocked(
        stampTotal: Int,
        stampStreak: Int,
        totalTableStars: Int,
        bestScore: Int,
        survivalBestQuestions: Int,
    ): Boolean = when (this) {
        BEGINNER -> true
        DAILY -> stampTotal >= 3
        STAR_HUNTER -> totalTableStars >= 9
        COMBO -> bestScore >= 2000 || survivalBestQuestions >= 12
        STREAK -> stampStreak >= 5
        KING -> totalTableStars >= 27
    }

    fun isUnlocked(state: GameUiState): Boolean = isUnlocked(
        stampTotal = state.stampTotal,
        stampStreak = state.stampStreak,
        totalTableStars = state.totalTableStars,
        bestScore = state.bestScore,
        survivalBestQuestions = state.survivalBestQuestions,
    )

    companion object {
        fun fromId(raw: String?): NeruTitle =
            entries.firstOrNull { it.id == raw } ?: BEGINNER
    }
}

object NeruRewardHelper {
    fun countUnlocked(
        stampTotal: Int,
        stampStreak: Int,
        totalTableStars: Int,
        bestScore: Int,
        survivalBestQuestions: Int,
    ): Int {
        val accCount = NeruAccessory.entries.count {
            it.isUnlocked(stampTotal, stampStreak, totalTableStars, bestScore, survivalBestQuestions)
        }
        val titleCount = NeruTitle.entries.count {
            it.isUnlocked(stampTotal, stampStreak, totalTableStars, bestScore, survivalBestQuestions)
        }
        return accCount + titleCount
    }

    val totalUnlockableAccessories: Int get() = NeruAccessory.entries.size
    val totalUnlockableTitles: Int get() = NeruTitle.entries.size
}
