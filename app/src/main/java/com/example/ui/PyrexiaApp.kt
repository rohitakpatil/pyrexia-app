package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.PyrexiaRepository
import com.example.data.analytics.AnalyticsRepository
import com.example.data.auth.performSignOut
import com.example.data.billing.PlayBillingManager
import com.example.model.MockTest
import com.example.model.Question
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MockTestRunnerScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.PracticeQuizScreen
import com.example.ui.screens.TestResultScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.screens.UpgradeProScreen
import com.example.ui.screens.VideosScreen
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private sealed interface SubScreen {
    data object None : SubScreen
    data class PracticeQuiz(val title: String, val questions: List<Question>) : SubScreen
    data class MockTestRun(val test: MockTest, val questions: List<Question>) : SubScreen
    data object TestResult : SubScreen
    data object Flashcards : SubScreen
    data object Analytics : SubScreen
    data object Bookmarks : SubScreen
    data object UpgradePro : SubScreen
    data object AdminPanel : SubScreen
}

@Composable
fun PyrexiaApp() {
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
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedPyrexiaShell(currentUserId = user.uid)
        }
    }
}

@Composable
private fun AuthenticatedPyrexiaShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = PyrexiaRepository(db),
                    analyticsRepository = AnalyticsRepository(app),
                    billingRepository = PlayBillingManager(app),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isPro by viewModel.isPro.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val selectedExamFilter by viewModel.selectedExamFilter.collectAsStateWithLifecycle()
    val questions by viewModel.questions.collectAsStateWithLifecycle()
    val tests by viewModel.mockTests.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val flashcards by viewModel.flashcards.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val dailyLogs by viewModel.dailyLogs.collectAsStateWithLifecycle()
    val subjectPerformance by viewModel.subjectPerformance.collectAsStateWithLifecycle()
    val localTestHistory by viewModel.localTestHistory.collectAsStateWithLifecycle()
    val flashcardMastery by viewModel.flashcardMastery.collectAsStateWithLifecycle()
    val lastTestResult by viewModel.lastTestResult.collectAsStateWithLifecycle()
    val billingPlans by viewModel.billingPlans.collectAsStateWithLifecycle()
    val billingStatus by viewModel.billingStatus.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.questionId }.toSet() }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    var activeTab by remember { mutableIntStateOf(0) }
    var subScreen by remember { mutableStateOf<SubScreen>(SubScreen.None) }

    BackHandler(enabled = subScreen != SubScreen.None) {
        subScreen = SubScreen.None
    }

    val navTabs = remember {
        listOf(
            NavTab("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            NavTab("Tests", Icons.Rounded.FactCheck, Icons.Outlined.FactCheck, "nav_tests"),
            NavTab("Notes", Icons.Rounded.Description, Icons.Outlined.Description, "nav_notes"),
            NavTab("Videos", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle, "nav_videos")
        )
    }

    fun startQuickQuiz() {
        val pool = questions.filter { !it.proOnly || isPro }
            .filter { selectedExamFilter == "ALL" || it.examTag == selectedExamFilter || it.examTag == "ALL" }
            .ifEmpty { questions }
            .shuffled()
            .take(7)
        subScreen = SubScreen.PracticeQuiz("Quick Clinical Quiz", pool)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && subScreen == SubScreen.None) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navTabs.forEachIndexed { idx, tab ->
                            val selected = activeTab == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.tag)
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
                if (useRail && subScreen == SubScreen.None) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navTabs.forEachIndexed { idx, tab ->
                            val selected = activeTab == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("${tab.tag}_rail")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (val active = subScreen) {
                        SubScreen.None -> when (activeTab) {
                            0 -> HomeScreen(
                                userProfile = userProfile,
                                questions = questions,
                                bookmarks = bookmarks,
                                selectedExamFilter = selectedExamFilter,
                                isPro = isPro,
                                isAdmin = isAdmin,
                                onSelectExamFilter = viewModel::selectExamFilter,
                                onStartQuickQuiz = ::startQuickQuiz,
                                onStartSubjectPractice = { subject ->
                                    val pool = questions.filter { it.subject == subject && (!it.proOnly || isPro) }
                                        .ifEmpty { questions.filter { it.subject == subject } }
                                    subScreen = SubScreen.PracticeQuiz(subject, pool)
                                },
                                onOpenFlashcards = { subScreen = SubScreen.Flashcards },
                                onOpenAnalytics = { subScreen = SubScreen.Analytics },
                                onOpenBookmarks = { subScreen = SubScreen.Bookmarks },
                                onOpenUpgrade = { subScreen = SubScreen.UpgradePro },
                                onOpenAdmin = { subScreen = SubScreen.AdminPanel },
                                onSignOut = {
                                    performSignOut(credentialManager, scope)
                                }
                            )
                            1 -> TestsScreen(
                                tests = tests,
                                questions = questions,
                                selectedExamFilter = selectedExamFilter,
                                isPro = isPro,
                                onSelectExamFilter = viewModel::selectExamFilter,
                                onStartTest = { test ->
                                    val linked = questions.filter { it.testId == test.id }
                                    val testPool = when {
                                        linked.isNotEmpty() -> linked
                                        test.subject == "Full Syllabus" -> questions.take(test.questionCount.toInt())
                                        else -> questions.filter { it.subject == test.subject }
                                            .ifEmpty { questions.take(test.questionCount.toInt()) }
                                    }
                                    subScreen = SubScreen.MockTestRun(test, testPool)
                                },
                                onOpenUpgrade = { subScreen = SubScreen.UpgradePro }
                            )
                            2 -> NotesScreen(
                                notes = notes,
                                isPro = isPro,
                                onOpenUpgrade = { subScreen = SubScreen.UpgradePro }
                            )
                            else -> VideosScreen(
                                videos = videos,
                                isPro = isPro,
                                onOpenUpgrade = { subScreen = SubScreen.UpgradePro }
                            )
                        }

                        is SubScreen.PracticeQuiz -> PracticeQuizScreen(
                            title = active.title,
                            questions = active.questions,
                            bookmarkedIds = bookmarkedIds,
                            onAnswerSubmitted = viewModel::recordPracticeAnswer,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onExit = { subScreen = SubScreen.None }
                        )

                        is SubScreen.MockTestRun -> MockTestRunnerScreen(
                            test = active.test,
                            testQuestions = active.questions,
                            onExit = { subScreen = SubScreen.None },
                            onSubmit = { answers, elapsed ->
                                viewModel.submitMockTest(active.test, active.questions, answers, elapsed)
                                subScreen = SubScreen.TestResult
                            }
                        )

                        SubScreen.TestResult -> {
                            val summary = lastTestResult
                            if (summary != null) {
                                TestResultScreen(
                                    result = summary,
                                    onDone = {
                                        subScreen = SubScreen.None
                                        activeTab = 1
                                    },
                                    onOpenAnalytics = { subScreen = SubScreen.Analytics }
                                )
                            } else {
                                subScreen = SubScreen.None
                            }
                        }

                        SubScreen.Flashcards -> FlashcardsScreen(
                            flashcards = flashcards,
                            masteryList = flashcardMastery,
                            isPro = isPro,
                            onMarkMastery = viewModel::recordFlashcardMastery,
                            onOpenUpgrade = { subScreen = SubScreen.UpgradePro },
                            onBack = { subScreen = SubScreen.None }
                        )

                        SubScreen.Analytics -> AnalyticsScreen(
                            dailyLogs = dailyLogs,
                            subjectPerformance = subjectPerformance,
                            testHistory = localTestHistory,
                            onStartQuickQuiz = ::startQuickQuiz,
                            onBack = { subScreen = SubScreen.None }
                        )

                        SubScreen.Bookmarks -> BookmarksScreen(
                            bookmarks = bookmarks,
                            questions = questions,
                            onPracticeBookmarks = { savedPool ->
                                subScreen = SubScreen.PracticeQuiz("Bookmarked Revision", savedPool)
                            },
                            onRemoveBookmark = { q -> viewModel.toggleBookmark(q) },
                            onBack = { subScreen = SubScreen.None }
                        )

                        SubScreen.UpgradePro -> UpgradeProScreen(
                            isPro = isPro,
                            plans = billingPlans,
                            billingStatus = billingStatus,
                            onPurchase = viewModel::purchasePlan,
                            onRestorePurchases = viewModel::restorePurchases,
                            onBack = { subScreen = SubScreen.None }
                        )

                        SubScreen.AdminPanel -> AdminPanelScreen(
                            questions = questions,
                            notes = notes,
                            videos = videos,
                            onSaveQuestion = viewModel::saveQuestion,
                            onDeleteQuestion = viewModel::deleteQuestion,
                            onSaveNote = viewModel::saveNote,
                            onDeleteNote = viewModel::deleteNote,
                            onSaveVideo = viewModel::saveVideo,
                            onDeleteVideo = viewModel::deleteVideo,
                            onSeedCurriculum = viewModel::seedSampleCurriculum,
                            onBack = { subScreen = SubScreen.None }
                        )
                    }
                }
            }
        }
    }
}
