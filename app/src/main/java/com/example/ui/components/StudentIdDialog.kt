package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.GameUiState
import com.example.game.NeruAccessory
import com.example.game.NeruTitle
import com.example.game.StudentProfileStore
import com.example.game.StudentProfileSummary
import com.example.ui.theme.ArcadeNumberFontFamily
import com.example.ui.theme.BurstGold
import com.example.ui.theme.BurstGoldDark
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
import java.util.Locale

/**
 * First-launch setup, editable preview, and sibling profile switcher (up to 3 Student IDs per device).
 */
@Composable
fun StudentIdDialog(
    state: GameUiState,
    isFirstLaunch: Boolean,
    onSaveName: (String) -> Unit,
    onSwitchProfile: (String) -> Unit = {},
    onCreateProfile: (String) -> Unit = {},
    onDeleteProfile: (String) -> Unit = {},
    onDismiss: () -> Unit,
) {
    var isAddingNew by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var nameInput by rememberSaveable(state.activeProfileId, state.playerName, isAddingNew) {
        mutableStateOf(if (isAddingNew) "" else state.playerName)
    }
    var showError by rememberSaveable(isAddingNew) { mutableStateOf(false) }

    val nextStudentNo = rememberNextStudentNumber(state.profiles)
    val previewNumber = if (isAddingNew) nextStudentNo else state.studentNumber
    val previewAccessory = if (isAddingNew) NeruAccessory.NONE else state.equippedAccessory
    val previewTitle = if (isAddingNew) NeruTitle.BEGINNER else state.equippedTitle
    val previewStars = if (isAddingNew) 0 else state.totalTableStars
    val previewStamps = if (isAddingNew) 0 else state.stampTotal
    val canAddMore = state.profiles.size < StudentProfileStore.MAX_PROFILES
    val canDelete = !isFirstLaunch && !isAddingNew && state.profiles.size > 1

    val trySave: () -> Unit = {
        val cleaned = nameInput.trim().take(10)
        if (cleaned.isEmpty()) {
            showError = true
        } else {
            showError = false
            if (isAddingNew) {
                onCreateProfile(cleaned)
                isAddingNew = false
            } else {
                onSaveName(cleaned)
            }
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
                .padding(horizontal = 18.dp)
                .widthIn(max = 430.dp)
                .border(3.dp, InkNavy, RoundedCornerShape(28.dp))
                .testTag("student_id_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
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
                                when {
                                    isFirstLaunch -> R.string.student_id_setup_heading
                                    isAddingNew -> R.string.student_id_add_heading
                                    else -> R.string.student_id_edit_heading
                                },
                            ),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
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

                // Sibling Switcher Section (up to 3 profiles)
                if (!isFirstLaunch && !isAddingNew && state.profiles.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.student_id_switch_heading,
                                    state.profiles.size,
                                    StudentProfileStore.MAX_PROFILES,
                                ),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = HeroBlueDark,
                            )
                            if (canAddMore) {
                                Surface(
                                    color = SoftMint,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .border(1.8.dp, MintGreenDark, RoundedCornerShape(50))
                                        .clickable {
                                            confirmDelete = false
                                            showError = false
                                            isAddingNew = true
                                        }
                                        .testTag("student_id_add_button"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = MintGreenDark,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = stringResource(R.string.student_id_add_button)
                                                .removePrefix("＋ ")
                                                .removePrefix("+ "),
                                            fontFamily = RoundedJapaneseFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp,
                                            color = MintGreenDark,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            state.profiles.forEach { profile ->
                                val isActive = profile.id == state.activeProfileId
                                SiblingProfileChip(
                                    profile = profile,
                                    isActive = isActive,
                                    onClick = {
                                        confirmDelete = false
                                        showError = false
                                        if (!isActive) {
                                            onSwitchProfile(profile.id)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("student_profile_chip_${profile.studentNumber}"),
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isAddingNew) MintGreenDark else HeroBlue)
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .background(SoftGold, RoundedCornerShape(14.dp))
                                    .border(2.dp, BurstGoldDark, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                NeruCatSprite(
                                    contentDescription = stringResource(R.string.cd_hero_cat),
                                    accessory = previewAccessory,
                                    modifier = Modifier.size(62.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.student_id_no_format, previewNumber),
                                    fontFamily = ArcadeNumberFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = InkMuted,
                                )
                                Text(
                                    text = previewName,
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp,
                                    color = InkNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Surface(
                                    color = previewTitle.badgeBg,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(1.4.dp, previewTitle.badgeBorder, RoundedCornerShape(50)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WorkspacePremium,
                                            contentDescription = null,
                                            tint = previewTitle.badgeBorder,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = previewTitle.label,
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
                                            text = "$previewStars/27",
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
                                            text = "スタンプ $previewStamps",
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

                // Primary Save / Create Button
                ChunkyArcadeButton(
                    onClick = trySave,
                    topColor = if (isAddingNew) HeroBlue else MintGreen,
                    lipColor = if (isAddingNew) HeroBlueDark else MintGreenDark,
                    cornerRadius = 18.dp,
                    lipDepth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("student_id_save_button"),
                ) {
                    Text(
                        text = stringResource(
                            when {
                                isFirstLaunch -> R.string.student_id_create_button
                                isAddingNew -> R.string.student_id_create_new_button
                                else -> R.string.student_id_save_button
                            },
                        ),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = CardWhite,
                        maxLines = 1,
                    )
                }

                // Back button when adding a new profile
                if (isAddingNew) {
                    ChunkyArcadeButton(
                        onClick = {
                            showError = false
                            isAddingNew = false
                        },
                        topColor = GaugeTrack,
                        lipColor = CardBorder,
                        cornerRadius = 16.dp,
                        lipDepth = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("student_id_back_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.student_id_back_button),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = InkNavy,
                        )
                    }
                }

                // Safe 2-step delete confirmation when >1 profile exists
                if (canDelete) {
                    if (!confirmDelete) {
                        Surface(
                            onClick = { confirmDelete = true },
                            color = CardWhite,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .border(1.5.dp, CoralRed.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                .testTag("student_id_delete_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = CoralRedDark,
                                    modifier = Modifier.size(17.dp),
                                )
                                Text(
                                    text = stringResource(R.string.student_id_delete_button),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = CoralRedDark,
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = SoftPeach,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, CoralRed, RoundedCornerShape(16.dp))
                                .testTag("student_id_delete_confirm_box"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = stringResource(R.string.student_id_delete_confirm_title),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = CoralRedDark,
                                )
                                Text(
                                    text = stringResource(R.string.student_id_delete_confirm_body, state.playerName),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = InkNavy,
                                    textAlign = TextAlign.Center,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ChunkyArcadeButton(
                                        onClick = { confirmDelete = false },
                                        topColor = GaugeTrack,
                                        lipColor = CardBorder,
                                        cornerRadius = 14.dp,
                                        lipDepth = 3.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("student_id_delete_cancel"),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.student_id_delete_confirm_no),
                                            fontFamily = RoundedJapaneseFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = InkNavy,
                                        )
                                    }
                                    ChunkyArcadeButton(
                                        onClick = {
                                            confirmDelete = false
                                            onDeleteProfile(state.activeProfileId)
                                        },
                                        topColor = CoralRed,
                                        lipColor = CoralRedDark,
                                        cornerRadius = 14.dp,
                                        lipDepth = 3.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("student_id_delete_confirm_yes"),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.student_id_delete_confirm_yes),
                                            fontFamily = RoundedJapaneseFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = CardWhite,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Helpful max-3-profile note
                Text(
                    text = stringResource(R.string.student_id_max_note),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun SiblingProfileChip(
    profile: StudentProfileSummary,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = if (isActive) SoftSky else CardWhite,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(
                width = if (isActive) 2.5.dp else 1.6.dp,
                color = if (isActive) HeroBlueDark else CardBorder,
                shape = RoundedCornerShape(16.dp),
            ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(if (isActive) SoftGold else GaugeTrack, RoundedCornerShape(10.dp))
                        .border(1.4.dp, if (isActive) BurstGoldDark else CardBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    NeruCatSprite(
                        contentDescription = null,
                        accessory = profile.equippedAccessory,
                        modifier = Modifier.size(34.dp),
                    )
                }
                if (isActive) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = HeroBlueDark,
                        modifier = Modifier
                            .size(14.dp)
                            .background(CardWhite, CircleShape),
                    )
                }
            }
            Text(
                text = profile.name,
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                color = InkNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "No.${profile.studentNumber}",
                    fontFamily = ArcadeNumberFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.5.sp,
                    color = InkMuted,
                    maxLines = 1,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = BurstGoldDark,
                    modifier = Modifier.size(10.dp),
                )
                Text(
                    text = "${profile.totalStars}",
                    fontFamily = ArcadeNumberFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    color = BurstOrangeDark,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun rememberNextStudentNumber(existing: List<StudentProfileSummary>): String {
    val used = existing.mapNotNull { it.studentNumber.toIntOrNull() }.toSet()
    var candidate = (used.maxOrNull() ?: 0) + 1
    if (candidate <= 0 || candidate > 9999) {
        candidate = (1..9999).firstOrNull { it !in used } ?: 1
    }
    return String.format(Locale.US, "%04d", candidate)
}
