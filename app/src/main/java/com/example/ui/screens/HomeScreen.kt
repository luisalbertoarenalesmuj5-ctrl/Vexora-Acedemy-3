package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.VexoraVoicePrefs
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraHearts
import com.example.data.AcademyContent
import com.example.data.MassiveCurriculumEngine
import com.example.model.Announcement
import com.example.model.LeaderboardEntry
import com.example.model.LevelCalculator
import com.example.model.MissionPeriod
import com.example.model.StudentProfile
import com.example.ui.components.AcademyHeroIllustration
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.HeartsHudPill
import com.example.ui.components.NeonGameButton
import com.example.ui.components.RadialLevelRing
import com.example.ui.components.StatsTopPills
import com.example.ui.components.VexoraLogoBadge
import com.example.ui.components.VirtualTeacherAvatar
import com.example.ui.components.XpProgressBar
import com.example.ui.components.formatNumber
import com.example.ui.components.subjectIcon
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRoyalBlue
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    profile: StudentProfile,
    leaderboard: List<LeaderboardEntry>,
    announcements: List<Announcement>,
    isAdmin: Boolean,
    onContinueLearning: () -> Unit,
    onOpenSubject: (String) -> Unit,
    onOpenMissions: () -> Unit,
    onOpenRanking: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenAi: () -> Unit,
    onOpenExams: () -> Unit = {},
    onOpenFlashcards: () -> Unit = {},
    onOpenFocus: () -> Unit = {},
    onOpenNotes: () -> Unit = {},
    onOpenCodeLab: () -> Unit = {},
    onOpenCodeLabMode: (String) -> Unit = { onOpenCodeLab() },
    onOpenCalculator: () -> Unit = {},
    onOpenSpeedQuiz: () -> Unit = {},
    onOpenFormulas: () -> Unit = {},
    onOpenPlanner: () -> Unit = {},
    onOpenConverter: () -> Unit = {},
    onOpenMemoryGame: () -> Unit = {},
    onOpenVocabTrainer: () -> Unit = {},
    onOpenWordGame: () -> Unit = {},
    onOpenSavings: () -> Unit = {},
    onOpenHabits: () -> Unit = {},
    onOpenPeriodicTable: () -> Unit = {},
    onOpenBreathing: () -> Unit = {},
    onOpenMathSprint: () -> Unit = {},
    onOpenKnowledgeAtlas: () -> Unit = {},
    onOpenSpeedReader: () -> Unit = {},
    onOpenTypingTest: () -> Unit = {},
    onOpenGpaCalc: () -> Unit = {},
    onOpenIntervals: () -> Unit = {},
    onOpenMassiveLessons: (String) -> Unit = {},
    onOpenProfile: () -> Unit,
    onOpenAdmin: () -> Unit,
    onClaimDailyReward: () -> Unit,
) {
    val context = LocalContext.current
    androidx.compose.runtime.LaunchedEffect(context) {
        VexoraVoicePrefs.ensureLoaded(context)
    }
    val activeVoice by VexoraVoicePrefs.preset.collectAsStateWithLifecycle()
    val heartsState = rememberVexoraHearts()
    val studyState = rememberStudyToolsState()
    val (level, intoXp, neededXp) = LevelCalculator.currentLevelProgress(profile.xp.toInt())
    val xpFraction = intoXp.toFloat() / neededXp.toFloat()
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val dailyClaimed = profile.lastDailyClaimDate == today
    val dailyMissions = AcademyContent.missions.filter { it.period == MissionPeriod.DIARIA }
    val totalLessonsDone = AcademyContent.lessons.count { it.id in profile.completedLessonIds }
    val totalCodeDone = profile.codeChallengesCompleted.toInt().coerceAtMost(AcademyContent.codeChallenges.size)
    val totalAchDone = AcademyContent.achievements.count { it.id in profile.unlockedAchievements }
    var selectedToolCategory by remember { mutableStateOf("Todas") }
    var toolSearchQuery by remember { mutableStateOf("") }
    val tq = toolSearchQuery.trim().lowercase()
    fun matchesSearch(keywords: String): Boolean = tq.isEmpty() || keywords.contains(tq)
    val habitsDoneToday = studyState.habits.count { it.isDoneToday(studyState.todayKey) }
    val showEstudio = (selectedToolCategory == "Todas" || selectedToolCategory == "Estudio") &&
        matchesSearch("flashcards pomodoro enfoque notas apuntes agenda escolar tareas lector rapido rsvp mecanografia escribir teclado promedio gpa calificaciones intervalos hiit descanso visual 20-20-20 estudio")
    val showCiencia = (selectedToolCategory == "Todas" || selectedToolCategory == "Ciencia") &&
        matchesSearch("code lab codigo calculadora formulas guia conversor tabla periodica quimica calculo mental sprint matematicas ciencia")
    val showVida = (selectedToolCategory == "Todas" || selectedToolCategory == "Vida") &&
        matchesSearch("habitos rutinas finanzas interes ahorro ingles voz vocabulario atlas saber respiracion calma vida")
    val showJuegos = (selectedToolCategory == "Todas" || selectedToolCategory == "Juegos") &&
        matchesSearch("reto relampago quiz memoria pares ahorcado saber juegos")

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Top Student HUD & Logo
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenProfile),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AvatarBadge(profile.avatarId, profile.equippedFrame, profile.equippedPet, size = 48.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VexoraTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Nivel $level • $intoXp/$neededXp XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraCyan,
                                )
                                Spacer(Modifier.height(3.dp))
                                XpProgressBar(xpFraction, Modifier.width(130.dp))
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HeartsHudPill(heartsState = heartsState, onClick = onContinueLearning)
                            if (isAdmin) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = VexoraPurple.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, VexoraPurple),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("open_admin_button")
                                        .clickable(onClick = onOpenAdmin),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Default.AdminPanelSettings, "Panel Admin", tint = VexoraGold, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Admin", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatsTopPills(profile.coins, profile.gems, profile.streakDays, onShopClick = onOpenShop)
                        }
                        Surface(
                            shape = CircleShape,
                            color = VexoraSurface,
                            border = BorderStroke(1.dp, VexoraGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quick_shop_button")
                                .clickable(onClick = onOpenShop),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Storefront, "Tienda Virtual", tint = VexoraGold, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }

            // 2. Hero Academy Banner & Primary CTAs (responsive, zero clipping)
            item {
                GlassCard(glowColor = VexoraCyan, cornerRadius = 26.dp) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AcademyHeroIllustration(
                            modifier = Modifier
                                .matchParentSize()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            VexoraLogoBadge(showTagline = true, crestSize = 54.dp)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = VexoraCyan.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.55f)),
                                modifier = Modifier.testTag("home_version_badge"),
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME} • Ultra Pro • 500K Código + Consola App/Web",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = VexoraCyan,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                NeonGameButton(
                                    text = "500K\nCódigo",
                                    icon = Icons.Default.Code,
                                    startColor = VexoraRoyalBlue,
                                    endColor = VexoraCyan,
                                    modifier = Modifier.weight(1f),
                                    testTag = "home_500k_code_button",
                                    onClick = { onOpenCodeLabMode("500k") },
                                )
                                NeonGameButton(
                                    text = "Consola\nApp & Web",
                                    icon = Icons.Default.PlayArrow,
                                    startColor = VexoraViolet,
                                    endColor = VexoraPurple,
                                    modifier = Modifier.weight(1f),
                                    testTag = "home_ide_console_button",
                                    onClick = { onOpenCodeLabMode("console") },
                                )
                            }
                        }
                    }
                }
            }

            // 2.5 Quick Mastery Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HomeQuickStatPill(
                        label = "Lecciones",
                        value = "$totalLessonsDone/${AcademyContent.lessons.size}",
                        color = VexoraCyan,
                        modifier = Modifier.weight(1f).clickable(onClick = onContinueLearning),
                    )
                    HomeQuickStatPill(
                        label = "Exámenes",
                        value = "${profile.examsCompleted}",
                        color = VexoraPurple,
                        modifier = Modifier.weight(1f).clickable(onClick = onOpenExams),
                    )
                    HomeQuickStatPill(
                        label = "Retos • Logros",
                        value = "$totalCodeDone/${AcademyContent.codeChallenges.size} • $totalAchDone/${AcademyContent.achievements.size}",
                        color = VexoraGold,
                        modifier = Modifier.weight(1f).clickable(onClick = onOpenMissions),
                    )
                }
            }

            // 2.7 Smart Resume Card ("Tu próximo desafío")
            item {
                val nextSubject = remember(profile.completedLessonIds) {
                    AcademyContent.subjects.firstOrNull { subj ->
                        val ls = AcademyContent.lessonsForSubject(subj.id)
                        ls.any { it.id !in profile.completedLessonIds }
                    } ?: AcademyContent.subjects.first()
                }
                val subjLessons = remember(nextSubject.id) { AcademyContent.lessonsForSubject(nextSubject.id) }
                val subjDone = remember(subjLessons, profile.completedLessonIds) {
                    subjLessons.count { it.id in profile.completedLessonIds }
                }
                val subjRatio = if (subjLessons.isEmpty()) 0f else subjDone.toFloat() / subjLessons.size.toFloat()
                val subjPct = (subjRatio * 100).toInt()

                GlassCard(
                    glowColor = nextSubject.color,
                    cornerRadius = 22.dp,
                    modifier = Modifier.fillMaxWidth().testTag("home_smart_resume_card"),
                    onClick = { onOpenSubject(nextSubject.id) },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Brush.linearGradient(listOf(nextSubject.color, nextSubject.accentColor))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = subjectIcon(nextSubject.iconKey),
                                contentDescription = nextSubject.name,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "TU PRÓXIMO DESAFÍO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = nextSubject.accentColor,
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = nextSubject.color.copy(alpha = 0.22f),
                                ) {
                                    Text(
                                        text = "$subjPct%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VexoraTextPrimary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                                    )
                                }
                            }
                            Text(
                                text = nextSubject.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = VexoraTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            XpProgressBar(
                                progress = subjRatio,
                                modifier = Modifier.fillMaxWidth().height(7.dp),
                                startColor = nextSubject.color,
                                endColor = nextSubject.accentColor,
                            )
                            Text(
                                text = "Hoy: ${studyState.todayFocusMinutes}/${studyState.dailyGoalMinutes} min • $subjDone/${subjLessons.size} lecc.",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = nextSubject.color.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, nextSubject.accentColor.copy(alpha = 0.65f)),
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Continuar ${nextSubject.name}",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 3. Announcement banner if admin posted one
            if (announcements.isNotEmpty()) {
                item {
                    val latest = announcements.first()
                    GlassCard(glowColor = VexoraGold) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Campaign, "Actualización", tint = VexoraGold, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(latest.title, style = MaterialTheme.typography.titleSmall, color = VexoraGold)
                                Text(latest.body, style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary, maxLines = 2)
                            }
                        }
                    }
                }
            }

            // 4. Daily Missions Card
            item {
                GlassCard(glowColor = VexoraGold) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Flag, "Misiones Diarias", tint = VexoraGold, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Misiones Diarias", style = MaterialTheme.typography.titleLarge, color = VexoraGold)
                        }
                        dailyMissions.forEach { mission ->
                            val current = mission.progressSelector(profile).coerceAtMost(mission.target)
                            val claimed = mission.id in profile.claimedMissionIds
                            val ratio = if (mission.target == 0) 0f else current.toFloat() / mission.target.toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = mission.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (claimed) VexoraEmerald else VexoraTextPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "$current/${mission.target}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VexoraCyan,
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = (if (claimed) VexoraEmerald else VexoraGold).copy(alpha = 0.22f),
                                        border = BorderStroke(0.8.dp, (if (claimed) VexoraEmerald else VexoraGold).copy(alpha = 0.6f)),
                                    ) {
                                        Text(
                                            text = if (claimed) "✓" else "+${mission.coinsReward}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (claimed) VexoraEmerald else VexoraGold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                XpProgressBar(
                                    progress = ratio,
                                    modifier = Modifier.fillMaxWidth().height(6.dp),
                                    startColor = if (claimed) VexoraEmerald else VexoraAmber,
                                    endColor = if (claimed) VexoraCyan else VexoraGold,
                                )
                            }
                        }
                        NeonGameButton(
                            text = "Ver Todas las Misiones",
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            startColor = VexoraAmber,
                            endColor = VexoraGold,
                            textColor = VexoraVoid,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "all_missions_button",
                            onClick = onOpenMissions,
                        )
                    }
                }
            }

            // 5. Nuestras Academias (8 glowing color-coded subject cards)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Nuestras Academias",
                            style = MaterialTheme.typography.headlineMedium,
                            color = VexoraTextPrimary,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VexoraCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.55f)),
                        ) {
                            Text(
                                text = "${MassiveCurriculumEngine.TOTAL_TRACK_COUNT} Opciones • ${formatNumber(MassiveCurriculumEngine.TOTAL_LESSONS.toLong())} Lecciones",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(AcademyContent.subjects, key = { it.id }) { subject ->
                            val lessons = AcademyContent.lessonsForSubject(subject.id)
                            val done = lessons.count { it.id in profile.completedLessonIds }
                            GlassCard(
                                glowColor = subject.color,
                                modifier = Modifier
                                    .width(156.dp)
                                    .testTag("academy_card_${subject.id}"),
                                onClick = { onOpenSubject(subject.id) },
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Brush.linearGradient(listOf(subject.color, subject.accentColor))),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = subjectIcon(subject.iconKey),
                                            contentDescription = subject.name,
                                            tint = Color.White,
                                            modifier = Modifier.size(30.dp),
                                        )
                                    }
                                    Text(
                                        text = subject.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = VexoraTextPrimary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        minLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val subProgress = if (lessons.isEmpty()) 0f else done.toFloat() / lessons.size.toFloat()
                                    Text(
                                        text = "$done/${lessons.size} + 20,000 lecc.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraTextSecondary,
                                    )
                                    XpProgressBar(
                                        progress = subProgress,
                                        modifier = Modifier.fillMaxWidth().height(5.dp),
                                        startColor = subject.color,
                                        endColor = subject.accentColor,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = subject.color,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "Entrar »",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5.25 Biblioteca 620,000 Lecciones Ultra Pro (20,000 en cada una de las 31 opciones)
            item {
                val totalMassive = MassiveCurriculumEngine.TOTAL_LESSONS
                GlassCard(
                    glowColor = VexoraGold,
                    cornerRadius = 22.dp,
                    modifier = Modifier.testTag("home_massive_lessons_card"),
                    onClick = { onOpenMassiveLessons("all") },
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(VexoraGold, VexoraAmber))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.LibraryBooks, "Biblioteca 620,000 Lecciones", tint = VexoraVoid, modifier = Modifier.size(28.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Biblioteca ${formatNumber(totalMassive.toLong())} Lecciones",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VexoraGold,
                            )
                            Text(
                                text = "20,000 lecciones por opción • Mapa Orbital Vexora con candado y estrellas",
                                style = MaterialTheme.typography.bodySmall,
                                color = VexoraTextSecondary,
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "Abrir biblioteca", tint = VexoraGold)
                    }
                }
            }

            // 5.5 Exámenes Pro Banner (70+ questions + AI generator)
            item {
                GlassCard(glowColor = VexoraPurple, cornerRadius = 22.dp, onClick = onOpenExams) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(VexoraViolet, VexoraCyan))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Quiz, "Centro de Exámenes", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Centro de Exámenes Pro",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = VexoraGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${AcademyContent.questions.size} preguntas • ${AcademyContent.subjects.size} academias • ${profile.examsCompleted} hechos",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        NeonGameButton(
                            text = "Practicar »",
                            startColor = VexoraViolet,
                            endColor = VexoraPurple,
                            testTag = "home_exams_button",
                            onClick = onOpenExams,
                        )
                    }
                }
            }

            // 5.6 Herramientas Ultra Pro (17 herramientas con filtro por categoría)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Herramientas Ultra Pro",
                            style = MaterialTheme.typography.headlineMedium,
                            color = VexoraTextPrimary,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VexoraEmerald.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, VexoraEmerald.copy(alpha = 0.55f)),
                        ) {
                            Text(
                                text = "Hoy: ${studyState.todayFocusMinutes}/${studyState.dailyGoalMinutes}m • H:$habitsDoneToday/${studyState.habits.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraEmerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    XpProgressBar(
                        progress = studyState.goalProgress,
                        modifier = Modifier.fillMaxWidth().height(7.dp),
                        startColor = VexoraCyan,
                        endColor = VexoraEmerald,
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VexoraGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, VexoraGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("home_tools_5000_strip")
                            .clickable { onOpenMassiveLessons("flashcards") },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.LibraryBooks, null, tint = VexoraGold, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Cada una de las 23 herramientas incluye 20,000 lecciones",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = VexoraGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text("Ver »", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = VexoraGold)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val cats = listOf("Todas", "Estudio", "Ciencia", "Vida", "Juegos")
                        items(cats) { cat ->
                            val selected = selectedToolCategory == cat
                            val accent = when (cat) {
                                "Estudio" -> VexoraCyan
                                "Ciencia" -> VexoraEmerald
                                "Vida" -> VexoraGold
                                "Juegos" -> VexoraPurple
                                else -> VexoraElectricBlue
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) accent.copy(alpha = 0.25f) else VexoraSurface,
                                border = BorderStroke(1.dp, if (selected) accent else accent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_tool_filter_$cat")
                                    .clickable { selectedToolCategory = cat },
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal),
                                    color = if (selected) accent else VexoraTextSecondary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = toolSearchQuery,
                        onValueChange = { toolSearchQuery = it },
                        placeholder = { Text("Buscar entre 23 herramientas...") },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = VexoraCyan) },
                        trailingIcon = {
                            if (toolSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { toolSearchQuery = "" }) {
                                    Icon(Icons.Default.Close, "Limpiar búsqueda", tint = VexoraTextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("home_tool_search_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VexoraCyan,
                            unfocusedBorderColor = VexoraCyan.copy(alpha = 0.35f),
                            focusedTextColor = VexoraTextPrimary,
                            unfocusedTextColor = VexoraTextPrimary,
                            focusedContainerColor = VexoraSurface,
                            unfocusedContainerColor = VexoraSurface,
                        ),
                    )
                    if (showEstudio) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProToolTile(
                                title = "Flashcards Pro",
                                subtitle = "${studyState.masteredCardIds.size}/${AcademyContent.lessons.size} dominadas",
                                icon = Icons.Default.Style,
                                accent = VexoraCyan,
                                modifier = Modifier.weight(1f),
                                testTag = "home_flashcards_tile",
                                onClick = onOpenFlashcards,
                            )
                            ProToolTile(
                                title = "Enfoque Pomodoro",
                                subtitle = "${studyState.totalFocusSessions} sesiones • meta ${studyState.dailyGoalMinutes}m",
                                icon = Icons.Default.Timer,
                                accent = VexoraEmerald,
                                modifier = Modifier.weight(1f),
                                testTag = "home_focus_tile",
                                onClick = onOpenFocus,
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProToolTile(
                                title = "Mis Notas",
                                subtitle = "${studyState.notes.size} apuntes con voz",
                                icon = Icons.Default.MenuBook,
                                accent = VexoraGold,
                                modifier = Modifier.weight(1f),
                                testTag = "home_notes_tile",
                                onClick = onOpenNotes,
                            )
                            val pendingTasks = studyState.tasks.count { !it.done }
                            ProToolTile(
                                title = "Agenda Escolar",
                                subtitle = "$pendingTasks pendientes",
                                icon = Icons.Default.CalendarMonth,
                                accent = VexoraCyan,
                                modifier = Modifier.weight(1f),
                                testTag = "home_planner_tile",
                                onClick = onOpenPlanner,
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProToolTile(
                                title = "Lector Rápido",
                                subtitle = "Récord: ${studyState.bestReadingWpm} PPM",
                                icon = Icons.Default.AutoStories,
                                accent = VexoraElectricBlue,
                                modifier = Modifier.weight(1f),
                                testTag = "home_speed_reader_tile",
                                onClick = onOpenSpeedReader,
                            )
                            ProToolTile(
                                title = "Mecanografía Pro",
                                subtitle = "Récord: ${studyState.bestTypingWpm} PPM",
                                icon = Icons.Default.Keyboard,
                                accent = VexoraPurple,
                                modifier = Modifier.weight(1f),
                                testTag = "home_typing_tile",
                                onClick = onOpenTypingTest,
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProToolTile(
                                title = "Promedio Pro",
                                subtitle = "${studyState.grades.size} materias • GPA",
                                icon = Icons.Default.Grade,
                                accent = VexoraGold,
                                modifier = Modifier.weight(1f),
                                testTag = "home_gpa_tile",
                                onClick = onOpenGpaCalc,
                            )
                            ProToolTile(
                                title = "Intervalos 20-20",
                                subtitle = "${studyState.intervalSessions} ciclos • ojos",
                                icon = Icons.Default.Visibility,
                                accent = VexoraEmerald,
                                modifier = Modifier.weight(1f),
                                testTag = "home_intervals_tile",
                                onClick = onOpenIntervals,
                            )
                        }
                    }
                    if (showCiencia) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProToolTile(
                                title = "Code Lab",
                                subtitle = "$totalCodeDone/${AcademyContent.codeChallenges.size} retos resueltos",
                                icon = Icons.Default.Code,
                                accent = VexoraPurple,
                                modifier = Modifier.weight(1f),
                                testTag = "home_codelab_tile",
                                onClick = onOpenCodeLab,
                            )
                            ProToolTile(
                                title = "Calculadora Pro",
                                subtitle = "Científica + voz",
                                icon = Icons.Default.Calculate,
                                accent = VexoraElectricBlue,
                                modifier = Modifier.weight(1f),
                                testTag = "home_calculator_tile",
                                onClick = onOpenCalculator,
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProToolTile(
                                title = "Fórmulas y Guía",
                                subtitle = "8 academias • copiar",
                                icon = Icons.Default.Functions,
                                accent = VexoraAmber,
                                modifier = Modifier.weight(1f),
                                testTag = "home_formulas_tile",
                                onClick = onOpenFormulas,
                            )
                            ProToolTile(
                                title = "Conversor Pro",
                                subtitle = "6 categorías offline",
                                icon = Icons.Default.SwapHoriz,
                                accent = VexoraEmerald,
                                modifier = Modifier.weight(1f),
                                testTag = "home_converter_tile",
                                onClick = onOpenConverter,
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProToolTile(
                                title = "Tabla Periódica",
                                subtitle = "Quiz: ${studyState.bestPeriodicScore}/6 • 28 elem.",
                                icon = Icons.Default.Science,
                                accent = VexoraCyan,
                                modifier = Modifier.weight(1f),
                                testTag = "home_periodic_tile",
                                onClick = onOpenPeriodicTable,
                            )
                            ProToolTile(
                                title = "Cálculo Mental",
                                subtitle = "Récord: ${studyState.bestMathSprintScore} pts • 45s",
                                icon = Icons.Default.Speed,
                                accent = VexoraGold,
                                modifier = Modifier.weight(1f),
                                testTag = "home_math_sprint_tile",
                                onClick = onOpenMathSprint,
                            )
                        }
                    }
                    if (showVida) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProToolTile(
                                title = "Hábitos Pro",
                                subtitle = "$habitsDoneToday/${studyState.habits.size} hechos hoy",
                                icon = Icons.Default.Checklist,
                                accent = VexoraEmerald,
                                modifier = Modifier.weight(1f),
                                testTag = "home_habits_tile",
                                onClick = onOpenHabits,
                            )
                            ProToolTile(
                                title = "Finanzas Pro",
                                subtitle = "Interés y 50/30/20",
                                icon = Icons.Default.Savings,
                                accent = VexoraGold,
                                modifier = Modifier.weight(1f),
                                testTag = "home_savings_tile",
                                onClick = onOpenSavings,
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProToolTile(
                                title = "Inglés & Voz",
                                subtitle = "${studyState.learnedVocabIds.size} frases + quiz",
                                icon = Icons.Default.Translate,
                                accent = VexoraElectricBlue,
                                modifier = Modifier.weight(1f),
                                testTag = "home_vocab_tile",
                                onClick = onOpenVocabTrainer,
                            )
                            ProToolTile(
                                title = "Atlas del Saber",
                                subtitle = "${studyState.favoriteAtlasIds.size} fav • 16 cápsulas",
                                icon = Icons.Default.Explore,
                                accent = VexoraPurple,
                                modifier = Modifier.weight(1f),
                                testTag = "home_atlas_tile",
                                onClick = onOpenKnowledgeAtlas,
                            )
                        }
                        GlassCard(glowColor = VexoraCyan, cornerRadius = 20.dp, onClick = onOpenBreathing) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(VexoraCyan, VexoraEmerald))),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.SelfImprovement, "Respiración y Calma", tint = VexoraVoid, modifier = Modifier.size(26.dp))
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Respiración y Calma",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = VexoraCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "3 técnicas con guía de voz • ${studyState.breathingSessions} sesiones",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraTextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                NeonGameButton(
                                    text = "Iniciar",
                                    startColor = VexoraCyan,
                                    endColor = VexoraEmerald,
                                    textColor = VexoraVoid,
                                    testTag = "home_breathing_button",
                                    onClick = onOpenBreathing,
                                )
                            }
                        }
                    }
                    if (showJuegos) {
                        GlassCard(glowColor = VexoraGold, cornerRadius = 20.dp, onClick = onOpenSpeedQuiz) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(VexoraAmber, VexoraGold))),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.Bolt, "Reto Relámpago", tint = VexoraVoid, modifier = Modifier.size(28.dp))
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Reto Relámpago 60s",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = VexoraGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Récord: ${studyState.bestSpeedScore} pts • Combos ×3",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraTextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                NeonGameButton(
                                    text = "¡Jugar!",
                                    startColor = VexoraAmber,
                                    endColor = VexoraGold,
                                    textColor = VexoraVoid,
                                    testTag = "home_speed_quiz_button",
                                    onClick = onOpenSpeedQuiz,
                                )
                            }
                        }
                        GlassCard(glowColor = VexoraEmerald, cornerRadius = 20.dp, onClick = onOpenMemoryGame) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(VexoraEmerald, VexoraCyan))),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.Extension, "Memoria Vexora", tint = VexoraVoid, modifier = Modifier.size(26.dp))
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Memoria Vexora (Pares)",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = VexoraEmerald,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (studyState.bestMemoryMoves > 0) "Récord: ${studyState.bestMemoryMoves} jugadas • 3 niveles" else "Empareja conceptos y gana XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraTextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                NeonGameButton(
                                    text = "Jugar",
                                    startColor = VexoraEmerald,
                                    endColor = VexoraCyan,
                                    textColor = VexoraVoid,
                                    testTag = "home_memory_button",
                                    onClick = onOpenMemoryGame,
                                )
                            }
                        }
                        GlassCard(glowColor = VexoraPurple, cornerRadius = 20.dp, onClick = onOpenWordGame) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(VexoraViolet, VexoraPurple))),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.Spellcheck, "Ahorcado Pro", tint = Color.White, modifier = Modifier.size(26.dp))
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Ahorcado del Saber",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = VexoraPurple,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Récord racha: ${studyState.bestWordStreak} • 8 academias",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraTextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                NeonGameButton(
                                    text = "Jugar",
                                    startColor = VexoraViolet,
                                    endColor = VexoraPurple,
                                    testTag = "home_wordgame_button",
                                    onClick = onOpenWordGame,
                                )
                            }
                        }
                    }
                    if (!showEstudio && !showCiencia && !showVida && !showJuegos) {
                        GlassCard(glowColor = VexoraCyan, cornerRadius = 18.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("No encontramos esa herramienta.", style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                                NeonGameButton(
                                    text = "Ver las 23 herramientas",
                                    startColor = VexoraCyan,
                                    endColor = VexoraElectricBlue,
                                    textColor = VexoraVoid,
                                    onClick = {
                                        toolSearchQuery = ""
                                        selectedToolCategory = "Todas"
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // 6. Progress + Daily Reward row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassCard(glowColor = VexoraCyan, modifier = Modifier.weight(1f)) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Tu Progreso", style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                            RadialLevelRing(level = level, progress = xpFraction, size = 82.dp)
                            Text("XP: $intoXp / $neededXp", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                            Text("Monedas: ${formatNumber(profile.coins)}", style = MaterialTheme.typography.labelSmall, color = VexoraGold)
                        }
                    }
                    GlassCard(glowColor = VexoraGold, modifier = Modifier.weight(1f)) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Recompensas", style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(listOf(VexoraAmber, Color(0xFFEF4444)))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.CardGiftcard, "Recompensa diaria", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                            Text(
                                text = if (dailyClaimed) "¡Reclamado hoy!" else "Monedas y gemas (XP en desafíos)",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraTextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            NeonGameButton(
                                text = if (dailyClaimed) "Listo ✓" else "Reclamar",
                                enabled = !dailyClaimed,
                                startColor = VexoraAmber,
                                endColor = VexoraGold,
                                textColor = VexoraVoid,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "claim_daily_reward_button",
                                onClick = onClaimDailyReward,
                            )
                        }
                    }
                }
            }

            // 7. Global Ranking Preview + VEXORA AI Assistant
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassCard(glowColor = VexoraElectricBlue, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EmojiEvents, "Ranking", tint = VexoraGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Clasificación", style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                            }
                            val top3 = leaderboard.take(3)
                            if (top3.isEmpty()) {
                                Text("Aún no hay registros.", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                            } else {
                                top3.forEachIndexed { idx, entry ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${idx + 1}. ${entry.displayName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexoraTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = "${formatNumber(entry.xp)} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexoraGold,
                                        )
                                    }
                                }
                            }
                            NeonGameButton(
                                text = "Ver Ranking",
                                startColor = VexoraRoyalBlue,
                                endColor = VexoraCyan,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "home_ranking_button",
                                onClick = onOpenRanking,
                            )
                        }
                    }

                    GlassCard(glowColor = activeVoice.accentColor, modifier = Modifier.weight(1f), onClick = onOpenAi) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(activeVoice.personaName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = activeVoice.accentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            VirtualTeacherAvatar(size = 76.dp, isActive = true, accentColor = activeVoice.accentColor)
                            Text("Voz ${activeVoice.label} • IA en vivo", style = MaterialTheme.typography.labelSmall, color = VexoraCyan, textAlign = TextAlign.Center)
                            NeonGameButton(
                                text = "Entrar a Clase »",
                                startColor = VexoraViolet,
                                endColor = activeVoice.accentColor,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "home_ai_button",
                                onClick = onOpenAi,
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun HomeQuickStatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.65f), color.copy(alpha = 0.22f))),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = color,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = VexoraTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ProToolTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit,
) {
    GlassCard(
        glowColor = accent,
        cornerRadius = 18.dp,
        modifier = modifier.testTag(testTag),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.32f), accent.copy(alpha = 0.14f))))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = VexoraTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = accent.copy(alpha = 0.72f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
