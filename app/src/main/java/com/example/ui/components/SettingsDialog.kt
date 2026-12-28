package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.AppEntitlements
import com.example.game.GameUiState
import com.example.ui.theme.BurstGoldDark
import com.example.ui.theme.BurstOrange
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
import kotlin.math.roundToInt

/**
 * Playful arcade-styled settings modal consolidating voice/reading toggles,
 * BGM & voice volume sliders, voice preview, and VOICEVOX voice credit.
 */
@Composable
fun SettingsDialog(
    state: GameUiState,
    onDismiss: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleReading: () -> Unit,
    onBgmVolumeChange: (Float) -> Unit,
    onVoiceVolumeChange: (Float) -> Unit,
    onPreviewVoice: () -> Unit,
    onToggleDevSimulateFreeMode: () -> Unit = {},
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = DeckCream,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp)
                .border(3.dp, InkNavy, RoundedCornerShape(28.dp))
                .testTag("settings_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(SoftSky, CircleShape)
                                .border(2.dp, HeroBlueDark, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = HeroBlueDark,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.settings_title),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                            color = InkNavy,
                        )
                    }
                    Surface(
                        color = CardWhite,
                        shape = CircleShape,
                        modifier = Modifier.border(2.dp, CardBorder, CircleShape),
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("settings_close_icon"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.settings_close),
                                tint = InkNavy,
                            )
                        }
                    }
                }

                // Voice section card
                SettingsSectionCard(borderColor = CoralRed.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                tint = CoralRedDark,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.settings_voice_label),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = InkNavy,
                            )
                        }
                        Switch(
                            checked = state.voiceEnabled,
                            onCheckedChange = { onToggleVoice() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CardWhite,
                                checkedTrackColor = CoralRed,
                                uncheckedThumbColor = CardWhite,
                                uncheckedTrackColor = CardBorder,
                            ),
                            modifier = Modifier.testTag("settings_voice_switch"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_voice_volume_label),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (state.voiceEnabled) InkMuted else InkMuted.copy(alpha = 0.55f),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                onClick = onPreviewVoice,
                                enabled = state.voiceEnabled && !state.isMuted,
                                color = if (state.voiceEnabled && !state.isMuted) SoftPeach else GaugeTrack,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .border(
                                        1.5.dp,
                                        if (state.voiceEnabled && !state.isMuted) CoralRed else CardBorder,
                                        RoundedCornerShape(50),
                                    )
                                    .testTag("settings_voice_preview"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = if (state.voiceEnabled && !state.isMuted) CoralRedDark else InkMuted.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_preview_voice),
                                        fontFamily = RoundedJapaneseFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = if (state.voiceEnabled && !state.isMuted) CoralRedDark else InkMuted.copy(alpha = 0.5f),
                                    )
                                }
                            }
                            Text(
                                text = stringResource(
                                    R.string.settings_percent_format,
                                    (state.voiceVolume * 100).roundToInt(),
                                ),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                color = InkNavy,
                                modifier = Modifier.widthIn(min = 38.dp),
                                textAlign = TextAlign.End,
                            )
                        }
                    }

                    Slider(
                        value = state.voiceVolume,
                        onValueChange = onVoiceVolumeChange,
                        enabled = state.voiceEnabled,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = CoralRed,
                            activeTrackColor = CoralRed,
                            inactiveTrackColor = GaugeTrack,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_voice_slider"),
                    )
                }

                // BGM section card
                SettingsSectionCard(borderColor = HeroBlue.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = HeroBlueDark,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.settings_bgm_volume_label),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = InkNavy,
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.settings_percent_format,
                                (state.bgmVolume * 100).roundToInt(),
                            ),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = HeroBlueDark,
                        )
                    }

                    Slider(
                        value = state.bgmVolume,
                        onValueChange = onBgmVolumeChange,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = HeroBlue,
                            activeTrackColor = HeroBlue,
                            inactiveTrackColor = GaugeTrack,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_bgm_slider"),
                    )
                }

                // Reading display toggle card
                SettingsSectionCard(borderColor = MintGreenDark.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TextFields,
                                contentDescription = null,
                                tint = MintGreenDark,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.settings_reading_label),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = InkNavy,
                            )
                        }
                        Switch(
                            checked = state.showKukuReading,
                            onCheckedChange = { onToggleReading() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CardWhite,
                                checkedTrackColor = MintGreen,
                                uncheckedThumbColor = CardWhite,
                                uncheckedTrackColor = CardBorder,
                            ),
                            modifier = Modifier.testTag("settings_reading_switch"),
                        )
                    }
                }

                // VOICEVOX credit box
                Surface(
                    color = SoftMint.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, CardBorder, RoundedCornerShape(16.dp))
                        .testTag("settings_credit_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_credit_title),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = InkMuted,
                        )
                        Text(
                            text = stringResource(R.string.settings_credit_body),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = InkNavy,
                        )
                    }
                }

                // Dev test switch to preview the Free Trial vs Full Unlock Pack experience
                if (AppEntitlements.DEV_FORCE_FULL_UNLOCK) {
                    SettingsSectionCard(borderColor = BurstGoldDark.copy(alpha = 0.65f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = stringResource(R.string.settings_dev_free_label),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = InkNavy,
                                )
                                Text(
                                    text = stringResource(R.string.settings_dev_free_desc),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = InkMuted,
                                )
                            }
                            Switch(
                                checked = state.devSimulateFreeMode,
                                onCheckedChange = { onToggleDevSimulateFreeMode() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CardWhite,
                                    checkedTrackColor = BurstOrange,
                                    uncheckedThumbColor = CardWhite,
                                    uncheckedTrackColor = CardBorder,
                                ),
                                modifier = Modifier.testTag("settings_dev_free_switch"),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                ChunkyArcadeButton(
                    onClick = onDismiss,
                    topColor = HeroBlue,
                    lipColor = HeroBlueDark,
                    cornerRadius = 18.dp,
                    lipDepth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("settings_done_button"),
                ) {
                    Text(
                        text = stringResource(R.string.settings_close),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = CardWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    borderColor: Color,
    content: @Composable () -> Unit,
) {
    Surface(
        color = CardWhite,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.8.dp, borderColor, RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            content()
        }
    }
}
