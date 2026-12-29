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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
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
import com.example.game.GameUiState
import com.example.game.RankingEntry
import com.example.ui.theme.ArcadeNumberFontFamily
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
import com.example.ui.theme.RoundedJapaneseFontFamily
import com.example.ui.theme.SoftGold

private val MedalSilver = Color(0xFFCBD5E1)
private val MedalSilverDark = Color(0xFF475569)
private val MedalBronze = Color(0xFFFDBA74)
private val MedalBronzeDark = Color(0xFF9A3412)

/**
 * Playful arcade Top 10 device-local leaderboard modal with Score & Survival tabs.
 */
@Composable
fun RankingDialog(
    state: GameUiState,
    onDismiss: () -> Unit,
) {
    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Score, 1 = Survival
    val entries = if (activeTab == 0) state.scoreRankings else state.survivalRankings

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = DeckCream,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .widthIn(max = 440.dp)
                .border(3.dp, InkNavy, RoundedCornerShape(28.dp))
                .testTag("ranking_dialog"),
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
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = BurstOrangeDark,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.ranking_title),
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
                            modifier = Modifier.testTag("ranking_close_icon"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.ranking_close),
                                tint = InkNavy,
                            )
                        }
                    }
                }

                // Segmented Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChunkyArcadeButton(
                        onClick = { activeTab = 0 },
                        topColor = if (activeTab == 0) BurstOrange else GaugeTrack,
                        lipColor = if (activeTab == 0) BurstOrangeDark else CardBorder,
                        cornerRadius = 16.dp,
                        lipDepth = 3.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("ranking_tab_score"),
                    ) {
                        Text(
                            text = stringResource(R.string.ranking_tab_score),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = if (activeTab == 0) CardWhite else InkNavy,
                        )
                    }
                    ChunkyArcadeButton(
                        onClick = { activeTab = 1 },
                        topColor = if (activeTab == 1) CoralRed else GaugeTrack,
                        lipColor = if (activeTab == 1) CoralRedDark else CardBorder,
                        cornerRadius = 16.dp,
                        lipDepth = 3.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("ranking_tab_survival"),
                    ) {
                        Text(
                            text = stringResource(R.string.ranking_tab_survival),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = if (activeTab == 1) CardWhite else InkNavy,
                        )
                    }
                }

                if (entries.isEmpty()) {
                    Surface(
                        color = CardWhite,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, CardBorder, RoundedCornerShape(20.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 22.dp, horizontal = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            NeruCatSprite(
                                contentDescription = stringResource(R.string.cd_hero_cat),
                                accessory = state.equippedAccessory,
                                modifier = Modifier.size(72.dp),
                            )
                            Text(
                                text = stringResource(R.string.ranking_empty),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = InkMuted,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        entries.forEachIndexed { idx, entry ->
                            RankingEntryRow(
                                rank = idx + 1,
                                entry = entry,
                                isSurvivalTab = activeTab == 1,
                                isLatest = entry.id == state.latestRankingId,
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.ranking_note),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                )

                ChunkyArcadeButton(
                    onClick = onDismiss,
                    topColor = HeroBlue,
                    lipColor = HeroBlueDark,
                    cornerRadius = 18.dp,
                    lipDepth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ranking_done_button"),
                ) {
                    Text(
                        text = stringResource(R.string.ranking_close),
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
private fun RankingEntryRow(
    rank: Int,
    entry: RankingEntry,
    isSurvivalTab: Boolean,
    isLatest: Boolean,
) {
    val badgeBg = when (rank) {
        1 -> BurstGold
        2 -> MedalSilver
        3 -> MedalBronze
        else -> GaugeTrack
    }
    val badgeBorder = when (rank) {
        1 -> BurstGoldDark
        2 -> MedalSilverDark
        3 -> MedalBronzeDark
        else -> CardBorder
    }
    val badgeText = when (rank) {
        1 -> InkNavy
        2 -> MedalSilverDark
        3 -> MedalBronzeDark
        else -> InkMuted
    }
    Surface(
        color = if (isLatest) SoftGold else CardWhite,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isLatest) 2.2.dp else 1.5.dp,
                color = if (isLatest) BurstOrangeDark else CardBorder,
                shape = RoundedCornerShape(16.dp),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(badgeBg, CircleShape)
                    .border(1.8.dp, badgeBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = rank.toString(),
                    fontFamily = ArcadeNumberFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = badgeText,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = entry.name,
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = InkNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isLatest) {
                        Surface(
                            color = CoralRed,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = stringResource(R.string.ranking_latest_badge),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                color = CardWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
                Text(
                    text = buildString {
                        append(entry.tableLabel)
                        if (entry.difficultyLabel.isNotBlank()) {
                            append(" ・ ")
                            append(entry.difficultyLabel)
                        }
                        if (entry.dateLabel.isNotBlank()) {
                            append(" ・ ")
                            append(entry.dateLabel)
                        }
                    },
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = InkMuted,
                    maxLines = 1,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isSurvivalTab) "${entry.correctCount}もん" else entry.score.toString(),
                    fontFamily = if (isSurvivalTab) RoundedJapaneseFontFamily else ArcadeNumberFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isSurvivalTab) 15.sp else 17.sp,
                    color = InkNavy,
                )
                Text(
                    text = if (isSurvivalTab) "${entry.score}pt" else "${entry.correctCount}もん",
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    color = InkMuted,
                )
            }
        }
    }
}
