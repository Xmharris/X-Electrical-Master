package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.data.firebase.FeedbackCategory
import com.example.data.firebase.FeedbackReport
import com.example.ui.theme.LocalNecColors
import java.text.SimpleDateFormat
import java.util.Locale

private val feedbackScreenContexts = listOf(
    "Dashboard",
    "Code DB",
    "Quizzes",
    "Flashcards",
    "AI Tutor",
    "Theme / UI",
    "General"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TesterFeedbackDialog(
    initialEmail: String?,
    previousReports: List<FeedbackReport>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        category: FeedbackCategory,
        subject: String,
        message: String,
        screenContext: String,
        appVersion: String,
        deviceInfo: String,
        contactEmail: String?
    ) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf(FeedbackCategory.BUG) }
    var selectedScreen by remember { mutableStateOf("Dashboard") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf(initialEmail.orEmpty()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val appVersionText = remember { "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})" }
    val deviceInfoText = remember {
        val model = listOfNotNull(Build.MANUFACTURER, Build.MODEL)
            .joinToString(" ")
            .trim()
            .ifBlank { "Android" }
        "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) • $model".take(120)
    }

    Dialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("tester_feedback_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BugReport,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.feedback_dialog_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "NEC X-PLORER v$appVersionText",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSubmitting,
                        modifier = Modifier.testTag("feedback_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close feedback form")
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("New Report") },
                        modifier = Modifier.testTag("feedback_tab_new")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Sent (${previousReports.size})") },
                        modifier = Modifier.testTag("feedback_tab_history")
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (selectedTab == 0) {
                        Text(
                            text = stringResource(R.string.feedback_dialog_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "Report Type",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FeedbackCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.label) },
                                    modifier = Modifier.testTag("feedback_cat_${cat.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = "App Section",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            feedbackScreenContexts.forEach { area ->
                                FilterChip(
                                    selected = selectedScreen == area,
                                    onClick = { selectedScreen = area },
                                    label = { Text(area) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = subject,
                            onValueChange = {
                                if (it.length <= 120) {
                                    subject = it
                                    validationError = null
                                }
                            },
                            label = { Text("Subject") },
                            placeholder = { Text("Brief summary of the bug or idea") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feedback_subject_input")
                        )

                        OutlinedTextField(
                            value = message,
                            onValueChange = {
                                if (it.length <= 2000) {
                                    message = it
                                    validationError = null
                                }
                            },
                            label = { Text("Details / Steps / Suggestion") },
                            placeholder = { Text("What happened, or what would make NEC X-PLORER better?") },
                            minLines = 3,
                            maxLines = 6,
                            supportingText = { Text("${message.trim().length}/2000 (min 10 chars)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feedback_message_input")
                        )

                        OutlinedTextField(
                            value = contactEmail,
                            onValueChange = { if (it.length <= 120) contactEmail = it },
                            label = { Text("Reply Email (optional)") },
                            placeholder = { Text("tester@example.com") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feedback_email_input")
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Diagnostics attached: $deviceInfoText • v$appVersionText",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        if (validationError != null) {
                            Text(
                                text = validationError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                val trimmedSubject = subject.trim()
                                val trimmedMessage = message.trim()
                                when {
                                    trimmedSubject.length < 3 -> {
                                        validationError = "Subject must be at least 3 characters."
                                    }
                                    trimmedMessage.length < 10 -> {
                                        validationError = "Please add at least 10 characters of details."
                                    }
                                    else -> {
                                        validationError = null
                                        onSubmit(
                                            selectedCategory,
                                            trimmedSubject,
                                            trimmedMessage,
                                            selectedScreen,
                                            appVersionText,
                                            deviceInfoText,
                                            contactEmail.trim().takeIf { it.isNotBlank() }
                                        )
                                    }
                                }
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("feedback_submit_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Sending to Dev Team...")
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.feedback_submit_cta))
                            }
                        }
                    } else {
                        if (previousReports.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "No reports submitted yet",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Any bug reports or feature suggestions you send will appear here so you can track what you shared.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            val necColors = LocalNecColors.current
                            previousReports.forEach { report ->
                                val dateStr = remember(report.createdAt) {
                                    report.createdAt?.toDate()?.let {
                                        SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()).format(it)
                                    } ?: "Just now"
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(
                                                    text = "${report.parsedCategory.label} • ${report.screenContext}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = necColors.masteryGreen,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Sent",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = necColors.masteryGreen
                                                )
                                            }
                                        }
                                        Text(
                                            text = report.subject,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = report.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                        Text(
                                            text = "$dateStr • v${report.appVersion}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
