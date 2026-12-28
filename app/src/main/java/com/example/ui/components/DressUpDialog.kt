package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.AppEntitlements
import com.example.game.GameUiState
import com.example.game.NeruAccessory
import com.example.game.NeruTitle
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleDark
import com.example.ui.theme.BurstGold
import com.example.ui.theme.BurstGoldDark
import com.example.ui.theme.BurstOrangeDark
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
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
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftMint

/**
 * Playful arcade modal for previewing and equipping unlockable accessories and titles ("しょうごう").
 */
@Composable
fun DressUpDialog(
    state: GameUiState,
    onDismiss: () -> Unit,
    onSelectAccessory: (NeruAccessory) -> Unit,
    onSelectTitle: (NeruTitle) -> Unit,
    onRequestUpgrade: () -> Unit = {},
) {
    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = accessory, 1 = title
    val unlockedAccessories = NeruAccessory.entries.count {
        AppEntitlements.isAccessoryIncluded(it, state.hasFullAccess) && it.isUnlocked(state)
    }
    val unlockedTitles = NeruTitle.entries.count {
        AppEntitlements.isTitleIncluded(it, state.hasFullAccess) && it.isUnlocked(state)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = DeckCream,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .widthIn(max = 440.dp)
                .border(3.dp, InkNavy, RoundedCornerShape(28.dp))
                .testTag("dressup_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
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
                                .background(SoftLavender, CircleShape)
                                .border(2.dp, BerryPurpleDark, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = BerryPurpleDark,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.dressup_title),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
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
                            modifier = Modifier.testTag("dressup_close_icon"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.dressup_close),
                                tint = InkNavy,
                            )
                        }
                    }
                }

                // Live Preview Stage
                Surface(
                    color = SoftGold,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.5.dp, BurstGoldDark, RoundedCornerShape(22.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NeruCatSprite(
                            contentDescription = stringResource(R.string.cd_hero_cat),
                            accessory = state.equippedAccessory,
                            modifier = Modifier
                                .size(104.dp)
                                .testTag("dressup_preview_cat"),
                        )
                        Surface(
                            color = state.equippedTitle.badgeBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(2.dp, state.equippedTitle.badgeBorder, RoundedCornerShape(50)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = state.equippedTitle.badgeBorder,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = state.equippedTitle.label,
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = InkNavy,
                                )
                            }
                        }
                    }
                }

                // Segmented Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DressUpTabButton(
                        label = stringResource(R.string.dressup_tab_accessory),
                        countText = stringResource(
                            R.string.dressup_unlocked_format,
                            unlockedAccessories,
                            NeruAccessory.entries.size,
                        ),
                        selected = activeTab == 0,
                        selectedColor = BerryPurple,
                        selectedLip = BerryPurpleDark,
                        onClick = { activeTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dressup_tab_accessory"),
                    )
                    DressUpTabButton(
                        label = stringResource(R.string.dressup_tab_title),
                        countText = stringResource(
                            R.string.dressup_unlocked_format,
                            unlockedTitles,
                            NeruTitle.entries.size,
                        ),
                        selected = activeTab == 1,
                        selectedColor = HeroBlue,
                        selectedLip = HeroBlueDark,
                        onClick = { activeTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dressup_tab_title"),
                    )
                }

                if (activeTab == 0) {
                    // Accessory Grid (2 columns)
                    val items = NeruAccessory.entries
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowItems.forEach { acc ->
                                    val inPack = AppEntitlements.isAccessoryIncluded(acc, state.hasFullAccess)
                                    val unlocked = inPack && acc.isUnlocked(state)
                                    val equipped = state.equippedAccessory == acc
                                    AccessoryOptionCard(
                                        accessory = acc,
                                        unlocked = unlocked,
                                        equipped = equipped,
                                        packLocked = !inPack,
                                        onClick = {
                                            when {
                                                !inPack -> {
                                                    onDismiss()
                                                    onRequestUpgrade()
                                                }
                                                unlocked -> onSelectAccessory(acc)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("accessory_card_${acc.id.lowercase()}"),
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    // Titles List
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NeruTitle.entries.forEach { title ->
                            val inPack = AppEntitlements.isTitleIncluded(title, state.hasFullAccess)
                            val unlocked = inPack && title.isUnlocked(state)
                            val equipped = state.equippedTitle == title
                            TitleOptionRow(
                                title = title,
                                unlocked = unlocked,
                                equipped = equipped,
                                packLocked = !inPack,
                                onClick = {
                                    when {
                                        !inPack -> {
                                            onDismiss()
                                            onRequestUpgrade()
                                        }
                                        unlocked -> onSelectTitle(title)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("title_card_${title.id.lowercase()}"),
                            )
                        }
                    }
                }

                ChunkyArcadeButton(
                    onClick = onDismiss,
                    topColor = HeroBlue,
                    lipColor = HeroBlueDark,
                    cornerRadius = 18.dp,
                    lipDepth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("dressup_done_button"),
                ) {
                    Text(
                        text = stringResource(R.string.dressup_close),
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
private fun DressUpTabButton(
    label: String,
    countText: String,
    selected: Boolean,
    selectedColor: Color,
    selectedLip: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChunkyArcadeButton(
        onClick = onClick,
        topColor = if (selected) selectedColor else GaugeTrack,
        lipColor = if (selected) selectedLip else CardBorder,
        cornerRadius = 16.dp,
        lipDepth = 3.dp,
        modifier = modifier.height(50.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
                color = if (selected) CardWhite else InkNavy,
                maxLines = 1,
            )
            Text(
                text = countText,
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = if (selected) CardWhite.copy(alpha = 0.9f) else InkMuted,
            )
        }
    }
}

@Composable
private fun AccessoryOptionCard(
    accessory: NeruAccessory,
    unlocked: Boolean,
    equipped: Boolean,
    packLocked: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        equipped -> SoftMint
        unlocked -> CardWhite
        else -> GaugeTrack.copy(alpha = 0.72f)
    }
    val borderColor = when {
        equipped -> MintGreenDark
        unlocked -> CardBorder
        else -> CardBorder.copy(alpha = 0.7f)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .heightIn(min = 104.dp)
            .border(if (equipped) 2.5.dp else 1.8.dp, borderColor, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = unlocked || packLocked, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier.size(54.dp),
                contentAlignment = Alignment.Center,
            ) {
                NeruCatSprite(
                    contentDescription = accessory.label,
                    accessory = accessory,
                    modifier = Modifier
                        .size(52.dp)
                        .alpha(if (unlocked) 1f else 0.35f),
                )
                if (!unlocked) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(CardWhite.copy(alpha = 0.92f), CircleShape)
                            .border(1.5.dp, InkMuted, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = stringResource(R.string.dressup_locked),
                            tint = InkMuted,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
            Text(
                text = accessory.label,
                fontFamily = RoundedJapaneseFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                color = if (unlocked) InkNavy else InkMuted,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (equipped) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MintGreenDark,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = stringResource(R.string.dressup_equipped),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                        color = MintGreenDark,
                    )
                }
            } else {
                Text(
                    text = if (packLocked) stringResource(R.string.unlock_pack_title) else accessory.conditionText,
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    color = if (unlocked) BurstOrangeDark else InkMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 11.sp,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun TitleOptionRow(
    title: NeruTitle,
    unlocked: Boolean,
    equipped: Boolean,
    packLocked: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        equipped -> SoftMint
        unlocked -> CardWhite
        else -> GaugeTrack.copy(alpha = 0.72f)
    }
    val borderColor = when {
        equipped -> MintGreenDark
        unlocked -> title.badgeBorder.copy(alpha = 0.55f)
        else -> CardBorder
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .heightIn(min = 56.dp)
            .border(if (equipped) 2.5.dp else 1.8.dp, borderColor, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = unlocked || packLocked, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(if (unlocked) title.badgeBg else GaugeTrack, CircleShape)
                        .border(1.5.dp, if (unlocked) title.badgeBorder else CardBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Rounded.WorkspacePremium else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (unlocked) title.badgeBorder else InkMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column {
                    Text(
                        text = title.label,
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = if (unlocked) InkNavy else InkMuted,
                    )
                    Text(
                        text = title.conditionText,
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = if (unlocked) InkMuted else InkMuted.copy(alpha = 0.8f),
                    )
                }
            }
            if (equipped) {
                Surface(
                    color = MintGreen,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.5.dp, MintGreenDark, RoundedCornerShape(50)),
                ) {
                    Text(
                        text = stringResource(R.string.dressup_equipped),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = CardWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            } else if (!unlocked) {
                Text(
                    text = if (packLocked) stringResource(R.string.unlock_pack_short_badge) else stringResource(R.string.dressup_locked),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = InkMuted,
                )
            }
        }
    }
}
