package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AcademyContent
import com.example.model.MissionItem
import com.example.model.MissionPeriod
import com.example.model.StudentProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid

@Composable
fun MissionsScreen(
    profile: StudentProfile,
    onBack: () -> Unit = {},
    onClaimMission: (MissionItem) -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) } // 0 = Misiones, 1 = Logros y Trofeos
    var periodFilter by remember { mutableStateOf<MissionPeriod?>(null) }

    val claimedCount = remember(profile.claimedMissionIds) {
        AcademyContent.missions.count { it.id in profile.claimedMissionIds }
    }
    val readyCount = remember(profile) {
        AcademyContent.missions.count { it.id !in profile.claimedMissionIds && it.progressSelector(profile) >= it.target }
    }
    val unlockedAchCount = remember(profile) {
        AcademyContent.achievements.count { it.id in profile.unlockedAchievements || it.condition(profile) }
    }
    val visibleMissions = remember(periodFilter) {
        if (periodFilter == null) AcademyContent.missions
        else AcademyContent.missions.filter { it.period == periodFilter }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("missions_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver al inicio", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                        Text("Misiones y Logros", style = MaterialTheme.typography.headlineMedium, color = VexoraTextPrimary)
                        Text("Cumple metas reales para reclamar XP, monedas y gemas.", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                    }
                }
            }

            // Ultra Pro Progress Summary Banner
            item {
                GlassCard(glowColor = if (readyCount > 0) VexoraGold else VexoraCyan) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MissionStatPill("Listas", "$readyCount", if (readyCount > 0) VexoraGold else VexoraCyan, Modifier.weight(1f))
                            MissionStatPill("Reclamadas", "$claimedCount/${AcademyContent.missions.size}", VexoraEmerald, Modifier.weight(1f))
                            MissionStatPill("Logros", "$unlockedAchCount/${AcademyContent.achievements.size}", VexoraPurple, Modifier.weight(1f))
                        }
                        val overall = (claimedCount + unlockedAchCount).toFloat() /
                            (AcademyContent.missions.size + AcademyContent.achievements.size).coerceAtLeast(1).toFloat()
                        XpProgressBar(overall, Modifier.fillMaxWidth(), VexoraGold, VexoraEmerald)
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Misiones", "Logros y Trofeos").forEachIndexed { idx, label ->
                        val active = tab == idx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) VexoraGold else VexoraSurface,
                            border = BorderStroke(1.dp, if (active) VexoraGold else VexoraBorder),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { tab = idx },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) VexoraVoid else Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp),
                            )
                        }
                    }
                }
            }

            if (tab == 0) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            PeriodFilterChip("Todas", periodFilter == null) { periodFilter = null }
                        }
                        items(MissionPeriod.entries) { period ->
                            PeriodFilterChip(
                                period.name.lowercase().replaceFirstChar { it.uppercase() },
                                periodFilter == period,
                            ) { periodFilter = period }
                        }
                    }
                }
                items(visibleMissions, key = { it.id }) { mission ->
                    val progress = mission.progressSelector(profile).coerceAtMost(mission.target)
                    val claimed = mission.id in profile.claimedMissionIds
                    val ready = progress >= mission.target && !claimed
                    GlassCard(glowColor = if (claimed) VexoraEmerald else if (ready) VexoraGold else VexoraCyan) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Flag, null, tint = if (ready) VexoraGold else if (claimed) VexoraEmerald else VexoraCyan, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(mission.title, style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                                        Text("${mission.period.name} • ${mission.description}", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                    }
                                }
                                Text("$progress/${mission.target}", style = MaterialTheme.typography.labelLarge, color = if (ready) VexoraGold else VexoraCyan)
                            }
                            XpProgressBar(
                                progress.toFloat() / mission.target.toFloat(),
                                Modifier.fillMaxWidth(),
                                if (claimed) VexoraEmerald else VexoraCyan,
                                if (ready) VexoraGold else VexoraPurple,
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("+${mission.xpReward} XP • +${mission.coinsReward}🪙 • +${mission.gemsReward}💎", style = MaterialTheme.typography.labelSmall, color = VexoraGold)
                                NeonGameButton(
                                    text = when {
                                        claimed -> "Reclamada ✓"
                                        ready -> "Reclamar"
                                        else -> "En progreso"
                                    },
                                    enabled = ready,
                                    startColor = VexoraAmber,
                                    endColor = VexoraGold,
                                    textColor = VexoraVoid,
                                    testTag = "claim_mission_${mission.id}",
                                    onClick = { onClaimMission(mission) },
                                )
                            }
                        }
                    }
                }
            } else {
                items(AcademyContent.achievements, key = { it.id }) { ach ->
                    val unlocked = ach.id in profile.unlockedAchievements || ach.condition(profile)
                    GlassCard(glowColor = if (unlocked) ach.color else VexoraBorder) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                contentDescription = ach.title,
                                tint = if (unlocked) ach.color else VexoraTextSecondary,
                                modifier = Modifier.size(34.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ach.title, style = MaterialTheme.typography.titleSmall, color = if (unlocked) VexoraTextPrimary else VexoraTextSecondary)
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                                Text("Meta: ${ach.requirementText}", style = MaterialTheme.typography.labelSmall, color = if (unlocked) VexoraEmerald else VexoraPurple)
                            }
                            if (unlocked) {
                                Icon(Icons.Default.CheckCircle, "Desbloqueado", tint = VexoraEmerald)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionStatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = VexoraVoid,
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
        }
    }
}

@Composable
private fun PeriodFilterChip(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
        border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
        modifier = Modifier.minimumInteractiveComponentSize().clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) VexoraCyan else VexoraTextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}
