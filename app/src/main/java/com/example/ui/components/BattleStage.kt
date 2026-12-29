package com.example.ui.components

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.AnswerFeedback
import com.example.game.BurstParticle
import com.example.game.DamagePopup
import com.example.game.EnemyKind
import com.example.game.EnemyState
import com.example.game.GameEngine
import com.example.game.GameUiState
import com.example.game.KukuReadingTable
import com.example.ui.theme.ArcadeNumberFontFamily
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleDark
import com.example.ui.theme.BurstGold
import com.example.ui.theme.BurstGoldDark
import com.example.ui.theme.BurstOrange
import com.example.ui.theme.BurstOrangeDark
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedDark
import com.example.ui.theme.GaugeTrack
import com.example.ui.theme.GrassLight
import com.example.ui.theme.GrassMid
import com.example.ui.theme.GrassShadow
import com.example.ui.theme.HeroBlue
import com.example.ui.theme.InkNavy
import com.example.ui.theme.LemonYellow
import com.example.ui.theme.LemonYellowDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.MintSlime
import com.example.ui.theme.MintSlimeDark
import com.example.ui.theme.RoundedJapaneseFontFamily
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyMid
import com.example.ui.theme.SkyTop
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftMint
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Top-half animated battle arena with HUD, boss HP gauge, enemy squad,
 * floating damage popups, and burst particle effects.
 */
@Composable
fun BattleStage(
    state: GameUiState,
    onBackClick: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "stage_idle")
    val sunRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)),
        label = "sun_rot",
    )
    val bobPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "bob_phase",
    )
    val cloudShift by infinite.animateFloat(
        initialValue = -0.15f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cloud_shift",
    )

    val flashAlpha = remember { Animatable(0f) }
    LaunchedEffect(state.flashTrigger) {
        if (state.flashTrigger > 0) {
            flashAlpha.snapTo(if (state.isSpecialFlash) 0.72f else 0.36f)
            flashAlpha.animateTo(0f, tween(if (state.isSpecialFlash) 420 else 240))
        }
    }

    // Smooth per-frame clock for particles & popups only while effects are active
    var frameNowMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(state.particles.isNotEmpty(), state.popups.isNotEmpty()) {
        if (state.particles.isNotEmpty() || state.popups.isNotEmpty()) {
            while (true) {
                withFrameNanos {
                    frameNowMs = SystemClock.elapsedRealtime()
                }
            }
        }
    }

    val boss = state.bossEnemy

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.verticalGradient(listOf(SkyTop, SkyMid, SkyBottom)),
            ),
    ) {
        // Sky, rotating sun rays, clouds, hills
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Rotating playful sun rays behind boss
            rotate(degrees = sunRotation, pivot = Offset(w * 0.5f, h * 0.52f)) {
                val rayCount = 12
                val rayColor = CardWhite.copy(alpha = 0.14f)
                for (i in 0 until rayCount) {
                    rotate(degrees = (360f / rayCount) * i, pivot = Offset(w * 0.5f, h * 0.52f)) {
                        val path = Path().apply {
                            moveTo(w * 0.5f, h * 0.52f)
                            lineTo(w * 0.43f, -h * 0.3f)
                            lineTo(w * 0.57f, -h * 0.3f)
                            close()
                        }
                        drawPath(path, rayColor)
                    }
                }
            }

            // Drifting puffy clouds
            drawCloud(Offset(w * ((cloudShift + 0.1f) % 1.3f - 0.15f), h * 0.24f), w * 0.14f)
            drawCloud(Offset(w * ((cloudShift * 0.7f + 0.65f) % 1.3f - 0.15f), h * 0.34f), w * 0.11f)

            // Back rolling hill
            drawOval(
                color = GrassLight,
                topLeft = Offset(-w * 0.22f, h * 0.68f),
                size = Size(w * 0.9f, h * 0.62f),
            )
            drawOval(
                color = GrassLight,
                topLeft = Offset(w * 0.36f, h * 0.66f),
                size = Size(w * 0.88f, h * 0.66f),
            )
            // Front ground meadow
            drawOval(
                color = GrassMid,
                topLeft = Offset(-w * 0.18f, h * 0.78f),
                size = Size(w * 1.36f, h * 0.55f),
            )
            // Subtle darker meadow rim
            drawRect(
                color = GrassShadow.copy(alpha = 0.35f),
                topLeft = Offset(0f, h * 0.96f),
                size = Size(w, h * 0.06f),
            )
        }

        // Top HUD + Boss HP bar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            BattleHudBar(
                state = state,
                onBackClick = onBackClick,
                onToggleMute = onToggleMute,
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Survival Time Gauge OR Minion Wave Progress OR Boss HP Gauge
            if (state.isSurvivalMode) {
                SurvivalTimeGaugeBar(
                    timeMs = state.survivalTimeMs,
                    fraction = state.survivalTimeFraction,
                    wave = state.survivalWave,
                    bonusMs = state.survivalTimeBonusMs,
                    bonusTrigger = state.survivalTimeBonusTrigger,
                )
            } else if (state.isBossPhase && boss != null) {
                BossHpBar(
                    bossName = boss.name,
                    hp = boss.hp,
                    maxHp = boss.maxHp,
                    aliveCount = state.aliveCount,
                    isPracticeMode = state.isPracticeLikeMode,
                    isWeakPracticeMode = state.isWeakPracticeMode,
                    practiceOrderHint = state.practiceOrder.shortHint,
                    practiceRemaining = state.practiceRemaining,
                )
            } else {
                MinionProgressBar(
                    defeatedCount = state.minionsDefeated,
                    totalMinions = GameEngine.MINIONS_PER_WAVE,
                    isPracticeMode = state.isPracticeLikeMode,
                    isWeakPracticeMode = state.isWeakPracticeMode,
                    practiceOrderHint = state.practiceOrder.shortHint,
                    practiceRemaining = state.practiceRemaining,
                )
            }

            // Combo, Boss Entrance & special feedback row
            val showBossIntroBanner = state.isBossPhase && state.bossIntroTrigger > 0L
            var bossBannerVisible by remember { androidx.compose.runtime.mutableStateOf(false) }
            LaunchedEffect(state.bossIntroTrigger) {
                if (state.bossIntroTrigger > 0L) {
                    bossBannerVisible = true
                    delay(1450L)
                    bossBannerVisible = false
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    showBossIntroBanner && bossBannerVisible -> {
                        FeedbackPill(
                            text = stringResource(R.string.boss_appear_banner),
                            bgColor = CoralRed,
                            borderColor = BurstGold,
                            textColor = CardWhite,
                            triggerKey = state.bossIntroTrigger,
                        )
                    }
                    state.feedback is AnswerFeedback.SpecialBurst -> {
                        FeedbackPill(
                            text = stringResource(R.string.special_burst_callout),
                            bgColor = BurstGold,
                            borderColor = InkNavy,
                            textColor = InkNavy,
                            triggerKey = state.feedback.triggerId,
                        )
                    }
                    state.combo >= 2 -> {
                        ComboBadge(combo = state.combo)
                    }
                    state.feedback is AnswerFeedback.Correct && state.feedback.leveledUp -> {
                        FeedbackPill(
                            text = "LEVEL UP! Lv.${state.level}",
                            bgColor = MintGreen,
                            borderColor = InkNavy,
                            textColor = CardWhite,
                            triggerKey = state.feedback.triggerId,
                        )
                    }
                    state.lastScoreDelta != 0 && state.lastScoreDeltaTrigger > 0L -> {
                        ScoreDeltaPill(
                            delta = state.lastScoreDelta,
                            triggerKey = state.lastScoreDeltaTrigger,
                        )
                    }
                }
            }

            // Enemy squad arena
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                val arenaWidth = maxWidth
                val arenaHeight = maxHeight

                // Hero Cat mascot on the left side facing the enemy squad
                HeroCatActor(
                    feedback = state.feedback,
                    isSpecialReady = state.isSpecialReady,
                    bobDp = (sin(bobPhase) * 4f).dp,
                    accessory = state.equippedAccessory,
                    modifier = Modifier
                        .size(116.dp)
                        .offset(
                            x = arenaWidth * 0.18f - 58.dp,
                            y = arenaHeight * 0.54f - 58.dp,
                        ),
                )

                // Draw boss first so front-row minions overlap gracefully (giant boss in Phase 2!)
                val orderedEnemies = state.enemies.sortedBy { if (it.isBoss) 0 else 1 }
                orderedEnemies.forEach { enemy ->
                    val xCenter = arenaWidth * GameEngine.slotXFraction(enemy.slotIndex)
                    val yCenter = arenaHeight * GameEngine.slotYFraction(enemy.slotIndex)
                    val boxW = if (enemy.isBoss) 168.dp else 80.dp
                    val boxH = if (enemy.isBoss) 144.dp else 76.dp
                    val isTargeted = enemy.isAlive && enemy.id == state.targetEnemyId
                    val phaseOffset = enemy.slotIndex * 1.1f
                    val bobDp = (sin(bobPhase + phaseOffset) * if (enemy.isBoss) 5f else 3f).dp

                    EnemyActor(
                        enemy = enemy,
                        isTargeted = isTargeted,
                        modifier = Modifier
                            .size(width = boxW, height = boxH)
                            .offset(
                                x = xCenter - boxW / 2,
                                y = yCenter - boxH / 2 + bobDp,
                            ),
                    )
                }

                // Floating damage popups
                state.popups.forEach { popup ->
                    val ageMs = (frameNowMs - popup.createdAtMs).coerceAtLeast(0L)
                    val t = (ageMs.toFloat() / 900f).coerceIn(0f, 1f)
                    val xCenter = arenaWidth * GameEngine.slotXFraction(popup.slotIndex)
                    val yStart = arenaHeight * (GameEngine.slotYFraction(popup.slotIndex) - 0.16f)
                    val yFloat = yStart - (42f * t).dp
                    DamagePopupView(
                        popup = popup,
                        progress = t,
                        modifier = Modifier
                            .offset(x = xCenter - 44.dp, y = yFloat)
                            .width(88.dp),
                    )
                }

                // Burst particles on Canvas
                if (state.particles.isNotEmpty()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawParticles(state.particles, frameNowMs)
                    }
                }

                // Comic speech bubble above ネル先生 when landing an attack
                val hasReadingLine = state.showKukuReading && state.feedback is AnswerFeedback.Correct
                AttackSpeechBubble(
                    feedback = state.feedback,
                    showKukuReading = state.showKukuReading,
                    tailStartPadding = (arenaWidth * 0.18f - 14.dp).coerceIn(22.dp, 72.dp),
                    modifier = Modifier.offset(
                        x = 4.dp,
                        y = (arenaHeight * 0.54f - if (hasReadingLine) 136.dp else 118.dp).coerceAtLeast(0.dp),
                    ),
                )
            }
        }

        // Critical / Special flash overlay
        if (flashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        (if (state.isSpecialFlash) BurstGold else CardWhite)
                            .copy(alpha = flashAlpha.value),
                    ),
            )
        }
    }
}

@Composable
private fun BattleHudBar(
    state: GameUiState,
    onBackClick: () -> Unit,
    onToggleMute: () -> Unit,
) {
    val isUrgent = state.remainingSeconds <= 10
    val timerPulse = if (isUrgent) {
        val inf = rememberInfiniteTransition(label = "urgent_timer")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
            label = "urgent_scale",
        ).value
    } else {
        1f
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Back button with >=48dp touch target
        Surface(
            color = CardWhite.copy(alpha = 0.92f),
            shape = CircleShape,
            shadowElevation = 2.dp,
            modifier = Modifier
                .border(2.dp, InkNavy, CircleShape),
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.testTag("battle_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back_to_title),
                    tint = InkNavy,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        // Timer pill (or 1/9 progress pill in Practice mode, or 第Xもん pill in Survival mode)
        when {
            state.isSurvivalMode -> {
                Surface(
                    color = CoralRed,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.border(2.dp, InkNavy, RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.survival_question_format, state.survivalQuestionNumber),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = CardWhite,
                            modifier = Modifier.testTag("survival_question_text"),
                        )
                    }
                }
            }
            state.isPracticeLikeMode -> {
                val total = state.sessionStepTotal
                val shownStep = (state.practiceIndex + 1).coerceAtMost(total)
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.border(
                        2.dp,
                        if (state.isWeakPracticeMode) BerryPurple else HeroBlue,
                        RoundedCornerShape(16.dp),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatListNumbered,
                            contentDescription = null,
                            tint = if (state.isWeakPracticeMode) BerryPurple else HeroBlue,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (state.isWeakPracticeMode) {
                                stringResource(R.string.weak_progress_format, shownStep, total)
                            } else {
                                stringResource(R.string.practice_progress_format, shownStep)
                            },
                            fontFamily = ArcadeNumberFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = InkNavy,
                            modifier = Modifier.testTag("practice_progress_text"),
                        )
                    }
                }
            }
            else -> {
                Surface(
                    color = if (isUrgent) CoralRed else CardWhite,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .scale(timerPulse)
                        .border(2.dp, InkNavy, RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isUrgent) CardWhite else BurstOrange,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = state.remainingSeconds.toString(),
                            fontFamily = ArcadeNumberFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                            color = if (isUrgent) CardWhite else InkNavy,
                            modifier = Modifier.testTag("timer_text"),
                        )
                    }
                }
            }
        }

        // Level + mini 5-answer progress bar
        Surface(
            color = CardWhite,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .weight(1f)
                .border(2.dp, InkNavy, RoundedCornerShape(16.dp)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.level_format, state.level),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = HeroBlue,
                        maxLines = 1,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = BurstGoldDark,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = state.score.toString(),
                            fontFamily = ArcadeNumberFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = InkNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.testTag("score_text"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                val animProgress by animateFloatAsState(
                    targetValue = state.levelProgress,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "lvl_progress",
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(GaugeTrack),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animProgress.coerceIn(0f, 1f))
                            .clip(CircleShape)
                            .background(MintGreen),
                    )
                }
            }
        }

        // Mute toggle with >=48dp touch target
        Surface(
            color = CardWhite.copy(alpha = 0.92f),
            shape = CircleShape,
            shadowElevation = 2.dp,
            modifier = Modifier
                .border(2.dp, InkNavy, CircleShape),
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("mute_button"),
            ) {
                Icon(
                    imageVector = if (state.isMuted) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = stringResource(
                        if (state.isMuted) R.string.cd_sound_off else R.string.cd_sound_on,
                    ),
                    tint = if (state.isMuted) CoralRed else InkNavy,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun BossHpBar(
    bossName: String,
    hp: Int,
    maxHp: Int,
    aliveCount: Int,
    isPracticeMode: Boolean,
    isWeakPracticeMode: Boolean,
    practiceOrderHint: String,
    practiceRemaining: Int,
) {
    val hpFraction by animateFloatAsState(
        targetValue = if (maxHp > 0) (hp.toFloat() / maxHp).coerceIn(0f, 1f) else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "boss_hp",
    )
    Surface(
        color = CardWhite.copy(alpha = 0.94f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, InkNavy, RoundedCornerShape(14.dp)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.boss_phase_label, bossName),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = CoralRedDark,
                )
                Text(
                    text = when {
                        isWeakPracticeMode -> stringResource(R.string.weak_boss_sub_format, practiceRemaining)
                        isPracticeMode -> "$practiceOrderHint  •  のこり ${practiceRemaining}もん"
                        else -> "${hp.coerceAtLeast(0)}/$maxHp  •  " +
                            stringResource(R.string.remaining_enemies_format, aliveCount)
                    },
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = when {
                        isWeakPracticeMode -> BerryPurple
                        isPracticeMode -> HeroBlue
                        else -> CoralRedDark
                    },
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(GaugeTrack)
                    .border(1.5.dp, InkNavy, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(hpFraction)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(CoralRed, BurstOrange, BurstGold)),
                        ),
                )
            }
        }
    }
}

@Composable
private fun MinionProgressBar(
    defeatedCount: Int,
    totalMinions: Int,
    isPracticeMode: Boolean,
    isWeakPracticeMode: Boolean,
    practiceOrderHint: String,
    practiceRemaining: Int,
) {
    val safeDefeated = defeatedCount.coerceIn(0, totalMinions)
    Surface(
        color = CardWhite.copy(alpha = 0.94f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, InkNavy, RoundedCornerShape(14.dp))
            .testTag("minion_progress_bar"),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "🐭 ${stringResource(R.string.minion_phase_title)}",
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = InkNavy,
                )
                Text(
                    text = when {
                        isWeakPracticeMode -> stringResource(R.string.weak_boss_sub_format, practiceRemaining)
                        isPracticeMode -> "$practiceOrderHint  •  のこり ${practiceRemaining}もん"
                        else -> stringResource(R.string.minion_phase_progress_format, safeDefeated, totalMinions)
                    },
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = when {
                        isWeakPracticeMode -> BerryPurple
                        isPracticeMode -> HeroBlue
                        else -> BurstOrangeDark
                    },
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                for (i in 0 until totalMinions) {
                    val done = i < safeDefeated
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(9.dp)
                            .clip(CircleShape)
                            .background(if (done) MintGreen else GaugeTrack)
                            .border(1.3.dp, InkNavy, CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreDeltaPill(
    delta: Int,
    triggerKey: Long,
) {
    val scale = remember { Animatable(0.6f) }
    val alpha = remember { Animatable(1f) }
    LaunchedEffect(triggerKey) {
        scale.snapTo(1.25f)
        alpha.snapTo(1f)
        scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
        delay(800L)
        alpha.animateTo(0f, tween(220))
    }
    if (alpha.value <= 0.02f) return
    val isGain = delta > 0
    Surface(
        color = if (isGain) SoftMint else CoralRed,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .graphicsLayer {
                this.alpha = alpha.value
                scaleX = scale.value
                scaleY = scale.value
            }
            .border(2.dp, if (isGain) MintGreenDark else InkNavy, RoundedCornerShape(50)),
    ) {
        Text(
            text = if (isGain) stringResource(R.string.score_popup_format, delta)
            else stringResource(R.string.wrong_penalty_format, -delta),
            fontFamily = ArcadeNumberFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            color = if (isGain) MintGreenDark else CardWhite,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun SurvivalTimeGaugeBar(
    timeMs: Long,
    fraction: Float,
    wave: Int,
    bonusMs: Long,
    bonusTrigger: Long,
) {
    val isUrgent = fraction <= 0.25f
    val pulse = if (isUrgent) {
        val inf = rememberInfiniteTransition(label = "survival_urgent")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.03f,
            animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
            label = "survival_urgent_scale",
        ).value
    } else {
        1f
    }
    val bonusAlpha = remember { Animatable(0f) }
    val bonusScale = remember { Animatable(0.6f) }
    LaunchedEffect(bonusTrigger) {
        if (bonusTrigger > 0L) {
            bonusAlpha.snapTo(1f)
            bonusScale.snapTo(1.25f)
            bonusScale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
            delay(650L)
            bonusAlpha.animateTo(0f, tween(250))
        }
    }

    val seconds = timeMs / 1000f
    val bonusSeconds = bonusMs / 1000f

    val barBrush = when {
        fraction <= 0.25f -> Brush.horizontalGradient(listOf(CoralRedDark, CoralRed))
        fraction <= 0.5f -> Brush.horizontalGradient(listOf(BurstOrange, BurstGold))
        else -> Brush.horizontalGradient(listOf(MintGreen, GrassLight))
    }

    Surface(
        color = CardWhite.copy(alpha = 0.95f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .scale(pulse)
            .border(
                width = 2.5.dp,
                color = if (isUrgent) CoralRed else InkNavy,
                shape = RoundedCornerShape(14.dp),
            )
            .testTag("survival_time_gauge"),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (isUrgent) CoralRed else MintGreenDark,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.survival_time_gauge_label),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = InkNavy,
                    )
                    if (bonusAlpha.value > 0.02f && bonusMs > 0L) {
                        Surface(
                            color = MintGreen,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .graphicsLayer {
                                    alpha = bonusAlpha.value
                                    scaleX = bonusScale.value
                                    scaleY = bonusScale.value
                                }
                                .border(1.5.dp, InkNavy, RoundedCornerShape(50)),
                        ) {
                            Text(
                                text = stringResource(R.string.survival_time_bonus_format, bonusSeconds),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                color = CardWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.survival_wave_format, wave),
                        fontFamily = ArcadeNumberFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = HeroBlue,
                    )
                    Text(
                        text = stringResource(R.string.survival_time_seconds_format, seconds),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = if (isUrgent) CoralRedDark else InkNavy,
                        modifier = Modifier.testTag("survival_time_text"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(GaugeTrack)
                    .border(1.5.dp, InkNavy, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .clip(CircleShape)
                        .background(barBrush),
                )
            }
        }
    }
}

@Composable
private fun ComboBadge(combo: Int) {
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(combo) {
        popScale.snapTo(1.32f)
        popScale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
    }
    Surface(
        color = if (combo >= 5) BurstOrange else BurstGold,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .scale(popScale.value)
            .border(2.5.dp, InkNavy, RoundedCornerShape(50)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = if (combo >= 5) CardWhite else InkNavy,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = stringResource(R.string.combo_format, combo),
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = if (combo >= 5) CardWhite else InkNavy,
                modifier = Modifier.testTag("combo_badge"),
            )
        }
    }
}

@Composable
private fun FeedbackPill(
    text: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    triggerKey: Long,
) {
    val scale = remember { Animatable(0.7f) }
    LaunchedEffect(triggerKey) {
        scale.snapTo(1.3f)
        scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .scale(scale.value)
            .border(2.5.dp, borderColor, RoundedCornerShape(50)),
    ) {
        Text(
            text = text,
            fontFamily = RoundedJapaneseFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = textColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun EnemyActor(
    enemy: EnemyState,
    isTargeted: Boolean,
    modifier: Modifier = Modifier,
) {
    val hitScale = remember { Animatable(1f) }
    val hitFlash = remember { Animatable(0f) }

    LaunchedEffect(enemy.hitTrigger) {
        if (enemy.hitTrigger > 0) {
            hitFlash.snapTo(1f)
            hitScale.snapTo(0.78f)
            hitScale.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
            hitFlash.animateTo(0f, tween(180))
        }
    }

    val spawnScale = remember { Animatable(if (enemy.isBoss) 0.15f else 1f) }
    LaunchedEffect(enemy.id) {
        if (enemy.isBoss) {
            spawnScale.snapTo(0.15f)
            spawnScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
            )
        }
    }

    val defeatScale by animateFloatAsState(
        targetValue = if (enemy.isAlive) 1f else 0f,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "defeat_scale",
    )

    if (defeatScale <= 0.02f) return

    val hpFraction by animateFloatAsState(
        targetValue = enemy.hpFraction,
        animationSpec = tween(200),
        label = "enemy_hp",
    )

    Column(
        modifier = modifier.scale(spawnScale.value * hitScale.value * defeatScale),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        // Active target chevron indicator
        if (isTargeted) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(BurstGold)
                    .border(2.dp, InkNavy, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "▼",
                    fontSize = 9.sp,
                    color = InkNavy,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
        } else {
            Spacer(modifier = Modifier.height(18.dp))
        }

        // Pixel-art colored & patterned mouse sprite facing ネル先生 (extra huge for the Boss!)
        val spriteW = if (enemy.isBoss) 148.dp else 68.dp
        val spriteH = if (enemy.isBoss) 86.dp else 39.dp
        val flashFilter = if (hitFlash.value > 0.35f) {
            ColorFilter.tint(CardWhite, BlendMode.SrcAtop)
        } else {
            null
        }
        Box(
            modifier = Modifier.size(width = spriteW, height = spriteH + if (enemy.isBoss) 20.dp else 0.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            // Subtle ground shadow
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 1.dp)
                    .size(width = spriteW * 0.72f, height = if (enemy.isBoss) 12.dp else 8.dp),
            ) {
                drawOval(color = InkNavy.copy(alpha = 0.24f))
            }

            MouseSprite(
                kind = enemy.kind,
                contentDescription = stringResource(
                    if (enemy.isBoss) R.string.cd_enemy_boss else R.string.cd_enemy_minion,
                ),
                colorFilter = flashFilter,
                modifier = Modifier
                    .size(width = spriteW, height = spriteH)
                    .align(Alignment.BottomCenter),
            )

            // Golden crown floating neatly over the giant boss mouse's ears
            if (enemy.isBoss) {
                Canvas(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 26.dp, y = 2.dp)
                        .size(width = 38.dp, height = 24.dp),
                ) {
                    val cw = size.width
                    val ch = size.height
                    val crown = Path().apply {
                        moveTo(cw * 0.12f, ch * 0.90f)
                        lineTo(cw * 0.06f, ch * 0.25f)
                        lineTo(cw * 0.32f, ch * 0.52f)
                        lineTo(cw * 0.50f, ch * 0.08f)
                        lineTo(cw * 0.68f, ch * 0.52f)
                        lineTo(cw * 0.94f, ch * 0.25f)
                        lineTo(cw * 0.88f, ch * 0.90f)
                        close()
                    }
                    drawPath(crown, BurstGold)
                    drawPath(crown, InkNavy, style = Stroke(width = 2.5.dp.toPx()))
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        // Mini HP bar under minions (boss has big top bar + compact indicator)
        if (!enemy.isBoss) {
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(CardWhite)
                    .border(1.5.dp, InkNavy, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(hpFraction)
                        .clip(CircleShape)
                        .background(
                            if (hpFraction > 0.4f) MintGreen else CoralRed,
                        ),
                )
            }
        }
    }
}

private fun DrawScope.drawMonsterBody(
    kind: EnemyKind,
    flashWhite: Boolean,
) {
    val w = size.width
    val h = size.height
    val (fill, shade) = when (kind) {
        EnemyKind.SLIME_MINT -> MintSlime to MintSlimeDark
        EnemyKind.SLIME_BERRY -> BerryPurple to BerryPurpleDark
        EnemyKind.SLIME_LEMON -> LemonYellow to LemonYellowDark
        EnemyKind.SLIME_CORAL -> CoralRed to CoralRedDark
        EnemyKind.BOSS_KING -> BurstOrange to BurstOrangeDark
    }
    val bodyColor = if (flashWhite) CardWhite else fill
    val strokeColor = InkNavy
    val strokeWidth = if (kind == EnemyKind.BOSS_KING) w * 0.055f else w * 0.06f

    // Ground shadow
    drawOval(
        color = InkNavy.copy(alpha = 0.2f),
        topLeft = Offset(w * 0.14f, h * 0.86f),
        size = Size(w * 0.72f, h * 0.14f),
    )

    // Crown or horns for boss
    if (kind == EnemyKind.BOSS_KING) {
        val crownPath = Path().apply {
            moveTo(w * 0.26f, h * 0.28f)
            lineTo(w * 0.22f, h * 0.06f)
            lineTo(w * 0.39f, h * 0.17f)
            lineTo(w * 0.50f, h * 0.02f)
            lineTo(w * 0.61f, h * 0.17f)
            lineTo(w * 0.78f, h * 0.06f)
            lineTo(w * 0.74f, h * 0.28f)
            close()
        }
        drawPath(crownPath, if (flashWhite) CardWhite else BurstGold)
        drawPath(crownPath, strokeColor, style = Stroke(width = strokeWidth * 0.85f))
    }

    // Little ears for minions
    if (kind == EnemyKind.SLIME_BERRY || kind == EnemyKind.SLIME_CORAL) {
        val leftEar = Path().apply {
            moveTo(w * 0.18f, h * 0.38f)
            lineTo(w * 0.12f, h * 0.12f)
            lineTo(w * 0.36f, h * 0.28f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(w * 0.82f, h * 0.38f)
            lineTo(w * 0.88f, h * 0.12f)
            lineTo(w * 0.64f, h * 0.28f)
            close()
        }
        drawPath(leftEar, bodyColor)
        drawPath(leftEar, strokeColor, style = Stroke(width = strokeWidth * 0.8f))
        drawPath(rightEar, bodyColor)
        drawPath(rightEar, strokeColor, style = Stroke(width = strokeWidth * 0.8f))
    }

    // Rounded monster blob body
    val bodyTop = if (kind == EnemyKind.BOSS_KING) h * 0.22f else h * 0.18f
    val bodyHeight = h * 0.72f
    drawRoundRect(
        color = shade,
        topLeft = Offset(w * 0.08f, bodyTop),
        size = Size(w * 0.84f, bodyHeight),
        cornerRadius = CornerRadius(w * 0.42f, h * 0.38f),
    )
    drawRoundRect(
        color = bodyColor,
        topLeft = Offset(w * 0.08f, bodyTop),
        size = Size(w * 0.84f, bodyHeight * 0.88f),
        cornerRadius = CornerRadius(w * 0.42f, h * 0.36f),
    )
    drawRoundRect(
        color = strokeColor,
        topLeft = Offset(w * 0.08f, bodyTop),
        size = Size(w * 0.84f, bodyHeight),
        cornerRadius = CornerRadius(w * 0.42f, h * 0.38f),
        style = Stroke(width = strokeWidth),
    )

    // Glossy highlight bubble
    drawOval(
        color = CardWhite.copy(alpha = 0.55f),
        topLeft = Offset(w * 0.20f, bodyTop + h * 0.09f),
        size = Size(w * 0.22f, h * 0.12f),
    )

    // Expressive eyes
    val eyeY = bodyTop + bodyHeight * 0.42f
    val eyeR = if (kind == EnemyKind.BOSS_KING) w * 0.09f else w * 0.10f
    drawCircle(CardWhite, eyeR, Offset(w * 0.34f, eyeY))
    drawCircle(CardWhite, eyeR, Offset(w * 0.66f, eyeY))
    drawCircle(strokeColor, eyeR * 0.55f, Offset(w * 0.35f, eyeY + eyeR * 0.1f))
    drawCircle(strokeColor, eyeR * 0.55f, Offset(w * 0.65f, eyeY + eyeR * 0.1f))
    // Sparkle dot in eyes
    drawCircle(CardWhite, eyeR * 0.24f, Offset(w * 0.33f, eyeY - eyeR * 0.15f))
    drawCircle(CardWhite, eyeR * 0.24f, Offset(w * 0.63f, eyeY - eyeR * 0.15f))

    // Boss eyebrows for playful fierce look
    if (kind == EnemyKind.BOSS_KING) {
        drawLine(
            color = strokeColor,
            start = Offset(w * 0.22f, eyeY - eyeR * 1.15f),
            end = Offset(w * 0.42f, eyeY - eyeR * 0.55f),
            strokeWidth = strokeWidth * 0.75f,
        )
        drawLine(
            color = strokeColor,
            start = Offset(w * 0.78f, eyeY - eyeR * 1.15f),
            end = Offset(w * 0.58f, eyeY - eyeR * 0.55f),
            strokeWidth = strokeWidth * 0.75f,
        )
    }

    // Mouth
    val mouthY = bodyTop + bodyHeight * 0.66f
    drawArc(
        color = strokeColor,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.38f, mouthY - h * 0.06f),
        size = Size(w * 0.24f, h * 0.14f),
        style = Stroke(width = strokeWidth * 0.7f),
    )

    // Rosy cheeks
    drawOval(
        color = CoralRed.copy(alpha = 0.35f),
        topLeft = Offset(w * 0.16f, eyeY + eyeR * 0.7f),
        size = Size(w * 0.14f, h * 0.08f),
    )
    drawOval(
        color = CoralRed.copy(alpha = 0.35f),
        topLeft = Offset(w * 0.70f, eyeY + eyeR * 0.7f),
        size = Size(w * 0.14f, h * 0.08f),
    )
}

@Composable
private fun DamagePopupView(
    popup: DamagePopup,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val alpha = (1f - progress * progress).coerceIn(0f, 1f)
    val scale = if (progress < 0.2f) 0.7f + progress * 2.4f else 1.18f - progress * 0.25f

    Column(
        modifier = modifier.scale(scale),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (popup.subText != null) {
            Surface(
                color = if (popup.isSpecial) BurstOrange else BurstGold,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.border(1.5.dp, InkNavy.copy(alpha = alpha), RoundedCornerShape(8.dp)),
            ) {
                Text(
                    text = popup.subText,
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = (if (popup.isSpecial) CardWhite else InkNavy).copy(alpha = alpha),
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    maxLines = 1,
                )
            }
        }
        Text(
            text = popup.text,
            fontFamily = ArcadeNumberFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (popup.isCritical) 24.sp else 20.sp,
            color = (if (popup.isCritical) SoftGold else CardWhite).copy(alpha = alpha),
        )
    }
}

private fun DrawScope.drawCloud(center: Offset, radius: Float) {
    val color = CardWhite.copy(alpha = 0.85f)
    drawCircle(color, radius * 0.7f, center + Offset(-radius * 0.75f, radius * 0.12f))
    drawCircle(color, radius * 0.92f, center)
    drawCircle(color, radius * 0.65f, center + Offset(radius * 0.82f, radius * 0.16f))
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - radius * 1.1f, center.y + radius * 0.05f),
        size = Size(radius * 2.2f, radius * 0.68f),
        cornerRadius = CornerRadius(radius * 0.35f, radius * 0.35f),
    )
}

private fun DrawScope.drawParticles(
    particles: List<BurstParticle>,
    nowMs: Long,
) {
    val w = size.width
    val h = size.height
    for (p in particles) {
        val age = (nowMs - p.createdAtMs).coerceAtLeast(0L)
        val t = (age.toFloat() / p.lifeMs).coerceIn(0f, 1f)
        if (t >= 1f) continue
        val x = w * (p.originXFraction + p.velocityX * t)
        val y = h * (p.originYFraction + p.velocityY * t + 0.32f * t * t)
        val alpha = (1f - t * t).coerceIn(0f, 1f)
        val r = p.sizeDp.dp.toPx() * (1f - t * 0.45f)
        if (p.isStar) {
            drawStarShape(Offset(x, y), r, p.color.copy(alpha = alpha), rotationDeg = t * 180f)
        } else {
            drawCircle(p.color.copy(alpha = alpha), r * 0.75f, Offset(x, y))
        }
    }
}

private fun DrawScope.drawStarShape(
    center: Offset,
    outerRadius: Float,
    color: Color,
    rotationDeg: Float,
) {
    val innerRadius = outerRadius * 0.46f
    val path = Path()
    for (i in 0 until 10) {
        val angleRad = Math.toRadians((i * 36.0) - 90.0 + rotationDeg)
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val px = center.x + (cos(angleRad) * r).toFloat()
        val py = center.y + (sin(angleRad) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color)
}

@Composable
private fun HeroCatActor(
    feedback: AnswerFeedback,
    isSpecialReady: Boolean,
    bobDp: Dp,
    accessory: com.example.game.NeruAccessory = com.example.game.NeruAccessory.NONE,
    modifier: Modifier = Modifier,
) {
    val lungeX = remember { Animatable(0f) }
    val jumpY = remember { Animatable(0f) }
    val tiltDeg = remember { Animatable(0f) }

    val feedbackTrigger = when (feedback) {
        is AnswerFeedback.Correct -> feedback.triggerId
        is AnswerFeedback.Wrong -> feedback.triggerId
        is AnswerFeedback.SpecialBurst -> feedback.triggerId
        is AnswerFeedback.EatSnack -> feedback.triggerId
        AnswerFeedback.None -> 0L
    }

    LaunchedEffect(feedbackTrigger) {
        when (feedback) {
            is AnswerFeedback.Correct -> {
                val lunge = if (feedback.isCritical) 34f else 24f
                lungeX.animateTo(lunge, tween(85))
                jumpY.animateTo(-14f, tween(80))
                tiltDeg.animateTo(10f, tween(60))
                jumpY.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
                tiltDeg.animateTo(0f, tween(120))
                lungeX.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium))
            }
            is AnswerFeedback.EatSnack -> {
                repeat(2) {
                    jumpY.animateTo(-20f, tween(95))
                    tiltDeg.animateTo(if (it == 0) -10f else 10f, tween(70))
                    jumpY.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
                }
                tiltDeg.animateTo(0f, tween(100))
            }
            is AnswerFeedback.SpecialBurst -> {
                lungeX.animateTo(44f, tween(110))
                jumpY.animateTo(-28f, tween(110))
                tiltDeg.animateTo(14f, tween(80))
                jumpY.animateTo(0f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium))
                tiltDeg.animateTo(0f, tween(150))
                lungeX.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow))
            }
            is AnswerFeedback.Wrong -> {
                tiltDeg.animateTo(-12f, tween(65))
                lungeX.animateTo(-10f, tween(65))
                tiltDeg.animateTo(10f, tween(75))
                tiltDeg.animateTo(0f, tween(90))
                lungeX.animateTo(0f, tween(100))
            }
            AnswerFeedback.None -> Unit
        }
    }

    val auraPulse = if (isSpecialReady) {
        val inf = rememberInfiniteTransition(label = "hero_aura")
        inf.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
            label = "aura_scale",
        ).value
    } else {
        1f
    }

    Box(
        modifier = modifier
            .offset(x = lungeX.value.dp, y = bobDp + jumpY.value.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Ground shadow
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
                .size(width = 80.dp, height = 16.dp),
        ) {
            drawOval(color = InkNavy.copy(alpha = 0.24f))
        }

        // Golden power aura when special gauge is full
        if (isSpecialReady) {
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .scale(auraPulse)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                BurstGold.copy(alpha = 0.65f),
                                BurstOrange.copy(alpha = 0.28f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        }

        NeruCatSprite(
            contentDescription = stringResource(R.string.cd_hero_cat),
            accessory = accessory,
            modifier = Modifier
                .size(104.dp)
                .rotate(tiltDeg.value)
                .testTag("battle_hero_cat"),
        )
    }
}

@Composable
private fun AttackSpeechBubble(
    feedback: AnswerFeedback,
    showKukuReading: Boolean,
    tailStartPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val triggerId = when (feedback) {
        is AnswerFeedback.Correct -> feedback.triggerId
        is AnswerFeedback.EatSnack -> feedback.triggerId
        else -> return
    }
    val isSnack = feedback is AnswerFeedback.EatSnack
    val isCritical = feedback is AnswerFeedback.Correct && feedback.isCritical

    val scale = remember { Animatable(0.45f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(triggerId) {
        scale.snapTo(0.45f)
        alpha.snapTo(1f)
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.52f,
                stiffness = Spring.StiffnessMedium,
            ),
        )
        delay(1150L)
        coroutineScope {
            launch { scale.animateTo(0.88f, tween(200)) }
            launch { alpha.animateTo(0f, tween(200)) }
        }
    }

    if (alpha.value <= 0.01f) return

    val fillColor = when {
        isSnack -> SoftMint
        isCritical -> SoftGold
        else -> CardWhite
    }
    val borderColor = when {
        isSnack -> MintGreenDark
        isCritical -> BurstOrangeDark
        else -> InkNavy
    }
    val bubbleShape = RoundedCornerShape(20.dp)
    val speechText = when (feedback) {
        is AnswerFeedback.Correct -> stringResource(
            R.string.hero_attack_speech_format,
            feedback.left.toFullWidthDigits(),
            feedback.right.toFullWidthDigits(),
            feedback.answer.toFullWidthDigits(),
        )
        is AnswerFeedback.EatSnack -> stringResource(R.string.survival_snack_speech)
        else -> ""
    }
    val readingText = if (showKukuReading && feedback is AnswerFeedback.Correct) {
        KukuReadingTable.readingFor(feedback.left, feedback.right)?.full
    } else {
        null
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                this.alpha = alpha.value
                scaleX = scale.value
                scaleY = scale.value
                transformOrigin = TransformOrigin(0.28f, 1f)
            }
            .testTag("hero_attack_speech_bubble"),
        horizontalAlignment = Alignment.Start,
    ) {
        Box(
            modifier = Modifier
                .background(fillColor, bubbleShape)
                .border(3.dp, borderColor, bubbleShape)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = speechText,
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                    color = InkNavy,
                    maxLines = 1,
                    softWrap = false,
                )
                if (readingText != null) {
                    Text(
                        text = readingText,
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = if (isCritical) BurstOrangeDark else HeroBlue,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.testTag("hero_attack_reading_text"),
                    )
                }
            }
        }
        // Seamless downward comic tail covering the bottom border stroke directly under the bubble
        Canvas(
            modifier = Modifier
                .padding(start = tailStartPadding)
                .offset(y = (-3.5).dp)
                .size(width = 20.dp, height = 14.dp),
        ) {
            val w = size.width
            val h = size.height
            val strokePx = 3.dp.toPx()
            val fillPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.42f, h * 0.92f)
                lineTo(w, 0f)
                close()
            }
            drawPath(fillPath, fillColor)

            val outlinePath = Path().apply {
                moveTo(0f, strokePx * 0.35f)
                lineTo(w * 0.42f, h * 0.92f)
                lineTo(w, strokePx * 0.35f)
            }
            drawPath(
                outlinePath,
                color = borderColor,
                style = Stroke(
                    width = strokePx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}

private fun Int.toFullWidthDigits(): String =
    toString().map { ch ->
        if (ch in '0'..'9') (ch.code - '0'.code + '０'.code).toChar() else ch
    }.joinToString("")


