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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.ArcadeNumberFontFamily
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedDark
import com.example.ui.theme.DeckCream
import com.example.ui.theme.HeroBlue
import com.example.ui.theme.HeroBlueDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.RoundedJapaneseFontFamily
import com.example.ui.theme.SoftSky
import kotlin.random.Random

private data class GateQuestion(val prompt: String, val answer: Int)

private fun randomGateQuestion(): GateQuestion {
    val a = Random.nextInt(12, 20)
    val b = Random.nextInt(3, 7)
    return GateQuestion(prompt = "$a × $b = ?", answer = a * b)
}

/**
 * Play Families-policy-compliant parental gate displayed before opening the Full Unlock Pack sheet.
 */
@Composable
fun ParentalGateDialog(
    onPassed: () -> Unit,
    onDismiss: () -> Unit,
) {
    var question by remember { mutableStateOf(randomGateQuestion()) }
    var answerText by rememberSaveable { mutableStateOf("") }
    var showWrong by rememberSaveable { mutableStateOf(false) }

    val tryVerify: () -> Unit = {
        val parsed = answerText.trim().toIntOrNull()
        if (parsed == question.answer) {
            showWrong = false
            onPassed()
        } else {
            showWrong = true
            answerText = ""
            question = randomGateQuestion()
        }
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
                .padding(horizontal = 24.dp)
                .widthIn(max = 380.dp)
                .border(3.dp, InkNavy, RoundedCornerShape(28.dp))
                .testTag("parental_gate_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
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
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = HeroBlueDark,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.parental_gate_title),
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
                            modifier = Modifier.testTag("parental_gate_close"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.settings_close),
                                tint = InkNavy,
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.parental_gate_desc),
                    fontFamily = RoundedJapaneseFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                )

                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, CardBorder, RoundedCornerShape(18.dp)),
                ) {
                    Text(
                        text = question.prompt,
                        fontFamily = ArcadeNumberFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        color = InkNavy,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }

                OutlinedTextField(
                    value = answerText,
                    onValueChange = { raw ->
                        answerText = raw.filter(Char::isDigit).take(4)
                        if (showWrong) showWrong = false
                    },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.parental_gate_placeholder),
                            fontFamily = RoundedJapaneseFontFamily,
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { tryVerify() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HeroBlue,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        focusedTextColor = InkNavy,
                        unfocusedTextColor = InkNavy,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parental_gate_input"),
                )

                if (showWrong) {
                    Text(
                        text = stringResource(R.string.parental_gate_wrong),
                        fontFamily = RoundedJapaneseFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = CoralRedDark,
                    )
                }

                ChunkyArcadeButton(
                    onClick = tryVerify,
                    topColor = HeroBlue,
                    lipColor = HeroBlueDark,
                    cornerRadius = 16.dp,
                    lipDepth = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("parental_gate_submit"),
                ) {
                    Text(
                        text = stringResource(R.string.parental_gate_confirm),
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
