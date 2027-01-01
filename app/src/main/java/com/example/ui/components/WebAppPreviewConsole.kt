package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraVoid

/**
 * Sandboxed live HTML/CSS/JS preview panel for learning Web & App development.
 * Disables file/content access, blocks external navigation, omits JS interfaces,
 * and forwards console.log messages safely to the IDE output console.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebAppPreviewConsole(
    htmlContent: String,
    runVersion: Int,
    onConsoleLog: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnLog by rememberUpdatedState(onConsoleLog)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(VexoraVoid)
            .border(1.2.dp, VexoraCyan.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0C152B))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Web, contentDescription = "Vista previa web", tint = VexoraCyan, modifier = Modifier.size(16.dp))
                Text(
                    text = "Vista Previa en Vivo (Sandbox)",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexoraCyan,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(Modifier.size(8.dp).background(VexoraRose, CircleShape))
                Box(Modifier.size(8.dp).background(VexoraGold, CircleShape))
                Box(Modifier.size(8.dp).background(VexoraEmerald, CircleShape))
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp),
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = false
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        settings.builtInZoomControls = false
                        settings.displayZoomControls = false
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        setBackgroundColor(android.graphics.Color.parseColor("#071226"))
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?,
                            ): Boolean {
                                // Block all external URL navigation from user-written code
                                return true
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                val msg = consoleMessage?.message().orEmpty()
                                if (msg.isNotBlank()) {
                                    val prefix = when (consoleMessage?.messageLevel()) {
                                        ConsoleMessage.MessageLevel.ERROR -> "[ERROR]"
                                        ConsoleMessage.MessageLevel.WARNING -> "[WARN]"
                                        else -> "[log]"
                                    }
                                    val lineNo = consoleMessage?.lineNumber() ?: 0
                                    val suffix = if (prefix == "[ERROR]" && lineNo > 0) " (línea $lineNo)" else ""
                                    currentOnLog("$prefix $msg$suffix")
                                }
                                return true
                            }
                        }
                        tag = runVersion
                        loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
                    }
                },
                update = { webView ->
                    val lastRun = webView.tag as? Int ?: -1
                    if (lastRun != runVersion) {
                        webView.tag = runVersion
                        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
                    }
                },
                onRelease = { webView ->
                    webView.stopLoading()
                    webView.destroy()
                },
            )
        }
    }
}
