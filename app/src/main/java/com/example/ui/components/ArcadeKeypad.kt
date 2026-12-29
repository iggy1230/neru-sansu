package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.AnswerFeedback
import com.example.game.GameEngine
import com.example.game.GameUiState
import com.example.game.KukuReadingTable
import com.example.ui.theme.ArcadeNumberFontFamily
import com.example.ui.theme.BerryPurple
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
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftPeach
import com.example.ui.theme.SoftSky

/**
 * Reusable chunky 3D-press arcade button with crisp navy border and bottom shadow lip.
 */
@Composable
fun ChunkyArcadeButton(
    onClick: () -> Unit,
    topColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 18.dp,
    lipDepth: Dp = 5.dp,
    borderColor: Color = InkNavy,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipDepth else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "chunky_press",
    )
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveTop = if (enabled) topColor else GaugeTrack
    val effectiveLip = if (enabled) lipColor else CardBorder

    Box(
        propagateMinConstraints = true,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
    ) {
        // Bottom lip layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipDepth)
                .clip(shape)
                .background(effectiveLip)
                .border(2.5.dp, borderColor, shape),
        )
        // Top cap layer that slides down on press
        Box(
            modifier = Modifier
                .padding(bottom = lipDepth)
                .offset(y = pressOffset)
                .clip(shape)
                .background(effectiveTop)
                .border(2.5.dp, borderColor, shape),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

/**
 * Bottom-half control area: equation display, critical speed bar, special gauge/burst button,
 * and calculator-style keypad.
 */
@Composable
fun ArcadeControlDeck(
    state: GameUiState,
    onDigitClick: (Int) -> Unit,
    onClearClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onSpecialClick: () -> Unit,
    onEatSnackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wrongFeedback = state.feedback as? AnswerFeedback.Wrong

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DeckCream)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Equation Card
        EquationCard(
            left = state.currentQuestion.left,
            right = state.currentQuestion.right,
            inputText = state.inputText,
            criticalProgress = state.criticalProgress,
            isTimerEnabled = state.isQuestionTimerEnabled,
            questionTimeRemainingMs = state.questionTimeRemainingMs,
            questionTimeFraction = state.questionTimeFraction,
            difficultyLabel = state.difficulty.label,
            wrongFeedback = wrongFeedback,
            isPracticeMode = state.isPracticeLikeMode,
            isWeakPracticeMode = state.isWeakPracticeMode,
            practiceOrder = state.practiceOrder,
            practiceMultipliers = state.practiceMultipliers,
            showKukuReading = state.showKukuReading,
            stepTotal = state.sessionStepTotal,
            practiceIndex = state.practiceIndex,
            modifier = Modifier.fillMaxWidth(),
        )

        // Special Gauge / Burst Trigger Button (or 5-streak Snack button in Survival mode)
        if (state.isSurvivalMode) {
            SnackGaugeBar(
                streak = state.survivalSnackStreak,
                remainingForSnack = state.survivalRemainingForSnack,
                isReady = state.survivalSnackReady,
                onEatSnackClick = onEatSnackClick,
            )
        } else {
            SpecialGaugeBar(
                gauge = state.specialGauge,
                isReady = state.isSpecialReady,
                onSpecialClick = onSpecialClick,
            )
        }

        // Calculator Keypad (4 rows x 3 columns)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KeypadRow(
                digits = listOf(7, 8, 9),
                enabled = !state.isInputLocked,
                onDigitClick = onDigitClick,
                modifier = Modifier.weight(1f),
            )
            KeypadRow(
                digits = listOf(4, 5, 6),
                enabled = !state.isInputLocked,
                onDigitClick = onDigitClick,
                modifier = Modifier.weight(1f),
            )
            KeypadRow(
                digits = listOf(1, 2, 3),
                enabled = !state.isInputLocked,
                onDigitClick = onDigitClick,
                modifier = Modifier.weight(1f),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // けす (Clear / Backspace)
                ChunkyArcadeButton(
                    onClick = onClearClick,
                    topColor = CoralRed,
                    lipColor = CoralRedDark,
                    enabled = !state.isInputLocked && state.inputText.isNotEmpty(),
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("key_clear"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = null,
                            tint = if (state.inputText.isNotEmpty()) CardWhite else InkMuted,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.keypad_clear),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = if (state.inputText.isNotEmpty()) CardWhite else InkMuted,
                            maxLines = 1,
                        )
                    }
                }

                // 0
                DigitKeyButton(
                    digit = 0,
                    enabled = !state.isInputLocked,
                    onClick = { onDigitClick(0) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )

                // けってい (Submit)
                ChunkyArcadeButton(
                    onClick = onSubmitClick,
                    topColor = if (state.inputText.isNotEmpty()) MintGreen else GaugeTrack,
                    lipColor = if (state.inputText.isNotEmpty()) MintGreenDark else CardBorder,
                    enabled = !state.isInputLocked && state.inputText.isNotEmpty(),
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("key_submit"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (state.inputText.isNotEmpty()) CardWhite else InkMuted,
                            modifier = Modifier.size(19.dp),
                        )
                        Text(
                            text = stringResource(R.string.keypad_submit),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = if (state.inputText.isNotEmpty()) CardWhite else InkMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EquationCard(
    left: Int,
    right: Int,
    inputText: String,
    criticalProgress: Float,
    isTimerEnabled: Boolean,
    questionTimeRemainingMs: Long,
    questionTimeFraction: Float,
    difficultyLabel: String,
    wrongFeedback: AnswerFeedback.Wrong?,
    isPracticeMode: Boolean,
    isWeakPracticeMode: Boolean,
    practiceOrder: com.example.game.PracticeOrder,
    practiceMultipliers: List<Int>,
    showKukuReading: Boolean,
    stepTotal: Int,
    practiceIndex: Int,
    modifier: Modifier = Modifier,
) {
    val isWrong = wrongFeedback != null
    val cardBg = if (isWrong) SoftPeach else CardWhite
    val borderColor = if (isWrong) CoralRed else InkNavy

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .border(3.dp, borderColor, RoundedCornerShape(22.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isPracticeMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (step in 0 until stepTotal) {
                        val isDone = step < practiceIndex
                        val isCurrent = step == practiceIndex
                        val dotBg = when {
                            isDone -> MintGreen
                            isCurrent -> BurstGold
                            else -> GaugeTrack
                        }
                        val dotText = when {
                            isDone -> CardWhite
                            isCurrent -> InkNavy
                            else -> InkMuted
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(20.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(dotBg)
                                .border(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = if (isCurrent) InkNavy else CardBorder,
                                    shape = RoundedCornerShape(8.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = when {
                                    isWeakPracticeMode -> "${step + 1}"
                                    practiceOrder == com.example.game.PracticeOrder.SHUFFLE -> "${step + 1}"
                                    else -> "×${practiceMultipliers.getOrNull(step) ?: (step + 1)}"
                                },
                                fontFamily = ArcadeNumberFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                color = dotText,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (isWrong) {
                val wrongReading = if (showKukuReading) {
                    KukuReadingTable.readingFor(wrongFeedback.left, wrongFeedback.right)?.full
                } else {
                    null
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (wrongFeedback.isTimeout) {
                                stringResource(R.string.question_timeout_format, wrongFeedback.correctAnswer)
                            } else {
                                stringResource(R.string.wrong_answer_format, wrongFeedback.correctAnswer)
                            },
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = CoralRedDark,
                            modifier = Modifier.testTag("wrong_feedback_text"),
                        )
                        if (wrongFeedback.penalty > 0) {
                            Surface(
                                color = CoralRed,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.5.dp, InkNavy, RoundedCornerShape(50)),
                            ) {
                                Text(
                                    text = stringResource(R.string.wrong_penalty_format, wrongFeedback.penalty),
                                    fontFamily = ArcadeNumberFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = CardWhite,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    if (wrongReading != null) {
                        Text(
                            text = wrongReading,
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = BurstOrangeDark,
                            modifier = Modifier.testTag("wrong_reading_text"),
                        )
                    }
                    if (isPracticeMode) {
                        Text(
                            text = stringResource(R.string.practice_retry_hint),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = InkMuted,
                        )
                    }
                }
            } else {
                val hintReading = if (showKukuReading && isPracticeMode) {
                    KukuReadingTable.readingFor(left, right)?.hint
                } else {
                    null
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Text(
                            text = "$left × $right =",
                            fontFamily = ArcadeNumberFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 38.sp,
                            color = InkNavy,
                            modifier = Modifier.testTag("equation_text"),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .width(86.dp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (inputText.isEmpty()) SoftSky else SoftGold)
                                .border(
                                    width = 2.5.dp,
                                    color = if (inputText.isEmpty()) HeroBlue else BurstOrange,
                                    shape = RoundedCornerShape(14.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = inputText.ifEmpty { "?" },
                                fontFamily = ArcadeNumberFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 34.sp,
                                color = if (inputText.isEmpty()) HeroBlue.copy(alpha = 0.65f) else InkNavy,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("answer_input_text"),
                            )
                        }
                    }
                    if (hintReading != null) {
                        Text(
                            text = hintReading,
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = if (isWeakPracticeMode) BerryPurple else HeroBlueDark,
                            modifier = Modifier.testTag("kuku_reading_hint_text"),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Per-question countdown timer bar (Battle/Survival) OR friendly speed bar (Practice)
            if (isTimerEnabled) {
                val isUrgent = questionTimeFraction <= 0.28f && !isWrong
                val isWarn = questionTimeFraction <= 0.50f && !isWrong
                val remainingSec = questionTimeRemainingMs / 1000f
                val barBrush = when {
                    isWrong -> Brush.horizontalGradient(listOf(CoralRed, CoralRed))
                    isUrgent -> Brush.horizontalGradient(listOf(CoralRedDark, CoralRed))
                    isWarn -> Brush.horizontalGradient(listOf(BurstOrange, BurstGold))
                    criticalProgress > 0.05f -> Brush.horizontalGradient(listOf(BurstGold, MintGreen))
                    else -> Brush.horizontalGradient(listOf(MintGreen, HeroBlue))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = SoftSky,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.2.dp, HeroBlueDark, RoundedCornerShape(50)),
                    ) {
                        Text(
                            text = difficultyLabel,
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.5.sp,
                            color = HeroBlueDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(GaugeTrack)
                            .border(1.dp, InkNavy.copy(alpha = 0.5f), CircleShape),
                    ) {
                        val animFrac by animateFloatAsState(
                            targetValue = if (isWrong) 0f else questionTimeFraction,
                            animationSpec = tween(75),
                            label = "q_timer_bar",
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animFrac.coerceIn(0f, 1f))
                                .clip(CircleShape)
                                .background(barBrush),
                        )
                    }
                    Text(
                        text = stringResource(R.string.question_timer_format, remainingSec),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        color = when {
                            isWrong || isUrgent -> CoralRedDark
                            criticalProgress > 0.05f -> BurstOrangeDark
                            else -> InkNavy
                        },
                        modifier = Modifier.testTag("question_timer_text"),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FlashOn,
                        contentDescription = null,
                        tint = if (criticalProgress > 0.05f && !isWrong) BurstOrange else InkMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(GaugeTrack),
                    ) {
                        val animCrit by animateFloatAsState(
                            targetValue = if (isWrong) 0f else criticalProgress,
                            animationSpec = tween(75),
                            label = "crit_bar",
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animCrit)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(BurstGold, BurstOrange)),
                                ),
                        )
                    }
                    Text(
                        text = if (criticalProgress > 0.05f && !isWrong) {
                            stringResource(R.string.critical_label)
                        } else {
                            "スピード"
                        },
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = if (criticalProgress > 0.05f && !isWrong) BurstOrangeDark else InkMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecialGaugeBar(
    gauge: Int,
    isReady: Boolean,
    onSpecialClick: () -> Unit,
) {
    val fill by animateFloatAsState(
        targetValue = (gauge.toFloat() / GameEngine.SPECIAL_MAX_GAUGE).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "special_fill",
    )

    if (isReady) {
        val inf = rememberInfiniteTransition(label = "special_pulse")
        val pulse by inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
            label = "sp_scale",
        )
        val specialCd = stringResource(R.string.cd_special)
        ChunkyArcadeButton(
            onClick = onSpecialClick,
            topColor = BurstGold,
            lipColor = BurstOrangeDark,
            cornerRadius = 18.dp,
            lipDepth = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .scale(pulse)
                .semantics { contentDescription = specialCd }
                .testTag("special_burst_button"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = CoralRedDark,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.special_button),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                    color = InkNavy,
                )
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = CoralRedDark,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    } else {
        Surface(
            color = CardWhite,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .border(2.dp, CardBorder, RoundedCornerShape(16.dp))
                .testTag("special_gauge_bar"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = BurstGoldDark,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.special_charging),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = InkMuted,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(GaugeTrack)
                        .border(1.5.dp, InkNavy, CircleShape),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fill)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(listOf(HeroBlue, BurstGold, BurstOrange)),
                            ),
                    )
                }
                Text(
                    text = "$gauge%",
                    fontFamily = ArcadeNumberFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = InkNavy,
                    modifier = Modifier.width(38.dp),
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

@Composable
private fun SnackGaugeBar(
    streak: Int,
    remainingForSnack: Int,
    isReady: Boolean,
    onEatSnackClick: () -> Unit,
) {
    if (isReady) {
        val inf = rememberInfiniteTransition(label = "snack_pulse")
        val pulse by inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
            label = "snack_scale",
        )
        val cd = stringResource(R.string.cd_eat_snack)
        ChunkyArcadeButton(
            onClick = onEatSnackClick,
            topColor = MintGreen,
            lipColor = MintGreenDark,
            cornerRadius = 18.dp,
            lipDepth = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .scale(pulse)
                .semantics { contentDescription = cd }
                .testTag("eat_snack_button"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Fastfood,
                    contentDescription = null,
                    tint = SoftGold,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(R.string.survival_eat_snack_button),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = CardWhite,
                )
                Surface(
                    color = SoftGold,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = stringResource(R.string.survival_snack_ready_hint),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = MintGreenDark,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
        }
    } else {
        Surface(
            color = SoftMint,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .border(2.dp, MintGreen.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .testTag("snack_gauge_bar"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fastfood,
                        contentDescription = null,
                        tint = MintGreenDark,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.survival_snack_gauge_format, remainingForSnack),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = InkNavy,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (i in 1..GameEngine.SURVIVAL_SNACK_STREAK_REQUIRED) {
                        val lit = i <= streak
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (lit) BurstGold else CardWhite)
                                .border(
                                    width = 1.8.dp,
                                    color = if (lit) BurstOrangeDark else CardBorder,
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (lit) {
                                Text(
                                    text = "★",
                                    fontSize = 11.sp,
                                    color = InkNavy,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadRow(
    digits: List<Int>,
    enabled: Boolean,
    onDigitClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        digits.forEach { digit ->
            DigitKeyButton(
                digit = digit,
                enabled = enabled,
                onClick = { onDigitClick(digit) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun DigitKeyButton(
    digit: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChunkyArcadeButton(
        onClick = onClick,
        topColor = CardWhite,
        lipColor = CardBorder,
        enabled = enabled,
        cornerRadius = 18.dp,
        modifier = modifier.testTag("key_$digit"),
    ) {
        Text(
            text = digit.toString(),
            fontFamily = ArcadeNumberFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = if (enabled) InkNavy else InkMuted,
        )
    }
}
