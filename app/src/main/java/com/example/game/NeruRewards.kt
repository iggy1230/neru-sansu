package com.example.game

import androidx.compose.ui.graphics.Color

/**
 * Unlockable dress-up accessories drawn as crisp proportional vector overlays on Neru-sensei.
 * IDs match the Web version in docs/index.html 1:1. (27 total: NONE + 26 unlockables)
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
    FLOWER_PIN(
        id = "FLOWER_PIN",
        label = "おはなかざり",
        conditionText = "段の★ 1こ",
        accentColor = Color(0xFFF472B6),
    ),
    BOW_TIE(
        id = "BOW_TIE",
        label = "ちょうネクタイ",
        conditionText = "段の★ 2こ",
        accentColor = Color(0xFFE11D48),
    ),
    BLUE_RIBBON(
        id = "BLUE_RIBBON",
        label = "あおいリボン",
        conditionText = "スコア300 / サバイバル2もん",
        accentColor = Color(0xFF38BDF8),
    ),
    CAT_BELL(
        id = "CAT_BELL",
        label = "きんのすず",
        conditionText = "スタンプ 2こ",
        accentColor = Color(0xFFF59E0B),
    ),
    SPROUT(
        id = "SPROUT",
        label = "わかばマーク",
        conditionText = "れんぞく 2日",
        accentColor = Color(0xFF10B981),
    ),
    GLASSES(
        id = "GLASSES",
        label = "せんせいメガネ",
        conditionText = "段の★ 3こ",
        accentColor = Color(0xFFF59E0B),
    ),
    BANDANA(
        id = "BANDANA",
        label = "あかいバンダナ",
        conditionText = "スコア600 / サバイバル4もん",
        accentColor = Color(0xFFEF4444),
    ),
    BERET(
        id = "BERET",
        label = "ベレーぼう",
        conditionText = "段の★ 5こ",
        accentColor = Color(0xFF14B8A6),
    ),
    STRAW_HAT(
        id = "STRAW_HAT",
        label = "むぎわらぼうし",
        conditionText = "れんぞく 3日",
        accentColor = Color(0xFFEAB308),
    ),
    HEART_SHADES(
        id = "HEART_SHADES",
        label = "ハートサングラス",
        conditionText = "スコア900 / サバイバル6もん",
        accentColor = Color(0xFFFB7185),
    ),
    LEAF_HAT(
        id = "LEAF_HAT",
        label = "はっぱのかさ",
        conditionText = "段の★ 6こ",
        accentColor = Color(0xFF22C55E),
    ),
    HALO(
        id = "HALO",
        label = "てんしのわ",
        conditionText = "スタンプ 4こ",
        accentColor = Color(0xFFFACC15),
    ),
    CAP(
        id = "CAP",
        label = "やきゅうぼう",
        conditionText = "スコア1200 / サバイバル8もん",
        accentColor = Color(0xFFF97316),
    ),
    MONOCLE(
        id = "MONOCLE",
        label = "モノクル",
        conditionText = "段の★ 8こ",
        accentColor = Color(0xFFD97706),
    ),
    BUNNY_EARS(
        id = "BUNNY_EARS",
        label = "うさみみバンド",
        conditionText = "スタンプ 5こ",
        accentColor = Color(0xFFF9A8D4),
    ),
    STAR_SHADES(
        id = "STAR_SHADES",
        label = "スターサングラス",
        conditionText = "スコア1500 / サバイバル10もん",
        accentColor = Color(0xFFFF6B6B),
    ),
    GRAD_CAP(
        id = "GRAD_CAP",
        label = "そつぎょうぼう",
        conditionText = "段の★ 10こ",
        accentColor = Color(0xFF334155),
    ),
    HEADPHONES(
        id = "HEADPHONES",
        label = "ヘッドホン",
        conditionText = "スコア1800 / サバイバル12もん",
        accentColor = Color(0xFF0EA5E9),
    ),
    CROWN(
        id = "CROWN",
        label = "おうかん",
        conditionText = "段の★ 12こ",
        accentColor = Color(0xFFFFC800),
    ),
    CHEF_HAT(
        id = "CHEF_HAT",
        label = "コックぼう",
        conditionText = "スタンプ 7こ",
        accentColor = Color(0xFFCBD5E1),
    ),
    NINJA_SCARF(
        id = "NINJA_SCARF",
        label = "にんじゃマフラー",
        conditionText = "れんぞく 7日",
        accentColor = Color(0xFFDC2626),
    ),
    PIRATE_HAT(
        id = "PIRATE_HAT",
        label = "かいぞくぼうし",
        conditionText = "スコア2400 / サバイバル16もん",
        accentColor = Color(0xFF1E3A8A),
    ),
    TIARA(
        id = "TIARA",
        label = "プリンセスティアラ",
        conditionText = "段の★ 15こ",
        accentColor = Color(0xFFF472B6),
    ),
    STAR_CROWN(
        id = "STAR_CROWN",
        label = "ほしのかんむり",
        conditionText = "段の★ 21こ",
        accentColor = Color(0xFF6366F1),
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
        FLOWER_PIN -> totalTableStars >= 1
        BOW_TIE -> totalTableStars >= 2
        BLUE_RIBBON -> bestScore >= 300 || survivalBestQuestions >= 2
        CAT_BELL -> stampTotal >= 2
        SPROUT -> stampStreak >= 2
        GLASSES -> totalTableStars >= 3
        BANDANA -> bestScore >= 600 || survivalBestQuestions >= 4
        BERET -> totalTableStars >= 5
        STRAW_HAT -> stampStreak >= 3
        HEART_SHADES -> bestScore >= 900 || survivalBestQuestions >= 6
        LEAF_HAT -> totalTableStars >= 6
        HALO -> stampTotal >= 4
        CAP -> bestScore >= 1200 || survivalBestQuestions >= 8
        MONOCLE -> totalTableStars >= 8
        BUNNY_EARS -> stampTotal >= 5
        STAR_SHADES -> bestScore >= 1500 || survivalBestQuestions >= 10
        GRAD_CAP -> totalTableStars >= 10
        HEADPHONES -> bestScore >= 1800 || survivalBestQuestions >= 12
        CROWN -> totalTableStars >= 12
        CHEF_HAT -> stampTotal >= 7
        NINJA_SCARF -> stampStreak >= 7
        PIRATE_HAT -> bestScore >= 2400 || survivalBestQuestions >= 16
        TIARA -> totalTableStars >= 15
        STAR_CROWN -> totalTableStars >= 21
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
 * Unlockable player titles ("しょうごう") displayed beneath Neru-sensei on the Start screen
 * and on the mini Student ID card. IDs match the Web version in docs/index.html 1:1. (26 total)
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
    FIRST_STEP(
        id = "FIRST_STEP",
        label = "はじめの一歩",
        conditionText = "スタンプ 1こ",
        badgeBg = Color(0xFFFCE7F3),
        badgeBorder = Color(0xFFDB2777),
    ),
    STAR_ROOKIE(
        id = "STAR_ROOKIE",
        label = "ほしのみつけや",
        conditionText = "段の★ 1こ",
        badgeBg = Color(0xFFFEF9C3),
        badgeBorder = Color(0xFFCA8A04),
    ),
    CHALLENGER(
        id = "CHALLENGER",
        label = "チャレンジャー",
        conditionText = "スコア300 / サバイバル2もん",
        badgeBg = Color(0xFFFFEDD5),
        badgeBorder = Color(0xFFEA580C),
    ),
    TWO_DAYS(
        id = "TWO_DAYS",
        label = "ふつかぼうず卒業",
        conditionText = "れんぞく 2日",
        badgeBg = Color(0xFFECFCCB),
        badgeBorder = Color(0xFF65A30D),
    ),
    MATH_BUDDY(
        id = "MATH_BUDDY",
        label = "さんすうのともだち",
        conditionText = "段の★ 3こ",
        badgeBg = Color(0xFFCCFBF1),
        badgeBorder = Color(0xFF0D9488),
    ),
    DAILY(
        id = "DAILY",
        label = "コツコツ名人",
        conditionText = "スタンプ 3こ",
        badgeBg = Color(0xFFFFE4E6),
        badgeBorder = Color(0xFFE11D48),
    ),
    QUICK_PAW(
        id = "QUICK_PAW",
        label = "はやうちニャン",
        conditionText = "スコア800 / サバイバル5もん",
        badgeBg = Color(0xFFDBEAFE),
        badgeBorder = Color(0xFF2563EB),
    ),
    THREE_DAYS(
        id = "THREE_DAYS",
        label = "3日つづいたよ",
        conditionText = "れんぞく 3日",
        badgeBg = Color(0xFFD1FAE5),
        badgeBorder = Color(0xFF059669),
    ),
    KUKU_STUDENT(
        id = "KUKU_STUDENT",
        label = "ネルせんせいの弟子",
        conditionText = "段の★ 5こ",
        badgeBg = Color(0xFFEDE9FE),
        badgeBorder = Color(0xFF7C3AED),
    ),
    SCORE_STAR(
        id = "SCORE_STAR",
        label = "スコアスター",
        conditionText = "スコア1200 / サバイバル8もん",
        badgeBg = Color(0xFFFEF3C7),
        badgeBorder = Color(0xFFD97706),
    ),
    STAMP_FAN(
        id = "STAMP_FAN",
        label = "スタンプコレクター",
        conditionText = "スタンプ 5こ",
        badgeBg = Color(0xFFFFE4E6),
        badgeBorder = Color(0xFFF43F5E),
    ),
    STAR_HUNTER(
        id = "STAR_HUNTER",
        label = "ほしあつめ",
        conditionText = "段の★ 9こ",
        badgeBg = Color(0xFFFEF3C7),
        badgeBorder = Color(0xFFD97706),
    ),
    SURVIVOR(
        id = "SURVIVOR",
        label = "サバイバルたんけんたい",
        conditionText = "サバイバル 10もん",
        badgeBg = Color(0xFFFEE2E2),
        badgeBorder = Color(0xFFDC2626),
    ),
    HALF_WAY(
        id = "HALF_WAY",
        label = "はんぶんクリア！",
        conditionText = "段の★ 12こ",
        badgeBg = Color(0xFFCFFAFE),
        badgeBorder = Color(0xFF0891B2),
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
    WEEK_HERO(
        id = "WEEK_HERO",
        label = "1しゅうかんヒーロー",
        conditionText = "れんぞく 7日",
        badgeBg = Color(0xFFFCE7F3),
        badgeBorder = Color(0xFFBE185D),
    ),
    SPEED_ACE(
        id = "SPEED_ACE",
        label = "けいさんエース",
        conditionText = "スコア2500 / サバイバル15もん",
        badgeBg = Color(0xFFE0E7FF),
        badgeBorder = Color(0xFF4F46E5),
    ),
    STAMP_EXPERT(
        id = "STAMP_EXPERT",
        label = "スタンプ達人",
        conditionText = "スタンプ 10こ",
        badgeBg = Color(0xFFCCFBF1),
        badgeBorder = Color(0xFF0F766E),
    ),
    STAR_CAPTAIN(
        id = "STAR_CAPTAIN",
        label = "ほしぞらキャプテン",
        conditionText = "段の★ 15こ",
        badgeBg = Color(0xFFDBEAFE),
        badgeBorder = Color(0xFF1D4ED8),
    ),
    SUPER_CAT(
        id = "SUPER_CAT",
        label = "スーパーにゃんこ",
        conditionText = "スコア3200 / サバイバル20もん",
        badgeBg = Color(0xFFFFEDD5),
        badgeBorder = Color(0xFFC2410C),
    ),
    STAR_KNIGHT(
        id = "STAR_KNIGHT",
        label = "くくのきし",
        conditionText = "段の★ 18こ",
        badgeBg = Color(0xFFE2E8F0),
        badgeBorder = Color(0xFF475569),
    ),
    STAMP_LEGEND(
        id = "STAMP_LEGEND",
        label = "スタンプでんせつ",
        conditionText = "スタンプ 14こ",
        badgeBg = Color(0xFFF3E8FF),
        badgeBorder = Color(0xFF6B21A8),
    ),
    LEGEND_CAT(
        id = "LEGEND_CAT",
        label = "でんせつの大てんさい",
        conditionText = "スコア4000 / サバイバル25もん / ★24",
        badgeBg = Color(0xFFFEF08A),
        badgeBorder = Color(0xFFCA8A04),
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
        FIRST_STEP -> stampTotal >= 1
        STAR_ROOKIE -> totalTableStars >= 1
        CHALLENGER -> bestScore >= 300 || survivalBestQuestions >= 2
        TWO_DAYS -> stampStreak >= 2
        MATH_BUDDY -> totalTableStars >= 3
        DAILY -> stampTotal >= 3
        QUICK_PAW -> bestScore >= 800 || survivalBestQuestions >= 5
        THREE_DAYS -> stampStreak >= 3
        KUKU_STUDENT -> totalTableStars >= 5
        SCORE_STAR -> bestScore >= 1200 || survivalBestQuestions >= 8
        STAMP_FAN -> stampTotal >= 5
        STAR_HUNTER -> totalTableStars >= 9
        SURVIVOR -> survivalBestQuestions >= 10
        HALF_WAY -> totalTableStars >= 12
        COMBO -> bestScore >= 2000 || survivalBestQuestions >= 12
        STREAK -> stampStreak >= 5
        WEEK_HERO -> stampStreak >= 7
        SPEED_ACE -> bestScore >= 2500 || survivalBestQuestions >= 15
        STAMP_EXPERT -> stampTotal >= 10
        STAR_CAPTAIN -> totalTableStars >= 15
        SUPER_CAT -> bestScore >= 3200 || survivalBestQuestions >= 20
        STAR_KNIGHT -> totalTableStars >= 18
        STAMP_LEGEND -> stampTotal >= 14
        LEGEND_CAT -> bestScore >= 4000 || survivalBestQuestions >= 25 || totalTableStars >= 24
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
