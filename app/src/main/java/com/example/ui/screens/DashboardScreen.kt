package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.firebase.CodeBookmark
import com.example.data.firebase.ExamGoal
import com.example.data.firebase.FeedbackCategory
import com.example.data.firebase.FeedbackReport
import com.example.data.firebase.FlashcardProgress
import com.example.data.firebase.MasteryLevel
import com.example.data.firebase.QuizAttempt
import com.example.data.firebase.UserProfile
import com.example.data.nec.NecCategory
import com.example.data.nec.NecFlashcardBank
import com.example.ui.components.TesterFeedbackDialog
import com.example.ui.theme.LocalNecColors
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DashboardScreen(
    profileState: UiState<UserProfile?>,
    attemptsState: UiState<List<QuizAttempt>>,
    flashcardState: UiState<List<FlashcardProgress>>,
    bookmarksState: UiState<List<CodeBookmark>>,
    categoryReadiness: Map<NecCategory, Int>,
    isDarkTheme: Boolean = true,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    userEmail: String? = null,
    feedbackReports: List<FeedbackReport> = emptyList(),
    submittingFeedback: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onSelectThemeMode: (ThemeMode) -> Unit = {},
    onSubmitFeedback: (
        FeedbackCategory,
        String,
        String,
        String,
        String,
        String,
        String?,
        () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onStartTimedExam: () -> Unit,
    onDrillCategory: (NecCategory) -> Unit,
    onOpenCodeDatabase: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onUpdatePreferences: (String, ExamGoal, String, Int) -> Unit,
    onSignOut: () -> Unit,
    deletingAccount: Boolean = false,
    onDeleteAccount: () -> Unit = {}
) {
    val profile = (profileState as? UiState.Success)?.data
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val flashcards = (flashcardState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val necColors = LocalNecColors.current

    var showPrefsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }

    val masteredCardsCount = flashcards.count { it.parsedMastery == MasteryLevel.MASTERED }
    val totalCardsCount = NecFlashcardBank.allCards.size
    val overallReadiness = remember(categoryReadiness, attempts, masteredCardsCount) {
        val domainAvg = if (categoryReadiness.isNotEmpty()) {
            categoryReadiness.values.average().toInt()
        } else 0
        if (attempts.isEmpty() && masteredCardsCount == 0) 0 else domainAvg
    }
    val targetScore = (profile?.targetScorePercent ?: 80L).toInt()

    val errorBanner = listOfNotNull(
        (profileState as? UiState.Error)?.message,
        (attemptsState as? UiState.Error)?.message,
        (flashcardState as? UiState.Error)?.message
    ).firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = profile?.displayName?.let { "Welcome, $it" } ?: "NEC Exam Prep",
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(
                                if (isDarkTheme) R.string.theme_toggle_to_light else R.string.theme_toggle_to_dark
                            )
                        )
                    }
                    IconButton(
                        onClick = { showFeedbackDialog = true },
                        modifier = Modifier.testTag("open_feedback_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BugReport,
                            contentDescription = stringResource(R.string.feedback_button_desc)
                        )
                    }
                    IconButton(
                        onClick = { showAboutDialog = true },
                        modifier = Modifier.testTag("about_privacy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = stringResource(R.string.about_content_desc)
                        )
                    }
                    IconButton(
                        onClick = { showPrefsDialog = true },
                        modifier = Modifier.testTag("edit_exam_goal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Edit exam goal, NEC edition, and theme"
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out"
                        )
                    }
                }
            }
        }

        if (errorBanner != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorBanner,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Readiness Hero Gauge Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        ReadinessArcGauge(
                            scorePercent = overallReadiness,
                            targetPercent = targetScore,
                            modifier = Modifier.size(116.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${profile?.parsedGoal?.label ?: "Journeyman Exam"} • ${profile?.necEdition ?: "2023"} NEC",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = when {
                                    overallReadiness >= targetScore -> "Exam Ready! Keep Sharpening"
                                    overallReadiness >= 50 -> "Building Momentum"
                                    else -> "Start Your First Study Drill"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Target passing score: $targetScore% • ${profile?.totalQuestionsAnswered ?: 0} questions logged",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStartTimedExam,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("start_mock_exam_button")
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("10-Q Mock Exam", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenAiTutor,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dashboard_ai_tutor_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Tutor", maxLines = 1)
                        }
                    }
                }
            }
        }

        // KPI Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    icon = Icons.Rounded.CheckCircle,
                    value = "${profile?.overallAccuracyPercent ?: 0}%",
                    label = "Accuracy",
                    accent = necColors.masteryGreen,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Rounded.Style,
                    value = "$masteredCardsCount/$totalCardsCount",
                    label = "Cards Mastered",
                    accent = necColors.mikeHoltAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Rounded.Bookmark,
                    value = "${bookmarks.size}",
                    label = "Saved Codes",
                    accent = necColors.tomHenryAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // NEC Domain Mastery Breakdown
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NEC Domain Mastery",
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = onOpenCodeDatabase) {
                    Text("Code DB")
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }

        items(NecCategory.entries, key = { it.name }) { category ->
            val pct = categoryReadiness[category] ?: 0
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDrillCategory(category) }
                    .testTag("domain_card_${category.name.lowercase()}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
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
                                    text = category.shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = category.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (pct >= targetScore) necColors.masteryGreen else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Drill ${category.displayName}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { pct / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = when {
                            pct >= targetScore -> necColors.masteryGreen
                            pct >= 40 -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.secondary
                        },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Recent Quiz Attempts Section
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Recent Quiz History",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (attemptsState is UiState.Loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }
        } else if (attempts.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No quizzes completed yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Take a 10-question mock exam or tap any NEC domain above to start tracking your readiness.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(attempts.take(6), key = { it.id }) { attempt ->
                val dateLabel = remember(attempt.createdAt) {
                    attempt.createdAt?.toDate()?.let {
                        SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()).format(it)
                    } ?: "Just now"
                }
                val passed = attempt.scorePercent >= targetScore
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = attempt.category,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${attempt.parsedMode.label} • ${attempt.correctCount}/${attempt.totalQuestions} correct • $dateLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (passed) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${attempt.scorePercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (passed) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Beta Tester Bug Report & Dev Contact Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showFeedbackDialog = true }
                    .testTag("dashboard_tester_feedback_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BugReport,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Beta Tester Bug & Contact Form",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Report issues, NEC corrections, or ideas directly to the dev team (${feedbackReports.size} sent).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showFeedbackDialog) {
        TesterFeedbackDialog(
            initialEmail = userEmail,
            previousReports = feedbackReports,
            isSubmitting = submittingFeedback,
            onDismiss = { showFeedbackDialog = false },
            onSubmit = { category, subject, message, screenContext, appVersion, deviceInfo, contactEmail ->
                onSubmitFeedback(
                    category,
                    subject,
                    message,
                    screenContext,
                    appVersion,
                    deviceInfo,
                    contactEmail
                ) {
                    showFeedbackDialog = false
                }
            }
        )
    }

    if (showPrefsDialog) {
        ExamGoalDialog(
            initialName = profile?.displayName ?: "Electrician",
            initialGoal = profile?.parsedGoal ?: ExamGoal.JOURNEYMAN,
            initialEdition = profile?.necEdition ?: "2023",
            initialTarget = targetScore,
            initialThemeMode = themeMode,
            onDismiss = { showPrefsDialog = false },
            onSave = { name, goal, edition, target, chosenTheme ->
                showPrefsDialog = false
                onSelectThemeMode(chosenTheme)
                onUpdatePreferences(name, goal, edition, target)
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { if (!deletingAccount) showAboutDialog = false },
            title = { Text(stringResource(R.string.about_privacy_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${stringResource(R.string.app_name)} v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.educational_disclaimer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    Text(
                        text = "Privacy & Synced Data",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = stringResource(R.string.privacy_summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    OutlinedButton(
                        onClick = {
                            showAboutDialog = false
                            showDeleteConfirmDialog = true
                        },
                        enabled = !deletingAccount,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_delete_account_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteForever,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.delete_account_label))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showAboutDialog = false },
                    enabled = !deletingAccount
                ) {
                    Text("Close")
                }
            }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { if (!deletingAccount) showDeleteConfirmDialog = false },
            title = { Text(stringResource(R.string.delete_account_confirm_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.delete_account_confirm_body),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (deletingAccount) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(
                                text = "Deleting cloud study data and account...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAccount()
                    },
                    enabled = !deletingAccount,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmDialog = false },
                    enabled = !deletingAccount
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ReadinessArcGauge(
    scorePercent: Int,
    targetPercent: Int,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val passColor = LocalNecColors.current.masteryGreen
    val activeColor = if (scorePercent >= targetPercent) passColor else primaryColor

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 11.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor,
                startAngle = 140f,
                sweepAngle = (260f * (scorePercent.coerceIn(0, 100) / 100f)),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$scorePercent%",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = activeColor
            )
            Text(
                text = "READY",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    value: String,
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExamGoalDialog(
    initialName: String,
    initialGoal: ExamGoal,
    initialEdition: String,
    initialTarget: Int,
    initialThemeMode: ThemeMode,
    onDismiss: () -> Unit,
    onSave: (String, ExamGoal, String, Int, ThemeMode) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedGoal by remember { mutableStateOf(initialGoal) }
    var selectedEdition by remember { mutableStateOf(initialEdition) }
    var targetSlider by remember { mutableFloatStateOf(initialTarget.toFloat()) }
    var selectedTheme by remember { mutableStateOf(initialThemeMode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Preferences & Exam Target") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Color Scheme", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = selectedTheme == mode,
                            onClick = { selectedTheme = mode },
                            label = { Text(mode.label) },
                            modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                        )
                    }
                }
                Text("License Track", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ExamGoal.entries.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { goal ->
                                FilterChip(
                                    selected = selectedGoal == goal,
                                    onClick = { selectedGoal = goal },
                                    label = { Text(goal.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }
                    }
                }
                Text("NEC Edition", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("2020", "2023", "2026").forEach { ed ->
                        FilterChip(
                            selected = selectedEdition == ed,
                            onClick = { selectedEdition = ed },
                            label = { Text("$ed NEC") }
                        )
                    }
                }
                Text(
                    text = "Target Passing Score: ${targetSlider.toInt()}%",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = targetSlider,
                    onValueChange = { targetSlider = it },
                    valueRange = 65f..95f,
                    steps = 5
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedGoal, selectedEdition, targetSlider.toInt(), selectedTheme) },
                modifier = Modifier.testTag("save_exam_goal_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
