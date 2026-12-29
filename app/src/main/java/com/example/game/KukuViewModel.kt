package com.example.game

import android.app.Application
import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.BgmPlayer
import com.example.audio.KukuVoicePlayer
import com.example.audio.RetroSoundPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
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
    private val voicePlayer = KukuVoicePlayer(application)

    private var profileSnapshot = StudentProfileStore.Snapshot(emptyList(), "")

    private val _uiState = MutableStateFlow(loadInitialUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var tickJob: Job? = null
    private var wrongDelayJob: Job? = null
    private var bossIntroJob: Job? = null
    private var voiceDelayJob: Job? = null
    private var nextEffectId = 1L
    private var battleStartMs = 0L
    private var lastSurvivalTickMs = 0L
    private var isAppPaused = false
    private val sessionWrongMap = linkedMapOf<String, WrongEquation>()
    private var retriedCurrentQuestion = false
    private var sessionWeakClearedCount = 0
    private var roundStartUnlockedCount = 0

    init {
        val muted = _uiState.value.isMuted
        soundPlayer.isMuted = muted
        bgmPlayer.isMuted = muted
        bgmPlayer.volume = _uiState.value.bgmVolume
        voicePlayer.isMuted = muted
        voicePlayer.isEnabled = _uiState.value.voiceEnabled
        voicePlayer.volume = _uiState.value.voiceVolume
    }

    private fun loadInitialUiState(): GameUiState {
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()
        profileSnapshot = StudentProfileStore.load(prefs) {
            val legacyName = prefs.getString(KEY_PLAYER_NAME, "").orEmpty().trim()
            if (legacyName.isEmpty()) {
                null
            } else {
                val legacyNo = prefs.getString(KEY_STUDENT_NUMBER, null)?.takeIf { it.isNotBlank() }
                    ?: "0001"
                StoredStudentProfile(
                    id = "p_legacy",
                    name = legacyName,
                    studentNumber = legacyNo,
                    bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
                    survivalBestQuestions = prefs.getInt(KEY_SURVIVAL_BEST, 0),
                    tableStars = StudentProfileStore.parseTableStars(prefs.getString(KEY_TABLE_STARS, null)),
                    weakQuestions = StudentProfileStore.parseWeakQuestions(prefs.getString(KEY_WEAK_QUESTIONS, null)),
                    cellStats = StudentProfileStore.parseCellStats(prefs.getString(KEY_CELL_STATS, null)),
                    stampLastDate = prefs.getString(KEY_STAMP_LAST_DATE, null)?.takeIf { it.isNotBlank() },
                    stampStreak = prefs.getInt(KEY_STAMP_STREAK, 0),
                    stampTotal = prefs.getInt(KEY_STAMP_TOTAL, 0),
                    stampHistory = StudentProfileStore.parseStampHistory(prefs.getString(KEY_STAMP_HISTORY, null)),
                    equippedAccessoryId = prefs.getString(KEY_EQUIPPED_ACCESSORY, NeruAccessory.NONE.id)
                        ?: NeruAccessory.NONE.id,
                    equippedTitleId = prefs.getString(KEY_EQUIPPED_TITLE, NeruTitle.BEGINNER.id)
                        ?: NeruTitle.BEGINNER.id,
                )
            }
        }
        val active = profileSnapshot.activeProfile
        val summaries = profileSnapshot.profiles.map { it.toSummary(today, yesterday) }
        val baseState = GameUiState(
            isMuted = prefs.getBoolean(KEY_MUTED, false),
            showKukuReading = prefs.getBoolean(KEY_SHOW_READING, true),
            voiceEnabled = prefs.getBoolean(KEY_VOICE_ENABLED, true),
            bgmVolume = prefs.getFloat(KEY_BGM_VOLUME, BgmPlayer.DEFAULT_BGM_VOLUME).coerceIn(0f, 1f),
            voiceVolume = prefs.getFloat(KEY_VOICE_VOLUME, 1.0f).coerceIn(0f, 1f),
            scoreRankings = parseRankings(prefs.getString(KEY_SCORE_RANKINGS, null)),
            survivalRankings = parseRankings(prefs.getString(KEY_SURVIVAL_RANKINGS, null)),
            difficulty = BattleDifficulty.fromId(prefs.getString(KEY_BATTLE_DIFFICULTY, null)),
            practiceOrder = PracticeOrder.fromId(prefs.getString(KEY_PRACTICE_ORDER, null)),
        )
        return applyActiveProfileToState(baseState, active, summaries, today, yesterday)
    }

    private fun applyActiveProfileToState(
        state: GameUiState,
        active: StoredStudentProfile?,
        summaries: List<StudentProfileSummary>,
        today: String = todayDateKey(),
        yesterday: String = yesterdayDateKey(),
    ): GameUiState {
        val lastDate = active?.stampLastDate
        val rawStreak = active?.stampStreak ?: 0
        val total = active?.stampTotal ?: 0
        val history = active?.stampHistory ?: emptySet()
        val effectiveStreak = if (lastDate == today || lastDate == yesterday) rawStreak else 0
        val bestScore = active?.bestScore ?: 0
        val survivalBest = active?.survivalBestQuestions ?: 0
        val tableStars = active?.tableStars ?: emptyMap()
        val totalTableStars = (1..9).sumOf { (tableStars[it] ?: 0).coerceIn(0, 3) }
        val savedAccessory = NeruAccessory.fromId(active?.equippedAccessoryId)
        val equippedAccessory = if (
            savedAccessory.isUnlocked(total, effectiveStreak, totalTableStars, bestScore, survivalBest) &&
            AppEntitlements.isAccessoryIncluded(savedAccessory, state.hasFullAccess)
        ) {
            savedAccessory
        } else {
            NeruAccessory.NONE
        }
        val savedTitle = NeruTitle.fromId(active?.equippedTitleId)
        val equippedTitle = if (
            savedTitle.isUnlocked(total, effectiveStreak, totalTableStars, bestScore, survivalBest) &&
            AppEntitlements.isTitleIncluded(savedTitle, state.hasFullAccess)
        ) {
            savedTitle
        } else {
            NeruTitle.BEGINNER
        }
        val weak = active?.weakQuestions ?: emptyMap()
        val safeMode = if (state.mode == GameMode.WEAK_PRACTICE && weak.isEmpty()) {
            if (state.hasFullAccess) GameMode.ALL_TABLES else GameMode.SELECTED_TABLES
        } else {
            state.mode
        }
        return state.copy(
            mode = safeMode,
            bestScore = bestScore,
            survivalBestQuestions = survivalBest,
            tableStars = tableStars,
            weakQuestions = weak,
            cellStats = active?.cellStats ?: emptyMap(),
            stampStreak = effectiveStreak,
            stampTotal = total,
            stampedToday = lastDate == today,
            weekStamps = buildWeekStamps(history, today),
            equippedAccessory = equippedAccessory,
            equippedTitle = equippedTitle,
            playerName = active?.name.orEmpty(),
            studentNumber = active?.studentNumber ?: StudentProfileStore.nextStudentNumber(profileSnapshot.profiles),
            activeProfileId = active?.id.orEmpty(),
            profiles = summaries,
            latestRankingId = null,
        )
    }

    private fun updateAndPersistActiveProfile(
        transform: (StoredStudentProfile) -> StoredStudentProfile,
    ): List<StudentProfileSummary> {
        val active = profileSnapshot.activeProfile ?: return emptyList()
        val updated = transform(active)
        val nextList = profileSnapshot.profiles.map { if (it.id == active.id) updated else it }
        profileSnapshot = profileSnapshot.copy(profiles = nextList, activeProfileId = active.id)
        StudentProfileStore.save(prefs, profileSnapshot)
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()
        return profileSnapshot.profiles.map { it.toSummary(today, yesterday) }
    }

    fun selectDifficulty(difficulty: BattleDifficulty) {
        soundPlayer.playTap()
        prefs.edit().putString(KEY_BATTLE_DIFFICULTY, difficulty.id).apply()
        _uiState.update { it.copy(difficulty = difficulty) }
    }

    fun selectPracticeOrder(order: PracticeOrder) {
        soundPlayer.playTap()
        prefs.edit().putString(KEY_PRACTICE_ORDER, order.id).apply()
        _uiState.update { it.copy(practiceOrder = order) }
    }

    fun saveStudentProfile(rawName: String) {
        val cleaned = rawName.trim().take(MAX_PLAYER_NAME_LENGTH)
        if (cleaned.isEmpty()) return
        soundPlayer.playLevelUp()
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()
        val active = profileSnapshot.activeProfile
        if (active == null) {
            val newNo = StudentProfileStore.nextStudentNumber(emptyList())
            val newProfile = StoredStudentProfile(
                id = "p_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
                name = cleaned,
                studentNumber = newNo,
            )
            profileSnapshot = StudentProfileStore.Snapshot(
                profiles = listOf(newProfile),
                activeProfileId = newProfile.id,
            )
            StudentProfileStore.save(prefs, profileSnapshot)
            val summaries = profileSnapshot.profiles.map { it.toSummary(today, yesterday) }
            _uiState.update { applyActiveProfileToState(it, newProfile, summaries, today, yesterday) }
        } else {
            val summaries = updateAndPersistActiveProfile { it.copy(name = cleaned) }
            _uiState.update {
                it.copy(
                    playerName = cleaned,
                    profiles = summaries,
                )
            }
        }
    }

    fun createProfile(rawName: String) {
        val cleaned = rawName.trim().take(MAX_PLAYER_NAME_LENGTH)
        if (cleaned.isEmpty()) return
        if (profileSnapshot.profiles.size >= StudentProfileStore.MAX_PROFILES) return
        soundPlayer.playLevelUp()
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()
        val nextNo = StudentProfileStore.nextStudentNumber(profileSnapshot.profiles)
        val newProfile = StoredStudentProfile(
            id = "p_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            name = cleaned,
            studentNumber = nextNo,
        )
        profileSnapshot = StudentProfileStore.Snapshot(
            profiles = profileSnapshot.profiles + newProfile,
            activeProfileId = newProfile.id,
        )
        StudentProfileStore.save(prefs, profileSnapshot)
        val summaries = profileSnapshot.profiles.map { it.toSummary(today, yesterday) }
        _uiState.update { applyActiveProfileToState(it, newProfile, summaries, today, yesterday) }
    }

    fun switchProfile(profileId: String) {
        if (profileId == profileSnapshot.activeProfileId) return
        val target = profileSnapshot.profiles.firstOrNull { it.id == profileId } ?: return
        soundPlayer.playTap()
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()
        profileSnapshot = profileSnapshot.copy(activeProfileId = target.id)
        StudentProfileStore.save(prefs, profileSnapshot)
        val summaries = profileSnapshot.profiles.map { it.toSummary(today, yesterday) }
        _uiState.update { applyActiveProfileToState(it, target, summaries, today, yesterday) }
    }

    fun deleteProfile(profileId: String) {
        if (profileSnapshot.profiles.size <= 1) return
        val remaining = profileSnapshot.profiles.filterNot { it.id == profileId }
        if (remaining.size == profileSnapshot.profiles.size || remaining.isEmpty()) return
        soundPlayer.playErase()
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()
        val nextActiveId = if (profileSnapshot.activeProfileId == profileId) {
            remaining.first().id
        } else {
            profileSnapshot.activeProfileId
        }
        profileSnapshot = StudentProfileStore.Snapshot(
            profiles = remaining,
            activeProfileId = nextActiveId,
        )
        StudentProfileStore.save(prefs, profileSnapshot)
        val nextActive = profileSnapshot.activeProfile
        val summaries = profileSnapshot.profiles.map { it.toSummary(today, yesterday) }
        _uiState.update { applyActiveProfileToState(it, nextActive, summaries, today, yesterday) }
    }

    fun selectMode(mode: GameMode) {
        if (!AppEntitlements.isModeUnlocked(mode, _uiState.value.hasFullAccess)) return
        soundPlayer.playTap()
        _uiState.update { state ->
            val nextSelected = if (state.hasFullAccess) {
                state.selectedTables
            } else {
                state.selectedTables.filter { it in AppEntitlements.FREE_TABLES }.toSet()
                    .ifEmpty { setOf(1, 2, 3) }
            }
            val nextPracticeTable = if (mode == GameMode.PRACTICE_ORDER && state.mode != GameMode.PRACTICE_ORDER) {
                nextSelected.minOrNull() ?: state.practiceTable
            } else {
                state.practiceTable
            }.let { if (AppEntitlements.isTableUnlocked(it, state.hasFullAccess)) it else 1 }
            state.copy(
                mode = mode,
                selectedTables = nextSelected,
                practiceTable = nextPracticeTable,
                selectionWarning = false,
            )
        }
    }

    fun toggleTable(table: Int) {
        if (table !in 1..9) return
        if (!AppEntitlements.isTableUnlocked(table, _uiState.value.hasFullAccess)) return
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
        if (!AppEntitlements.isTableUnlocked(table, _uiState.value.hasFullAccess)) return
        _uiState.update { it.copy(mode = GameMode.PRACTICE_ORDER, practiceTable = table) }
        startGame()
    }

    fun startWeakPractice() {
        val current = _uiState.value
        if (!AppEntitlements.isWeakPracticeUnlocked(current.hasFullAccess)) return
        val queue = buildWeakQueue(current.weakQuestions, SystemClock.elapsedRealtime())
        if (queue.isEmpty()) return
        _uiState.update {
            it.copy(
                mode = GameMode.WEAK_PRACTICE,
                weakQueue = queue,
                weakTotalCount = queue.size,
            )
        }
        startGame()
    }

    fun toggleDevSimulateFreeMode() {
        if (!AppEntitlements.DEV_FORCE_FULL_UNLOCK) return
        soundPlayer.playTap()
        _uiState.update { state ->
            val nextSimFree = !state.devSimulateFreeMode
            val nextHasFull = state.isFullUnlocked && !nextSimFree
            if (nextHasFull) {
                state.copy(devSimulateFreeMode = false)
            } else {
                val safeTables = state.selectedTables.filter { it in AppEntitlements.FREE_TABLES }
                    .toSet().ifEmpty { setOf(1, 2, 3) }
                val safeMode = if (AppEntitlements.isModeUnlocked(state.mode, false)) {
                    state.mode
                } else {
                    GameMode.SELECTED_TABLES
                }
                val safePractice = if (AppEntitlements.isTableUnlocked(state.practiceTable, false)) {
                    state.practiceTable
                } else {
                    2
                }
                val safeAcc = if (AppEntitlements.isAccessoryIncluded(state.equippedAccessory, false)) {
                    state.equippedAccessory
                } else {
                    NeruAccessory.NONE
                }
                val safeTitle = if (AppEntitlements.isTitleIncluded(state.equippedTitle, false)) {
                    state.equippedTitle
                } else {
                    NeruTitle.BEGINNER
                }
                state.copy(
                    devSimulateFreeMode = true,
                    mode = safeMode,
                    selectedTables = safeTables,
                    practiceTable = safePractice,
                    equippedAccessory = safeAcc,
                    equippedTitle = safeTitle,
                )
            }
        }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        soundPlayer.isMuted = nextMuted
        bgmPlayer.isMuted = nextMuted
        voicePlayer.isMuted = nextMuted
        prefs.edit().putBoolean(KEY_MUTED, nextMuted).apply()
        _uiState.update { it.copy(isMuted = nextMuted) }
        if (!nextMuted) {
            soundPlayer.playTap()
        }
    }

    fun toggleKukuReading() {
        val next = !_uiState.value.showKukuReading
        prefs.edit().putBoolean(KEY_SHOW_READING, next).apply()
        soundPlayer.playTap()
        _uiState.update { it.copy(showKukuReading = next) }
    }

    fun toggleVoice() {
        val next = !_uiState.value.voiceEnabled
        voicePlayer.isEnabled = next
        prefs.edit().putBoolean(KEY_VOICE_ENABLED, next).apply()
        soundPlayer.playTap()
        _uiState.update { it.copy(voiceEnabled = next) }
    }

    fun setBgmVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        bgmPlayer.volume = clamped
        prefs.edit().putFloat(KEY_BGM_VOLUME, clamped).apply()
        _uiState.update { it.copy(bgmVolume = clamped) }
    }

    fun setVoiceVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        voicePlayer.volume = clamped
        prefs.edit().putFloat(KEY_VOICE_VOLUME, clamped).apply()
        _uiState.update { it.copy(voiceVolume = clamped) }
    }

    fun previewVoice() {
        if (_uiState.value.isMuted || !_uiState.value.voiceEnabled) return
        voiceDelayJob?.cancel()
        voicePlayer.playQuestion(3, 6)
        voiceDelayJob = viewModelScope.launch {
            delay(850L)
            if (!_uiState.value.isMuted && _uiState.value.voiceEnabled) {
                voicePlayer.playAnswer(18)
            }
        }
    }

    fun selectAccessory(accessory: NeruAccessory) {
        val current = _uiState.value
        if (!AppEntitlements.isAccessoryIncluded(accessory, current.hasFullAccess)) return
        if (!accessory.isUnlocked(current)) return
        soundPlayer.playTap()
        val summaries = updateAndPersistActiveProfile { it.copy(equippedAccessoryId = accessory.id) }
        _uiState.update {
            it.copy(
                equippedAccessory = accessory,
                profiles = if (summaries.isNotEmpty()) summaries else it.profiles,
            )
        }
    }

    fun selectTitle(title: NeruTitle) {
        val current = _uiState.value
        if (!AppEntitlements.isTitleIncluded(title, current.hasFullAccess)) return
        if (!title.isUnlocked(current)) return
        soundPlayer.playTap()
        val summaries = updateAndPersistActiveProfile { it.copy(equippedTitleId = title.id) }
        _uiState.update {
            it.copy(
                equippedTitle = title,
                profiles = if (summaries.isNotEmpty()) summaries else it.profiles,
            )
        }
    }

    fun startGame() {
        var current = _uiState.value
        if (current.mode == GameMode.SELECTED_TABLES && current.selectedTables.isEmpty()) {
            soundPlayer.playWrong()
            _uiState.update { it.copy(selectionWarning = true) }
            return
        }
        val now = SystemClock.elapsedRealtime()
        var weakQueue = emptyList<QuizQuestion>()
        if (current.mode == GameMode.WEAK_PRACTICE) {
            weakQueue = buildWeakQueue(current.weakQuestions, now)
            if (weakQueue.isEmpty()) {
                _uiState.update { it.copy(mode = GameMode.ALL_TABLES) }
                current = _uiState.value
            }
        }
        soundPlayer.playLevelUp()
        cancelBattleLoops()

        sessionWrongMap.clear()
        retriedCurrentQuestion = false
        sessionWeakClearedCount = 0
        roundStartUnlockedCount = NeruRewardHelper.countUnlocked(
            stampTotal = current.stampTotal,
            stampStreak = current.stampStreak,
            totalTableStars = current.totalTableStars,
            bestScore = current.bestScore,
            survivalBestQuestions = current.survivalBestQuestions,
        )

        battleStartMs = now
        lastSurvivalTickMs = now
        val isPractice = current.isPracticeMode
        val isWeakPractice = current.isWeakPracticeMode
        val isPracticeLike = isPractice || isWeakPractice
        val isSurvival = current.isSurvivalMode
        val difficulty = current.difficulty
        val enemies = GameEngine.createMinionSquad(
            isPractice = isPracticeLike,
            difficulty = difficulty,
            hpScale = 1.0f,
        )
        val firstTarget = GameEngine.pickTargetEnemy(enemies)
        val initialLimitMs = GameEngine.computeQuestionTimeLimitMs(
            difficulty = difficulty,
            isBossPhase = false,
            correctCount = 0,
            minionsDefeated = 0,
        )
        val practiceSeq = if (isPractice) {
            questionGenerator.buildPracticeSequence(current.practiceOrder)
        } else {
            (1..9).toList()
        }
        val firstQuestion = when {
            isWeakPractice -> weakQueue.first()
            isPractice -> questionGenerator.practiceQuestion(
                table = current.practiceTable,
                multiplier = practiceSeq.first(),
                nowMs = now,
            )
            else -> questionGenerator.nextQuestion(
                tables = current.activeTables,
                previous = null,
                nowMs = now,
            )
        }

        _uiState.update { state ->
            state.copy(
                screen = ScreenRoute.BATTLE,
                battlePhase = BattlePhase.MINIONS,
                minionsDefeated = 0,
                bossIntroTrigger = 0L,
                questionTimeLimitMs = initialLimitMs,
                scoreBreakdown = ScoreBreakdown(),
                lastScoreDelta = 0,
                lastScoreDeltaTrigger = 0L,
                practiceMultipliers = practiceSeq,
                practiceIndex = 0,
                weakQueue = weakQueue,
                weakTotalCount = weakQueue.size,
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
        bgmPlayer.play(if (isPracticeLike) R.raw.bgm_practice else R.raw.bgm_battle)
        startBattleLoops(enableCountdown = !isPracticeLike && !isSurvival)
        scheduleQuestionVoice(firstQuestion, delayMs = 420L)
    }

    fun returnToStart() {
        soundPlayer.playTap()
        bgmPlayer.stop()
        cancelBattleLoops()
        _uiState.update { state ->
            state.copy(
                screen = ScreenRoute.START,
                mode = if (state.mode == GameMode.WEAK_PRACTICE) GameMode.ALL_TABLES else state.mode,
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
        if (state.screen != ScreenRoute.BATTLE || !state.isSpecialReady || state.isInputLocked) return
        val now = SystemClock.elapsedRealtime()
        val burstDamage = GameEngine.computeSpecialDamage(state.level)
        soundPlayer.playSpecial()

        var totalDealt = 0
        var newlyDefeatedMinions = 0
        var defeatedBoss = false
        val newPopups = mutableListOf<DamagePopup>()
        val newParticles = mutableListOf<BurstParticle>()

        val updatedEnemies = state.enemies.map { enemy ->
            if (!enemy.isAlive) {
                enemy
            } else {
                val applied = minOf(burstDamage, enemy.hp)
                totalDealt += applied
                val rawHp = (enemy.hp - burstDamage).coerceAtLeast(0)
                // In ordered or weak practice mode, leave boss standing with >=1 HP until last item is solved
                val nextHp = if (state.isPracticeLikeMode && enemy.isBoss) rawHp.coerceAtLeast(1) else rawHp
                if (nextHp == 0) {
                    if (enemy.isBoss) defeatedBoss = true else newlyDefeatedMinions++
                }
                val x = GameEngine.slotXFraction(enemy.slotIndex)
                val y = GameEngine.slotYFraction(enemy.slotIndex)
                newPopups += DamagePopup(
                    id = nextEffectId++,
                    text = "-$burstDamage",
                    subText = if (nextHp == 0) "撃破!" else "バースト!",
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

        val bonusScore = GameEngine.computeSpecialBonus(state.level)
        val defeatBonus = newlyDefeatedMinions * GameEngine.MINION_DEFEAT_BONUS +
            if (defeatedBoss) GameEngine.BOSS_DEFEAT_BONUS else 0
        val nextBreakdown = state.scoreBreakdown.copy(
            specialBonus = state.scoreBreakdown.specialBonus + bonusScore,
            defeatBonus = state.scoreBreakdown.defeatBonus + defeatBonus,
        )
        val nextScore = nextBreakdown.total
        val nextBest = maxOf(state.bestScore, nextScore)
        val waveCleared = updatedEnemies.none { it.isAlive }
        val enterBossPhase = waveCleared && state.battlePhase == BattlePhase.MINIONS
        val bossCleared = waveCleared && state.battlePhase == BattlePhase.BOSS
        val respawnWave = state.isSurvivalMode && bossCleared
        val allDefeated = !state.isSurvivalMode && bossCleared

        val nextPhase = when {
            enterBossPhase -> BattlePhase.BOSS
            respawnWave -> BattlePhase.MINIONS
            else -> state.battlePhase
        }
        val nextWave = if (respawnWave) state.survivalWave + 1 else state.survivalWave
        val nextMinionsDefeated = when {
            enterBossPhase -> GameEngine.MINIONS_PER_WAVE
            respawnWave -> 0
            else -> (state.minionsDefeated + newlyDefeatedMinions).coerceAtMost(GameEngine.MINIONS_PER_WAVE)
        }
        val hpScale = if (state.isSurvivalMode) {
            1.0f + ((nextWave - 1) * 0.15f).coerceAtMost(1.2f)
        } else {
            1.0f
        }
        val prefix = if (state.isSurvivalMode) "w${nextWave}_" else ""
        val finalEnemies = when {
            enterBossPhase -> listOf(
                GameEngine.createBossEnemy(
                    isPractice = state.isPracticeLikeMode,
                    difficulty = state.difficulty,
                    hpScale = hpScale,
                    idPrefix = prefix,
                ),
            )
            respawnWave -> GameEngine.createMinionSquad(
                isPractice = false,
                difficulty = state.difficulty,
                hpScale = hpScale,
                idPrefix = prefix,
            )
            else -> updatedEnemies
        }
        if (enterBossPhase) {
            soundPlayer.playCatMeow(rate = 0.82f, volume = 1.0f)
            soundPlayer.playLevelUp()
            newParticles += createBurstParticles(
                originX = GameEngine.slotXFraction(GameEngine.BOSS_SLOT_INDEX),
                originY = GameEngine.slotYFraction(GameEngine.BOSS_SLOT_INDEX),
                count = 20,
                now = now,
            )
        }
        val nextTarget = GameEngine.pickTargetEnemy(finalEnemies)
        val nextLimitMs = GameEngine.computeQuestionTimeLimitMs(
            difficulty = state.difficulty,
            isBossPhase = nextPhase == BattlePhase.BOSS,
            correctCount = state.correctCount,
            minionsDefeated = nextMinionsDefeated,
        )

        _uiState.update { s ->
            s.copy(
                battlePhase = nextPhase,
                minionsDefeated = nextMinionsDefeated,
                survivalWave = nextWave,
                bossIntroTrigger = if (enterBossPhase) nextEffectId++ else s.bossIntroTrigger,
                questionTimeLimitMs = nextLimitMs,
                isInputLocked = enterBossPhase || s.isInputLocked,
                questionElapsedMs = if (enterBossPhase) 0L else s.questionElapsedMs,
                score = nextScore,
                bestScore = nextBest,
                scoreBreakdown = nextBreakdown,
                lastScoreDelta = bonusScore + defeatBonus,
                lastScoreDeltaTrigger = nextEffectId++,
                specialGauge = 0,
                enemies = finalEnemies,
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
        } else if (enterBossPhase) {
            scheduleBossIntroUnlock(nextQuestionOverride = null)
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
        // Trigger voice before computing popups/particles so playback feels instant on tap
        voiceDelayJob?.cancel()
        val playedAnswerVoice = voicePlayer.playAnswer(state.currentQuestion.answer)
        val elapsed = (now - state.currentQuestion.askedAtMs).coerceAtLeast(0L)
        val isCritical = elapsed <= GameEngine.CRITICAL_WINDOW_MS
        val nextCombo = state.combo + 1
        val nextMaxCombo = maxOf(state.maxCombo, nextCombo)
        val nextCorrect = state.correctCount + 1
        val nextCritCount = if (isCritical) state.criticalCount + 1 else state.criticalCount
        val nextLevel = (nextCorrect / GameEngine.CORRECT_PER_LEVEL) + 1
        val leveledUp = nextLevel > state.level

        val damage = GameEngine.computeAttackDamage(nextCombo, nextLevel, isCritical)
        val scoreDetail = GameEngine.computeDetailedScore(
            elapsedMs = elapsed,
            timeLimitMs = state.questionTimeLimitMs,
            isTimerEnabled = state.isQuestionTimerEnabled,
            combo = nextCombo,
            difficulty = state.difficulty,
        )
        val gaugeGain = GameEngine.computeGaugeGain(isCritical)
        val nextGauge = (state.specialGauge + gaugeGain).coerceAtMost(GameEngine.SPECIAL_MAX_GAUGE)

        val target = GameEngine.pickTargetEnemy(state.enemies)
        val newPopups = mutableListOf<DamagePopup>()
        val newParticles = mutableListOf<BurstParticle>()
        var newlyDefeatedMinions = 0
        var defeatedBoss = false

        val isPractice = state.isPracticeMode
        val isWeakPractice = state.isWeakPracticeMode
        val isPracticeLike = isPractice || isWeakPractice
        val stepTotal = state.sessionStepTotal
        val nextPracticeIndex = if (isPracticeLike) state.practiceIndex + 1 else state.practiceIndex
        val practiceFinished = isPracticeLike && nextPracticeIndex >= stepTotal

        // Update weak-question record on first-try correct answers (or when overcoming inside WEAK_PRACTICE)
        val answeredKey = state.currentQuestion.key
        var updatedWeakQuestions = state.weakQuestions
        var overcameWeak = false
        val currentWeakCount = state.weakQuestions[answeredKey]
        if (currentWeakCount != null && (!retriedCurrentQuestion || isWeakPractice)) {
            val nextWeak = state.weakQuestions.toMutableMap()
            val decremented = currentWeakCount - 1
            if (decremented <= 0) {
                nextWeak.remove(answeredKey)
                overcameWeak = true
                sessionWeakClearedCount++
            } else {
                nextWeak[answeredKey] = decremented
            }
            updatedWeakQuestions = nextWeak
            persistWeakQuestions(updatedWeakQuestions)
        }
        val prevCell = state.cellStats[answeredKey] ?: CellStat()
        val updatedCellStats = state.cellStats.toMutableMap().apply {
            put(answeredKey, prevCell.copy(correct = prevCell.correct + 1))
        }
        persistCellStats(updatedCellStats)
        retriedCurrentQuestion = false

        val updatedEnemies = state.enemies.map { enemy ->
            when {
                practiceFinished && enemy.isAlive -> {
                    if (enemy.isBoss) defeatedBoss = true else newlyDefeatedMinions++
                    val x = GameEngine.slotXFraction(enemy.slotIndex)
                    val y = GameEngine.slotYFraction(enemy.slotIndex)
                    newPopups += DamagePopup(
                        id = nextEffectId++,
                        text = "-${enemy.hp}",
                        subText = if (overcameWeak) "こくふく!" else "撃破!",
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
                    val nextHp = if (isPracticeLike && enemy.isBoss) rawHp.coerceAtLeast(1) else rawHp
                    if (nextHp == 0) {
                        if (enemy.isBoss) defeatedBoss = true else newlyDefeatedMinions++
                    }
                    val x = GameEngine.slotXFraction(enemy.slotIndex)
                    val y = GameEngine.slotYFraction(enemy.slotIndex)
                    newPopups += DamagePopup(
                        id = nextEffectId++,
                        text = "-$damage",
                        subText = when {
                            overcameWeak -> "こくふく!"
                            nextHp == 0 -> "撃破!"
                            isCritical -> "クリティカル!"
                            else -> null
                        },
                        slotIndex = enemy.slotIndex,
                        isCritical = isCritical || overcameWeak,
                        isSpecial = overcameWeak,
                        createdAtMs = now,
                    )
                    val count = when {
                        nextHp == 0 -> 18
                        isCritical || overcameWeak -> 12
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

        val defeatBonus = newlyDefeatedMinions * GameEngine.MINION_DEFEAT_BONUS +
            if (defeatedBoss) GameEngine.BOSS_DEFEAT_BONUS else 0
        val nextBreakdown = state.scoreBreakdown.copy(
            basePoints = state.scoreBreakdown.basePoints + scoreDetail.basePoints,
            speedBonus = state.scoreBreakdown.speedBonus + scoreDetail.speedBonus,
            comboBonus = state.scoreBreakdown.comboBonus + scoreDetail.comboBonus,
            difficultyBonus = state.scoreBreakdown.difficultyBonus + scoreDetail.difficultyBonus,
            defeatBonus = state.scoreBreakdown.defeatBonus + defeatBonus,
            totalAnswerTimeMs = state.scoreBreakdown.totalAnswerTimeMs + elapsed.coerceAtMost(20_000L),
        )
        val totalDelta = scoreDetail.total + defeatBonus
        val nextScore = nextBreakdown.total
        val nextBest = maxOf(state.bestScore, nextScore)

        val isSurvival = state.isSurvivalMode
        val rawAllDefeated = updatedEnemies.none { it.isAlive }
        val enterBossPhase = !practiceFinished && rawAllDefeated && state.battlePhase == BattlePhase.MINIONS
        val respawnWave = isSurvival && rawAllDefeated && state.battlePhase == BattlePhase.BOSS
        val allDefeated = practiceFinished || (!isSurvival && rawAllDefeated && state.battlePhase == BattlePhase.BOSS)

        when {
            enterBossPhase -> {
                soundPlayer.playCatMeow(rate = 0.82f, volume = 1.0f)
                soundPlayer.playLevelUp()
            }
            leveledUp -> {
                if (!playedAnswerVoice) {
                    soundPlayer.playCatMeow(rate = 1.08f, volume = 0.9f)
                }
                soundPlayer.playLevelUp()
            }
            isCritical -> {
                if (playedAnswerVoice) soundPlayer.playCriticalChime() else soundPlayer.playCritical()
            }
            !playedAnswerVoice -> soundPlayer.playCorrect()
        }

        val nextPhase = when {
            enterBossPhase -> BattlePhase.BOSS
            respawnWave -> BattlePhase.MINIONS
            else -> state.battlePhase
        }
        val nextWave = if (respawnWave) state.survivalWave + 1 else state.survivalWave
        val nextMinionsDefeated = when {
            enterBossPhase -> GameEngine.MINIONS_PER_WAVE
            respawnWave -> 0
            else -> (state.minionsDefeated + newlyDefeatedMinions).coerceAtMost(GameEngine.MINIONS_PER_WAVE)
        }
        val hpScale = if (isSurvival) 1.0f + ((nextWave - 1) * 0.15f).coerceAtMost(1.2f) else 1.0f
        val prefix = if (isSurvival) "w${nextWave}_" else ""
        val finalEnemies = when {
            enterBossPhase -> {
                newParticles += createBurstParticles(
                    originX = GameEngine.slotXFraction(GameEngine.BOSS_SLOT_INDEX),
                    originY = GameEngine.slotYFraction(GameEngine.BOSS_SLOT_INDEX),
                    count = 20,
                    now = now,
                )
                listOf(
                    GameEngine.createBossEnemy(
                        isPractice = isPracticeLike,
                        difficulty = state.difficulty,
                        hpScale = hpScale,
                        idPrefix = prefix,
                    ),
                )
            }
            respawnWave -> GameEngine.createMinionSquad(
                isPractice = false,
                difficulty = state.difficulty,
                hpScale = hpScale,
                idPrefix = prefix,
            )
            else -> updatedEnemies
        }
        val nextTarget = GameEngine.pickTargetEnemy(finalEnemies)
        val nextLimitMs = GameEngine.computeQuestionTimeLimitMs(
            difficulty = state.difficulty,
            isBossPhase = nextPhase == BattlePhase.BOSS,
            correctCount = nextCorrect,
            minionsDefeated = nextMinionsDefeated,
        )
        val nextQuestion = when {
            allDefeated -> state.currentQuestion
            isWeakPractice -> state.weakQueue
                .getOrNull(nextPracticeIndex)
                ?.copy(askedAtMs = now)
                ?: state.currentQuestion
            isPractice -> questionGenerator.practiceQuestion(
                table = state.practiceTable,
                multiplier = state.practiceMultipliers.getOrNull(nextPracticeIndex) ?: (nextPracticeIndex + 1),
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
                battlePhase = nextPhase,
                minionsDefeated = nextMinionsDefeated,
                bossIntroTrigger = if (enterBossPhase) nextEffectId++ else s.bossIntroTrigger,
                questionTimeLimitMs = nextLimitMs,
                isInputLocked = enterBossPhase,
                practiceIndex = nextPracticeIndex.coerceAtMost(stepTotal),
                weakQuestions = updatedWeakQuestions,
                cellStats = updatedCellStats,
                survivalTimeMs = nextSurvivalTimeMs,
                survivalSnackStreak = nextSnackStreak,
                survivalSnackReady = nextSnackReady,
                survivalWave = nextWave,
                survivalTimeBonusMs = if (timeBonusMs > 0L) timeBonusMs else s.survivalTimeBonusMs,
                survivalTimeBonusTrigger = if (timeBonusMs > 0L) nextEffectId++ else s.survivalTimeBonusTrigger,
                score = nextScore,
                bestScore = nextBest,
                scoreBreakdown = nextBreakdown,
                lastScoreDelta = totalDelta,
                lastScoreDeltaTrigger = nextEffectId++,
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
                    scoreDelta = totalDelta,
                    speedBonus = scoreDetail.speedBonus,
                    comboBonus = scoreDetail.comboBonus,
                ),
                popups = (s.popups + newPopups).takeLast(12),
                particles = (s.particles + newParticles).takeLast(90),
                shakeTrigger = if (enterBossPhase) s.shakeTrigger + 1 else s.shakeTrigger,
                flashTrigger = if (isCritical || practiceFinished || respawnWave || enterBossPhase) s.flashTrigger + 1 else s.flashTrigger,
                isSpecialFlash = practiceFinished || respawnWave || enterBossPhase,
            )
        }

        if (allDefeated) {
            triggerDelayedClear()
        } else if (enterBossPhase) {
            scheduleBossIntroUnlock(nextQuestionOverride = nextQuestion)
        } else {
            val nextVoiceDelayMs = if (playedAnswerVoice) {
                voicePlayer.getAnswerDurationMs(state.currentQuestion.answer) + 380L
            } else {
                120L
            }
            scheduleQuestionVoice(nextQuestion, delayMs = nextVoiceDelayMs)
        }
    }

    private fun scheduleBossIntroUnlock(nextQuestionOverride: QuizQuestion?) {
        bossIntroJob?.cancel()
        bossIntroJob = viewModelScope.launch {
            delay(GameEngine.BOSS_INTRO_DELAY_MS)
            val current = _uiState.value
            if (current.screen != ScreenRoute.BATTLE) return@launch
            val now = SystemClock.elapsedRealtime()
            val refreshedQuestion = (nextQuestionOverride ?: current.currentQuestion).copy(askedAtMs = now)
            _uiState.update { s ->
                s.copy(
                    currentQuestion = refreshedQuestion,
                    isInputLocked = false,
                    questionElapsedMs = 0L,
                )
            }
            scheduleQuestionVoice(refreshedQuestion, delayMs = 150L)
        }
    }

    private fun triggerDelayedClear() {
        timerJob?.cancel()
        bgmPlayer.stop()
        voiceDelayJob?.cancel()
        soundPlayer.playClearFanfare()
        _uiState.update { it.copy(isInputLocked = true) }
        viewModelScope.launch {
            delay(520L)
            if (_uiState.value.screen == ScreenRoute.BATTLE) {
                finishGame(isCleared = true, playSound = false)
            }
        }
    }

    private fun handleWrongAnswer(state: GameUiState, isTimeout: Boolean = false) {
        voiceDelayJob?.cancel()
        voicePlayer.stopAll()
        soundPlayer.playWrong()
        val q = state.currentQuestion
        val equationText = "${q.left} × ${q.right}"
        val correctAnswer = q.answer
        val hasAnswerVoice = voicePlayer.hasAnswerVoice(correctAnswer) && !state.isMuted && state.voiceEnabled
        if (hasAnswerVoice) {
            voiceDelayJob = viewModelScope.launch {
                delay(120L)
                if (_uiState.value.screen == ScreenRoute.BATTLE) {
                    voicePlayer.playAnswer(correctAnswer)
                }
            }
        }

        // Record mistake once per question turn so retries don't double-count
        sessionWrongMap.putIfAbsent(q.key, WrongEquation(q.left, q.right, q.answer))
        var updatedWeakQuestions = state.weakQuestions
        var updatedCellStats = state.cellStats
        if (!retriedCurrentQuestion) {
            val nextWeak = state.weakQuestions.toMutableMap()
            val prevCount = nextWeak[q.key] ?: 0
            nextWeak[q.key] = (prevCount + 1).coerceAtMost(GameEngine.WEAK_MAX_COUNT)
            updatedWeakQuestions = nextWeak
            persistWeakQuestions(updatedWeakQuestions)

            val prevCell = state.cellStats[q.key] ?: CellStat()
            updatedCellStats = state.cellStats.toMutableMap().apply {
                put(q.key, prevCell.copy(wrong = prevCell.wrong + 1))
            }
            persistCellStats(updatedCellStats)
        }
        retriedCurrentQuestion = true

        // Apply penalty only in battle/survival modes (never below 0)
        val rawPenalty = when {
            state.isPracticeLikeMode -> 0
            isTimeout -> state.difficulty.timeoutPenalty
            else -> state.difficulty.wrongPenalty
        }
        val actualPenalty = minOf(rawPenalty, state.score)
        val nextBreakdown = if (isTimeout) {
            state.scoreBreakdown.copy(
                timeoutPenalty = state.scoreBreakdown.timeoutPenalty + actualPenalty,
                timeoutCount = state.scoreBreakdown.timeoutCount + 1,
            )
        } else {
            state.scoreBreakdown.copy(
                wrongPenalty = state.scoreBreakdown.wrongPenalty + actualPenalty,
                wrongCount = state.scoreBreakdown.wrongCount + 1,
            )
        }
        val nextScore = nextBreakdown.total

        _uiState.update { s ->
            s.copy(
                score = nextScore,
                scoreBreakdown = nextBreakdown,
                lastScoreDelta = if (actualPenalty > 0) -actualPenalty else 0,
                lastScoreDeltaTrigger = if (actualPenalty > 0) nextEffectId++ else s.lastScoreDeltaTrigger,
                combo = 0,
                weakQuestions = updatedWeakQuestions,
                cellStats = updatedCellStats,
                survivalSnackStreak = if (s.isSurvivalMode && !s.survivalSnackReady) 0 else s.survivalSnackStreak,
                isInputLocked = true,
                shakeTrigger = s.shakeTrigger + 1,
                feedback = AnswerFeedback.Wrong(
                    left = q.left,
                    right = q.right,
                    correctAnswer = correctAnswer,
                    equationText = equationText,
                    triggerId = nextEffectId++,
                    isTimeout = isTimeout,
                    penalty = actualPenalty,
                ),
            )
        }

        wrongDelayJob?.cancel()
        wrongDelayJob = viewModelScope.launch {
            val revealMs = when {
                state.isPracticeLikeMode -> GameEngine.PRACTICE_WRONG_REVEAL_MS
                isTimeout -> GameEngine.TIMEOUT_REVEAL_DELAY_MS
                else -> GameEngine.WRONG_REVEAL_DELAY_MS
            }
            delay(revealMs)
            val current = _uiState.value
            if (current.screen != ScreenRoute.BATTLE) return@launch
            val now = SystemClock.elapsedRealtime()
            val nextLimitMs = GameEngine.computeQuestionTimeLimitMs(
                difficulty = current.difficulty,
                isBossPhase = current.battlePhase == BattlePhase.BOSS,
                correctCount = current.correctCount,
                minionsDefeated = current.minionsDefeated,
            )
            val nextQuestion = if (current.isPracticeLikeMode) {
                // Keep the exact same question so learners retry and master it
                current.currentQuestion.copy(askedAtMs = now)
            } else {
                retriedCurrentQuestion = false
                questionGenerator.nextQuestion(
                    tables = current.activeTables,
                    previous = current.currentQuestion,
                    nowMs = now,
                )
            }
            _uiState.update { s ->
                s.copy(
                    currentQuestion = nextQuestion,
                    questionTimeLimitMs = nextLimitMs,
                    inputText = "",
                    isInputLocked = false,
                    questionElapsedMs = 0L,
                    feedback = AnswerFeedback.None,
                )
            }
            val postWrongGapMs = if (hasAnswerVoice) {
                (120L + voicePlayer.getAnswerDurationMs(correctAnswer) + 380L - revealMs).coerceAtLeast(220L)
            } else {
                120L
            }
            scheduleQuestionVoice(nextQuestion, delayMs = postWrongGapMs)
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

                // Per-question time-up counts as a miss in battle & survival modes
                if (current.isQuestionTimerEnabled &&
                    !current.isInputLocked &&
                    !isAppPaused &&
                    elapsed >= current.questionTimeLimitMs
                ) {
                    handleWrongAnswer(current.copy(questionElapsedMs = current.questionTimeLimitMs), isTimeout = true)
                }
            }
        }
    }

    private fun finishGame(isCleared: Boolean, playSound: Boolean = true) {
        cancelBattleLoops()
        bgmPlayer.stop()
        val state = _uiState.value
        val isPractice = state.isPracticeMode
        val isWeakPractice = state.isWeakPracticeMode
        val isPracticeLike = isPractice || isWeakPractice
        val isSurvival = state.isSurvivalMode
        val timeBonus = if (isCleared && !isPracticeLike && !isSurvival) {
            state.remainingSeconds * GameEngine.TIME_BONUS_PER_SECOND
        } else {
            0
        }
        val finalBreakdown = state.scoreBreakdown.copy(timeBonus = timeBonus)
        val finalScore = finalBreakdown.total
        val best = maxOf(state.bestScore, finalScore)
        val isNewRecord = isSurvival && state.correctCount > state.survivalBestQuestions && state.correctCount > 0
        val nextSurvivalBest = if (isSurvival) {
            maxOf(state.survivalBestQuestions, state.correctCount)
        } else {
            state.survivalBestQuestions
        }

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
            isWeakPractice -> GameEngine.computeWeakPracticeStars(
                totalCount = state.weakTotalCount,
                maxCombo = state.maxCombo,
                criticalCount = state.criticalCount,
            )
            isPractice -> GameEngine.computePracticeStars(state.maxCombo, state.criticalCount)
            isSurvival -> GameEngine.computeSurvivalStars(state.correctCount)
            else -> GameEngine.computeStars(isCleared, state.correctCount, finalScore)
        }

        // Award per-table mastery stars when completing a single table (practice or single selected table)
        val targetTable: Int? = when {
            isPractice && isCleared -> state.practiceTable
            state.mode == GameMode.SELECTED_TABLES &&
                state.selectedTables.size == 1 &&
                (isCleared || state.correctCount >= 9) -> state.selectedTables.first()
            else -> null
        }
        var nextTableStars = state.tableStars
        var earnedTableStar = false
        var updatedTableStarsValue = 0
        if (targetTable != null) {
            val prevStars = (state.tableStars[targetTable] ?: 0).coerceIn(0, 3)
            val bestStarsForTable = maxOf(prevStars, stars.coerceIn(1, 3))
            earnedTableStar = bestStarsForTable > prevStars
            updatedTableStarsValue = bestStarsForTable
            if (earnedTableStar) {
                val mutableStars = state.tableStars.toMutableMap()
                mutableStars[targetTable] = bestStarsForTable
                nextTableStars = mutableStars
            }
        }

        // Record daily paw stamp per sibling profile once per calendar day when a round finishes
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()
        val activeProfile = profileSnapshot.activeProfile
        val prevStampDate = activeProfile?.stampLastDate
        val prevHistory = activeProfile?.stampHistory ?: emptySet()
        var nextStampStreak = activeProfile?.stampStreak ?: 0
        var nextStampTotal = activeProfile?.stampTotal ?: 0
        val nextHistory = prevHistory.toMutableSet()
        val earnedDailyStamp = prevStampDate != today
        if (earnedDailyStamp) {
            nextStampStreak = if (prevStampDate == yesterday) nextStampStreak + 1 else 1
            nextStampTotal += 1
            nextHistory.add(today)
        } else if (nextStampStreak <= 0) {
            nextStampStreak = 1
        }
        val trimmedHistory = nextHistory.sorted().takeLast(21).toSet()
        val nextWeekStamps = buildWeekStamps(trimmedHistory, today)

        val nextTotalStars = (1..9).sumOf { (nextTableStars[it] ?: 0).coerceIn(0, 3) }
        val nextUnlockedCount = NeruRewardHelper.countUnlocked(
            stampTotal = nextStampTotal,
            stampStreak = nextStampStreak,
            totalTableStars = nextTotalStars,
            bestScore = best,
            survivalBestQuestions = nextSurvivalBest,
        )
        val newRewardsCount = (nextUnlockedCount - roundStartUnlockedCount).coerceAtLeast(0)

        // Record into Top 10 device-local rankings (battle score & survival rounds)
        var nextScoreRankings = state.scoreRankings
        var nextSurvivalRankings = state.survivalRankings
        var rankingPosition: Int? = null
        var latestRankingId: String? = null
        val displayName = state.playerName.ifBlank { "ゲスト" }
        val nowWall = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val dateLabel = String.format(
            Locale.US,
            "%d/%d",
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
        if (AppEntitlements.isRankingUnlocked(state.hasFullAccess) && isSurvival && state.correctCount > 0) {
            val entry = RankingEntry(
                id = "${nowWall}_${Random.nextInt(100, 999)}",
                name = displayName,
                score = finalScore,
                correctCount = state.correctCount,
                maxCombo = state.maxCombo,
                stars = stars,
                tableLabel = "サバイバル",
                dateLabel = dateLabel,
                titleLabel = state.equippedTitle.label,
                timestampMs = nowWall,
                difficultyLabel = state.difficulty.label,
            )
            nextSurvivalRankings = (state.survivalRankings + entry)
                .sortedWith(
                    compareByDescending<RankingEntry> { it.correctCount }
                        .thenByDescending { it.score }
                        .thenByDescending { it.timestampMs },
                )
                .take(MAX_RANKING_ENTRIES)
            val idx = nextSurvivalRankings.indexOfFirst { it.id == entry.id }
            if (idx >= 0) {
                rankingPosition = idx + 1
                latestRankingId = entry.id
            }
        } else if (AppEntitlements.isRankingUnlocked(state.hasFullAccess) && !isPracticeLike && finalScore > 0) {
            val tableLbl = when (state.mode) {
                GameMode.ALL_TABLES -> "ぜんぶ"
                GameMode.SELECTED_TABLES -> {
                    val sorted = state.selectedTables.sorted()
                    if (sorted.size <= 3) "${sorted.joinToString("・")}のだん" else "${sorted.size}つの段"
                }
                else -> "ぜんぶ"
            }
            val entry = RankingEntry(
                id = "${nowWall}_${Random.nextInt(100, 999)}",
                name = displayName,
                score = finalScore,
                correctCount = state.correctCount,
                maxCombo = state.maxCombo,
                stars = stars,
                tableLabel = tableLbl,
                dateLabel = dateLabel,
                titleLabel = state.equippedTitle.label,
                timestampMs = nowWall,
                difficultyLabel = state.difficulty.label,
            )
            nextScoreRankings = (state.scoreRankings + entry)
                .sortedWith(
                    compareByDescending<RankingEntry> { it.score }
                        .thenByDescending { it.correctCount }
                        .thenByDescending { it.timestampMs },
                )
                .take(MAX_RANKING_ENTRIES)
            val idx = nextScoreRankings.indexOfFirst { it.id == entry.id }
            if (idx >= 0) {
                rankingPosition = idx + 1
                latestRankingId = entry.id
            }
        }

        // Device-shared Top 10 rankings (siblings compete together!)
        prefs.edit()
            .putString(KEY_SCORE_RANKINGS, serializeRankings(nextScoreRankings))
            .putString(KEY_SURVIVAL_RANKINGS, serializeRankings(nextSurvivalRankings))
            .apply()

        // Per-profile progress & stamps
        val updatedSummaries = updateAndPersistActiveProfile { p ->
            p.copy(
                bestScore = best,
                survivalBestQuestions = nextSurvivalBest,
                tableStars = nextTableStars,
                stampLastDate = today,
                stampStreak = nextStampStreak,
                stampTotal = nextStampTotal,
                stampHistory = trimmedHistory,
            )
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
            isWeakPractice = isWeakPractice,
            wrongEquations = sessionWrongMap.values.toList(),
            weakClearedCount = sessionWeakClearedCount,
            remainingWeakCount = state.weakQuestions.size,
            earnedTableStar = earnedTableStar,
            updatedTable = targetTable,
            updatedTableStars = updatedTableStarsValue,
            earnedDailyStamp = earnedDailyStamp,
            dailyStampStreak = nextStampStreak,
            newRewardsCount = newRewardsCount,
            rankingPosition = rankingPosition,
            difficulty = state.difficulty,
            scoreBreakdown = finalBreakdown,
        )

        _uiState.update { s ->
            s.copy(
                screen = ScreenRoute.RESULT,
                score = finalScore,
                bestScore = best,
                survivalBestQuestions = nextSurvivalBest,
                tableStars = nextTableStars,
                stampStreak = nextStampStreak,
                stampTotal = nextStampTotal,
                stampedToday = true,
                weekStamps = nextWeekStamps,
                profiles = if (updatedSummaries.isNotEmpty()) updatedSummaries else s.profiles,
                scoreRankings = nextScoreRankings,
                survivalRankings = nextSurvivalRankings,
                latestRankingId = latestRankingId,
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

    private fun scheduleQuestionVoice(question: QuizQuestion, delayMs: Long) {
        voiceDelayJob?.cancel()
        if (!voicePlayer.hasQuestionVoice(question.left, question.right)) return
        voiceDelayJob = viewModelScope.launch {
            if (delayMs > 0L) delay(delayMs)
            val current = _uiState.value
            if (current.screen == ScreenRoute.BATTLE && !isAppPaused && current.currentQuestion.key == question.key) {
                voicePlayer.playQuestion(question.left, question.right)
            }
        }
    }

    private fun cancelBattleLoops() {
        timerJob?.cancel()
        tickJob?.cancel()
        wrongDelayJob?.cancel()
        bossIntroJob?.cancel()
        voiceDelayJob?.cancel()
        voicePlayer.stopAll()
    }

    fun onAppPause() {
        isAppPaused = true
        lastSurvivalTickMs = 0L
        voiceDelayJob?.cancel()
        voicePlayer.stopAll()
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
        voicePlayer.release()
        soundPlayer.release()
        super.onCleared()
    }

    private fun persistWeakQuestions(weakMap: Map<String, Int>) {
        updateAndPersistActiveProfile { it.copy(weakQuestions = weakMap) }
    }

    private fun buildWeakQueue(weakMap: Map<String, Int>, nowMs: Long): List<QuizQuestion> =
        weakMap.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .take(GameEngine.WEAK_MAX_QUEUE_SIZE)
            .mapNotNull { (key, _) ->
                val parts = key.split('x')
                val left = parts.getOrNull(0)?.toIntOrNull()
                val right = parts.getOrNull(1)?.toIntOrNull()
                if (left != null && right != null && left in 1..9 && right in 1..9) {
                    QuizQuestion(left = left, right = right, askedAtMs = nowMs)
                } else {
                    null
                }
            }

    private fun parseTableStars(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return buildMap {
            raw.split(',').forEach { entry ->
                val parts = entry.split(':')
                val table = parts.getOrNull(0)?.toIntOrNull()
                val stars = parts.getOrNull(1)?.toIntOrNull()
                if (table != null && table in 1..9 && stars != null && stars in 1..3) {
                    put(table, stars)
                }
            }
        }
    }

    private fun serializeTableStars(map: Map<Int, Int>): String =
        map.entries
            .filter { it.key in 1..9 && it.value in 1..3 }
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value}" }

    private fun parseWeakQuestions(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return buildMap {
            raw.split(',').forEach { entry ->
                val parts = entry.split(':')
                val key = parts.getOrNull(0)?.trim().orEmpty()
                val count = parts.getOrNull(1)?.toIntOrNull()
                val kParts = key.split('x')
                val l = kParts.getOrNull(0)?.toIntOrNull()
                val r = kParts.getOrNull(1)?.toIntOrNull()
                if (l != null && r != null && l in 1..9 && r in 1..9 && count != null && count > 0) {
                    put(key, count.coerceAtMost(GameEngine.WEAK_MAX_COUNT))
                }
            }
        }
    }

    private fun serializeWeakQuestions(map: Map<String, Int>): String =
        map.entries
            .filter { it.value > 0 }
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value.coerceAtMost(GameEngine.WEAK_MAX_COUNT)}" }

    private fun formatDateKey(cal: Calendar): String = String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
    )

    private fun todayDateKey(): String = formatDateKey(Calendar.getInstance())

    private fun yesterdayDateKey(): String = formatDateKey(
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) },
    )

    private fun parseStampHistory(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(',').map { it.trim() }.filter { it.matches(Regex("""\d{4}-\d{2}-\d{2}""")) }.toSet()
    }

    private fun buildWeekStamps(history: Set<String>, todayKey: String): List<DayStampInfo> {
        val labels = listOf("月", "火", "水", "木", "金", "土", "日")
        val cal = Calendar.getInstance()
        val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2, ..., Sat=7
        val offsetFromMonday = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        cal.add(Calendar.DAY_OF_YEAR, -offsetFromMonday)
        return labels.map { label ->
            val key = formatDateKey(cal)
            val info = DayStampInfo(
                dateKey = key,
                dayLabel = label,
                isStamped = history.contains(key),
                isToday = key == todayKey,
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            info
        }
    }

    companion object {
        private const val KEY_BEST_SCORE = "best_score"
        private const val KEY_SURVIVAL_BEST = "survival_best_questions"
        private const val KEY_MUTED = "sound_muted"
        private const val KEY_SHOW_READING = "show_kuku_reading"
        private const val KEY_VOICE_ENABLED = "voice_enabled"
        private const val KEY_BGM_VOLUME = "bgm_volume"
        private const val KEY_VOICE_VOLUME = "voice_volume"
        private const val KEY_TABLE_STARS = "table_stars"
        private const val KEY_WEAK_QUESTIONS = "weak_questions"
        private const val KEY_CELL_STATS = "cell_stats"
        private const val KEY_STAMP_LAST_DATE = "stamp_last_date"
        private const val KEY_STAMP_STREAK = "stamp_streak"
        private const val KEY_STAMP_TOTAL = "stamp_total"
        private const val KEY_STAMP_HISTORY = "stamp_history"
        private const val KEY_EQUIPPED_ACCESSORY = "equipped_accessory"
        private const val KEY_EQUIPPED_TITLE = "equipped_title"
        private const val KEY_PLAYER_NAME = "player_name"
        private const val KEY_STUDENT_NUMBER = "student_number"
        private const val KEY_SCORE_RANKINGS = "score_rankings"
        private const val KEY_SURVIVAL_RANKINGS = "survival_rankings"
        private const val KEY_BATTLE_DIFFICULTY = "battle_difficulty"
        private const val KEY_PRACTICE_ORDER = "practice_order"
        private const val MAX_RANKING_ENTRIES = 10
        private const val MAX_PLAYER_NAME_LENGTH = 10
    }

    private fun parseRankings(raw: String?): List<RankingEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        RankingEntry(
                            id = obj.optString("id", "r_$i"),
                            name = obj.optString("name", "ゲスト").ifBlank { "ゲスト" },
                            score = obj.optInt("score", 0),
                            correctCount = obj.optInt("correctCount", 0),
                            maxCombo = obj.optInt("maxCombo", 0),
                            stars = obj.optInt("stars", 1).coerceIn(1, 3),
                            tableLabel = obj.optString("tableLabel", "ぜんぶ"),
                            dateLabel = obj.optString("dateLabel", ""),
                            titleLabel = obj.optString("titleLabel", ""),
                            timestampMs = obj.optLong("timestampMs", 0L),
                            difficultyLabel = obj.optString("difficultyLabel", BattleDifficulty.NORMAL.label),
                        ),
                    )
                }
            }.take(MAX_RANKING_ENTRIES)
        }.getOrDefault(emptyList())
    }

    private fun serializeRankings(entries: List<RankingEntry>): String {
        val arr = JSONArray()
        entries.take(MAX_RANKING_ENTRIES).forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("name", e.name)
                    put("score", e.score)
                    put("correctCount", e.correctCount)
                    put("maxCombo", e.maxCombo)
                    put("stars", e.stars)
                    put("tableLabel", e.tableLabel)
                    put("dateLabel", e.dateLabel)
                    put("titleLabel", e.titleLabel)
                    put("timestampMs", e.timestampMs)
                    put("difficultyLabel", e.difficultyLabel)
                },
            )
        }
        return arr.toString()
    }

    private fun persistCellStats(stats: Map<String, CellStat>) {
        updateAndPersistActiveProfile { it.copy(cellStats = stats) }
    }

    private fun parseCellStats(raw: String?): Map<String, CellStat> {
        if (raw.isNullOrBlank()) return emptyMap()
        return buildMap {
            raw.split(',').forEach { entry ->
                val parts = entry.split(':')
                val key = parts.getOrNull(0)?.trim().orEmpty()
                val correct = parts.getOrNull(1)?.toIntOrNull() ?: return@forEach
                val wrong = parts.getOrNull(2)?.toIntOrNull() ?: return@forEach
                val kParts = key.split('x')
                val l = kParts.getOrNull(0)?.toIntOrNull()
                val r = kParts.getOrNull(1)?.toIntOrNull()
                if (l != null && r != null && l in 1..9 && r in 1..9 && correct >= 0 && wrong >= 0) {
                    put(key, CellStat(correct = correct, wrong = wrong))
                }
            }
        }
    }

    private fun serializeCellStats(stats: Map<String, CellStat>): String =
        stats.entries
            .filter { it.value.total > 0 }
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value.correct}:${it.value.wrong}" }
}
