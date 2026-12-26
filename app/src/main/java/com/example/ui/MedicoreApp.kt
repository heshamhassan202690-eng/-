package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import com.example.data.MedicoreRepository
import com.example.data.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.MedicoreWordmark
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.MembershipScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.QuestionsScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.theme.BorderLine
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.SidebarBackground
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.MedicoreViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class MedicoreDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val primaryNav: Boolean
) {
    OVERVIEW("Overview", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, true),
    QUESTIONS("Questions", Icons.Filled.Book, Icons.Outlined.Book, true),
    EXAMS("Exams", Icons.Filled.AssignmentTurnedIn, Icons.Outlined.AssignmentTurnedIn, true),
    PLANNER("Planner", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, true),
    TIMER("Timer", Icons.Filled.AccessTime, Icons.Outlined.AccessTime, true),
    FLASHCARDS("Flashcards", Icons.Filled.Psychology, Icons.Outlined.Psychology, false),
    ANALYTICS("Analytics", Icons.Filled.Analytics, Icons.Outlined.Analytics, false),
    MEMBERSHIP("Membership", Icons.Filled.WorkspacePremium, Icons.Outlined.WorkspacePremium, false)
}

@Composable
fun AppContent() {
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
            MedicoreWorkspace(
                currentUserId = user.uid,
                displayName = user.displayName.orEmpty().ifBlank { "Medical Student" },
                email = user.email
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MedicoreWorkspace(
    currentUserId: String,
    displayName: String,
    email: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MedicoreViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MedicoreViewModel(
                    repository = MedicoreRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    initialEmail = email
                )
            }
        }
    )

    var destination by remember { mutableStateOf(MedicoreDestination.OVERVIEW) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val questionsState by viewModel.questionsState.collectAsStateWithLifecycle()
    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val flashcardsState by viewModel.flashcardsState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()
    val focusLogsState by viewModel.focusLogsState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    if (destination != MedicoreDestination.OVERVIEW) {
        BackHandler { destination = MedicoreDestination.OVERVIEW }
    }

    val profile = (profileState as? UiState.Success)?.data
    val questions = (questionsState as? UiState.Success)?.data.orEmpty()
    val sessions = (sessionsState as? UiState.Success)?.data.orEmpty()
    val flashcards = (flashcardsState as? UiState.Success)?.data.orEmpty()
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val focusLogs = (focusLogsState as? UiState.Success)?.data.orEmpty()

    val isInitialLoading = questionsState is UiState.Loading && sessionsState is UiState.Loading

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
    ) {
        val useRail = maxWidth >= 600.dp

        val mainContent: @Composable () -> Unit = {
            if (isInitialLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = SkyPrimary)
                        Text(
                            text = "Loading your workspace…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp)
                    ) {
                        when (destination) {
                            MedicoreDestination.OVERVIEW -> OverviewScreen(
                                displayName = profile?.displayName ?: displayName,
                                profile = profile,
                                questions = questions,
                                sessions = sessions,
                                flashcards = flashcards,
                                attempts = attempts,
                                focusLogs = focusLogs,
                                onNavigate = { destination = it },
                                onLoadStarterDeck = { viewModel.loadStarterMedicalDeck() },
                                isBusy = isBusy
                            )

                            MedicoreDestination.QUESTIONS -> QuestionsScreen(
                                questions = questions,
                                isBusy = isBusy,
                                onAddQuestion = viewModel::addQuestion,
                                onDeleteQuestion = viewModel::deleteQuestion,
                                onLoadStarterDeck = { viewModel.loadStarterMedicalDeck() }
                            )

                            MedicoreDestination.EXAMS -> ExamsScreen(
                                questions = questions,
                                onExamCompleted = viewModel::recordExamAttempt,
                                onLoadStarterDeck = { viewModel.loadStarterMedicalDeck() }
                            )

                            MedicoreDestination.PLANNER -> PlannerScreen(
                                sessions = sessions,
                                isBusy = isBusy,
                                onAddSession = viewModel::addSession,
                                onToggleSession = viewModel::toggleSession,
                                onDeleteSession = viewModel::deleteSession
                            )

                            MedicoreDestination.TIMER -> TimerScreen(
                                focusLogs = focusLogs,
                                onSessionCompleted = viewModel::recordFocusLog
                            )

                            MedicoreDestination.FLASHCARDS -> FlashcardsScreen(
                                flashcards = flashcards,
                                isBusy = isBusy,
                                onAddFlashcard = viewModel::addFlashcard,
                                onToggleMastered = viewModel::toggleFlashcardMastered,
                                onDeleteFlashcard = viewModel::deleteFlashcard,
                                onLoadStarterDeck = { viewModel.loadStarterMedicalDeck() }
                            )

                            MedicoreDestination.ANALYTICS -> AnalyticsScreen(
                                questions = questions,
                                flashcards = flashcards,
                                attempts = attempts
                            )

                            MedicoreDestination.MEMBERSHIP -> MembershipScreen()
                        }
                    }
                }
            }
        }

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = SidebarBackground,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    Spacer(Modifier.height(10.dp))
                    MedicoreDestination.entries.forEach { dest ->
                        val selected = destination == dest
                        NavigationRailItem(
                            selected = selected,
                            onClick = { destination = dest },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label, maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = SkyLight,
                                selectedTextColor = SkyLight,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = SkyPrimary.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier.testTag("rail_nav_${dest.name.lowercase()}")
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(
                        onClick = { signOutUser(credentialManager, scope) },
                        modifier = Modifier.testTag("rail_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out",
                            tint = TextMuted
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Box(modifier = Modifier.width(1.dp).fillMaxSize().background(BorderLine))
                Scaffold(
                    containerColor = NavyBackground,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = { MedicoreWordmark(showTagline = false) },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = SidebarBackground,
                                titleContentColor = TextPrimary
                            )
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        mainContent()
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = NavyBackground,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = { MedicoreWordmark(showTagline = false) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = SidebarBackground,
                            titleContentColor = TextPrimary
                        ),
                        actions = {
                            IconButton(
                                onClick = { showOverflowMenu = true },
                                modifier = Modifier.testTag("topbar_more_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MoreVert,
                                    contentDescription = "More tools and account",
                                    tint = SkyLight
                                )
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false },
                                containerColor = PanelSurface
                            ) {
                                MedicoreDestination.entries.filter { !it.primaryNav }.forEach { dest ->
                                    DropdownMenuItem(
                                        text = { Text(dest.label, color = TextPrimary) },
                                        leadingIcon = {
                                            Icon(dest.unselectedIcon, null, tint = SkyLight, modifier = Modifier.size(20.dp))
                                        },
                                        onClick = {
                                            destination = dest
                                            showOverflowMenu = false
                                        },
                                        modifier = Modifier.testTag("menu_${dest.name.lowercase()}")
                                    )
                                }
                                HorizontalDivider(color = BorderLine)
                                DropdownMenuItem(
                                    text = { Text("Sign out", color = TextMuted) },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = TextMuted, modifier = Modifier.size(20.dp))
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        signOutUser(credentialManager, scope)
                                    },
                                    modifier = Modifier.testTag("menu_sign_out")
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = SidebarBackground,
                        tonalElevation = 0.dp
                    ) {
                        MedicoreDestination.entries.filter { it.primaryNav }.forEach { dest ->
                            val selected = destination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { destination = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SkyLight,
                                    selectedTextColor = SkyLight,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                    indicatorColor = SkyPrimary.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag("bottom_nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    mainContent()
                }
            }
        }
    }
}
