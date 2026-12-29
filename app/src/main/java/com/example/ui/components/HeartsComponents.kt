package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.HeartsState
import com.example.core.VexoraHeartsManager
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid

@Composable
fun HeartsRow(
    hearts: Int,
    maxHearts: Int = VexoraHeartsManager.MAX_HEARTS,
    iconSize: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(maxHearts) { idx ->
            val filled = idx < hearts
            Icon(
                imageVector = if (filled) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (filled) "Corazón activo" else "Corazón vacío",
                tint = if (filled) VexoraRose else VexoraTextSecondary.copy(alpha = 0.55f),
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Composable
fun HeartsHudPill(
    heartsState: HeartsState,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val locked = heartsState.isLockedOut
    val pulse by rememberInfiniteTransition(label = "hearts_pill_pulse").animateFloat(
        initialValue = if (locked) 0.94f else 1f,
        targetValue = if (locked) 1.04f else 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "hp_scale",
    )
    val accent = when {
        locked -> VexoraRose
        heartsState.hearts <= 1 -> VexoraRose
        heartsState.hearts <= 2 -> VexoraGold
        else -> VexoraRose
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = if (locked) VexoraRose.copy(alpha = 0.22f) else VexoraSurface,
        border = BorderStroke(1.1.dp, accent.copy(alpha = if (locked) 0.9f else 0.65f)),
        modifier = modifier
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            }
            .testTag("hearts_hud_pill")
            .then(
                if (onClick != null) Modifier.minimumInteractiveComponentSize().clickable(onClick = onClick)
                else Modifier
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = if (locked) Icons.Default.HourglassTop else Icons.Default.Favorite,
                contentDescription = if (locked) "Recargando corazones" else "Corazones",
                tint = accent,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = if (locked) {
                    heartsState.formattedCountdown()
                } else {
                    "${heartsState.hearts}/${VexoraHeartsManager.MAX_HEARTS}"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = if (locked) Color.White else VexoraTextPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun OutOfHeartsCard(
    heartsState: HeartsState,
    modifier: Modifier = Modifier,
    onOpenTeacher: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
) {
    GlassCard(
        glowColor = VexoraRose,
        cornerRadius = 24.dp,
        modifier = modifier.fillMaxWidth().testTag("out_of_hearts_card"),
    ) {
        Column(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(VexoraRose, Color(0xFF9F1239)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "Sin corazones",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp),
                )
            }

            Text(
                text = "¡Te quedaste sin corazones!",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = VexoraRose,
                textAlign = TextAlign.Center,
            )

            HeartsRow(hearts = 0, maxHearts = VexoraHeartsManager.MAX_HEARTS, iconSize = 24.dp)

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = VexoraVoid,
                border = BorderStroke(1.2.dp, VexoraRose.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = VexoraGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Recarga en 5 horas",
                            style = MaterialTheme.typography.labelLarge,
                            color = VexoraGold,
                        )
                    }
                    Text(
                        text = heartsState.formattedCountdown(),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.testTag("hearts_countdown_text"),
                    )
                    XpProgressBar(
                        progress = heartsState.rechargeProgress,
                        modifier = Modifier.fillMaxWidth().height(7.dp),
                        startColor = VexoraRose,
                        endColor = VexoraGold,
                    )
                }
            }

            Text(
                text = "Perdiste tus 5 corazones. Espera a que termine el temporizador para recuperar los 5 y volver a jugar lecciones y exámenes. Mientras tanto puedes repasar con el Maestro Virtual.",
                style = MaterialTheme.typography.bodySmall,
                color = VexoraTextSecondary,
                textAlign = TextAlign.Center,
            )

            if (onOpenTeacher != null) {
                NeonGameButton(
                    text = "Repasar con Maestro Virtual",
                    icon = Icons.Default.Psychology,
                    startColor = VexoraViolet,
                    endColor = VexoraPurple,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "out_of_hearts_teacher_button",
                    onClick = onOpenTeacher,
                )
            }
            if (onClose != null) {
                NeonGameButton(
                    text = "Entendido",
                    startColor = VexoraBorder,
                    endColor = VexoraCyan.copy(alpha = 0.65f),
                    textColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "out_of_hearts_close_button",
                    onClick = onClose,
                )
            }
        }
    }
}
