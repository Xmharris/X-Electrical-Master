package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.ExamMode
import com.example.data.firebase.NecAiRepository
import com.example.data.firebase.StudyRepository
import com.example.data.firebase.configureAppCheck
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.CodeDatabaseScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FlashcardScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.theme.NecMasterTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreferenceStore
import com.example.viewmodel.NecMasterViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class NecTab(
    val routeId: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("dashboard", R.string.nav_dashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    CODES("code_database", R.string.nav_codes, Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    QUIZZES("quizzes", R.string.nav_quizzes, Icons.Rounded.Quiz, Icons.Outlined.Quiz),
    FLASHCARDS("flashcards", R.string.nav_flashcards, Icons.Rounded.Style, Icons.Outlined.Style),
    TUTOR("ai_tutor", R.string.nav_tutor, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val themeStore = ThemePreferenceStore(applicationContext)

        setContent {
            var themeMode by remember { mutableStateOf(themeStore.getThemeMode()) }
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }

            SideEffect {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(Color.Transparent.toArgb())
                } else {
                    SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            val updateThemeMode: (ThemeMode) -> Unit = { newMode ->
                themeMode = newMode
                themeStore.setThemeMode(newMode)
            }
            val toggleDarkLight: () -> Unit = {
                val nextMode = if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
                updateThemeMode(nextMode)
            }

            NecMasterTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NecXPlorerRoot(
                        isDarkTheme = isDarkTheme,
                        themeMode = themeMode,
                        onToggleTheme = toggleDarkLight,
                        onSelectThemeMode = updateThemeMode
                    )
                }
            }
        }
    }
}

@Composable
private fun NecXPlorerRoot(
    isDarkTheme: Boolean,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedNecShell(
                currentUserId = user.uid,
                displayName = user.displayName,
                userEmail = user.email,
                isDarkTheme = isDarkTheme,
                themeMode = themeMode,
                onToggleTheme = onToggleTheme,
                onSelectThemeMode = onSelectThemeMode
            )
        }
    }
}

@Composable
private fun AuthenticatedNecShell(
    currentUserId: String,
    displayName: String?,
    userEmail: String?,
    isDarkTheme: Boolean,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: NecMasterViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                NecMasterViewModel(
                    studyRepository = StudyRepository(db),
                    aiRepository = NecAiRepository(),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()
    val flashcardsState by viewModel.flashcardProgressState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val feedbackReportsState by viewModel.feedbackReportsState.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val aiDrillLoading by viewModel.aiDrillLoading.collectAsStateWithLifecycle()
    val aiDrillError by viewModel.aiDrillError.collectAsStateWithLifecycle()
    val tutorMessages by viewModel.tutorMessages.collectAsStateWithLifecycle()
    val tutorBusy by viewModel.tutorBusy.collectAsStateWithLifecycle()
    val tutorError by viewModel.tutorError.collectAsStateWithLifecycle()
    val articleAiState by viewModel.articleAiState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val deletingAccount by viewModel.deletingAccount.collectAsStateWithLifecycle()
    val submittingFeedback by viewModel.submittingFeedback.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(NecTab.DASHBOARD) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = currentTab != NecTab.DASHBOARD) {
        currentTab = NecTab.DASHBOARD
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val flashcards = (flashcardsState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val feedbackReports = (feedbackReportsState as? UiState.Success)?.data.orEmpty()
    val profile = (profileState as? UiState.Success)?.data
    val targetScore = (profile?.targetScorePercent ?: 80L).toInt()
    val necEdition = profile?.necEdition ?: "2023"

    val categoryReadiness = remember(attempts, flashcards) {
        viewModel.computeCategoryReadiness(attempts, flashcards)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        NecTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = stringResource(tab.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.routeId}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        NecTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = stringResource(tab.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${tab.routeId}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        NecTab.DASHBOARD -> DashboardScreen(
                            profileState = profileState,
                            attemptsState = attemptsState,
                            flashcardState = flashcardsState,
                            bookmarksState = bookmarksState,
                            categoryReadiness = categoryReadiness,
                            isDarkTheme = isDarkTheme,
                            themeMode = themeMode,
                            userEmail = userEmail,
                            feedbackReports = feedbackReports,
                            submittingFeedback = submittingFeedback,
                            onToggleTheme = onToggleTheme,
                            onSelectThemeMode = onSelectThemeMode,
                            onSubmitFeedback = viewModel::submitFeedbackReport,
                            onStartTimedExam = {
                                currentTab = NecTab.QUIZZES
                                viewModel.startCategoryQuiz(null, ExamMode.TIMED_EXAM)
                            },
                            onDrillCategory = { category ->
                                currentTab = NecTab.QUIZZES
                                viewModel.startCategoryQuiz(category, ExamMode.PRACTICE)
                            },
                            onOpenCodeDatabase = { currentTab = NecTab.CODES },
                            onOpenAiTutor = { currentTab = NecTab.TUTOR },
                            onUpdatePreferences = viewModel::updateExamPreferences,
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            },
                            deletingAccount = deletingAccount,
                            onDeleteAccount = {
                                viewModel.deleteAccountAndData {
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            }
                        )

                        NecTab.CODES -> CodeDatabaseScreen(
                            bookmarks = bookmarks,
                            articleAiState = articleAiState,
                            onToggleBookmark = viewModel::toggleArticleBookmark,
                            onSaveNote = viewModel::saveArticleNote,
                            onRequestAiDeepDive = viewModel::requestArticleAiDeepDive,
                            onDrillArticleCategory = { category ->
                                currentTab = NecTab.QUIZZES
                                viewModel.startCategoryQuiz(category, ExamMode.PRACTICE)
                            }
                        )

                        NecTab.QUIZZES -> QuizScreen(
                            activeSession = quizSession,
                            targetScorePercent = targetScore,
                            aiDrillLoading = aiDrillLoading,
                            aiDrillError = aiDrillError,
                            onStartCategoryQuiz = viewModel::startCategoryQuiz,
                            onStartAiDrill = viewModel::startAiCustomDrill,
                            onSelectOption = viewModel::selectQuizOption,
                            onNextQuestion = viewModel::advanceQuizQuestion,
                            onDismissSession = viewModel::dismissQuizSession
                        )

                        NecTab.FLASHCARDS -> FlashcardScreen(
                            progressList = flashcards,
                            onRecordResult = viewModel::recordFlashcardResult,
                            onToggleBookmark = viewModel::toggleFlashcardBookmark
                        )

                        NecTab.TUTOR -> AiTutorScreen(
                            messages = tutorMessages,
                            isBusy = tutorBusy,
                            errorMessage = tutorError,
                            necEdition = necEdition,
                            onSendMessage = viewModel::sendTutorMessage,
                            onResetChat = viewModel::resetTutorChat
                        )
                    }
                }
            }
        }
    }
}
