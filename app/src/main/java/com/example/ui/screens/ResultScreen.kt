package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BattleDifficulty
import com.example.game.GameEngine
import com.example.game.GameResult
import com.example.game.KukuReadingTable
import com.example.game.NeruAccessory
import com.example.game.NeruCommentGenerator
import com.example.game.ScoreBreakdown
import com.example.ui.components.ChunkyArcadeButton
import com.example.ui.components.NeruCatSprite
import com.example.ui.theme.ArcadeNumberFontFamily
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleDark
import com.example.ui.theme.BurstGold
import com.example.ui.theme.BurstGoldDark
import com.example.ui.theme.BurstOrange
import com.example.ui.theme.BurstOrangeDark
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedDark
import com.example.ui.theme.DeckCream
import com.example.ui.theme.GaugeTrack
import com.example.ui.theme.HeroBlue
import com.example.ui.theme.HeroBlueDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.RoundedJapaneseFontFamily
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyMid
import com.example.ui.theme.SkyTop
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftPeach
import com.example.ui.theme.SoftSky
import kotlinx.coroutines.delay

/**
 * Celebratory result screen displaying clear/time-up banner, star rating,
 * score, stats grid, retry button, and return-to-select button.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultScreen(
    result: GameResult,
    onRetryClick: () -> Unit,
    onBackToSelectClick: () -> Unit,
    onNextTableClick: (Int) -> Unit = {},
    onWeakPracticeClick: () -> Unit = {},
    showKukuReading: Boolean = true,
    equippedAccessory: NeruAccessory = NeruAccessory.NONE,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackToSelectClick)

    val infinite = rememberInfiniteTransition(label = "result_confetti")
    val confettiFall by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing)),
        label = "fall",
    )

    val bannerScale = remember { Animatable(0.6f) }
    LaunchedEffect(result) {
        bannerScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyTop, SkyMid, SkyBottom))),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Falling celebratory confetti shapes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val count = if (result.isCleared || result.isNewRecord) 28 else 16
            for (i in 0 until count) {
                val xFrac = ((i * 37) % 100) / 100f
                val phase = (confettiFall + (i * 0.13f)) % 1f
                val x = w * xFrac
                val y = -24f + (h + 60f) * phase
                val c = GameEngine.BurstColors[i % GameEngine.BurstColors.size]
                rotate(degrees = phase * 360f + i * 25f, pivot = Offset(x, y)) {
                    drawRoundRect(
                        color = c.copy(alpha = 0.85f),
                        topLeft = Offset(x - 6.dp.toPx(), y - 3.dp.toPx()),
                        size = Size(12.dp.toPx(), 6.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 500.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Clear / Timeup / Survival Banner
            Surface(
                color = when {
                    result.isWeakPractice -> BerryPurple
                    result.isCleared -> BurstGold
                    result.isSurvival -> CoralRed
                    else -> BurstOrange
                },
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .scale(bannerScale.value)
                    .border(4.dp, InkNavy, RoundedCornerShape(28.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (result.isCleared && !result.isWeakPractice) InkNavy else CardWhite,
                        modifier = Modifier.size(30.dp),
                    )
                    Text(
                        text = when {
                            result.isWeakPractice -> stringResource(R.string.weak_mode_title)
                            result.isSurvival -> stringResource(R.string.survival_result_title)
                            result.isPractice && result.practiceTable != null ->
                                stringResource(R.string.practice_clear)
                            result.isCleared -> stringResource(R.string.result_clear)
                            else -> stringResource(R.string.result_timeup)
                        },
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (result.isPractice || result.isSurvival || result.isWeakPractice) 24.sp else 30.sp,
                        color = if (result.isCleared && !result.isWeakPractice) InkNavy else CardWhite,
                        modifier = Modifier.testTag("result_title"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 1..3 animated stars
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (i in 1..3) {
                    val lit = i <= result.stars
                    val s = remember { Animatable(0f) }
                    LaunchedEffect(result.stars) {
                        delay(i * 120L)
                        s.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium))
                    }
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = stringResource(R.string.cd_star),
                        tint = if (lit) BurstGold else CardWhite.copy(alpha = 0.45f),
                        modifier = Modifier
                            .size(if (i == 2) 52.dp else 40.dp)
                            .scale(s.value),
                    )
                }
            }

            // Celebrating pixel cat mascot
            NeruCatSprite(
                contentDescription = stringResource(R.string.cd_hero_cat),
                accessory = equippedAccessory,
                modifier = Modifier
                    .size(104.dp)
                    .offset(y = (kotlin.math.sin(confettiFall * Math.PI * 6.0).toFloat() * 5f).dp)
                    .testTag("result_hero_cat"),
            )

            // Neru-sensei's commentary speech bubble
            val neruComment = remember(result) { NeruCommentGenerator.build(result) }
            NeruCommentBubble(
                mainText = neruComment.main,
                tipText = neruComment.tip,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .testTag("result_neru_comment"),
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Main result card
            Surface(
                color = DeckCream,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, InkNavy, RoundedCornerShape(28.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Big Score display (or Questions Answered display in Survival mode)
                    Surface(
                        color = SoftGold,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.5.dp, BurstGoldDark, RoundedCornerShape(20.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (result.isSurvival && result.isNewRecord) {
                                Surface(
                                    color = CoralRed,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .padding(bottom = 4.dp)
                                        .border(1.5.dp, InkNavy, RoundedCornerShape(50)),
                                ) {
                                    Text(
                                        text = stringResource(R.string.survival_new_record),
                                        fontFamily = RoundedJapaneseFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = CardWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            if (!result.isPractice && !result.isWeakPractice) {
                                val diffBg = when (result.difficulty) {
                                    BattleDifficulty.EASY -> SoftMint
                                    BattleDifficulty.NORMAL -> SoftSky
                                    BattleDifficulty.HARD -> SoftPeach
                                }
                                val diffBorder = when (result.difficulty) {
                                    BattleDifficulty.EASY -> MintGreenDark
                                    BattleDifficulty.NORMAL -> HeroBlueDark
                                    BattleDifficulty.HARD -> CoralRedDark
                                }
                                Surface(
                                    color = diffBg,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .padding(bottom = 4.dp)
                                        .border(1.5.dp, diffBorder, RoundedCornerShape(50)),
                                ) {
                                    Text(
                                        text = result.difficulty.label,
                                        fontFamily = RoundedJapaneseFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.5.sp,
                                        color = diffBorder,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = if (result.isSurvival) {
                                    stringResource(R.string.survival_result_label)
                                } else {
                                    stringResource(R.string.result_score_label)
                                },
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = BurstOrangeDark,
                            )
                            Text(
                                text = if (result.isSurvival) {
                                    stringResource(R.string.unit_questions, result.correctCount)
                                } else {
                                    result.score.toString()
                                },
                                fontFamily = if (result.isSurvival) RoundedJapaneseFontFamily else ArcadeNumberFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (result.isSurvival) 42.sp else 48.sp,
                                color = InkNavy,
                                modifier = Modifier.testTag("result_score_text"),
                            )
                            Text(
                                text = if (result.isSurvival) {
                                    stringResource(R.string.survival_best_format, result.survivalBestQuestions)
                                } else {
                                    stringResource(R.string.best_score_format, result.bestScore)
                                },
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = InkMuted,
                            )
                        }
                    }

                    // Highlight ranking, new reward, daily paw stamp, new table star, or overcome weak questions
                    val tableNum = result.updatedTable
                    val rankPos = result.rankingPosition
                    if (rankPos != null ||
                        result.earnedDailyStamp ||
                        (result.earnedTableStar && tableNum != null) ||
                        result.weakClearedCount > 0 ||
                        result.newRewardsCount > 0
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (rankPos != null) {
                                Surface(
                                    color = BurstGold,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(2.dp, InkNavy, RoundedCornerShape(50)),
                                ) {
                                    Text(
                                        text = stringResource(R.string.result_ranking_badge_format, rankPos),
                                        fontFamily = RoundedJapaneseFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = InkNavy,
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                            .testTag("result_ranking_badge"),
                                    )
                                }
                            }
                            if (result.newRewardsCount > 0) {
                                Surface(
                                    color = SoftLavender,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(2.dp, BerryPurpleDark, RoundedCornerShape(50)),
                                ) {
                                    Text(
                                        text = stringResource(R.string.result_new_reward_format, result.newRewardsCount),
                                        fontFamily = RoundedJapaneseFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = BerryPurpleDark,
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                            .testTag("new_reward_badge"),
                                    )
                                }
                            }
                            if (result.earnedDailyStamp) {
                                Surface(
                                    color = SoftPeach,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(2.dp, CoralRed, RoundedCornerShape(50)),
                                ) {
                                    Text(
                                        text = stringResource(R.string.stamp_get_badge_format, result.dailyStampStreak),
                                        fontFamily = RoundedJapaneseFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = CoralRedDark,
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                            .testTag("daily_stamp_get_badge"),
                                    )
                                }
                            }
                            if (result.earnedTableStar && tableNum != null) {
                                Surface(
                                    color = BurstGold,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(2.dp, InkNavy, RoundedCornerShape(50)),
                                ) {
                                    Text(
                                        text = if (result.updatedTableStars >= 3) {
                                            stringResource(R.string.table_star_master_format, tableNum)
                                        } else {
                                            stringResource(R.string.table_star_up_format, tableNum, result.updatedTableStars)
                                        },
                                        fontFamily = RoundedJapaneseFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = InkNavy,
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                            .testTag("table_star_up_badge"),
                                    )
                                }
                            }
                            if (result.weakClearedCount > 0) {
                                Surface(
                                    color = SoftMint,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(2.dp, MintGreenDark, RoundedCornerShape(50)),
                                ) {
                                    Text(
                                        text = stringResource(R.string.weak_cleared_badge_format, result.weakClearedCount),
                                        fontFamily = RoundedJapaneseFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = MintGreenDark,
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                            .testTag("weak_cleared_badge"),
                                    )
                                }
                            }
                        }
                    }

                    // 2x2 Stats Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatTile(
                            label = if (result.isSurvival) {
                                stringResource(R.string.result_score_label)
                            } else {
                                stringResource(R.string.result_correct_label)
                            },
                            value = if (result.isSurvival) {
                                result.score.toString()
                            } else {
                                stringResource(R.string.unit_questions, result.correctCount)
                            },
                            icon = if (result.isSurvival) Icons.Rounded.Star else Icons.Rounded.CheckCircle,
                            tint = if (result.isSurvival) BurstGoldDark else MintGreenDark,
                            bg = SoftMint,
                            modifier = Modifier.weight(1f),
                        )
                        StatTile(
                            label = stringResource(R.string.result_max_combo_label),
                            value = result.maxCombo.toString(),
                            icon = Icons.Rounded.Bolt,
                            tint = BurstOrangeDark,
                            bg = SoftGold,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatTile(
                            label = stringResource(R.string.result_level_label),
                            value = stringResource(R.string.level_format, result.level),
                            icon = Icons.Rounded.TrendingUp,
                            tint = HeroBlueDark,
                            bg = SoftSky,
                            modifier = Modifier.weight(1f),
                        )
                        StatTile(
                            label = stringResource(R.string.result_critical_label),
                            value = stringResource(R.string.unit_times, result.criticalCount),
                            icon = Icons.Rounded.FlashOn,
                            tint = InkNavy,
                            bg = SoftLavender,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Granular score breakdown receipt
                    if (result.score > 0 || result.scoreBreakdown.wrongCount > 0 || result.scoreBreakdown.timeoutCount > 0) {
                        ScoreBreakdownCard(
                            breakdown = result.scoreBreakdown,
                            correctCount = result.correctCount,
                            maxCombo = result.maxCombo,
                            difficulty = result.difficulty,
                            showDifficultyRow = !result.isPractice && !result.isWeakPractice && result.scoreBreakdown.difficultyBonus > 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("result_score_breakdown_card"),
                        )
                    }

                    // Mistakes review card for this round
                    if (result.wrongEquations.isNotEmpty()) {
                        Surface(
                            color = SoftPeach,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, CoralRed.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                .testTag("result_wrong_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.weak_result_section_title),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = CoralRedDark,
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    result.wrongEquations.forEach { wrong ->
                                        val reading = if (showKukuReading) {
                                            KukuReadingTable.readingFor(wrong.left, wrong.right)?.full
                                        } else {
                                            null
                                        }
                                        Surface(
                                            color = CardWhite,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.border(1.5.dp, CoralRed.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            ) {
                                                Text(
                                                    text = "${wrong.left}×${wrong.right}＝${wrong.answer}",
                                                    fontFamily = ArcadeNumberFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    color = InkNavy,
                                                )
                                                if (reading != null) {
                                                    Text(
                                                        text = reading,
                                                        fontFamily = RoundedJapaneseFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp,
                                                        color = BurstOrangeDark,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Weak-question training shortcut when any weak items remain
                    if (result.remainingWeakCount > 0) {
                        ChunkyArcadeButton(
                            onClick = onWeakPracticeClick,
                            topColor = BerryPurple,
                            lipColor = BerryPurpleDark,
                            cornerRadius = 20.dp,
                            lipDepth = 5.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("result_weak_practice_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Psychology,
                                    contentDescription = stringResource(R.string.cd_weak_practice),
                                    tint = CardWhite,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = stringResource(R.string.weak_mode_button_format, result.remainingWeakCount),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp,
                                    color = CardWhite,
                                )
                            }
                        }
                    }

                    // Next table button in practice mode (1..8 -> next table)
                    val nextDan = result.practiceTable?.takeIf { result.isPractice && it in 1..8 }?.plus(1)
                    if (nextDan != null) {
                        ChunkyArcadeButton(
                            onClick = { onNextTableClick(nextDan) },
                            topColor = HeroBlue,
                            lipColor = HeroBlueDark,
                            cornerRadius = 20.dp,
                            lipDepth = 5.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("next_table_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.practice_next_table_format, nextDan),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = CardWhite,
                            )
                        }
                    }

                    // Retry button
                    ChunkyArcadeButton(
                        onClick = onRetryClick,
                        topColor = MintGreen,
                        lipColor = MintGreenDark,
                        cornerRadius = 20.dp,
                        lipDepth = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("retry_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                tint = CardWhite,
                                modifier = Modifier.size(26.dp),
                            )
                            Text(
                                text = stringResource(R.string.retry_button),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp,
                                color = CardWhite,
                            )
                        }
                    }

                    // Return to table select button
                    ChunkyArcadeButton(
                        onClick = onBackToSelectClick,
                        topColor = GaugeTrack,
                        lipColor = CardBorder,
                        cornerRadius = 18.dp,
                        lipDepth = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("back_to_select_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = InkNavy,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = stringResource(R.string.back_to_select),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = InkNavy,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.border(2.dp, InkNavy.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = InkMuted,
                maxLines = 1,
            )
            Text(
                text = value,
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = InkNavy,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun NeruCommentBubble(
    mainText: String,
    tipText: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Upward triangle tail pointing at Neru-sensei
        Canvas(
            modifier = Modifier
                .size(width = 22.dp, height = 11.dp)
                .offset(y = 2.dp),
        ) {
            val w = size.width
            val h = size.height
            val fillPath = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.5f, 0f)
                lineTo(w, h)
                close()
            }
            val strokePath = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.5f, 0f)
                lineTo(w, h)
            }
            drawPath(fillPath, CardWhite)
            drawPath(
                path = strokePath,
                color = InkNavy,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
        Surface(
            color = CardWhite,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.6.dp, InkNavy, RoundedCornerShape(20.dp)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(R.string.neru_comment_label),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                    color = BurstOrangeDark,
                )
                Text(
                    text = mainText,
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = InkNavy,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp,
                )
                if (tipText != null) {
                    Text(
                        text = tipText,
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = CoralRedDark,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreBreakdownCard(
    breakdown: ScoreBreakdown,
    correctCount: Int,
    maxCombo: Int,
    difficulty: BattleDifficulty,
    showDifficultyRow: Boolean,
    modifier: Modifier = Modifier,
) {
    val avgSec = breakdown.averageAnswerSeconds(correctCount)
    Surface(
        color = CardWhite,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.border(2.dp, CardBorder, RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = stringResource(R.string.score_breakdown_title),
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
                color = InkNavy,
            )
            ScoreBreakdownRow(
                label = stringResource(R.string.score_bd_base, correctCount),
                value = "+${breakdown.basePoints}",
                valueColor = InkNavy,
            )
            if (breakdown.speedBonus > 0) {
                ScoreBreakdownRow(
                    label = stringResource(R.string.score_bd_speed, avgSec),
                    value = "+${breakdown.speedBonus}",
                    valueColor = HeroBlueDark,
                )
            }
            if (breakdown.comboBonus > 0) {
                ScoreBreakdownRow(
                    label = stringResource(R.string.score_bd_combo, maxCombo),
                    value = "+${breakdown.comboBonus}",
                    valueColor = BurstOrangeDark,
                )
            }
            if (breakdown.defeatBonus > 0) {
                ScoreBreakdownRow(
                    label = stringResource(R.string.score_bd_defeat),
                    value = "+${breakdown.defeatBonus}",
                    valueColor = MintGreenDark,
                )
            }
            if (breakdown.specialBonus > 0) {
                ScoreBreakdownRow(
                    label = stringResource(R.string.score_bd_special),
                    value = "+${breakdown.specialBonus}",
                    valueColor = BerryPurpleDark,
                )
            }
            if (showDifficultyRow) {
                ScoreBreakdownRow(
                    label = stringResource(R.string.score_bd_difficulty, difficulty.label),
                    value = "+${breakdown.difficultyBonus}",
                    valueColor = BurstOrangeDark,
                )
            }
            if (breakdown.timeBonus > 0) {
                ScoreBreakdownRow(
                    label = stringResource(R.string.score_bd_time),
                    value = "+${breakdown.timeBonus}",
                    valueColor = HeroBlueDark,
                )
            }
            if (breakdown.wrongPenalty > 0 || breakdown.wrongCount > 0) {
                ScoreBreakdownRow(
                    label = stringResource(R.string.score_bd_wrong, breakdown.wrongCount),
                    value = if (breakdown.wrongPenalty > 0) "-${breakdown.wrongPenalty}" else "0",
                    valueColor = CoralRedDark,
                )
            }
            if (breakdown.timeoutPenalty > 0 || breakdown.timeoutCount > 0) {
                ScoreBreakdownRow(
                    label = stringResource(R.string.score_bd_timeout, breakdown.timeoutCount),
                    value = if (breakdown.timeoutPenalty > 0) "-${breakdown.timeoutPenalty}" else "0",
                    valueColor = CoralRedDark,
                )
            }
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(GaugeTrack),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.score_bd_total),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = InkNavy,
                )
                Text(
                    text = "${breakdown.total}pt",
                    fontFamily = ArcadeNumberFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = BurstOrangeDark,
                )
            }
        }
    }
}

@Composable
private fun ScoreBreakdownRow(
    label: String,
    value: String,
    valueColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = RoundedJapaneseFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = InkMuted,
        )
        Text(
            text = value,
            fontFamily = ArcadeNumberFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.5.sp,
            color = valueColor,
        )
    }
}
