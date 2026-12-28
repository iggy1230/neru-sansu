package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.GameUiState
import com.example.ui.theme.ArcadeNumberFontFamily
import com.example.ui.theme.BurstGold
import com.example.ui.theme.BurstGoldDark
import com.example.ui.theme.BurstOrangeDark
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedDark
import com.example.ui.theme.DeckCream
import com.example.ui.theme.HeroBlue
import com.example.ui.theme.HeroBlueDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.RoundedJapaneseFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SoftSky

/**
 * First-launch setup & editable preview dialog for the player's mini Student ID card ("がくせいしょう").
 */
@Composable
fun StudentIdDialog(
    state: GameUiState,
    isFirstLaunch: Boolean,
    onSaveName: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var nameInput by rememberSaveable(state.playerName) { mutableStateOf(state.playerName) }
    var showError by rememberSaveable { mutableStateOf(false) }

    val trySave: () -> Unit = {
        val cleaned = nameInput.trim().take(10)
        if (cleaned.isEmpty()) {
            showError = true
        } else {
            showError = false
            onSaveName(cleaned)
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = { if (!isFirstLaunch) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !isFirstLaunch,
            dismissOnClickOutside = !isFirstLaunch,
        ),
    ) {
        Surface(
            color = DeckCream,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp)
                .border(3.dp, InkNavy, RoundedCornerShape(28.dp))
                .testTag("student_id_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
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
                                .background(SoftGold, CircleShape)
                                .border(2.dp, BurstGoldDark, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = null,
                                tint = BurstOrangeDark,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = stringResource(
                                if (isFirstLaunch) R.string.student_id_setup_heading else R.string.student_id_edit_heading,
                            ),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.5.sp,
                            color = InkNavy,
                        )
                    }
                    if (!isFirstLaunch) {
                        Surface(
                            color = CardWhite,
                            shape = CircleShape,
                            modifier = Modifier.border(2.dp, CardBorder, CircleShape),
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("student_id_close_icon"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.settings_close),
                                    tint = InkNavy,
                                )
                            }
                        }
                    }
                }

                // Live Student ID Card Preview
                val previewName = nameInput.trim().ifEmpty { stringResource(R.string.student_id_default_name) }
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.8.dp, InkNavy, RoundedCornerShape(20.dp))
                        .testTag("student_id_preview_card"),
                ) {
                    Column {
                        // Top school banner stripe
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HeroBlue)
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.student_id_school_label),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = CardWhite,
                            )
                            Surface(
                                color = BurstGold,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.2.dp, InkNavy, RoundedCornerShape(50)),
                            ) {
                                Text(
                                    text = stringResource(R.string.student_id_card_title),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    color = InkNavy,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
                                )
                            }
                        }
                        // Card body
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(SoftGold, RoundedCornerShape(14.dp))
                                    .border(2.dp, BurstGoldDark, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                NeruCatSprite(
                                    contentDescription = stringResource(R.string.cd_hero_cat),
                                    accessory = state.equippedAccessory,
                                    modifier = Modifier.size(64.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.student_id_no_format, state.studentNumber),
                                    fontFamily = ArcadeNumberFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = InkMuted,
                                )
                                Text(
                                    text = previewName,
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = InkNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Surface(
                                    color = state.equippedTitle.badgeBg,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(1.4.dp, state.equippedTitle.badgeBorder, RoundedCornerShape(50)),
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
                                            fontSize = 10.5.sp,
                                            color = InkNavy,
                                            maxLines = 1,
                                        )
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = BurstGoldDark,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = "${state.totalTableStars}/27",
                                            fontFamily = ArcadeNumberFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            color = BurstOrangeDark,
                                        )
                                    }
                                    Surface(
                                        color = SoftMint,
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Text(
                                            text = "スタンプ ${state.stampTotal}",
                                            fontFamily = RoundedJapaneseFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = MintGreenDark,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Name Input Field
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { raw ->
                        nameInput = raw.take(10)
                        if (showError && raw.trim().isNotEmpty()) showError = false
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.student_id_name_label),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.student_id_name_placeholder),
                            fontFamily = RoundedJapaneseFontFamily,
                        )
                    },
                    supportingText = {
                        Text(
                            text = stringResource(
                                if (showError) R.string.student_id_name_required else R.string.student_id_name_hint,
                            ),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (showError) CoralRedDark else InkMuted,
                        )
                    },
                    isError = showError,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { trySave() }),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HeroBlueDark,
                        unfocusedBorderColor = CardBorder,
                        errorBorderColor = CoralRed,
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        focusedTextColor = InkNavy,
                        unfocusedTextColor = InkNavy,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_id_name_input"),
                )

                ChunkyArcadeButton(
                    onClick = trySave,
                    topColor = MintGreen,
                    lipColor = MintGreenDark,
                    cornerRadius = 18.dp,
                    lipDepth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("student_id_save_button"),
                ) {
                    Text(
                        text = stringResource(
                            if (isFirstLaunch) R.string.student_id_create_button else R.string.student_id_save_button,
                        ),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = CardWhite,
                    )
                }
            }
        }
    }
}
