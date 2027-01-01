package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.VexoraHeartsManager
import com.example.core.VexoraStudyToolsManager
import com.example.core.configureAppCheck
import com.example.data.VexoraRepository
import com.example.model.StudentProfile
import com.example.model.UiState
import com.example.ui.components.NeonGameButton
import com.example.ui.components.VexoraBackdrop
import com.example.ui.components.VexoraIntroPresentation
import com.example.ui.screens.AcademiesHubScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BreathingScreen
import com.example.ui.screens.CodeLabScreen
import com.example.ui.screens.EnglishTrainerScreen
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.FocusTimerScreen
import com.example.ui.screens.FormulasScreen
import com.example.ui.screens.GpaCalculatorScreen
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IntervalStudyScreen
import com.example.ui.screens.KnowledgeAtlasScreen
import com.example.ui.screens.MassiveLessonsScreen
import com.example.ui.screens.MathSprintScreen
import com.example.ui.screens.MemoryGameScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.PeriodicTableScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RankingScreen
import com.example.ui.screens.SavingsSimulatorScreen
import com.example.ui.screens.ScientificCalculatorScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SpeedQuizScreen
import com.example.ui.screens.SpeedReaderScreen
import com.example.ui.screens.StudyPlannerScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.TypingTestScreen
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.screens.VexoraAiScreen
import com.example.ui.screens.WordGuessGameScreen
import com.example.ui.screens.performSignOut
import com.example.ui.theme.VexoraAcademyTheme
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextMuted
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraVoid
import com.example.data.AcademyContent
import com.example.viewmodel.AiExamState
import com.example.viewmodel.VexoraAiViewModel
import com.example.viewmodel.VexoraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class NavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val unselectedIcon: ImageVector,
)

private object Routes {
    const val HOME = "home"
    const val ACADEMIES = "academies"
    const val AI = "ai"
    const val PROFILE = "profile"
    const val SUBJECT = "subject/{subjectId}"
    const val CODELAB = "codelab?mode={mode}"
    const val EXAM = "exam/{subjectId}"
    const val RANKING = "ranking"
    const val SHOP = "shop"
    const val MISSIONS = "missions"
    const val ADMIN = "admin"
    const val FLASHCARDS = "flashcards/{subjectId}"
    const val FOCUS = "focus"
    const val NOTES = "notes"
    const val CALCULATOR = "calculator"
    const val SPEED_QUIZ = "speed_quiz"
    const val FORMULAS = "formulas"
    const val PLANNER = "planner"
    const val CONVERTER = "converter"
    const val MEMORY_GAME = "memory_game"
    const val VOCAB_TRAINER = "vocab_trainer"
    const val WORD_GAME = "word_game"
    const val SAVINGS_CALC = "savings_calc"
    const val HABITS = "habits"
    const val PERIODIC_TABLE = "periodic_table"
    const val BREATHING = "breathing"
    const val MATH_SPRINT = "math_sprint"
    const val KNOWLEDGE_ATLAS = "knowledge_atlas"
    const val SPEED_READER = "speed_reader"
    const val TYPING_TEST = "typing_test"
    const val GPA_CALC = "gpa_calc"
    const val INTERVAL_STUDY = "interval_study"
    const val MASSIVE_LESSONS = "massive_lessons/{subjectId}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure App Check with launch intent before UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            VexoraAcademyTheme {
                VexoraAppRoot()
            }
        }
    }
}

@Composable
private fun VexoraAppRoot() {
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
            VexoraAuthenticatedApp(
                currentUserId = user.uid,
                userEmail = user.email,
                displayName = user.displayName,
                emailVerified = user.isEmailVerified,
            )
        }
    }
}

@Composable
private fun VexoraAuthenticatedApp(
    currentUserId: String,
    userEmail: String?,
    displayName: String?,
    emailVerified: Boolean,
) {
    val context = LocalContext.current
    LaunchedEffect(context, currentUserId) {
        VexoraHeartsManager.ensureLoaded(context, currentUserId)
        VexoraStudyToolsManager.ensureLoaded(context, currentUserId)
    }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vexoraViewModel: VexoraViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                VexoraViewModel(
                    repository = VexoraRepository(db),
                    currentUserId = currentUserId,
                    userEmail = userEmail,
                    initialDisplayName = displayName,
                    emailVerified = emailVerified,
                )
            }
        }
    )
    val aiViewModel: VexoraAiViewModel = viewModel(key = "ai_$currentUserId")

    val profileState by vexoraViewModel.profileState.collectAsStateWithLifecycle()
    val leaderboardState by vexoraViewModel.leaderboardState.collectAsStateWithLifecycle()
    val examResultsState by vexoraViewModel.examResultsState.collectAsStateWithLifecycle()
    val certificatesState by vexoraViewModel.certificatesState.collectAsStateWithLifecycle()
    val customLessonsState by vexoraViewModel.customLessonsState.collectAsStateWithLifecycle()
    val customQuestionsState by vexoraViewModel.customQuestionsState.collectAsStateWithLifecycle()
    val announcementsState by vexoraViewModel.announcementsState.collectAsStateWithLifecycle()
    val studyRoomsState by vexoraViewModel.studyRoomsState.collectAsStateWithLifecycle()
    val reportsState by vexoraViewModel.reportsState.collectAsStateWithLifecycle()
    val toastMsg by vexoraViewModel.toastMessage.collectAsStateWithLifecycle()
    val levelUp by vexoraViewModel.levelUpBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toastMsg!!)
            vexoraViewModel.clearToast()
        }
    }

    var showIntroPresentation by remember(currentUserId) { mutableStateOf(true) }
    var pendingAiPrompt by remember { mutableStateOf<String?>(null) }
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.HOME

    // Highlight the parent top-level tab even when viewing a nested sub-screen
    val activeTabRoute = when {
        currentRoute == Routes.HOME || currentRoute == Routes.FOCUS || currentRoute == Routes.NOTES ||
            currentRoute == Routes.CALCULATOR || currentRoute == Routes.SPEED_QUIZ || currentRoute == Routes.FORMULAS ||
            currentRoute == Routes.PLANNER || currentRoute == Routes.CONVERTER || currentRoute == Routes.MEMORY_GAME ||
            currentRoute == Routes.VOCAB_TRAINER || currentRoute == Routes.WORD_GAME || currentRoute == Routes.SAVINGS_CALC ||
            currentRoute == Routes.HABITS || currentRoute == Routes.PERIODIC_TABLE || currentRoute == Routes.BREATHING ||
            currentRoute == Routes.MATH_SPRINT || currentRoute == Routes.KNOWLEDGE_ATLAS ||
            currentRoute == Routes.SPEED_READER || currentRoute == Routes.TYPING_TEST ||
            currentRoute == Routes.GPA_CALC || currentRoute == Routes.INTERVAL_STUDY -> Routes.HOME
        currentRoute == Routes.ACADEMIES || currentRoute == Routes.SUBJECT || currentRoute.startsWith("codelab") || currentRoute == Routes.EXAM || currentRoute == Routes.FLASHCARDS || currentRoute == Routes.MASSIVE_LESSONS -> Routes.ACADEMIES
        currentRoute == Routes.AI -> Routes.AI
        currentRoute == Routes.PROFILE || currentRoute == Routes.ADMIN -> Routes.PROFILE
        else -> Routes.HOME
    }

    fun navigateToTab(route: String) {
        vexoraViewModel.soundManager.playClick()
        if (route == Routes.HOME) {
            val popped = navController.popBackStack(Routes.HOME, inclusive = false)
            if (!popped && currentRoute != Routes.HOME) {
                navController.navigate(Routes.HOME) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            if (currentRoute == route) return
            navController.navigate(route) {
                popUpTo(Routes.HOME) {
                    inclusive = false
                    saveState = false
                }
                launchSingleTop = true
                restoreState = false
            }
        }
    }

    fun safeNavigate(route: String) {
        vexoraViewModel.soundManager.playClick()
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun safePopBack() {
        vexoraViewModel.soundManager.playClick()
        if (!navController.popBackStack()) {
            navigateToTab(Routes.HOME)
        }
    }

    val tabs = remember {
        listOf(
            NavTab(Routes.HOME, "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
            NavTab(Routes.ACADEMIES, "Academias", Icons.Filled.School, Icons.Outlined.School),
            NavTab(Routes.AI, "Maestro", Icons.Filled.Psychology, Icons.Outlined.Psychology),
            NavTab(Routes.PROFILE, "Perfil", Icons.Filled.Person, Icons.Outlined.Person),
        )
    }
    val aiExamState by aiViewModel.aiExamState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val leaderboard = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val examResults = (examResultsState as? UiState.Success)?.data.orEmpty()
    val certificates = (certificatesState as? UiState.Success)?.data.orEmpty()
    val customLessons = (customLessonsState as? UiState.Success)?.data.orEmpty()
    val customQuestions = (customQuestionsState as? UiState.Success)?.data.orEmpty()
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
    val studyRooms = (studyRoomsState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()

    VexoraBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            VexoraVoid.copy(alpha = 0.65f),
                                            VexoraVoid.copy(alpha = 0.92f),
                                        )
                                    )
                                )
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(30.dp),
                                color = Color(0xF00B1324),
                                shadowElevation = 0.dp,
                                border = BorderStroke(
                                    width = 0.9.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.22f),
                                            Color.White.copy(alpha = 0.06f),
                                        )
                                    ),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(
                                        elevation = 20.dp,
                                        shape = RoundedCornerShape(30.dp),
                                        ambientColor = Color.Black.copy(alpha = 0.7f),
                                        spotColor = VexoraCyan.copy(alpha = 0.28f),
                                    ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color(0xFF13203B).copy(alpha = 0.88f),
                                                    Color(0xFF070D1B).copy(alpha = 0.96f),
                                                )
                                            )
                                        )
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    tabs.forEach { tab ->
                                        val isSelected = activeTabRoute == tab.route
                                        val scale by animateFloatAsState(
                                            targetValue = if (isSelected) 1.06f else 1.0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMediumLow,
                                            ),
                                            label = "dock_scale_${tab.route}",
                                        )
                                        val interaction = remember { MutableInteractionSource() }
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(22.dp))
                                                .background(
                                                    if (isSelected) {
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                VexoraCyan.copy(alpha = 0.20f),
                                                                VexoraCyan.copy(alpha = 0.08f),
                                                            )
                                                        )
                                                    } else {
                                                        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                                    }
                                                )
                                                .semantics { selected = isSelected }
                                                .testTag("nav_tab_${tab.route}")
                                                .clickable(
                                                    interactionSource = interaction,
                                                    indication = androidx.compose.material3.ripple(color = VexoraCyan.copy(alpha = 0.24f)),
                                                    role = Role.Tab,
                                                    onClick = { navigateToTab(tab.route) },
                                                )
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                            ) {
                                                Icon(
                                                    imageVector = if (isSelected) tab.icon else tab.unselectedIcon,
                                                    contentDescription = tab.label,
                                                    tint = if (isSelected) VexoraCyan else Color(0xFF94A3B8),
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .graphicsLayer {
                                                            scaleX = scale
                                                            scaleY = scale
                                                        },
                                                )
                                                Text(
                                                    text = tab.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 11.sp,
                                                        letterSpacing = 0.1.sp,
                                                    ),
                                                    color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                                    maxLines = 1,
                                                )
                                            }
                                            if (isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopCenter)
                                                        .size(width = 18.dp, height = 2.5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            Brush.horizontalGradient(listOf(VexoraCyan, Color(0xFFA78BFA)))
                                                        ),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .then(if (useRail) Modifier.safeDrawingPadding() else Modifier),
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = VexoraVoid.copy(alpha = 0.92f)) {
                            tabs.forEach { tab ->
                                val selected = activeTabRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = VexoraCyan,
                                        selectedTextColor = VexoraCyan,
                                        unselectedIconColor = VexoraTextMuted,
                                        unselectedTextColor = VexoraTextMuted,
                                        indicatorColor = VexoraPurple.copy(alpha = 0.35f),
                                    ),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        val activeProfile: StudentProfile = profile ?: StudentProfile(
                            userId = currentUserId,
                            displayName = displayName?.ifBlank { "Estudiante" } ?: "Estudiante",
                        )

                        if (profileState is UiState.Loading) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = VexoraCyan)
                            }
                        } else {
                            NavHost(
                                navController = navController,
                                startDestination = Routes.HOME,
                                enterTransition = { fadeIn(animationSpec = tween(180)) },
                                exitTransition = { fadeOut(animationSpec = tween(150)) },
                                popEnterTransition = { fadeIn(animationSpec = tween(180)) },
                                popExitTransition = { fadeOut(animationSpec = tween(150)) },
                            ) {
                                composable(Routes.HOME) {
                                    HomeScreen(
                                        profile = activeProfile,
                                        leaderboard = leaderboard,
                                        announcements = announcements,
                                        isAdmin = vexoraViewModel.isAdmin,
                                        onContinueLearning = { navigateToTab(Routes.ACADEMIES) },
                                        onOpenSubject = { id -> safeNavigate("subject/$id") },
                                        onOpenMissions = { safeNavigate(Routes.MISSIONS) },
                                        onOpenRanking = { safeNavigate(Routes.RANKING) },
                                        onOpenShop = { safeNavigate(Routes.SHOP) },
                                        onOpenAi = { navigateToTab(Routes.AI) },
                                        onOpenExams = { safeNavigate("exam/all") },
                                        onOpenFlashcards = { safeNavigate("flashcards/all") },
                                        onOpenFocus = { safeNavigate(Routes.FOCUS) },
                                        onOpenNotes = { safeNavigate(Routes.NOTES) },
                                        onOpenCodeLab = { safeNavigate("codelab?mode=500k") },
                                        onOpenCodeLabMode = { mode -> safeNavigate("codelab?mode=$mode") },
                                        onOpenCalculator = { safeNavigate(Routes.CALCULATOR) },
                                        onOpenSpeedQuiz = { safeNavigate(Routes.SPEED_QUIZ) },
                                        onOpenFormulas = { safeNavigate(Routes.FORMULAS) },
                                        onOpenPlanner = { safeNavigate(Routes.PLANNER) },
                                        onOpenConverter = { safeNavigate(Routes.CONVERTER) },
                                        onOpenMemoryGame = { safeNavigate(Routes.MEMORY_GAME) },
                                        onOpenVocabTrainer = { safeNavigate(Routes.VOCAB_TRAINER) },
                                        onOpenWordGame = { safeNavigate(Routes.WORD_GAME) },
                                        onOpenSavings = { safeNavigate(Routes.SAVINGS_CALC) },
                                        onOpenHabits = { safeNavigate(Routes.HABITS) },
                                        onOpenPeriodicTable = { safeNavigate(Routes.PERIODIC_TABLE) },
                                        onOpenBreathing = { safeNavigate(Routes.BREATHING) },
                                        onOpenMathSprint = { safeNavigate(Routes.MATH_SPRINT) },
                                        onOpenKnowledgeAtlas = { safeNavigate(Routes.KNOWLEDGE_ATLAS) },
                                        onOpenSpeedReader = { safeNavigate(Routes.SPEED_READER) },
                                        onOpenTypingTest = { safeNavigate(Routes.TYPING_TEST) },
                                        onOpenGpaCalc = { safeNavigate(Routes.GPA_CALC) },
                                        onOpenIntervals = { safeNavigate(Routes.INTERVAL_STUDY) },
                                        onOpenMassiveLessons = { id -> safeNavigate("massive_lessons/$id") },
                                        onOpenProfile = { navigateToTab(Routes.PROFILE) },
                                        onOpenAdmin = { safeNavigate(Routes.ADMIN) },
                                        onClaimDailyReward = { vexoraViewModel.claimDailyReward() },
                                    )
                                }
                                composable(Routes.ACADEMIES) {
                                    AcademiesHubScreen(
                                        profile = activeProfile,
                                        onOpenSubject = { id -> safeNavigate("subject/$id") },
                                        onOpenCodeLab = { safeNavigate("codelab?mode=500k") },
                                        onOpenExam = { id -> safeNavigate("exam/$id") },
                                        onOpenMassiveLessons = { id -> safeNavigate("massive_lessons/$id") },
                                    )
                                }
                                composable(
                                    route = Routes.SUBJECT,
                                    arguments = listOf(navArgument("subjectId") { type = NavType.StringType }),
                                ) { entry ->
                                    val sid = entry.arguments?.getString("subjectId") ?: "programacion"
                                    SubjectDetailScreen(
                                        subjectId = sid,
                                        profile = activeProfile,
                                        customLessons = customLessons,
                                        onBack = { safePopBack() },
                                        onCompleteLesson = vexoraViewModel::completeLesson,
                                        onOpenCodeLab = { safeNavigate("codelab?mode=500k") },
                                        onOpenExam = { id -> safeNavigate("exam/$id") },
                                        onOpenFlashcards = { id -> safeNavigate("flashcards/$id") },
                                        onOpenMassiveLessons = { id -> safeNavigate("massive_lessons/$id") },
                                        onAskTeacher = { subjectId, prompt ->
                                            aiViewModel.setSubject(subjectId)
                                            pendingAiPrompt = prompt
                                            navigateToTab(Routes.AI)
                                        },
                                    )
                                }
                                composable(
                                    route = Routes.MASSIVE_LESSONS,
                                    arguments = listOf(navArgument("subjectId") { type = NavType.StringType }),
                                ) { entry ->
                                    val sid = entry.arguments?.getString("subjectId") ?: "all"
                                    MassiveLessonsScreen(
                                        initialSubjectId = sid,
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                        onAskTeacher = { subjectId, prompt ->
                                            if (subjectId != "all") aiViewModel.setSubject(subjectId)
                                            pendingAiPrompt = prompt
                                            navigateToTab(Routes.AI)
                                        },
                                    )
                                }
                                composable(
                                    route = Routes.CODELAB,
                                    arguments = listOf(navArgument("mode") {
                                        type = NavType.StringType
                                        defaultValue = "500k"
                                    }),
                                ) { entry ->
                                    val mode = entry.arguments?.getString("mode") ?: "500k"
                                    CodeLabScreen(
                                        profile = activeProfile,
                                        initialMode = mode,
                                        onBack = { safePopBack() },
                                        onChallengeCompleted = vexoraViewModel::completeCodeChallenge,
                                        onAskAiHelp = { prompt ->
                                            pendingAiPrompt = prompt
                                            navigateToTab(Routes.AI)
                                        },
                                        onEarnPracticeReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(
                                    route = Routes.EXAM,
                                    arguments = listOf(navArgument("subjectId") { type = NavType.StringType }),
                                ) { entry ->
                                    val sid = entry.arguments?.getString("subjectId") ?: "all"
                                    val readyAi = aiExamState as? AiExamState.Ready
                                    ExamScreen(
                                        subjectId = sid,
                                        customQuestions = customQuestions,
                                        preloadedAiQuestions = if (readyAi != null && readyAi.subjectId == sid) readyAi.questions else null,
                                        onClearPreloadedAi = { aiViewModel.clearAiExam() },
                                        isGeneratingAiExam = aiExamState is AiExamState.Loading,
                                        aiExamError = (aiExamState as? AiExamState.Error)?.message,
                                        onRequestAiExam = { diff ->
                                            val name = if (sid == "all") "Cultura General y Academias Vexora" else AcademyContent.subjectById(sid).name
                                            aiViewModel.generateAiExam(sid, name, diff)
                                        },
                                        onAskTeacher = { prompt ->
                                            if (sid != "all") aiViewModel.setSubject(sid)
                                            pendingAiPrompt = prompt
                                            navigateToTab(Routes.AI)
                                        },
                                        onBack = { safePopBack() },
                                        onFinishExam = vexoraViewModel::recordExamResult,
                                    )
                                }
                                composable(Routes.AI) {
                                    VexoraAiScreen(
                                        aiViewModel = aiViewModel,
                                        initialPrompt = pendingAiPrompt,
                                        onConsumeInitialPrompt = { pendingAiPrompt = null },
                                        onStartAiExam = { targetSubjectId ->
                                            safeNavigate("exam/$targetSubjectId")
                                        },
                                        onEarnQuizReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.RANKING) {
                                    RankingScreen(
                                        currentUserId = currentUserId,
                                        leaderboard = leaderboard,
                                        studyRooms = studyRooms,
                                        onBack = { safePopBack() },
                                        onStartMathDuel = { safeNavigate("exam/matematicas") },
                                        onStartCodeDuel = { safeNavigate("codelab?mode=challenges") },
                                        onCreateRoom = vexoraViewModel::createStudyRoom,
                                        onJoinRoom = vexoraViewModel::joinStudyRoom,
                                        onReportRoom = { roomId, reason ->
                                            vexoraViewModel.submitReport("studyRoom", roomId, reason)
                                        },
                                    )
                                }
                                composable(Routes.SHOP) {
                                    ShopScreen(
                                        profile = activeProfile,
                                        onBack = { safePopBack() },
                                        onBuyOrEquip = vexoraViewModel::buyOrEquipShopItem,
                                    )
                                }
                                composable(Routes.MISSIONS) {
                                    MissionsScreen(
                                        profile = activeProfile,
                                        onBack = { safePopBack() },
                                        onClaimMission = vexoraViewModel::claimMission,
                                    )
                                }
                                composable(Routes.PROFILE) {
                                    ProfileScreen(
                                        profile = activeProfile,
                                        userEmail = userEmail,
                                        examResults = examResults,
                                        certificates = certificates,
                                        isAdmin = vexoraViewModel.isAdmin,
                                        onUpdateName = vexoraViewModel::updateDisplayName,
                                        onToggleFavorite = vexoraViewModel::toggleFavoriteSubject,
                                        onToggleSound = vexoraViewModel::toggleSound,
                                        onToggleMusic = vexoraViewModel::toggleMusic,
                                        onOpenAdmin = { safeNavigate(Routes.ADMIN) },
                                        onOpenFlashcards = { safeNavigate("flashcards/all") },
                                        onOpenFocus = { safeNavigate(Routes.FOCUS) },
                                        onOpenNotes = { safeNavigate(Routes.NOTES) },
                                        onReplayIntro = { showIntroPresentation = true },
                                        onSignOut = { performSignOut(credentialManager, scope) },
                                    )
                                }
                                composable(
                                    route = Routes.FLASHCARDS,
                                    arguments = listOf(navArgument("subjectId") { type = NavType.StringType }),
                                ) { entry ->
                                    val sid = entry.arguments?.getString("subjectId") ?: "all"
                                    FlashcardsScreen(
                                        initialSubjectId = sid,
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                        onAskTeacher = { subjectId, prompt ->
                                            if (subjectId != "all") aiViewModel.setSubject(subjectId)
                                            pendingAiPrompt = prompt
                                            navigateToTab(Routes.AI)
                                        },
                                    )
                                }
                                composable(Routes.FOCUS) {
                                    FocusTimerScreen(
                                        onBack = { safePopBack() },
                                        onSessionReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.NOTES) {
                                    NotesScreen(
                                        onBack = { safePopBack() },
                                    )
                                }
                                composable(Routes.CALCULATOR) {
                                    ScientificCalculatorScreen(
                                        onBack = { safePopBack() },
                                        onAskTeacher = { prompt ->
                                            aiViewModel.setSubject("matematicas")
                                            pendingAiPrompt = prompt
                                            navigateToTab(Routes.AI)
                                        },
                                    )
                                }
                                composable(Routes.SPEED_QUIZ) {
                                    SpeedQuizScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.FORMULAS) {
                                    FormulasScreen(
                                        onBack = { safePopBack() },
                                    )
                                }
                                composable(Routes.PLANNER) {
                                    StudyPlannerScreen(
                                        onBack = { safePopBack() },
                                    )
                                }
                                composable(Routes.CONVERTER) {
                                    UnitConverterScreen(
                                        onBack = { safePopBack() },
                                    )
                                }
                                composable(Routes.MEMORY_GAME) {
                                    MemoryGameScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.VOCAB_TRAINER) {
                                    EnglishTrainerScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.WORD_GAME) {
                                    WordGuessGameScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.SAVINGS_CALC) {
                                    SavingsSimulatorScreen(
                                        onBack = { safePopBack() },
                                    )
                                }
                                composable(Routes.HABITS) {
                                    HabitsScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.PERIODIC_TABLE) {
                                    PeriodicTableScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.BREATHING) {
                                    BreathingScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.MATH_SPRINT) {
                                    MathSprintScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.KNOWLEDGE_ATLAS) {
                                    KnowledgeAtlasScreen(
                                        onBack = { safePopBack() },
                                    )
                                }
                                composable(Routes.SPEED_READER) {
                                    SpeedReaderScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.TYPING_TEST) {
                                    TypingTestScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.GPA_CALC) {
                                    GpaCalculatorScreen(
                                        onBack = { safePopBack() },
                                    )
                                }
                                composable(Routes.INTERVAL_STUDY) {
                                    IntervalStudyScreen(
                                        onBack = { safePopBack() },
                                        onEarnReward = { xp, coins, msg ->
                                            vexoraViewModel.earnPracticeReward(xp, coins, msg)
                                        },
                                    )
                                }
                                composable(Routes.ADMIN) {
                                    AdminScreen(
                                        isAdmin = vexoraViewModel.isAdmin,
                                        customLessons = customLessons,
                                        reports = reports,
                                        totalStudents = leaderboard.size,
                                        onBack = { safePopBack() },
                                        onCreateLesson = vexoraViewModel::adminCreateLesson,
                                        onDeleteLesson = vexoraViewModel::adminDeleteLesson,
                                        onPublishAnnouncement = vexoraViewModel::adminPublishAnnouncement,
                                        onCreateQuestion = vexoraViewModel::adminCreateQuestion,
                                        onResolveReport = vexoraViewModel::adminResolveReport,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    levelUp?.let { newLvl ->
        AlertDialog(
            onDismissRequest = { vexoraViewModel.dismissLevelUp() },
            containerColor = VexoraSurface,
            icon = { Icon(Icons.Default.EmojiEvents, null, tint = VexoraGold) },
            title = { Text("¡SUBISTE AL NIVEL $newLvl!", color = VexoraGold) },
            text = { Text("¡Sigue completando desafíos y academias para obtener más diplomas PDF y recompensas!", color = VexoraTextPrimary) },
            confirmButton = {
                NeonGameButton(text = "¡Continuar!", onClick = { vexoraViewModel.dismissLevelUp() })
            },
        )
    }

    if (showIntroPresentation) {
        VexoraIntroPresentation(
            userEmail = userEmail,
            displayName = profile?.displayName ?: displayName,
            onFinished = { showIntroPresentation = false },
        )
    }
}
