package com.example.game

/**
 * Single source of truth for Free Trial vs. One-Time "Full Unlock Pack" (買い切り・広告なし) rules.
 *
 * During development and testing, [DEV_FORCE_FULL_UNLOCK] stays `true` so every feature is open.
 * Right before publishing the paid-unlock build to Google Play, set [DEV_FORCE_FULL_UNLOCK] to
 * `false` and connect [FULL_UNLOCK_PRODUCT_ID] to Google Play Billing.
 */
object AppEntitlements {
    const val DEV_FORCE_FULL_UNLOCK = true
    const val FULL_UNLOCK_PRODUCT_ID = "full_unlock_pack"

    val FREE_TABLES: Set<Int> = setOf(1, 2, 3)

    val FREE_MODES: Set<GameMode> = setOf(
        GameMode.SELECTED_TABLES,
        GameMode.PRACTICE_ORDER,
    )

    val FREE_ACCESSORIES: Set<NeruAccessory> = setOf(
        NeruAccessory.NONE,
        NeruAccessory.RIBBON,
        NeruAccessory.FLOWER_PIN,
        NeruAccessory.BOW_TIE,
        NeruAccessory.BLUE_RIBBON,
        NeruAccessory.CAT_BELL,
    )

    val FREE_TITLES: Set<NeruTitle> = setOf(
        NeruTitle.BEGINNER,
        NeruTitle.FIRST_STEP,
        NeruTitle.STAR_ROOKIE,
        NeruTitle.CHALLENGER,
        NeruTitle.TWO_DAYS,
    )

    fun isTableUnlocked(dan: Int, hasFullAccess: Boolean): Boolean =
        hasFullAccess || dan in FREE_TABLES

    fun isModeUnlocked(mode: GameMode, hasFullAccess: Boolean): Boolean =
        hasFullAccess || mode in FREE_MODES

    fun isWeakPracticeUnlocked(hasFullAccess: Boolean): Boolean =
        hasFullAccess

    fun isRankingUnlocked(hasFullAccess: Boolean): Boolean =
        hasFullAccess

    fun isAccessoryIncluded(accessory: NeruAccessory, hasFullAccess: Boolean): Boolean =
        hasFullAccess || accessory in FREE_ACCESSORIES

    fun isTitleIncluded(title: NeruTitle, hasFullAccess: Boolean): Boolean =
        hasFullAccess || title in FREE_TITLES
}
