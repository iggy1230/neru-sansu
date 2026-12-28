package com.example.ui.components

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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.AppEntitlements
import com.example.game.CellMastery
import com.example.game.GameUiState
import com.example.game.KukuReadingTable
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
import kotlin.math.roundToInt

private val HeatmapLearningBg = Color(0xFFFEF08A)
private val HeatmapGoodBg = Color(0xFFBBF7D0)
private val HeatmapMasteredBg = Color(0xFF34D399)
private val HeatmapNeedsWorkBg = Color(0xFFFFCDD2)

private fun masteryBg(m: CellMastery): Color = when (m) {
    CellMastery.UNTRIED -> GaugeTrack
    CellMastery.NEEDS_WORK -> HeatmapNeedsWorkBg
    CellMastery.LEARNING -> HeatmapLearningBg
    CellMastery.GOOD -> HeatmapGoodBg
    CellMastery.MASTERED -> HeatmapMasteredBg
}

private fun masteryBorder(m: CellMastery): Color = when (m) {
    CellMastery.UNTRIED -> CardBorder
    CellMastery.NEEDS_WORK -> CoralRed
    CellMastery.LEARNING -> BurstGoldDark
    CellMastery.GOOD -> MintGreen
    CellMastery.MASTERED -> MintGreenDark
}

private fun masteryText(m: CellMastery): Color = when (m) {
    CellMastery.UNTRIED -> InkMuted.copy(alpha = 0.72f)
    CellMastery.NEEDS_WORK -> CoralRedDark
    CellMastery.LEARNING -> BurstOrangeDark
    CellMastery.GOOD -> MintGreenDark
    CellMastery.MASTERED -> CardWhite
}

/**
 * Interactive 9x9 multiplication mastery heatmap modal showing cumulative accuracy,
 * color-coded mastery tiers, per-cell detail card, and a quick-practice button per row.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KukuHeatmapDialog(
    state: GameUiState,
    onDismiss: () -> Unit,
    onPracticeTableClick: (Int) -> Unit,
    onRequestUpgrade: () -> Unit = {},
) {
    var selectedRow by rememberSaveable { mutableIntStateOf(2) }
    var selectedCol by rememberSaveable { mutableIntStateOf(3) }

    val masteryGrid = remember(state.cellStats, state.weakQuestions) {
        buildMap {
            for (r in 1..9) {
                for (c in 1..9) {
                    val key = "${r}x$c"
                    val isWeak = (state.weakQuestions[key] ?: 0) > 0
                    put(key, CellMastery.of(state.cellStats[key], isWeak))
                }
            }
        }
    }
    val masteredCount = masteryGrid.values.count { it == CellMastery.MASTERED }
    val goodCount = masteryGrid.values.count { it == CellMastery.GOOD }
    val weakCount = masteryGrid.values.count { it == CellMastery.NEEDS_WORK }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = DeckCream,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .widthIn(max = 460.dp)
                .border(3.dp, InkNavy, RoundedCornerShape(28.dp))
                .testTag("heatmap_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp),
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
                                .background(SoftSky, CircleShape)
                                .border(2.dp, HeroBlueDark, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridOn,
                                contentDescription = null,
                                tint = HeroBlueDark,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.heatmap_title),
                            fontFamily = RoundedJapaneseFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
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
                            modifier = Modifier.testTag("heatmap_close_icon"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.heatmap_close),
                                tint = InkNavy,
                            )
                        }
                    }
                }

                // Compact Summary Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SummaryChip(
                        text = stringResource(R.string.heatmap_mastered_format, masteredCount),
                        bg = SoftMint,
                        border = MintGreenDark,
                        textColor = MintGreenDark,
                        modifier = Modifier.weight(1f),
                    )
                    SummaryChip(
                        text = stringResource(R.string.heatmap_good_format, goodCount),
                        bg = SoftGold,
                        border = BurstGoldDark,
                        textColor = BurstOrangeDark,
                        modifier = Modifier.weight(1f),
                    )
                    SummaryChip(
                        text = stringResource(R.string.heatmap_weak_format, weakCount),
                        bg = SoftPeach,
                        border = CoralRed,
                        textColor = CoralRedDark,
                        modifier = Modifier.weight(1f),
                    )
                }

                // 9x9 Interactive Heatmap Card
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, CardBorder, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        // Top column labels (×, 1..9)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(0.75f)
                                    .aspectRatio(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "×",
                                    fontFamily = ArcadeNumberFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = HeroBlueDark,
                                )
                            }
                            for (c in 1..9) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = c.toString(),
                                        fontFamily = ArcadeNumberFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = if (c == selectedCol) HeroBlueDark else InkMuted,
                                    )
                                }
                            }
                        }

                        // 9 data rows
                        for (r in 1..9) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                // Row header
                                Box(
                                    modifier = Modifier
                                        .weight(0.75f)
                                        .aspectRatio(1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = r.toString(),
                                        fontFamily = ArcadeNumberFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = if (r == selectedRow) HeroBlueDark else InkMuted,
                                    )
                                }
                                // Cells 1..9
                                for (c in 1..9) {
                                    val key = "${r}x$c"
                                    val mastery = masteryGrid[key] ?: CellMastery.UNTRIED
                                    val isSelected = r == selectedRow && c == selectedCol
                                    val cellCd = stringResource(
                                        R.string.cd_heatmap_cell_format,
                                        r,
                                        c,
                                        r * c,
                                        mastery.label,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(masteryBg(mastery))
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) InkNavy else masteryBorder(mastery).copy(alpha = 0.55f),
                                                shape = RoundedCornerShape(6.dp),
                                            )
                                            .semantics { contentDescription = cellCd }
                                            .clickable {
                                                selectedRow = r
                                                selectedCol = c
                                            }
                                            .testTag("heatmap_cell_${r}x$c"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = (r * c).toString(),
                                            fontFamily = ArcadeNumberFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp,
                                            color = masteryText(mastery),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected Cell Detail Card
                val selKey = "${selectedRow}x$selectedCol"
                val selStat = state.cellStats[selKey]
                val selMastery = masteryGrid[selKey] ?: CellMastery.UNTRIED
                val selReading = if (state.showKukuReading) {
                    KukuReadingTable.readingFor(selectedRow, selectedCol)?.full
                } else {
                    null
                }
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, InkNavy, RoundedCornerShape(20.dp))
                        .testTag("heatmap_detail_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "$selectedRow × $selectedCol ＝ ${selectedRow * selectedCol}",
                                    fontFamily = ArcadeNumberFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = InkNavy,
                                )
                                if (selReading != null) {
                                    Text(
                                        text = selReading,
                                        fontFamily = RoundedJapaneseFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = BurstOrangeDark,
                                    )
                                }
                            }
                            Surface(
                                color = masteryBg(selMastery),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.8.dp, masteryBorder(selMastery), RoundedCornerShape(50)),
                            ) {
                                Text(
                                    text = selMastery.label,
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    color = masteryText(selMastery),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                )
                            }
                        }

                        if (selStat != null && selStat.total > 0) {
                            val pct = (selStat.accuracy * 100f).roundToInt()
                            Text(
                                text = stringResource(R.string.heatmap_detail_counts_format, selStat.correct, selStat.wrong) +
                                    stringResource(R.string.heatmap_detail_accuracy_format, pct),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = InkMuted,
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.heatmap_detail_untried),
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = InkMuted,
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        val isDanUnlocked = AppEntitlements.isTableUnlocked(selectedRow, state.hasFullAccess)
                        ChunkyArcadeButton(
                            onClick = {
                                onDismiss()
                                if (isDanUnlocked) {
                                    onPracticeTableClick(selectedRow)
                                } else {
                                    onRequestUpgrade()
                                }
                            },
                            topColor = if (isDanUnlocked) HeroBlue else GaugeTrack,
                            lipColor = if (isDanUnlocked) HeroBlueDark else CardBorder,
                            cornerRadius = 16.dp,
                            lipDepth = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("heatmap_practice_dan_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (isDanUnlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
                                    contentDescription = if (isDanUnlocked) null else stringResource(R.string.unlock_pack_locked_cd),
                                    tint = if (isDanUnlocked) CardWhite else InkMuted,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = stringResource(R.string.heatmap_practice_dan_format, selectedRow),
                                    fontFamily = RoundedJapaneseFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = if (isDanUnlocked) CardWhite else InkNavy,
                                )
                            }
                        }
                    }
                }

                // Legend Row
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    CellMastery.entries.forEach { m ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(masteryBg(m))
                                    .border(1.dp, masteryBorder(m), RoundedCornerShape(3.dp)),
                            )
                            Text(
                                text = m.label,
                                fontFamily = RoundedJapaneseFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = InkMuted,
                            )
                        }
                    }
                }

                // Close Button
                ChunkyArcadeButton(
                    onClick = onDismiss,
                    topColor = BurstGold,
                    lipColor = BurstGoldDark,
                    cornerRadius = 18.dp,
                    lipDepth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("heatmap_done_button"),
                ) {
                    Text(
                        text = stringResource(R.string.heatmap_close),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        color = InkNavy,
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryChip(
    text: String,
    bg: Color,
    border: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier.border(1.6.dp, border, RoundedCornerShape(50)),
    ) {
        Text(
            text = text,
            fontFamily = RoundedJapaneseFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.5.sp,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        )
    }
}
