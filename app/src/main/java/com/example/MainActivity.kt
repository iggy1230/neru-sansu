package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.KukuViewModel
import com.example.game.ScreenRoute
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StartScreen
import com.example.ui.theme.KukuBurstTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KukuBurstTheme {
                val viewModel: KukuViewModel = viewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current

                DisposableEffect(lifecycleOwner, viewModel) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> viewModel.onAppPause()
                            Lifecycle.Event.ON_RESUME -> viewModel.onAppResume()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                Crossfade(
                    targetState = state.screen,
                    animationSpec = tween(durationMillis = 220),
                    label = "screen_crossfade",
                ) { screen ->
                    when (screen) {
                        ScreenRoute.START -> {
                            StartScreen(
                                state = state,
                                onSelectMode = viewModel::selectMode,
                                onToggleTable = viewModel::toggleTable,
                                onStartClick = viewModel::startGame,
                                onToggleMute = viewModel::toggleMute,
                                onWeakPracticeClick = viewModel::startWeakPractice,
                                onToggleReading = viewModel::toggleKukuReading,
                                onToggleVoice = viewModel::toggleVoice,
                                onBgmVolumeChange = viewModel::setBgmVolume,
                                onVoiceVolumeChange = viewModel::setVoiceVolume,
                                onPreviewVoice = viewModel::previewVoice,
                                onSelectAccessory = viewModel::selectAccessory,
                                onSelectTitle = viewModel::selectTitle,
                                onPracticeTableClick = viewModel::startPracticeTable,
                                onSaveStudentName = viewModel::saveStudentProfile,
                                onSwitchProfile = viewModel::switchProfile,
                                onCreateProfile = viewModel::createProfile,
                                onDeleteProfile = viewModel::deleteProfile,
                                onToggleDevSimulateFreeMode = viewModel::toggleDevSimulateFreeMode,
                                onSelectDifficulty = viewModel::selectDifficulty,
                                onSelectPracticeOrder = viewModel::selectPracticeOrder,
                            )
                        }

                        ScreenRoute.BATTLE -> {
                            BattleScreen(
                                state = state,
                                onDigitClick = viewModel::onDigitPressed,
                                onClearClick = viewModel::onClearPressed,
                                onSubmitClick = viewModel::onSubmitPressed,
                                onSpecialClick = viewModel::onSpecialBurst,
                                onEatSnackClick = viewModel::onEatSnack,
                                onToggleMute = viewModel::toggleMute,
                                onBackClick = viewModel::returnToStart,
                            )
                        }

                        ScreenRoute.RESULT -> {
                            val result = state.result
                            if (result != null) {
                                ResultScreen(
                                    result = result,
                                    onRetryClick = viewModel::startGame,
                                    onBackToSelectClick = viewModel::returnToStart,
                                    onNextTableClick = viewModel::startPracticeTable,
                                    onWeakPracticeClick = viewModel::startWeakPractice,
                                    showKukuReading = state.showKukuReading,
                                    equippedAccessory = state.equippedAccessory,
                                )
                            } else {
                                StartScreen(
                                    state = state,
                                    onSelectMode = viewModel::selectMode,
                                    onToggleTable = viewModel::toggleTable,
                                    onStartClick = viewModel::startGame,
                                    onToggleMute = viewModel::toggleMute,
                                    onWeakPracticeClick = viewModel::startWeakPractice,
                                    onToggleReading = viewModel::toggleKukuReading,
                                    onToggleVoice = viewModel::toggleVoice,
                                    onBgmVolumeChange = viewModel::setBgmVolume,
                                    onVoiceVolumeChange = viewModel::setVoiceVolume,
                                    onPreviewVoice = viewModel::previewVoice,
                                    onSelectAccessory = viewModel::selectAccessory,
                                    onSelectTitle = viewModel::selectTitle,
                                    onPracticeTableClick = viewModel::startPracticeTable,
                                    onSaveStudentName = viewModel::saveStudentProfile,
                                    onSwitchProfile = viewModel::switchProfile,
                                    onCreateProfile = viewModel::createProfile,
                                    onDeleteProfile = viewModel::deleteProfile,
                                    onToggleDevSimulateFreeMode = viewModel::toggleDevSimulateFreeMode,
                                    onSelectDifficulty = viewModel::selectDifficulty,
                                    onSelectPracticeOrder = viewModel::selectPracticeOrder,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
