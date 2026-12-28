package com.example.game

import android.app.Application
import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.BgmPlayer
import com.example.audio.RetroSoundPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * ViewModel owning all Kuku Burst game state, timers, particles, and sound triggers.
 */
class KukuViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("kuku_burst_prefs", Context.MODE_PRIVATE)
    private val questionGenerator = QuestionGenerator()
    private val soundPlayer = RetroSoundPlayer(application)
    private val bgmPlayer = BgmPlayer(application)

    private val _uiState = MutableStateFlow(
        GameUiState(
            bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
            survivalBestQuestions = prefs.getInt(KEY_SURVIVAL_BEST, 0),
            isMuted = prefs.getBoolean(KEY_MUTED, false),
        ),
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var tickJob: Job? = null
    private var wrongDelayJob: Job? = null
    private var nextEffectId = 1L
    private var battleStartMs = 0L
    private var lastSurvivalTickMs = 0L
    private var isAppPaused = false

    init {
        val muted = _uiState.value.isMuted
        soundPlayer.isMuted = muted
        bgmPlayer.isMuted = muted
    }

    fun selectMode(mode: GameMode) {
        soundPlayer.playTap()
        _uiState.update { state ->
            val nextPracticeTable = if (mode == GameMode.PRACTICE_ORDER && state.mode != GameMode.PRACTICE_ORDER) {
                state.selectedTables.minOrNull() ?: state.practiceTable
            } else {
                state.practiceTable
            }
            state.copy(
                mode = mode,
                practiceTable = nextPracticeTable,
                selectionWarning = false,
            )
        }
    }

    fun toggleTable(table: Int) {
        if (table !in 1..9) return
        soundPlayer.playTap()
        _uiState.update { state ->
            if (state.mode == GameMode.PRACTICE_ORDER) {
                state.copy(
                    practiceTable = table,
                    selectionWarning = false,
                )
            } else {
                val updated = state.selectedTables.toMutableSet()
                if (updated.contains(table)) {
                    updated.remove(table)
                } else {
                    updated.add(table)
                }
                state.copy(
                    mode = GameMode.SELECTED_TABLES,
                    selectedTables = updated,
                    selectionWarning = false,
                )
            }
        }
    }

    fun startPracticeTable(table: Int) {
        if (table !in 1..9) return
        _uiState.update { it.copy(mode = GameMode.PRACTICE_ORDER, practiceTable = table) }
        startGame()
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        soundPlayer.isMuted = nextMuted
        bgmPlayer.isMuted = nextMuted
        prefs.edit().putBoolean(KEY_MUTED, nextMuted).apply()
        _uiState.update { it.copy(isMuted = nextMuted) }
        if (!nextMuted) {
            soundPlayer.playTap()
        }
    }

    fun startGame() {
        val current = _uiState.value
        if (current.mode == GameMode.SELECTED_TABLES && current.selectedTables.isEmpty()) {
            soundPlayer.playWrong()
            _uiState.update { it.copy(selectionWarning = true) }
            return
        }
        soundPlayer.playLevelUp()
        cancelBattleLoops()

        val now = SystemClock.elapsedRealtime()
        battleStartMs = now
        lastSurvivalTickMs = now
        val isPractice = current.isPracticeMode
        val isSurvival = current.isSurvivalMode
        val enemies = if (isPractice) GameEngine.createPracticeSquad() else GameEngine.createEnemySquad()
        val firstTarget = GameEngine.pickTargetEnemy(enemies)
        val firstQuestion = if (isPractice) {
            questionGenerator.orderedQuestion(
                table = current.practiceTable,
                stepIndex = 0,
                nowMs = now,
            )
        } else {
            questionGenerator.nextQuestion(
                tables = current.activeTables,
                previous = null,
                nowMs = now,
            )
        }

        _uiState.update { state ->
            state.copy(
                screen = ScreenRoute.BATTLE,
                practiceIndex = 0,
                selectionWarning = false,
                remainingSeconds = GameEngine.ROUND_DURATION_SECONDS,
                survivalTimeMs = GameEngine.SURVIVAL_MAX_TIME_MS,
                survivalSnackStreak = 0,
                survivalSnackReady = false,
                survivalWave = 1,
                survivalTimeBonusMs = 0L,
                survivalTimeBonusTrigger = 0L,
                score = 0,
                combo = 0,
                maxCombo = 0,
                correctCount = 0,
                criticalCount = 0,
                level = 1,
                specialGauge = 0,
                enemies = enemies,
                currentQuestion = firstQuestion,
                inputText = "",
                isInputLocked = false,
                questionElapsedMs = 0L,
                feedback = AnswerFeedback.None,
                popups = emptyList(),
                particles = emptyList(),
                shakeTrigger = 0,
                flashTrigger = 0,
                isSpecialFlash = false,
                targetEnemyId = firstTarget?.id,
                result = null,
            )
        }
        bgmPlayer.play(if (isPractice) R.raw.bgm_practice else R.raw.bgm_battle)
        startBattleLoops(enableCountdown = !isPractice && !isSurvival)
    }

    fun returnToStart() {
        soundPlayer.playTap()
        bgmPlayer.stop()
        cancelBattleLoops()
        _uiState.update { state ->
            state.copy(
                screen = ScreenRoute.START,
                inputText = "",
                isInputLocked = false,
                feedback = AnswerFeedback.None,
                popups = emptyList(),
                particles = emptyList(),
                result = null,
            )
        }
    }

    fun onDigitPressed(digit: Int) {
        if (digit !in 0..9) return
        val state = _uiState.value
        if (state.screen != ScreenRoute.BATTLE || state.isInputLocked) return
        if (state.inputText.length >= GameEngine.MAX_INPUT_LENGTH) return

        // Avoid silly leading zeros like "03"
        val nextText = if (state.inputText == "0") digit.toString() else state.inputText + digit
        val typed = nextText.toIntOrNull()
        if (typed != null && typed == state.currentQuestion.answer) {
            val now = SystemClock.elapsedRealtime()
            handleCorrectAnswer(state.copy(inputText = nextText), now)
        } else {
            soundPlayer.playTap()
            _uiState.update { it.copy(inputText = nextText) }
        }
    }

    fun onClearPressed() {
        val state = _uiState.value
        if (state.screen != ScreenRoute.BATTLE || state.isInputLocked) return
        if (state.inputText.isEmpty()) return
        soundPlayer.playErase()
        _uiState.update { it.copy(inputText = it.inputText.dropLast(1)) }
    }

    fun onSubmitPressed() {
        val state = _uiState.value
        if (state.screen != ScreenRoute.BATTLE || state.isInputLocked) return
        val typed = state.inputText.toIntOrNull() ?: return
        val now = SystemClock.elapsedRealtime()

        if (typed == state.currentQuestion.answer) {
            handleCorrectAnswer(state, now)
        } else {
            handleWrongAnswer(state)
        }
    }

    fun onSpecialBurst() {
        val state = _uiState.value
        if (state.screen != ScreenRoute.BATTLE || !state.isSpecialReady) return
        val now = SystemClock.elapsedRealtime()
        val burstDamage = GameEngine.computeSpecialDamage(state.level)
        soundPlayer.playSpecial()

        var totalDealt = 0
        val newPopups = mutableListOf<DamagePopup>()
        val newParticles = mutableListOf<BurstParticle>()

        val updatedEnemies = state.enemies.map { enemy ->
            if (!enemy.isAlive) {
                enemy
            } else {
                val applied = minOf(burstDamage, enemy.hp)
                totalDealt += applied
                val rawHp = (enemy.hp - burstDamage).coerceAtLeast(0)
                // In ordered practice mode, leave boss standing with >=1 HP until ×9 is solved
                val nextHp = if (state.isPracticeMode && enemy.isBoss) rawHp.coerceAtLeast(1) else rawHp
                val x = GameEngine.slotXFraction(enemy.slotIndex)
                val y = GameEngine.slotYFraction(enemy.slotIndex)
                newPopups += DamagePopup(
                    id = nextEffectId++,
                    text = "-$burstDamage",
                    subText = "バースト!",
                    slotIndex = enemy.slotIndex,
                    isCritical = true,
                    isSpecial = true,
                    createdAtMs = now,
                )
                newParticles += createBurstParticles(x, y, count = if (nextHp == 0) 14 else 8, now = now)
                enemy.copy(
                    hp = nextHp,
                    hitTrigger = enemy.hitTrigger + 1,
                    defeatedAtMs = if (nextHp == 0) now else enemy.defeatedAtMs,
                )
            }
        }

        val bonusScore = 300 + state.level * 50
        val nextScore = state.score + bonusScore
        val nextBest = maxOf(state.bestScore, nextScore)
        val allDefeated = updatedEnemies.none { it.isAlive }
        val nextTarget = GameEngine.pickTargetEnemy(updatedEnemies)

        _uiState.update { s ->
            s.copy(
                score = nextScore,
                bestScore = nextBest,
                specialGauge = 0,
                enemies = updatedEnemies,
                targetEnemyId = nextTarget?.id,
                feedback = AnswerFeedback.SpecialBurst(totalDamage = totalDealt, triggerId = nextEffectId++),
                popups = (s.popups + newPopups).takeLast(12),
                particles = (s.particles + newParticles).takeLast(90),
                shakeTrigger = s.shakeTrigger + 1,
                flashTrigger = s.flashTrigger + 1,
                isSpecialFlash = true,
            )
        }

        if (allDefeated) {
            triggerDelayedClear()
        }
    }

    fun onEatSnack() {
        val state = _uiState.value
        if (state.screen != ScreenRoute.BATTLE || !state.isSurvivalMode || !state.survivalSnackReady) return
        val now = SystemClock.elapsedRealtime()
        val healMs = GameEngine.SURVIVAL_SNACK_BONUS_MS
        val nextTimeMs = (state.survivalTimeMs + healMs).coerceAtMost(GameEngine.SURVIVAL_MAX_TIME_MS)

        soundPlayer.playCatMeow(rate = 1.12f, volume = 1.0f)
        soundPlayer.playLevelUp()

        val snackParticles = createBurstParticles(originX = 0.18f, originY = 0.54f, count = 18, now = now)
        _uiState.update { s ->
            s.copy(
                survivalTimeMs = nextTimeMs,
                survivalSnackStreak = 0,
                survivalSnackReady = false,
                survivalTimeBonusMs = healMs,
                survivalTimeBonusTrigger = nextEffectId++,
                feedback = AnswerFeedback.EatSnack(healMs = healMs, triggerId = nextEffectId++),
                particles = (s.particles + snackParticles).takeLast(90),
                flashTrigger = s.flashTrigger + 1,
                isSpecialFlash = true,
            )
        }
    }

    private fun handleCorrectAnswer(state: GameUiState, now: Long) {
        val elapsed = (now - state.currentQuestion.askedAtMs).coerceAtLeast(0L)
        val isCritical = elapsed <= GameEngine.CRITICAL_WINDOW_MS
        val nextCombo = state.combo + 1
        val nextMaxCombo = maxOf(state.maxCombo, nextCombo)
        val nextCorrect = state.correctCount + 1
        val nextCritCount = if (isCritical) state.criticalCount + 1 else state.criticalCount
        val nextLevel = (nextCorrect / GameEngine.CORRECT_PER_LEVEL) + 1
        val leveledUp = nextLevel > state.level

        val damage = GameEngine.computeAttackDamage(nextCombo, nextLevel, isCritical)
        val scoreGain = GameEngine.computeScoreGain(nextCombo, nextLevel, isCritical)
        val gaugeGain = GameEngine.computeGaugeGain(isCritical)
        val nextGauge = (state.specialGauge + gaugeGain).coerceAtMost(GameEngine.SPECIAL_MAX_GAUGE)
        val nextScore = state.score + scoreGain
        val nextBest = maxOf(state.bestScore, nextScore)

        val target = GameEngine.pickTargetEnemy(state.enemies)
        val newPopups = mutableListOf<DamagePopup>()
        val newParticles = mutableListOf<BurstParticle>()

        val isPractice = state.isPracticeMode
        val nextPracticeIndex = if (isPractice) state.practiceIndex + 1 else state.practiceIndex
        val practiceFinished = isPractice && nextPracticeIndex >= GameEngine.PRACTICE_TOTAL_QUESTIONS

        val updatedEnemies = state.enemies.map { enemy ->
            when {
                practiceFinished && enemy.isAlive -> {
                    val x = GameEngine.slotXFraction(enemy.slotIndex)
                    val y = GameEngine.slotYFraction(enemy.slotIndex)
                    newPopups += DamagePopup(
                        id = nextEffectId++,
                        text = "-${enemy.hp}",
                        subText = "撃破!",
                        slotIndex = enemy.slotIndex,
                        isCritical = true,
                        isSpecial = true,
                        createdAtMs = now,
                    )
                    newParticles += createBurstParticles(x, y, count = 16, now = now)
                    enemy.copy(hp = 0, hitTrigger = enemy.hitTrigger + 1, defeatedAtMs = now)
                }
                target != null && enemy.id == target.id -> {
                    val rawHp = (enemy.hp - damage).coerceAtLeast(0)
                    val nextHp = if (isPractice && enemy.isBoss) rawHp.coerceAtLeast(1) else rawHp
                    val x = GameEngine.slotXFraction(enemy.slotIndex)
                    val y = GameEngine.slotYFraction(enemy.slotIndex)
                    newPopups += DamagePopup(
                        id = nextEffectId++,
                        text = "-$damage",
                        subText = when {
                            nextHp == 0 -> "撃破!"
                            isCritical -> "クリティカル!"
                            else -> null
                        },
                        slotIndex = enemy.slotIndex,
                        isCritical = isCritical,
                        isSpecial = false,
                        createdAtMs = now,
                    )
                    val count = when {
                        nextHp == 0 -> 18
                        isCritical -> 12
                        else -> 7
                    }
                    newParticles += createBurstParticles(x, y, count = count, now = now)
                    enemy.copy(
                        hp = nextHp,
                        hitTrigger = enemy.hitTrigger + 1,
                        defeatedAtMs = if (nextHp == 0) now else enemy.defeatedAtMs,
                    )
                }
                else -> enemy
            }
        }

        when {
            leveledUp -> {
                soundPlayer.playCatMeow(rate = 1.08f, volume = 0.9f)
                soundPlayer.playLevelUp()
            }
            isCritical -> soundPlayer.playCritical()
            else -> soundPlayer.playCorrect()
        }

        val isSurvival = state.isSurvivalMode
        val rawAllDefeated = practiceFinished || updatedEnemies.none { it.isAlive }
        val respawnWave = isSurvival && rawAllDefeated
        val nextWave = if (respawnWave) state.survivalWave + 1 else state.survivalWave
        val finalEnemies = if (respawnWave) {
            val hpScale = 1.0f + ((nextWave - 1) * 0.15f).coerceAtMost(1.2f)
            GameEngine.createEnemySquad().map { enemy ->
                val scaledHp = (enemy.maxHp * hpScale).toInt()
                enemy.copy(id = "w${nextWave}_${enemy.id}", maxHp = scaledHp, hp = scaledHp)
            }
        } else {
            updatedEnemies
        }
        val allDefeated = !isSurvival && rawAllDefeated
        val nextTarget = GameEngine.pickTargetEnemy(finalEnemies)
        val nextQuestion = when {
            allDefeated -> state.currentQuestion
            isPractice -> questionGenerator.orderedQuestion(
                table = state.practiceTable,
                stepIndex = nextPracticeIndex,
                nowMs = now,
            )
            else -> questionGenerator.nextQuestion(
                tables = state.activeTables,
                previous = state.currentQuestion,
                nowMs = now,
            )
        }

        // Survival time bonus on fast answer & 5-streak snack counter
        val timeBonusMs = if (isSurvival && isCritical) GameEngine.SURVIVAL_FAST_BONUS_MS else 0L
        val nextSurvivalTimeMs = if (isSurvival) {
            (state.survivalTimeMs + timeBonusMs).coerceAtMost(GameEngine.SURVIVAL_MAX_TIME_MS)
        } else {
            state.survivalTimeMs
        }
        val nextSnackStreak = when {
            !isSurvival -> state.survivalSnackStreak
            state.survivalSnackReady -> GameEngine.SURVIVAL_SNACK_STREAK_REQUIRED
            else -> (state.survivalSnackStreak + 1).coerceAtMost(GameEngine.SURVIVAL_SNACK_STREAK_REQUIRED)
        }
        val nextSnackReady = isSurvival &&
            (state.survivalSnackReady || nextSnackStreak >= GameEngine.SURVIVAL_SNACK_STREAK_REQUIRED)

        _uiState.update { s ->
            s.copy(
                practiceIndex = nextPracticeIndex.coerceAtMost(GameEngine.PRACTICE_TOTAL_QUESTIONS),
                survivalTimeMs = nextSurvivalTimeMs,
                survivalSnackStreak = nextSnackStreak,
                survivalSnackReady = nextSnackReady,
                survivalWave = nextWave,
                survivalTimeBonusMs = if (timeBonusMs > 0L) timeBonusMs else s.survivalTimeBonusMs,
                survivalTimeBonusTrigger = if (timeBonusMs > 0L) nextEffectId++ else s.survivalTimeBonusTrigger,
                score = nextScore,
                bestScore = nextBest,
                combo = nextCombo,
                maxCombo = nextMaxCombo,
                correctCount = nextCorrect,
                criticalCount = nextCritCount,
                level = nextLevel,
                specialGauge = nextGauge,
                enemies = finalEnemies,
                targetEnemyId = nextTarget?.id,
                currentQuestion = nextQuestion,
                inputText = "",
                questionElapsedMs = 0L,
                feedback = AnswerFeedback.Correct(
                    damage = damage,
                    isCritical = isCritical,
                    leveledUp = leveledUp,
                    triggerId = nextEffectId++,
                    left = state.currentQuestion.left,
                    right = state.currentQuestion.right,
                    answer = state.currentQuestion.answer,
                ),
                popups = (s.popups + newPopups).takeLast(12),
                particles = (s.particles + newParticles).takeLast(90),
                flashTrigger = if (isCritical || practiceFinished || respawnWave) s.flashTrigger + 1 else s.flashTrigger,
                isSpecialFlash = practiceFinished || respawnWave,
            )
        }

        if (allDefeated) {
            triggerDelayedClear()
        }
    }

    private fun triggerDelayedClear() {
        timerJob?.cancel()
        bgmPlayer.stop()
        soundPlayer.playClearFanfare()
        _uiState.update { it.copy(isInputLocked = true) }
        viewModelScope.launch {
            delay(520L)
            if (_uiState.value.screen == ScreenRoute.BATTLE) {
                finishGame(isCleared = true, playSound = false)
            }
        }
    }

    private fun handleWrongAnswer(state: GameUiState) {
        soundPlayer.playWrong()
        val equationText = "${state.currentQuestion.left} × ${state.currentQuestion.right}"
        val correctAnswer = state.currentQuestion.answer

        _uiState.update { s ->
            s.copy(
                combo = 0,
                survivalSnackStreak = if (s.isSurvivalMode && !s.survivalSnackReady) 0 else s.survivalSnackStreak,
                isInputLocked = true,
                shakeTrigger = s.shakeTrigger + 1,
                feedback = AnswerFeedback.Wrong(
                    correctAnswer = correctAnswer,
                    equationText = equationText,
                    triggerId = nextEffectId++,
                ),
            )
        }

        wrongDelayJob?.cancel()
        wrongDelayJob = viewModelScope.launch {
            val revealMs = if (state.isPracticeMode) {
                GameEngine.PRACTICE_WRONG_REVEAL_MS
            } else {
                GameEngine.WRONG_REVEAL_DELAY_MS
            }
            delay(revealMs)
            val current = _uiState.value
            if (current.screen != ScreenRoute.BATTLE) return@launch
            val now = SystemClock.elapsedRealtime()
            val nextQuestion = if (current.isPracticeMode) {
                // Keep the exact same question so learners retry and master it
                current.currentQuestion.copy(askedAtMs = now)
            } else {
                questionGenerator.nextQuestion(
                    tables = current.activeTables,
                    previous = current.currentQuestion,
                    nowMs = now,
                )
            }
            _uiState.update { s ->
                s.copy(
                    currentQuestion = nextQuestion,
                    inputText = "",
                    isInputLocked = false,
                    questionElapsedMs = 0L,
                    feedback = AnswerFeedback.None,
                )
            }
        }
    }

    private fun startBattleLoops(enableCountdown: Boolean = true) {
        timerJob?.cancel()
        if (enableCountdown) {
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val current = _uiState.value
                    if (current.screen != ScreenRoute.BATTLE) break
                    val nextSeconds = (current.remainingSeconds - 1).coerceAtLeast(0)
                    _uiState.update { it.copy(remainingSeconds = nextSeconds) }
                    if (nextSeconds == 0) {
                        finishGame(isCleared = false)
                        break
                    }
                }
            }
        }

        tickJob?.cancel()
        tickJob = viewModelScope.launch {
            while (true) {
                delay(60L)
                val current = _uiState.value
                if (current.screen != ScreenRoute.BATTLE) break
                val now = SystemClock.elapsedRealtime()
                val elapsed = (now - current.currentQuestion.askedAtMs).coerceAtLeast(0L)
                val livePopups = current.popups.filter { now - it.createdAtMs < 950L }
                val liveParticles = current.particles.filter { now - it.createdAtMs < it.lifeMs }

                var nextSurvivalMs = current.survivalTimeMs
                var survivalTimedOut = false
                if (current.isSurvivalMode && !isAppPaused) {
                    if (lastSurvivalTickMs == 0L) {
                        lastSurvivalTickMs = now
                    } else {
                        val dt = (now - lastSurvivalTickMs).coerceIn(0L, 250L)
                        lastSurvivalTickMs = now
                        val drain = (dt * GameEngine.computeSurvivalDrainMultiplier(current.correctCount)).toLong()
                        nextSurvivalMs = (current.survivalTimeMs - drain).coerceAtLeast(0L)
                        if (nextSurvivalMs == 0L) {
                            survivalTimedOut = true
                        }
                    }
                }

                _uiState.update { s ->
                    s.copy(
                        survivalTimeMs = nextSurvivalMs,
                        questionElapsedMs = if (s.isInputLocked) s.questionElapsedMs else elapsed,
                        popups = livePopups,
                        particles = liveParticles,
                    )
                }

                if (survivalTimedOut) {
                    finishGame(isCleared = false)
                    break
                }
            }
        }
    }

    private fun finishGame(isCleared: Boolean, playSound: Boolean = true) {
        cancelBattleLoops()
        bgmPlayer.stop()
        val state = _uiState.value
        val isPractice = state.isPracticeMode
        val isSurvival = state.isSurvivalMode
        val timeBonus = if (isCleared && !isPractice && !isSurvival) state.remainingSeconds * 35 else 0
        val finalScore = state.score + timeBonus
        val best = maxOf(state.bestScore, finalScore)
        val isNewRecord = isSurvival && state.correctCount > state.survivalBestQuestions && state.correctCount > 0
        val nextSurvivalBest = if (isSurvival) {
            maxOf(state.survivalBestQuestions, state.correctCount)
        } else {
            state.survivalBestQuestions
        }
        prefs.edit()
            .putInt(KEY_BEST_SCORE, best)
            .putInt(KEY_SURVIVAL_BEST, nextSurvivalBest)
            .apply()

        val elapsedSeconds = ((SystemClock.elapsedRealtime() - battleStartMs) / 1000L)
            .toInt()
            .coerceAtLeast(1)

        if (playSound) {
            if (isCleared) {
                soundPlayer.playClearFanfare()
            } else {
                soundPlayer.playLevelUp()
            }
        }

        val stars = when {
            isPractice -> GameEngine.computePracticeStars(state.maxCombo, state.criticalCount)
            isSurvival -> GameEngine.computeSurvivalStars(state.correctCount)
            else -> GameEngine.computeStars(isCleared, state.correctCount, finalScore)
        }

        val result = GameResult(
            isCleared = isCleared,
            score = finalScore,
            bestScore = best,
            correctCount = state.correctCount,
            maxCombo = state.maxCombo,
            level = state.level,
            criticalCount = state.criticalCount,
            stars = stars,
            elapsedSeconds = elapsedSeconds,
            isPractice = isPractice,
            practiceTable = if (isPractice) state.practiceTable else null,
            isSurvival = isSurvival,
            survivalBestQuestions = nextSurvivalBest,
            isNewRecord = isNewRecord,
        )

        _uiState.update { s ->
            s.copy(
                screen = ScreenRoute.RESULT,
                score = finalScore,
                bestScore = best,
                survivalBestQuestions = nextSurvivalBest,
                isInputLocked = false,
                result = result,
            )
        }
    }

    private fun createBurstParticles(
        originX: Float,
        originY: Float,
        count: Int,
        now: Long,
    ): List<BurstParticle> = List(count) { idx ->
        val angle = (idx.toDouble() / count) * (Math.PI * 2.0) + Random.nextDouble(-0.25, 0.25)
        val speed = Random.nextDouble(0.22, 0.52).toFloat()
        BurstParticle(
            id = nextEffectId++,
            originXFraction = originX,
            originYFraction = originY,
            velocityX = (cos(angle) * speed).toFloat(),
            velocityY = (sin(angle) * speed - 0.14).toFloat(),
            sizeDp = Random.nextDouble(7.0, 14.0).toFloat(),
            color = GameEngine.BurstColors[Random.nextInt(GameEngine.BurstColors.size)],
            isStar = idx % 2 == 0,
            createdAtMs = now,
            lifeMs = Random.nextLong(480L, 760L),
        )
    }

    private fun cancelBattleLoops() {
        timerJob?.cancel()
        tickJob?.cancel()
        wrongDelayJob?.cancel()
    }

    fun onAppPause() {
        isAppPaused = true
        lastSurvivalTickMs = 0L
        bgmPlayer.onAppPause()
    }

    fun onAppResume() {
        isAppPaused = false
        lastSurvivalTickMs = 0L
        bgmPlayer.onAppResume()
    }

    override fun onCleared() {
        cancelBattleLoops()
        bgmPlayer.release()
        soundPlayer.release()
        super.onCleared()
    }

    companion object {
        private const val KEY_BEST_SCORE = "best_score"
        private const val KEY_SURVIVAL_BEST = "survival_best_questions"
        private const val KEY_MUTED = "sound_muted"
    }
}
