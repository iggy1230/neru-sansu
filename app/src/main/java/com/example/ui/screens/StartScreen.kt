package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.DayStampInfo
import com.example.game.EnemyKind
import com.example.game.AppEntitlements
import com.example.game.BattleDifficulty
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.NeruAccessory
import com.example.game.NeruTitle
import com.example.game.PracticeOrder
import com.example.game.StudentProfileStore
import com.example.ui.components.ChunkyArcadeButton
import com.example.ui.components.DressUpDialog
import com.example.ui.components.FullUnlockDialog
import com.example.ui.components.KukuHeatmapDialog
import com.example.ui.components.MouseSprite
import com.example.ui.components.NeruCatSprite
import com.example.ui.components.ParentalGateDialog
import com.example.ui.components.RankingDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.components.StudentIdDialog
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
import com.example.ui.theme.LemonYellow
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.MintSlime
import com.example.ui.theme.RoundedJapaneseFontFamily
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyMid
import com.example.ui.theme.SkyTop
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftPeach
import com.example.ui.theme.SoftSky
import kotlin.math.PI
import kotlin.math.sin

/**
 * Start screen with playful logo, cute slime mascots, table mode selector (1..9 all or custom),
 * and chunky Start button.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StartScreen(
    state: GameUiState,
    onSelectMode: (GameMode) -> Unit,
    onToggleTable: (Int) -> Unit,
    onStartClick: () -> Unit,
    onToggleMute: () -> Unit,
    onWeakPracticeClick: () -> Unit = {},
    onToggleReading: () -> Unit = {},
    onToggleVoice: () -> Unit = {},
    onBgmVolumeChange: (Float) -> Unit = {},
    onVoiceVolumeChange: (Float) -> Unit = {},
    onPreviewVoice: () -> Unit = {},
    onSelectAccessory: (NeruAccessory) -> Unit = {},
    onSelectTitle: (NeruTitle) -> Unit = {},
    onPracticeTableClick: (Int) -> Unit = {},
    onSaveStudentName: (String) -> Unit = {},
    onSwitchProfile: (String) -> Unit = {},
    onCreateProfile: (String) -> Unit = {},
    onDeleteProfile: (String) -> Unit = {},
    onToggleDevSimulateFreeMode: () -> Unit = {},
    onSelectDifficulty: (BattleDifficulty) -> Unit = {},
    onSelectPracticeOrder: (PracticeOrder) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showDressUp by rememberSaveable { mutableStateOf(false) }
    var showHeatmap by rememberSaveable { mutableStateOf(false) }
    var showRanking by rememberSaveable { mutableStateOf(false) }
    var showStudentId by rememberSaveable { mutableStateOf(false) }
    var showParentalGate by rememberSaveable { mutableStateOf(false) }
    var showFullUnlock by rememberSaveable { mutableStateOf(false) }
    val infinite = rememberInfiniteTransition(label = "start_idle")
    val bounce by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "mascot_bounce",
    )
    val tilt by infinite.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "logo_tilt",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyTop, SkyMid, SkyBottom))),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Decorative sky sparkles & soft circles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(CardWhite.copy(alpha = 0.22f), w * 0.24f, Offset(w * 0.1f, h * 0.12f))
            drawCircle(CardWhite.copy(alpha = 0.18f), w * 0.18f, Offset(w * 0.92f, h * 0.22f))
            drawCircle(BurstGold.copy(alpha = 0.28f), 14.dp.toPx(), Offset(w * 0.16f, h * 0.28f))
            drawCircle(CardWhite.copy(alpha = 0.5f), 8.dp.toPx(), Offset(w * 0.84f, h * 0.11f))
            drawCircle(LemonYellow.copy(alpha = 0.45f), 9.dp.toPx(), Offset(w * 0.78f, h * 0.31f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: Best score & Mute toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = CardWhite.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(2.dp, InkNavy, RoundedCornerShape(50)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = BurstGoldDark,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (state.isSurvivalMode) {
                                stringResource(R.string.survival_best_format, state.survivalBestQuestions)
                            } else {
                                stringResource(R.string.best_score_format, state.bestScore)
                            },
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = InkNavy,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = CardWhite.copy(alpha = 0.94f),
                        shape = CircleShape,
                        modifier = Modifier.border(2.dp, InkNavy, CircleShape),
                    ) {
                        IconButton(
                            onClick = { showSettings = true },
                            modifier = Modifier.testTag("start_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_open_settings),
                                tint = InkNavy,
                            )
                        }
                    }

                    Surface(
                        color = CardWhite.copy(alpha = 0.94f),
                        shape = CircleShape,
                        modifier = Modifier.border(2.dp, InkNavy, CircleShape),
                    ) {
                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier.testTag("start_mute_button"),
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

            Spacer(modifier = Modifier.height(10.dp))

            // Subtitle chip
            Surface(
                color = BurstGold,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .rotate(-2f)
                    .border(2.dp, InkNavy, RoundedCornerShape(50)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = CoralRedDark,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(R.string.title_subtitle),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = InkNavy,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Logo Banner
            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .rotate(tilt * 0.4f)
                    .border(4.dp, InkNavy, RoundedCornerShape(28.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(listOf(SoftGold, CardWhite, SoftGold)),
                        )
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 27.sp,
                        color = BurstOrangeDark,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Cute pixel cat hero peeking over the deck flanked by patterned mice
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.height(104.dp),
            ) {
                MouseSprite(
                    kind = EnemyKind.SLIME_MINT,
                    contentDescription = stringResource(R.string.cd_enemy_minion),
                    modifier = Modifier
                        .size(width = 64.dp, height = 38.dp)
                        .scale(scaleX = -1f, scaleY = 1f)
                        .offset(y = (sin(bounce) * 4f).dp - 6.dp),
                )
                NeruCatSprite(
                    contentDescription = stringResource(R.string.cd_hero_cat),
                    accessory = state.equippedAccessory,
                    modifier = Modifier
                        .size(100.dp)
                        .offset(y = (sin(bounce + 1.1f) * 5f).dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { showDressUp = true }
                        .testTag("start_hero_cat"),
                )
                MouseSprite(
                    kind = EnemyKind.SLIME_CORAL,
                    contentDescription = stringResource(R.string.cd_enemy_minion),
                    modifier = Modifier
                        .size(width = 64.dp, height = 38.dp)
                        .offset(y = (sin(bounce + 2.2f) * 4f).dp - 6.dp),
                )
            }

            // Mini Student ID card (tap to view/edit)
            MiniStudentIdCard(
                state = state,
                onClick = { showStudentId = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 6.dp)
                    .testTag("start_student_id_card"),
            )

            // Action pills row: Dress-up | Heatmap | Ranking
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            ) {
                ChunkyArcadeButton(
                    onClick = { showDressUp = true },
                    topColor = BerryPurple,
                    lipColor = BerryPurpleDark,
                    cornerRadius = 50.dp,
                    lipDepth = 3.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("start_dressup_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_open_dressup),
                            tint = CardWhite,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(R.string.dressup_button_label),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = CardWhite,
                            maxLines = 1,
                        )
                    }
                }
                ChunkyArcadeButton(
                    onClick = { showHeatmap = true },
                    topColor = HeroBlue,
                    lipColor = HeroBlueDark,
                    cornerRadius = 50.dp,
                    lipDepth = 3.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("start_heatmap_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridOn,
                            contentDescription = stringResource(R.string.cd_open_heatmap),
                            tint = CardWhite,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(R.string.heatmap_button_label),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = CardWhite,
                            maxLines = 1,
                        )
                    }
                }
                val rankingUnlocked = AppEntitlements.isRankingUnlocked(state.hasFullAccess)
                ChunkyArcadeButton(
                    onClick = {
                        if (rankingUnlocked) showRanking = true else showParentalGate = true
                    },
                    topColor = if (rankingUnlocked) BurstOrange else GaugeTrack,
                    lipColor = if (rankingUnlocked) BurstOrangeDark else CardBorder,
                    cornerRadius = 50.dp,
                    lipDepth = 3.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("start_ranking_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = if (rankingUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                            contentDescription = stringResource(
                                if (rankingUnlocked) R.string.cd_open_ranking else R.string.unlock_pack_locked_cd,
                            ),
                            tint = if (rankingUnlocked) CardWhite else InkMuted,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(R.string.ranking_button_label),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = if (rankingUnlocked) CardWhite else InkNavy,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Selection Card Deck
            Surface(
                color = DeckCream,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(3.dp, InkNavy, RoundedCornerShape(28.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Mode selector buttons (2x2 chunky grid: All / Selected / Practice / Survival)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val allUnlocked = AppEntitlements.isModeUnlocked(GameMode.ALL_TABLES, state.hasFullAccess)
                            ModeChipButton(
                                label = "ぜんぶ",
                                selected = state.mode == GameMode.ALL_TABLES,
                                icon = if (allUnlocked) Icons.Rounded.GridView else Icons.Rounded.Lock,
                                selectedTop = BurstOrange,
                                selectedLip = BurstOrangeDark,
                                onClick = {
                                    if (allUnlocked) onSelectMode(GameMode.ALL_TABLES) else showParentalGate = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_all_button"),
                            )
                            ModeChipButton(
                                label = "えらぶ",
                                selected = state.mode == GameMode.SELECTED_TABLES,
                                icon = Icons.Rounded.Tune,
                                selectedTop = BurstOrange,
                                selectedLip = BurstOrangeDark,
                                onClick = { onSelectMode(GameMode.SELECTED_TABLES) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_selected_button"),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ModeChipButton(
                                label = stringResource(R.string.mode_practice),
                                selected = state.mode == GameMode.PRACTICE_ORDER,
                                icon = Icons.Rounded.FormatListNumbered,
                                selectedTop = HeroBlue,
                                selectedLip = HeroBlueDark,
                                onClick = { onSelectMode(GameMode.PRACTICE_ORDER) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_practice_button"),
                            )
                            val survUnlocked = AppEntitlements.isModeUnlocked(GameMode.SURVIVAL, state.hasFullAccess)
                            ModeChipButton(
                                label = stringResource(R.string.mode_survival),
                                selected = state.mode == GameMode.SURVIVAL,
                                icon = if (survUnlocked) Icons.Rounded.LocalFireDepartment else Icons.Rounded.Lock,
                                selectedTop = CoralRed,
                                selectedLip = CoralRedDark,
                                onClick = {
                                    if (survUnlocked) onSelectMode(GameMode.SURVIVAL) else showParentalGate = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_survival_button"),
                            )
                        }
                    }

                    // Survival rules card OR 1..9 table grid
                    if (state.isSurvivalMode) {
                        SurvivalRulesCard(bestQuestions = state.survivalBestQuestions)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = when (state.mode) {
                                        GameMode.ALL_TABLES -> stringResource(R.string.selected_summary_all)
                                        GameMode.SELECTED_TABLES -> stringResource(R.string.select_tables_hint)
                                        GameMode.PRACTICE_ORDER -> when (state.practiceOrder) {
                                            PracticeOrder.ASC -> stringResource(R.string.practice_hint_asc)
                                            PracticeOrder.DESC -> stringResource(R.string.practice_hint_desc)
                                            PracticeOrder.SHUFFLE -> stringResource(R.string.practice_hint_shuffle)
                                        }
                                        GameMode.SURVIVAL -> stringResource(R.string.survival_rules_title)
                                        GameMode.WEAK_PRACTICE -> stringResource(R.string.weak_mode_hint)
                                    },
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = if (state.isPracticeMode) HeroBlueDark else InkMuted,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = SoftGold,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(1.5.dp, BurstGoldDark, RoundedCornerShape(50)),
                                ) {
                                    Text(
                                        text = stringResource(R.string.table_stars_total_format, state.totalTableStars),
                                        fontFamily = ArcadeNumberFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = BurstOrangeDark,
                                        modifier = Modifier
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                            .testTag("total_table_stars_badge"),
                                    )
                                }
                            }

                            for (row in 0 until 3) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    for (col in 1..3) {
                                        val dan = row * 3 + col
                                        val danStars = (state.tableStars[dan] ?: 0).coerceIn(0, 3)
                                        val danUnlocked = AppEntitlements.isTableUnlocked(dan, state.hasFullAccess)
                                        val isSelected = danUnlocked && when (state.mode) {
                                            GameMode.ALL_TABLES, GameMode.SURVIVAL, GameMode.WEAK_PRACTICE -> true
                                            GameMode.SELECTED_TABLES -> state.selectedTables.contains(dan)
                                            GameMode.PRACTICE_ORDER -> state.practiceTable == dan
                                        }
                                        val activeTop = when {
                                            !danUnlocked -> GaugeTrack
                                            state.mode == GameMode.ALL_TABLES -> HeroBlue.copy(alpha = 0.88f)
                                            state.mode == GameMode.PRACTICE_ORDER && isSelected -> HeroBlue
                                            isSelected -> BurstGold
                                            else -> CardWhite
                                        }
                                        val activeLip = when {
                                            !danUnlocked -> CardBorder
                                            state.mode == GameMode.ALL_TABLES -> HeroBlueDark
                                            state.mode == GameMode.PRACTICE_ORDER && isSelected -> HeroBlueDark
                                            isSelected -> BurstGoldDark
                                            else -> CardBorder
                                        }
                                        val textColor = when {
                                            !danUnlocked -> InkMuted
                                            state.mode == GameMode.ALL_TABLES -> CardWhite
                                            state.mode == GameMode.PRACTICE_ORDER && isSelected -> CardWhite
                                            isSelected -> InkNavy
                                            else -> InkMuted
                                        }
                                        val isBlueBg = danUnlocked && (
                                            state.mode == GameMode.ALL_TABLES ||
                                                (state.mode == GameMode.PRACTICE_ORDER && isSelected)
                                            )
                                        val litStarColor = when {
                                            isBlueBg -> BurstGold
                                            isSelected -> BurstOrangeDark
                                            else -> BurstGoldDark
                                        }
                                        val unlitStarColor = when {
                                            isBlueBg -> CardWhite.copy(alpha = 0.34f)
                                            isSelected -> InkNavy.copy(alpha = 0.18f)
                                            else -> InkMuted.copy(alpha = 0.24f)
                                        }

                                        ChunkyArcadeButton(
                                            onClick = {
                                                if (danUnlocked) onToggleTable(dan) else showParentalGate = true
                                            },
                                            topColor = activeTop,
                                            lipColor = activeLip,
                                            cornerRadius = 16.dp,
                                            lipDepth = 4.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(60.dp)
                                                .testTag("table_button_$dan"),
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center,
                                                ) {
                                                    if (!danUnlocked) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Lock,
                                                            contentDescription = stringResource(R.string.unlock_pack_locked_cd),
                                                            tint = InkMuted,
                                                            modifier = Modifier.size(13.dp),
                                                        )
                                                        Spacer(modifier = Modifier.width(2.dp))
                                                    }
                                                    Text(
                                                        text = dan.toString(),
                                                        fontFamily = ArcadeNumberFontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 20.sp,
                                                        color = textColor,
                                                    )
                                                    Spacer(modifier = Modifier.width(2.dp))
                                                    Text(
                                                        text = "のだん",
                                                        fontFamily = RoundedJapaneseFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp,
                                                        color = textColor,
                                                    )
                                                }
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    val starDesc = stringResource(R.string.cd_table_stars_format, dan, danStars)
                                                    for (sIdx in 1..3) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Star,
                                                            contentDescription = if (sIdx == 1) starDesc else null,
                                                            tint = if (sIdx <= danStars) litStarColor else unlitStarColor,
                                                            modifier = Modifier.size(12.dp),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Friendly warning if user cleared all tables
                        AnimatedVisibility(
                            visible = state.selectionWarning,
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Surface(
                                color = SoftPeach,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, CoralRed, RoundedCornerShape(12.dp)),
                            ) {
                                Text(
                                    text = stringResource(R.string.select_at_least_one),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = CoralRedDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp),
                                )
                            }
                        }
                    }

                    // Weak-question training shortcut when mistakes are recorded
                    if (state.weakQuestionCount > 0) {
                        val weakUnlocked = AppEntitlements.isWeakPracticeUnlocked(state.hasFullAccess)
                        ChunkyArcadeButton(
                            onClick = {
                                if (weakUnlocked) onWeakPracticeClick() else showParentalGate = true
                            },
                            topColor = if (weakUnlocked) BerryPurple else GaugeTrack,
                            lipColor = if (weakUnlocked) BerryPurpleDark else CardBorder,
                            cornerRadius = 18.dp,
                            lipDepth = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("weak_practice_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (weakUnlocked) Icons.Rounded.Psychology else Icons.Rounded.Lock,
                                    contentDescription = stringResource(
                                        if (weakUnlocked) R.string.cd_weak_practice else R.string.unlock_pack_locked_cd,
                                    ),
                                    tint = if (weakUnlocked) CardWhite else InkMuted,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = stringResource(R.string.weak_mode_button_format, state.weakQuestionCount),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = if (weakUnlocked) CardWhite else InkNavy,
                                )
                            }
                        }
                    }

                    // Practice order switch (ASC / DESC / SHUFFLE) OR 3-tier battle difficulty selector
                    if (state.isPracticeMode) {
                        PracticeOrderSelectorRow(
                            selected = state.practiceOrder,
                            onSelect = onSelectPracticeOrder,
                        )
                    } else if (!state.isPracticeLikeMode) {
                        DifficultySelectorRow(
                            selected = state.difficulty,
                            onSelect = onSelectDifficulty,
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Big Start Button
                    ChunkyArcadeButton(
                        onClick = onStartClick,
                        topColor = if (state.isSurvivalMode) CoralRed else MintGreen,
                        lipColor = if (state.isSurvivalMode) CoralRedDark else MintGreenDark,
                        cornerRadius = 22.dp,
                        lipDepth = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .testTag("start_game_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = CardWhite,
                                modifier = Modifier.size(32.dp),
                            )
                            Text(
                                text = when {
                                    state.isSurvivalMode -> stringResource(R.string.survival_start_button)
                                    state.isPracticeMode -> stringResource(R.string.practice_start_button)
                                    else -> stringResource(R.string.start_button)
                                },
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (state.isPracticeMode || state.isSurvivalMode) 21.sp else 24.sp,
                                color = CardWhite,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Weekly Daily Paw Stamp Card (Mon..Sun)
            DailyPawStampCard(
                weekStamps = state.weekStamps,
                streak = state.stampStreak,
                total = state.stampTotal,
                stampedToday = state.stampedToday,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Hardware keyboard tip
            Text(
                text = stringResource(R.string.keyboard_tip),
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = InkNavy.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showSettings) {
        SettingsDialog(
            state = state,
            onDismiss = { showSettings = false },
            onToggleVoice = onToggleVoice,
            onToggleReading = onToggleReading,
            onBgmVolumeChange = onBgmVolumeChange,
            onVoiceVolumeChange = onVoiceVolumeChange,
            onPreviewVoice = onPreviewVoice,
            onToggleDevSimulateFreeMode = onToggleDevSimulateFreeMode,
        )
    }

    if (showDressUp) {
        DressUpDialog(
            state = state,
            onDismiss = { showDressUp = false },
            onSelectAccessory = onSelectAccessory,
            onSelectTitle = onSelectTitle,
            onRequestUpgrade = { showParentalGate = true },
        )
    }

    if (showHeatmap) {
        KukuHeatmapDialog(
            state = state,
            onDismiss = { showHeatmap = false },
            onPracticeTableClick = onPracticeTableClick,
            onRequestUpgrade = { showParentalGate = true },
        )
    }

    if (showRanking) {
        RankingDialog(
            state = state,
            onDismiss = { showRanking = false },
        )
    }

    if (showParentalGate) {
        ParentalGateDialog(
            onPassed = {
                showParentalGate = false
                showFullUnlock = true
            },
            onDismiss = { showParentalGate = false },
        )
    }

    if (showFullUnlock) {
        FullUnlockDialog(
            onDismiss = { showFullUnlock = false },
        )
    }

    val needsInitialId = !state.hasStudentId
    if (needsInitialId || showStudentId) {
        StudentIdDialog(
            state = state,
            isFirstLaunch = needsInitialId,
            onSaveName = onSaveStudentName,
            onSwitchProfile = onSwitchProfile,
            onCreateProfile = onCreateProfile,
            onDeleteProfile = onDeleteProfile,
            onDismiss = { showStudentId = false },
        )
    }
}

@Composable
private fun MiniStudentIdCard(
    state: GameUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = CardWhite.copy(alpha = 0.97f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .border(2.2.dp, InkNavy, RoundedCornerShape(18.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(SoftGold, RoundedCornerShape(11.dp))
                    .border(1.6.dp, BurstGoldDark, RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                NeruCatSprite(
                    contentDescription = stringResource(R.string.student_id_edit_cd),
                    accessory = state.equippedAccessory,
                    modifier = Modifier.size(36.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Surface(
                        color = HeroBlue,
                        shape = RoundedCornerShape(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.student_id_card_title),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp,
                            color = CardWhite,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.student_id_no_format, state.studentNumber),
                        fontFamily = ArcadeNumberFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        color = InkMuted,
                    )
                }
                Text(
                    text = state.playerName.ifBlank { stringResource(R.string.student_id_default_name) },
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    color = InkNavy,
                    maxLines = 1,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Surface(
                    color = state.equippedTitle.badgeBg,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .border(1.5.dp, state.equippedTitle.badgeBorder, RoundedCornerShape(50))
                        .testTag("start_title_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = state.equippedTitle.badgeBorder,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = state.equippedTitle.label,
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            color = InkNavy,
                            maxLines = 1,
                        )
                    }
                }
                if (state.profiles.size > 1) {
                    Surface(
                        color = SoftSky,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, HeroBlueDark.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .testTag("start_profile_switch_chip"),
                    ) {
                        Text(
                            text = "${stringResource(R.string.student_id_switch_chip)} ${state.profiles.size}/${StudentProfileStore.MAX_PROFILES}",
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp,
                            color = HeroBlueDark,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.Badge,
                contentDescription = stringResource(R.string.student_id_edit_cd),
                tint = InkMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun DailyPawStampCard(
    weekStamps: List<DayStampInfo>,
    streak: Int,
    total: Int,
    stampedToday: Boolean,
) {
    Surface(
        color = CardWhite.copy(alpha = 0.96f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(3.dp, InkNavy, RoundedCornerShape(24.dp))
            .testTag("daily_paw_stamp_card"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PawPrintMark(
                        color = CoralRed,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.stamp_card_title),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = InkNavy,
                    )
                }
                Surface(
                    color = if (streak > 0) SoftGold else GaugeTrack,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(
                        1.5.dp,
                        if (streak > 0) BurstGoldDark else CardBorder,
                        RoundedCornerShape(50),
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.stamp_streak_format, streak),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = if (streak > 0) BurstOrangeDark else InkMuted,
                        modifier = Modifier
                            .padding(horizontal = 9.dp, vertical = 2.dp)
                            .testTag("paw_stamp_streak_text"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                weekStamps.forEach { day ->
                    val slotBg = when {
                        day.isStamped -> SoftPeach
                        day.isToday -> SoftGold
                        else -> GaugeTrack.copy(alpha = 0.7f)
                    }
                    val slotBorder = when {
                        day.isToday && !day.isStamped -> BurstOrange
                        day.isStamped -> CoralRed
                        else -> CardBorder
                    }
                    Surface(
                        color = slotBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = if (day.isToday) 2.2.dp else 1.5.dp,
                                color = slotBorder,
                                shape = RoundedCornerShape(14.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = day.dayLabel,
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                color = if (day.isToday) InkNavy else InkMuted,
                            )
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (day.isStamped) CardWhite else Color.Transparent),
                                contentAlignment = Alignment.Center,
                            ) {
                                PawPrintMark(
                                    color = if (day.isStamped) CoralRed else InkMuted.copy(alpha = 0.2f),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        if (stampedToday) R.string.stamp_done_today else R.string.stamp_hint_today,
                    ),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (stampedToday) MintGreenDark else InkMuted,
                )
                Text(
                    text = stringResource(R.string.stamp_total_format, total),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = InkNavy,
                    modifier = Modifier.testTag("paw_stamp_total_text"),
                )
            }
        }
    }
}

@Composable
private fun PawPrintMark(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // 4 toe beans
        drawOval(color, Offset(w * 0.10f, h * 0.26f), Size(w * 0.19f, h * 0.26f))
        drawOval(color, Offset(w * 0.29f, h * 0.08f), Size(w * 0.19f, h * 0.28f))
        drawOval(color, Offset(w * 0.52f, h * 0.08f), Size(w * 0.19f, h * 0.28f))
        drawOval(color, Offset(w * 0.71f, h * 0.26f), Size(w * 0.19f, h * 0.26f))
        // Main center palm pad
        drawOval(color, Offset(w * 0.22f, h * 0.44f), Size(w * 0.56f, h * 0.44f))
    }
}

@Composable
private fun ModeChipButton(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    selectedTop: Color,
    selectedLip: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChunkyArcadeButton(
        onClick = onClick,
        topColor = if (selected) selectedTop else GaugeTrack,
        lipColor = if (selected) selectedLip else CardBorder,
        cornerRadius = 16.dp,
        lipDepth = 4.dp,
        modifier = modifier.height(50.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) CardWhite else InkMuted,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = if (selected) CardWhite else InkNavy,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SurvivalRulesCard(bestQuestions: Int) {
    Surface(
        color = SoftPeach,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.5.dp, CoralRed.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = CoralRedDark,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(R.string.survival_rules_title),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = InkNavy,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SurvivalRuleRow(
                    icon = Icons.Rounded.Timer,
                    iconTint = CoralRedDark,
                    bg = CardWhite,
                    text = stringResource(R.string.survival_rule_1),
                )
                SurvivalRuleRow(
                    icon = Icons.Rounded.FlashOn,
                    iconTint = BurstOrangeDark,
                    bg = SoftGold,
                    text = stringResource(R.string.survival_rule_2),
                )
                SurvivalRuleRow(
                    icon = Icons.Rounded.Fastfood,
                    iconTint = MintGreenDark,
                    bg = SoftMint,
                    text = stringResource(R.string.survival_rule_3),
                )
            }

            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(2.dp, BurstGoldDark, RoundedCornerShape(50)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = BurstGoldDark,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.survival_best_format, bestQuestions),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = InkNavy,
                    )
                }
            }
        }
    }
}

@Composable
private fun SurvivalRuleRow(
    icon: ImageVector,
    iconTint: Color,
    bg: Color,
    text: String,
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, InkNavy.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = text,
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = InkNavy,
            )
        }
    }
}

@Composable
private fun MiniMascotBlob(
    color: Color,
    sizeDp: Int,
    isCrowned: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(sizeDp.dp)) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.06f

        if (isCrowned) {
            val crown = Path().apply {
                moveTo(w * 0.28f, h * 0.28f)
                lineTo(w * 0.24f, h * 0.06f)
                lineTo(w * 0.40f, h * 0.16f)
                lineTo(w * 0.50f, h * 0.02f)
                lineTo(w * 0.60f, h * 0.16f)
                lineTo(w * 0.76f, h * 0.06f)
                lineTo(w * 0.72f, h * 0.28f)
                close()
            }
            drawPath(crown, BurstGold)
            drawPath(crown, InkNavy, style = Stroke(width = stroke * 0.85f))
        }

        val top = if (isCrowned) h * 0.22f else h * 0.14f
        val bh = h - top - stroke * 0.5f
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.08f, top),
            size = Size(w * 0.84f, bh),
            cornerRadius = CornerRadius(w * 0.42f, bh * 0.48f),
        )
        drawRoundRect(
            color = InkNavy,
            topLeft = Offset(w * 0.08f, top),
            size = Size(w * 0.84f, bh),
            cornerRadius = CornerRadius(w * 0.42f, bh * 0.48f),
            style = Stroke(width = stroke),
        )
        // Highlight
        drawOval(
            color = CardWhite.copy(alpha = 0.5f),
            topLeft = Offset(w * 0.22f, top + bh * 0.12f),
            size = Size(w * 0.22f, bh * 0.16f),
        )
        // Eyes
        val eyeY = top + bh * 0.46f
        val eyeR = w * 0.095f
        drawCircle(CardWhite, eyeR, Offset(w * 0.35f, eyeY))
        drawCircle(CardWhite, eyeR, Offset(w * 0.65f, eyeY))
        drawCircle(InkNavy, eyeR * 0.56f, Offset(w * 0.36f, eyeY))
        drawCircle(InkNavy, eyeR * 0.56f, Offset(w * 0.64f, eyeY))
        // Smile
        drawArc(
            color = InkNavy,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.39f, top + bh * 0.62f),
            size = Size(w * 0.22f, bh * 0.18f),
            style = Stroke(width = stroke * 0.7f),
        )
    }
}

@Composable
private fun DifficultySelectorRow(
    selected: BattleDifficulty,
    onSelect: (BattleDifficulty) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = stringResource(R.string.difficulty_section_label),
            fontFamily = RoundedJapaneseFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = InkMuted,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            BattleDifficulty.entries.forEach { diff ->
                val isSelected = diff == selected
                val (topColor, lipColor) = when (diff) {
                    BattleDifficulty.EASY -> MintGreen to MintGreenDark
                    BattleDifficulty.NORMAL -> HeroBlue to HeroBlueDark
                    BattleDifficulty.HARD -> CoralRed to CoralRedDark
                }
                val baseSec = if (diff.baseTimeMs % 1000L == 0L) {
                    (diff.baseTimeMs / 1000L).toString()
                } else {
                    String.format(java.util.Locale.US, "%.1f", diff.baseTimeMs / 1000f)
                }
                val minSec = if (diff.minTimeMs % 1000L == 0L) {
                    (diff.minTimeMs / 1000L).toString()
                } else {
                    String.format(java.util.Locale.US, "%.1f", diff.minTimeMs / 1000f)
                }
                ChunkyArcadeButton(
                    onClick = { onSelect(diff) },
                    topColor = if (isSelected) topColor else GaugeTrack,
                    lipColor = if (isSelected) lipColor else CardBorder,
                    cornerRadius = 14.dp,
                    lipDepth = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("difficulty_${diff.id.lowercase()}_button"),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 3.dp),
                    ) {
                        Text(
                            text = diff.label,
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = if (isSelected) CardWhite else InkNavy,
                            maxLines = 1,
                        )
                        Text(
                            text = "${baseSec}〜${minSec}秒",
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            color = if (isSelected) CardWhite.copy(alpha = 0.92f) else InkMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeOrderSelectorRow(
    selected: PracticeOrder,
    onSelect: (PracticeOrder) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = stringResource(R.string.practice_order_label),
            fontFamily = RoundedJapaneseFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = HeroBlueDark,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            PracticeOrder.entries.forEach { order ->
                val isSelected = order == selected
                val (topColor, lipColor) = when (order) {
                    PracticeOrder.ASC -> HeroBlue to HeroBlueDark
                    PracticeOrder.DESC -> BurstOrange to BurstOrangeDark
                    PracticeOrder.SHUFFLE -> BerryPurple to BerryPurpleDark
                }
                ChunkyArcadeButton(
                    onClick = { onSelect(order) },
                    topColor = if (isSelected) topColor else GaugeTrack,
                    lipColor = if (isSelected) lipColor else CardBorder,
                    cornerRadius = 14.dp,
                    lipDepth = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("practice_order_${order.id.lowercase()}_button"),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 3.dp),
                    ) {
                        Text(
                            text = order.label,
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = if (isSelected) CardWhite else InkNavy,
                            maxLines = 1,
                        )
                        Text(
                            text = order.shortHint,
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            color = if (isSelected) CardWhite.copy(alpha = 0.92f) else InkMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

