package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.game.GameUiState
import com.example.ui.components.ArcadeControlDeck
import com.example.ui.components.BattleStage
import com.example.ui.theme.DeckCream
import com.example.ui.theme.SkyTop
import kotlin.math.roundToInt

/**
 * Main 9:16 portrait battle screen combining the animated top BattleStage
 * and bottom tactile ArcadeControlDeck with hardware keyboard support.
 */
@Composable
fun BattleScreen(
    state: GameUiState,
    onDigitClick: (Int) -> Unit,
    onClearClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onSpecialClick: () -> Unit,
    onEatSnackClick: () -> Unit,
    onToggleMute: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackClick)

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Horizontal screen shake on wrong answer or special burst
    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(state.shakeTrigger) {
        if (state.shakeTrigger > 0) {
            val sequence = listOf(16f, -14f, 11f, -8f, 4f, 0f)
            for (target in sequence) {
                shakeX.animateTo(target, tween(42))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeckCream)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.Zero, Key.NumPad0 -> { onDigitClick(0); true }
                    Key.One, Key.NumPad1 -> { onDigitClick(1); true }
                    Key.Two, Key.NumPad2 -> { onDigitClick(2); true }
                    Key.Three, Key.NumPad3 -> { onDigitClick(3); true }
                    Key.Four, Key.NumPad4 -> { onDigitClick(4); true }
                    Key.Five, Key.NumPad5 -> { onDigitClick(5); true }
                    Key.Six, Key.NumPad6 -> { onDigitClick(6); true }
                    Key.Seven, Key.NumPad7 -> { onDigitClick(7); true }
                    Key.Eight, Key.NumPad8 -> { onDigitClick(8); true }
                    Key.Nine, Key.NumPad9 -> { onDigitClick(9); true }
                    Key.Backspace, Key.Delete -> { onClearClick(); true }
                    Key.Enter, Key.NumPadEnter -> { onSubmitClick(); true }
                    Key.Spacebar -> {
                        when {
                            state.isSurvivalMode && state.survivalSnackReady -> {
                                onEatSnackClick()
                                true
                            }
                            !state.isSurvivalMode && state.isSpecialReady -> {
                                onSpecialClick()
                                true
                            }
                            else -> false
                        }
                    }
                    else -> false
                }
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        // Fill sky color behind status bar for seamless edge-to-edge top
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .offset { IntOffset(shakeX.value.dp.toPx().roundToInt(), 0) },
        ) {
            // Top half: Battle Arena
            Box(
                modifier = Modifier
                    .weight(0.47f)
                    .background(SkyTop)
                    .statusBarsPadding(),
            ) {
                BattleStage(
                    state = state,
                    onBackClick = onBackClick,
                    onToggleMute = onToggleMute,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Bottom half: Equation + Special + Keypad
            ArcadeControlDeck(
                state = state,
                onDigitClick = onDigitClick,
                onClearClick = onClearClick,
                onSubmitClick = onSubmitClick,
                onSpecialClick = onSpecialClick,
                onEatSnackClick = onEatSnackClick,
                modifier = Modifier
                    .weight(0.53f)
                    .navigationBarsPadding(),
            )
        }
    }
}
