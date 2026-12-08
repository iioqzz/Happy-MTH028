package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.OfflineBankStatus
import com.example.model.MthChapter
import com.example.model.UiState
import com.example.ui.ChapterSummary
import com.example.ui.StudyDashboardData
import com.example.ui.theme.LocalStudyColors

@Composable
fun HomeScreen(
    uiState: UiState<StudyDashboardData>,
    isOfflineMode: Boolean,
    offlineStatus: OfflineBankStatus,
    actionMessage: String?,
    onClearActionMessage: () -> Unit,
    onContinuePractice: () -> Unit,
    onStartChapter: (MthChapter, Int) -> Unit,
    onOpenWrongBank: () -> Unit,
    onOpenDoubtBank: () -> Unit,
    onOpenAllQuestions: () -> Unit,
    onStartWrongReview: () -> Unit,
    onDownloadOfflineBank: () -> Unit,
    onResetProgressToStart: () -> Unit,
    onSignOut: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val studyColors = LocalStudyColors.current

    LaunchedEffect(actionMessage) {
        if (!actionMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(actionMessage)
            onClearActionMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Top Baicizhan sky-cobalt gradient backdrop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(studyColors.heroStart, MaterialTheme.colorScheme.background)
                        )
                    )
            )

            when (uiState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.home_loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier.widthIn(max = 480.dp),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = studyColors.wrong,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = uiState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = onSignOut,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(text = stringResource(R.string.home_sign_out))
                                }
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    HomeContent(
                        data = uiState.data,
                        isOfflineMode = isOfflineMode,
                        offlineStatus = offlineStatus,
                        onContinuePractice = onContinuePractice,
                        onStartChapter = onStartChapter,
                        onOpenWrongBank = onOpenWrongBank,
                        onOpenDoubtBank = onOpenDoubtBank,
                        onOpenAllQuestions = onOpenAllQuestions,
                        onStartWrongReview = onStartWrongReview,
                        onDownloadOfflineBank = onDownloadOfflineBank,
                        onResetProgressToStart = onResetProgressToStart,
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeContent(
    data: StudyDashboardData,
    isOfflineMode: Boolean,
    offlineStatus: OfflineBankStatus,
    onContinuePractice: () -> Unit,
    onStartChapter: (MthChapter, Int) -> Unit,
    onOpenWrongBank: () -> Unit,
    onOpenDoubtBank: () -> Unit,
    onOpenAllQuestions: () -> Unit,
    onStartWrongReview: () -> Unit,
    onDownloadOfflineBank: () -> Unit,
    onResetProgressToStart: () -> Unit,
    onSignOut: () -> Unit
) {
    val studyColors = LocalStudyColors.current
    val accuracyPercent = if (data.answeredCount > 0) {
        (data.correctCount * 100) / data.answeredCount
    } else 0
    val deckProgress = if (data.totalQuestions > 0) {
        data.answeredCount.toFloat() / data.totalQuestions.toFloat()
    } else 0f

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.home_greeting),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isOfflineMode) studyColors.doubtContainer else studyColors.correctContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isOfflineMode) Icons.Filled.CloudOff else Icons.Filled.CloudDone,
                                        contentDescription = null,
                                        tint = if (isOfflineMode) studyColors.doubt else studyColors.correct,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (isOfflineMode) {
                                            stringResource(R.string.offline_mode_badge)
                                        } else {
                                            stringResource(R.string.cloud_mode_badge)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isOfflineMode) studyColors.doubt else studyColors.correct
                                    )
                                }
                            }
                        }
                        Text(
                            text = stringResource(R.string.home_deck_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
                        )
                    }
                    if (isOfflineMode) {
                        TextButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("switch_to_login_button")
                        ) {
                            Text(
                                text = stringResource(R.string.home_switch_to_login),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = stringResource(R.string.cd_sign_out),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // Baicizhan-inspired Hero Deck Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Book cover badge (like Baicizhan IELTS deck cover)
                            Surface(
                                modifier = Modifier.size(width = 64.dp, height = 82.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "MTH\n028",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "核心题库",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.home_plan_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (data.resumeIndex > 0) {
                                        TextButton(
                                            onClick = onResetProgressToStart,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("reset_progress_button"),
                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.RestartAlt,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.home_reset_progress),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                LinearProgressIndicator(
                                    progress = { deckProgress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${data.answeredCount} / ${data.totalQuestions} 题",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "当前断点：第 ${data.resumeIndex + 1} 题",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Bold numeral stats columns matching Baicizhan home card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatNumeralColumn(
                                label = stringResource(R.string.home_stat_answered),
                                value = "${data.answeredCount}",
                                suffix = "/ ${data.totalQuestions}",
                                modifier = Modifier.weight(1f)
                            )
                            StatNumeralColumn(
                                label = stringResource(R.string.home_stat_accuracy),
                                value = "$accuracyPercent",
                                suffix = "%",
                                modifier = Modifier.weight(1f)
                            )
                            StatNumeralColumn(
                                label = stringResource(R.string.home_stat_wrong),
                                value = "${data.wrongQuestions.size}",
                                suffix = "题",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Dual CTA Buttons ("继续刷题" & "错题复习")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = onContinuePractice,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("continue_practice_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (data.answeredCount == 0 && data.resumeIndex == 0) {
                                        stringResource(R.string.home_btn_start)
                                    } else {
                                        stringResource(R.string.home_btn_continue)
                                    },
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            FilledTonalButton(
                                onClick = {
                                    if (data.wrongQuestions.isNotEmpty()) {
                                        onStartWrongReview()
                                    } else {
                                        onOpenWrongBank()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("review_wrong_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(
                                    text = "${stringResource(R.string.home_btn_review_wrong)} (${data.wrongQuestions.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 4-Tile Quick Navigation Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickTile(
                        icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                        label = stringResource(R.string.home_tile_chapters),
                        tint = MaterialTheme.colorScheme.primary,
                        badgeCount = 0,
                        testTag = "chapters_tile",
                        onClick = onContinuePractice,
                        modifier = Modifier.weight(1f)
                    )
                    QuickTile(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        label = stringResource(R.string.home_tile_wrong),
                        tint = studyColors.wrong,
                        badgeCount = data.wrongQuestions.size,
                        testTag = "wrong_bank_tile",
                        onClick = onOpenWrongBank,
                        modifier = Modifier.weight(1f)
                    )
                    QuickTile(
                        icon = Icons.Filled.Flag,
                        label = stringResource(R.string.home_tile_doubt),
                        tint = studyColors.doubt,
                        badgeCount = data.flaggedQuestions.size,
                        testTag = "doubt_bank_tile",
                        onClick = onOpenDoubtBank,
                        modifier = Modifier.weight(1f)
                    )
                    QuickTile(
                        icon = Icons.Filled.LibraryBooks,
                        label = stringResource(R.string.home_tile_all),
                        tint = studyColors.concept,
                        badgeCount = 0,
                        testTag = "all_questions_tile",
                        onClick = onOpenAllQuestions,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // One-tap Offline Question Bank Download Card
            item {
                OfflineDownloadCard(
                    totalQuestions = data.totalQuestions,
                    sampleExpansionCount = data.sampleExpansionCount,
                    status = offlineStatus,
                    onDownloadClick = onDownloadOfflineBank
                )
            }

            // Sequential Curriculum Chapters Header
            item {
                Text(
                    text = stringResource(R.string.home_chapters_header),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(
                items = data.chapterSummaries,
                key = { it.chapter.name }
            ) { summary ->
                ChapterSummaryCard(
                    summary = summary,
                    onClick = { onStartChapter(summary.chapter, summary.startIndex) }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatNumeralColumn(
    label: String,
    value: String,
    suffix: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = suffix,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    badgeCount: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BadgedBox(
                badge = {
                    if (badgeCount > 0) {
                        Badge(
                            containerColor = tint,
                            contentColor = Color.White
                        ) {
                            Text(text = if (badgeCount > 99) "99+" else "$badgeCount")
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChapterSummaryCard(
    summary: ChapterSummary,
    onClick: () -> Unit
) {
    val progress = if (summary.totalCount > 0) {
        summary.answeredCount.toFloat() / summary.totalCount.toFloat()
    } else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("chapter_card_${summary.chapter.order}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = summary.chapter.code,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "第 ${summary.startIndex + 1} 题起 · ${summary.answeredCount}/${summary.totalCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = summary.chapter.englishTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = summary.chapter.chineseTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )
        }
    }
}

@Composable
private fun OfflineDownloadCard(
    totalQuestions: Int,
    sampleExpansionCount: Int,
    status: OfflineBankStatus,
    onDownloadClick: () -> Unit
) {
    val studyColors = LocalStudyColors.current
    val ratioPct = if (totalQuestions > 0) (sampleExpansionCount * 100) / totalQuestions else 60

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (status.isDownloaded) Icons.Filled.DownloadDone else Icons.Filled.Download,
                        contentDescription = stringResource(R.string.cd_download_bank),
                        tint = if (status.isDownloaded) studyColors.correct else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.offline_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "新判断占比 $ratioPct%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = if (status.isDownloaded) {
                    "已离线保存至设备 · 共 ${status.questionCount} 题（含 $sampleExpansionCount 道 Sample 风格判断题）· ${status.fileSizeKb} KB"
                } else {
                    stringResource(R.string.offline_status_not_downloaded)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (status.isDownloaded) studyColors.correct else MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (status.isDownloaded) {
                OutlinedButton(
                    onClick = onDownloadClick,
                    enabled = !status.isDownloading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("download_offline_bank_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (status.isDownloading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.offline_btn_downloading))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.DownloadDone,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.offline_btn_update))
                    }
                }
            } else {
                Button(
                    onClick = onDownloadClick,
                    enabled = !status.isDownloading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("download_offline_bank_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (status.isDownloading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.offline_btn_downloading))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.offline_btn_download))
                    }
                }
            }
        }
    }
}

