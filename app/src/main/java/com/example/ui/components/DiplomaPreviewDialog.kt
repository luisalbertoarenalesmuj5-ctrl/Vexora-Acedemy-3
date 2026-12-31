package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.DiplomaPdfGenerator
import com.example.model.Certificate
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid

/**
 * Reusable Ultra Pro diploma preview dialog with real PDF export (SAF zero-permission save)
 * and direct PDF sharing (FileProvider).
 */
@Composable
fun DiplomaPreviewDialog(
    cert: Certificate,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var statusText by remember(cert.id) { mutableStateOf<String?>(null) }
    var isError by remember(cert.id) { mutableStateOf(false) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
        if (uri != null) {
            DiplomaPdfGenerator.writePdfToUri(context, cert, uri)
                .onSuccess {
                    isError = false
                    statusText = "¡Diploma PDF guardado con éxito!"
                }
                .onFailure { err ->
                    isError = true
                    statusText = err.localizedMessage ?: "No se pudo guardar el PDF."
                }
        }
    }

    val subtitleText = when {
        cert.subjectId == "codelab" ->
            "Por completar todos los Desafíos de Programación del Laboratorio de Código"
        cert.subjectId.startsWith("exam_") ->
            "Por aprobar con excelencia el examen de ${cert.subjectName}"
        else ->
            "Por completar satisfactoriamente la Academia de ${cert.subjectName}"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VexoraVoid,
        title = null,
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF0E1B42), Color(0xFF1E0F47), Color(0xFF0B1433))),
                            RoundedCornerShape(20.dp),
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(VexoraGold, VexoraCyan, VexoraGold)),
                            shape = RoundedCornerShape(20.dp),
                        )
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = "Sello de diploma",
                        tint = VexoraGold,
                        modifier = Modifier.size(50.dp),
                    )
                    Text(
                        text = "DIPLOMA DE EXCELENCIA",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = VexoraGold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "VEXORA ACADEMY • ULTRA PRO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = VexoraCyan,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text("Otorgado con honor a:", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    Text(
                        text = cert.studentName,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = VexoraTextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VexoraCyan.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = "${cert.subjectName} • Nivel ${cert.levelReached}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = VexoraGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = "Fecha: ${cert.completedDate} • ID: ${cert.certificateCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraCyan,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Certificado digital de Vexora Academy. No constituye un título académico oficial.",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraTextSecondary.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                    )
                }

                if (!statusText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = (if (isError) VexoraRose else VexoraEmerald).copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = statusText!!,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isError) VexoraRose else VexoraEmerald,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NeonGameButton(
                        text = "Guardar PDF",
                        icon = Icons.Default.Download,
                        startColor = VexoraGold,
                        endColor = Color(0xFFF59E0B),
                        textColor = VexoraVoid,
                        modifier = Modifier.weight(1f),
                        testTag = "diploma_save_pdf_button",
                        onClick = { savePdfLauncher.launch(DiplomaPdfGenerator.suggestedFileName(cert)) },
                    )
                    NeonGameButton(
                        text = "Compartir",
                        icon = Icons.Default.Share,
                        startColor = VexoraPurple,
                        endColor = VexoraCyan,
                        modifier = Modifier.weight(1f),
                        testTag = "diploma_share_pdf_button",
                        onClick = {
                            DiplomaPdfGenerator.shareCertificatePdf(context, cert)
                                .onSuccess {
                                    isError = false
                                    statusText = "Diploma PDF listo para compartir."
                                }
                                .onFailure { err ->
                                    isError = true
                                    statusText = err.localizedMessage ?: "No se pudo compartir el PDF."
                                }
                        },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = VexoraGold)
            }
        },
    )
}
