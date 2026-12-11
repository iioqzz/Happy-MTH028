package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.firebase.StudyRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.isFirebaseConfigured
import com.example.data.firebase.signOut
import com.example.data.local.LocalOfflineBankStore
import com.example.data.local.LocalStudyProgressStore
import com.example.model.UiState
import com.example.ui.StudyViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BankScreen
import com.example.ui.screens.BankViewKind
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.theme.Mth028Theme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.flowOf

private const val ROUTE_HOME = "home"
private const val ROUTE_PRACTICE = "practice"
private const val ROUTE_WRONG_BANK = "wrong_bank"
private const val ROUTE_DOUBT_BANK = "doubt_bank"
private const val ROUTE_ALL_BANK = "all_bank"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Mth028Theme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val firebaseReady = remember(context) { isFirebaseConfigured(context) }
    val authFlow = remember(firebaseReady) {
        if (firebaseReady) Firebase.auth.authStateFlow() else flowOf<FirebaseUser?>(null)
    }
    val initialUser = remember(firebaseReady) {
        if (firebaseReady) Firebase.auth.currentUser else null
    }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = initialUser)
    val user = if (firebaseReady) currentUser else null

    var isOfflineEntry by remember {
        mutableStateOf(
            LocalStudyProgressStore.isOfflineEntryPreferred(context) || !firebaseReady
        )
    }

    if (user != null) {
        key(user.uid) {
            AuthenticatedApp(
                currentUserId = user.uid,
                displayName = user.displayName,
                isOfflineMode = false,
                onSwitchToSignIn = {}
            )
        }
    } else if (isOfflineEntry) {
        key(LocalStudyProgressStore.OFFLINE_LOCAL_SCOPE_ID) {
            AuthenticatedApp(
                currentUserId = LocalStudyProgressStore.OFFLINE_LOCAL_SCOPE_ID,
                displayName = "离线学习",
                isOfflineMode = true,
                onSwitchToSignIn = {
                    LocalStudyProgressStore.setOfflineEntryPreferred(context, false)
                    isOfflineEntry = false
                }
            )
        }
    } else {
        AuthScreen(
            onAuthSuccess = {
                LocalStudyProgressStore.setOfflineEntryPreferred(context, false)
                isOfflineEntry = false
            },
            onEnterOfflineMode = {
                LocalStudyProgressStore.setOfflineEntryPreferred(context, true)
                isOfflineEntry = true
            }
        )
    }
}

@Composable
private fun AuthenticatedApp(
    currentUserId: String,
    displayName: String?,
    isOfflineMode: Boolean,
    onSwitchToSignIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: StudyViewModel = viewModel(
        key = "${currentUserId}_$isOfflineMode",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo = if (!isOfflineMode) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    StudyRepository(FirebaseFirestore.getInstance(databaseId))
                } else {
                    null
                }
                StudyViewModel(
                    repository = repo,
                    localProgressStore = LocalStudyProgressStore(app, currentUserId),
                    localOfflineBankStore = LocalOfflineBankStore(app),
                    currentUserId = currentUserId,
                    displayName = displayName,
                    isOfflineMode = isOfflineMode
                )
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val offlineStatus by viewModel.offlineBankStatus.collectAsStateWithLifecycle()
    val allQuestions by viewModel.questionsState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    val questionsById = remember(allQuestions) { allQuestions.associateBy { it.id } }
    val recordsById = (dashboardState as? UiState.Success)?.data?.recordsById ?: emptyMap()
    val wrongList = (dashboardState as? UiState.Success)?.data?.wrongQuestions ?: emptyList()
    val flaggedList = (dashboardState as? UiState.Success)?.data?.flaggedQuestions ?: emptyList()

    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(
                uiState = dashboardState,
                isOfflineMode = isOfflineMode,
                offlineStatus = offlineStatus,
                actionMessage = actionMessage,
                onClearActionMessage = viewModel::clearActionMessage,
                onContinuePractice = {
                    viewModel.startSequentialPractice()
                    navController.navigate(ROUTE_PRACTICE)
                },
                onStartChapter = { _, startIndex ->
                    viewModel.startSequentialPractice(startIndex = startIndex)
                    navController.navigate(ROUTE_PRACTICE)
                },
                onOpenWrongBank = { navController.navigate(ROUTE_WRONG_BANK) },
                onOpenDoubtBank = { navController.navigate(ROUTE_DOUBT_BANK) },
                onOpenAllQuestions = { navController.navigate(ROUTE_ALL_BANK) },
                onStartWrongReview = {
                    viewModel.startWrongBankPractice()
                    navController.navigate(ROUTE_PRACTICE)
                },
                onDownloadOfflineBank = viewModel::downloadQuestionBankToLocal,
                onResetProgressToStart = viewModel::resetSequentialProgressToStart,
                onSignOut = {
                    if (isOfflineMode) {
                        onSwitchToSignIn()
                    } else {
                        signOut(credentialManager = credentialManager, scope = scope)
                    }
                }
            )
        }

        composable(ROUTE_PRACTICE) {
            PracticeScreen(
                sessionState = sessionState,
                questionsById = questionsById,
                recordsById = recordsById,
                actionMessage = actionMessage,
                onClearActionMessage = viewModel::clearActionMessage,
                onSelectOption = viewModel::selectAnswer,
                onNext = {
                    val advanced = viewModel.moveToNextQuestion()
                    if (!advanced) {
                        navController.popBackStack()
                    }
                },
                onPrev = viewModel::moveToPreviousQuestion,
                onToggleFlag = viewModel::toggleFlag,
                onMarkWrongMastered = viewModel::markWrongQuestionMastered,
                onBack = { navController.popBackStack() }
            )
        }

        composable(ROUTE_WRONG_BANK) {
            BankScreen(
                kind = BankViewKind.WRONG,
                questions = wrongList,
                recordsById = recordsById,
                onStartReviewFromBeginning = {
                    viewModel.startWrongBankPractice()
                    navController.navigate(ROUTE_PRACTICE)
                },
                onOpenQuestion = { question ->
                    viewModel.startWrongBankPractice(startQuestionId = question.id)
                    navController.navigate(ROUTE_PRACTICE)
                },
                onRemoveFromWrong = viewModel::markWrongQuestionMastered,
                onUnflag = { qId -> viewModel.toggleFlag(qId, currentFlagged = true) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(ROUTE_DOUBT_BANK) {
            BankScreen(
                kind = BankViewKind.DOUBT,
                questions = flaggedList,
                recordsById = recordsById,
                onStartReviewFromBeginning = {
                    viewModel.startDoubtBankPractice()
                    navController.navigate(ROUTE_PRACTICE)
                },
                onOpenQuestion = { question ->
                    viewModel.startDoubtBankPractice(startQuestionId = question.id)
                    navController.navigate(ROUTE_PRACTICE)
                },
                onRemoveFromWrong = viewModel::markWrongQuestionMastered,
                onUnflag = { qId -> viewModel.toggleFlag(qId, currentFlagged = true) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(ROUTE_ALL_BANK) {
            BankScreen(
                kind = BankViewKind.ALL,
                questions = allQuestions,
                recordsById = recordsById,
                onStartReviewFromBeginning = {
                    viewModel.startSequentialPractice(startIndex = 0)
                    navController.navigate(ROUTE_PRACTICE)
                },
                onOpenQuestion = { question ->
                    val idx = viewModel.indexById(question.id)
                    viewModel.startSequentialPractice(startIndex = idx)
                    navController.navigate(ROUTE_PRACTICE)
                },
                onRemoveFromWrong = viewModel::markWrongQuestionMastered,
                onUnflag = { qId -> viewModel.toggleFlag(qId, currentFlagged = true) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
