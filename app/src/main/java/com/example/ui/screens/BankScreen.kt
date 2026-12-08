package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MthChapter
import com.example.model.MthQuestion
import com.example.model.QuestionRecord
import com.example.ui.theme.LocalStudyColors

enum class BankViewKind {
    WRONG,
    DOUBT,
    ALL
}

@Composable
fun BankScreen(
    kind: BankViewKind,
    questions: List<MthQuestion>,
    recordsById: Map<String, QuestionRecord>,
    onStartReviewFromBeginning: () -> Unit,
    onOpenQuestion: (MthQuestion) -> Unit,
    onRemoveFromWrong: (String) -> Unit,
    onUnflag: (String) -> Unit,
    onBack: () -> Unit
) {
    val studyColors = LocalStudyColors.current
    var selectedChapter by remember { mutableStateOf<MthChapter?>(null) }
    var onlySampleTf by remember { mutableStateOf(false) }

    val filteredQuestions = remember(questions, selectedChapter, onlySampleTf) {
        questions.filter { q ->
            (selectedChapter == null || q.chapter == selectedChapter) &&
                (!onlySampleTf || q.isSampleExpansion)
        }
    }

    val title = when (kind) {
        BankViewKind.WRONG -> stringResource(R.string.bank_wrong_title)
        BankViewKind.DOUBT -> stringResource(R.string.bank_doubt_title)
        BankViewKind.ALL -> stringResource(R.string.bank_all_title)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("bank_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Text(
                        text = "$title (${questions.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (questions.isNotEmpty() && kind != BankViewKind.ALL) {
                    Button(
                        onClick = onStartReviewFromBeginning,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("start_bank_practice_button"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.bank_start_review),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Chapter Filter Bar
            Row(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedChapter == null && !onlySampleTf,
                    onClick = {
                        selectedChapter = null
                        onlySampleTf = false
                    },
                    label = { Text(text = stringResource(R.string.bank_filter_all)) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                FilterChip(
                    selected = onlySampleTf,
                    onClick = { onlySampleTf = !onlySampleTf },
                    label = { Text(text = stringResource(R.string.bank_filter_sample_tf)) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                MthChapter.entries.sortedBy { it.order }.forEach { ch ->
                    FilterChip(
                        selected = selectedChapter == ch,
                        onClick = { selectedChapter = if (selectedChapter == ch) null else ch },
                        label = { Text(text = ch.code) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            if (filteredQuestions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (kind == BankViewKind.DOUBT) Icons.Filled.Flag else Icons.Filled.CheckCircleOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = when (kind) {
                                BankViewKind.WRONG -> stringResource(R.string.bank_empty_wrong)
                                BankViewKind.DOUBT -> stringResource(R.string.bank_empty_doubt)
                                BankViewKind.ALL -> "该章节暂无匹配题目"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = filteredQuestions,
                        key = { it.id }
                    ) { question ->
                        val record = recordsById[question.id]
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenQuestion(question) }
                                .testTag("bank_item_${question.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "#${question.sequenceNumber} · ${question.chapter.code}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        if (question.isSampleExpansion) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = studyColors.conceptContainer
                                            ) {
                                                Text(
                                                    text = "Sample判断",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = studyColors.concept,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        if (record != null && record.wrongCount > 0L) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = studyColors.wrongContainer
                                            ) {
                                                Text(
                                                    text = "错 ${record.wrongCount} 次",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = studyColors.wrong,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        if (record?.flagged == true) {
                                            Icon(
                                                imageVector = Icons.Filled.Flag,
                                                contentDescription = null,
                                                tint = studyColors.doubt,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    when (kind) {
                                        BankViewKind.WRONG -> {
                                            TextButton(
                                                onClick = { onRemoveFromWrong(question.id) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = stringResource(R.string.bank_remove_wrong),
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }

                                        BankViewKind.DOUBT -> {
                                            TextButton(
                                                onClick = { onUnflag(question.id) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.bank_unflag),
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }

                                        BankViewKind.ALL -> {
                                            val statusText = when {
                                                record == null || record.selectedIndex < 0L -> "未作答"
                                                record.correct -> "已答对"
                                                else -> "待复盘"
                                            }
                                            val statusColor = when {
                                                record == null || record.selectedIndex < 0L -> MaterialTheme.colorScheme.onSurfaceVariant
                                                record.correct -> studyColors.correct
                                                else -> studyColors.wrong
                                            }
                                            Text(
                                                text = statusText,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = statusColor,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = question.promptEn,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "考点：${question.keyConceptZh}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
