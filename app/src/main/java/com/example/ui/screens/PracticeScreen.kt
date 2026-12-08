package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.bank.MthQuestionBank
import com.example.model.MthQuestion
import com.example.model.PracticeMode
import com.example.model.QuestionRecord
import com.example.model.QuestionType
import com.example.ui.PracticeSessionState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalStudyColors

@Composable
fun PracticeScreen(
    sessionState: PracticeSessionState,
    questionsById: Map<String, MthQuestion>,
    recordsById: Map<String, QuestionRecord>,
    actionMessage: String?,
    onClearActionMessage: () -> Unit,
    onSelectOption: (MthQuestion, Int) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onToggleFlag: (String, Boolean) -> Unit,
    onMarkWrongMastered: (String) -> Unit,
    onBack: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val studyColors = LocalStudyColors.current
    val scrollState = rememberScrollState()

    val currentQuestionId = sessionState.questionIds.getOrNull(sessionState.currentPos)
    val question = currentQuestionId?.let { questionsById[it] ?: MthQuestionBank.getById(it) }

    LaunchedEffect(actionMessage) {
        if (!actionMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(actionMessage)
            onClearActionMessage()
        }
    }

    LaunchedEffect(currentQuestionId) {
        scrollState.scrollTo(0)
    }

    if (question == null) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "当前题单已全部练习完毕",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(text = stringResource(R.string.practice_finish))
                    }
                }
            }
        }
        return
    }

    val record = recordsById[question.id]
    val isFlagged = record?.flagged == true
    val isInWrongBank = record?.inWrongBank == true && !sessionState.masteredInSession.contains(question.id)
    val selectedOption = sessionState.sessionAnswers[question.id]
    val isAnswered = selectedOption != null
    val isCorrect = selectedOption == question.correctIndex

    val modeLabel = when (sessionState.mode) {
        PracticeMode.SEQUENTIAL -> stringResource(R.string.practice_mode_seq)
        PracticeMode.WRONG_BANK -> stringResource(R.string.practice_mode_wrong)
        PracticeMode.DOUBT_BANK -> stringResource(R.string.practice_mode_doubt)
    }
    val totalInSession = sessionState.questionIds.size.coerceAtLeast(1)
    val posLabel = "${sessionState.currentPos + 1} / $totalInSession"
    val progressRatio = (sessionState.currentPos + 1).toFloat() / totalInSession.toFloat()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onPrev,
                            enabled = sessionState.currentPos > 0,
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("prev_question_button"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Text(text = stringResource(R.string.practice_prev))
                        }

                        OutlinedButton(
                            onClick = { onToggleFlag(question.id, isFlagged) },
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("bottom_flag_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isFlagged) studyColors.doubt else MaterialTheme.colorScheme.outline
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isFlagged) studyColors.doubtContainer else Color.Transparent,
                                contentColor = if (isFlagged) studyColors.doubt else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                                contentDescription = stringResource(R.string.cd_flag),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isFlagged) stringResource(R.string.practice_flagged)
                                else stringResource(R.string.practice_flag),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Button(
                            onClick = onNext,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("next_question_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (sessionState.currentPos >= sessionState.questionIds.lastIndex) {
                                    stringResource(R.string.practice_finish)
                                } else {
                                    stringResource(R.string.practice_next)
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar matching Baicizhan study card header
            Row(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("practice_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$modeLabel · $posLabel",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${question.chapter.code} ${question.chapter.chineseTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { onToggleFlag(question.id, isFlagged) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("flag_question_button")
                ) {
                    Icon(
                        imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                        contentDescription = stringResource(R.string.cd_flag),
                        tint = if (isFlagged) studyColors.doubt else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progressRatio.coerceIn(0f, 1f) },
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .height(4.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )

            // Main scrollable question + options + explanation body
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Metadata chips row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChipBadge(
                        text = "#${question.sequenceNumber} · ${question.type.labelEn}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                    ChipBadge(
                        text = question.sourceTag,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isInWrongBank) {
                        ChipBadge(
                            text = stringResource(R.string.practice_in_wrong_bank),
                            containerColor = studyColors.wrongContainer,
                            contentColor = studyColors.wrong
                        )
                    }
                }

                // English Question Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = question.promptEn,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                lineHeight = 26.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (!question.mathBlock.isNullOrBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = studyColors.mathSurface,
                                border = BorderStroke(1.dp, studyColors.cardBorder)
                            ) {
                                Text(
                                    text = question.mathBlock,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }

                // Answer Option Cards (Baicizhan clean stacked cards)
                question.optionsEn.forEachIndexed { index, optionText ->
                    val letter = when {
                        question.type == QuestionType.TRUE_FALSE && index == 0 -> "T"
                        question.type == QuestionType.TRUE_FALSE && index == 1 -> "F"
                        else -> ('A' + index).toString()
                    }
                    OptionCard(
                        letter = letter,
                        text = optionText,
                        isAnswered = isAnswered,
                        isSelected = selectedOption == index,
                        isCorrectChoice = index == question.correctIndex,
                        onClick = { onSelectOption(question, index) },
                        modifier = Modifier.testTag("option_card_$index")
                    )
                }

                // Baicizhan-style Chinese Explanation Card (revealed immediately on selection)
                AnimatedVisibility(
                    visible = isAnswered,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Result Status Banner
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCorrect) studyColors.correctContainer else studyColors.wrongContainer,
                            border = BorderStroke(
                                1.dp,
                                if (isCorrect) studyColors.correct else studyColors.wrong
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = if (isCorrect) studyColors.correct else studyColors.wrong,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isCorrect) {
                                        stringResource(R.string.practice_correct_banner)
                                    } else {
                                        stringResource(R.string.practice_wrong_banner)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isCorrect) studyColors.correct else studyColors.wrong
                                )
                            }
                        }

                        // Explanation Detail Card (Baicizhan dark-pill sections style)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SectionPill(label = stringResource(R.string.practice_concept_label))
                                Text(
                                    text = question.keyConceptZh,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                SectionPill(label = stringResource(R.string.practice_explanation_label))
                                Text(
                                    text = question.explanationZh,
                                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = studyColors.doubtContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lightbulb,
                                            contentDescription = null,
                                            tint = studyColors.doubt,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = stringResource(R.string.practice_pitfall_label),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = studyColors.doubt
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = question.commonPitfallZh,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                if (isCorrect && isInWrongBank) {
                                    OutlinedButton(
                                        onClick = { onMarkWrongMastered(question.id) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("master_wrong_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, studyColors.correct),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = studyColors.correct
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = stringResource(R.string.practice_mark_mastered))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun OptionCard(
    letter: String,
    text: String,
    isAnswered: Boolean,
    isSelected: Boolean,
    isCorrectChoice: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val containerColor = when {
        !isAnswered -> MaterialTheme.colorScheme.surface
        isCorrectChoice -> studyColors.correctContainer
        isSelected -> studyColors.wrongContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        !isAnswered -> studyColors.cardBorder
        isCorrectChoice -> studyColors.correct
        isSelected -> studyColors.wrong
        else -> studyColors.cardBorder
    }
    val badgeColor = when {
        !isAnswered -> MaterialTheme.colorScheme.primaryContainer
        isCorrectChoice -> studyColors.correct
        isSelected -> studyColors.wrong
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeTextColor = when {
        !isAnswered -> MaterialTheme.colorScheme.primary
        isCorrectChoice || isSelected -> Color.White
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = !isAnswered, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(width = if (isAnswered && (isCorrectChoice || isSelected)) 1.5.dp else 1.dp, color = borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isAnswered) 0.dp else 1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelLarge,
                    color = badgeTextColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (isAnswered && isCorrectChoice) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = studyColors.correct,
                    modifier = Modifier.size(20.dp)
                )
            } else if (isAnswered && isSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    tint = studyColors.wrong,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ChipBadge(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun SectionPill(label: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
