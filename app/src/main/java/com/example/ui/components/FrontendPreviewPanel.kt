package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.PreviewPayload
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperAmber
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperBlueContainer
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCrimson
import com.example.ui.theme.VesperCrimsonContainer
import com.example.ui.theme.VesperEmerald
import com.example.ui.theme.VesperEmeraldContainer
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperSurfaceCard
import com.example.ui.theme.VesperSurfaceElevated
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary
import kotlin.math.roundToInt

@Composable
fun FrontendPreviewPanel(
    payload: PreviewPayload,
    onWebLog: (String, Boolean) -> Unit,
    onQuickRun: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, VesperBorder),
        modifier = modifier
            .fillMaxSize()
            .testTag("frontend_preview_panel")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Preview header strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VesperSurfaceElevated)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = "Output preview",
                        tint = VesperBlueGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when (payload) {
                            is PreviewPayload.WebPreview -> "${payload.runtimeLabel} • ${payload.viewportMode}"
                            is PreviewPayload.VisionPreview -> payload.title
                            is PreviewPayload.PytestPreview -> "pytest • ${payload.suiteName}"
                            is PreviewPayload.CnnPreview -> "${payload.modelName} • ${payload.datasetName}"
                            is PreviewPayload.ConsoleVisualPreview -> "${payload.language.displayName} • ${payload.fileName}"
                            PreviewPayload.Idle -> "Output & Frontend Preview"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = VesperTextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VesperBlueContainer
                ) {
                    Text(
                        text = "LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = VesperBlueGlow,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            when (payload) {
                PreviewPayload.Idle -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Output / Preview ready",
                                style = MaterialTheme.typography.titleMedium,
                                color = VesperTextPrimary
                            )
                            Text(
                                text = "Tap Run to execute Python, C, C++, Rust, OpenCV, pytest, CNN, or live HTML/CSS/React UI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VesperTextSecondary
                            )
                            Surface(
                                onClick = onQuickRun,
                                shape = RoundedCornerShape(999.dp),
                                color = VesperBlueBright
                            ) {
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Run", tint = Color.White)
                                    Text("Run Active File", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                is PreviewPayload.WebPreview -> {
                    LiveWebPreviewBox(
                        htmlDocument = payload.htmlDocument,
                        onWebLog = onWebLog,
                        modifier = Modifier.weight(1f)
                    )
                }

                is PreviewPayload.VisionPreview -> {
                    VisionPreviewBox(payload = payload, modifier = Modifier.weight(1f))
                }

                is PreviewPayload.PytestPreview -> {
                    PytestPreviewBox(payload = payload, modifier = Modifier.weight(1f))
                }

                is PreviewPayload.CnnPreview -> {
                    CnnPreviewBox(payload = payload, modifier = Modifier.weight(1f))
                }

                is PreviewPayload.ConsoleVisualPreview -> {
                    ConsoleVisualBox(payload = payload, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LiveWebPreviewBox(
    htmlDocument: String,
    onWebLog: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clip(RoundedCornerShape(18.dp)),
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                setBackgroundColor(android.graphics.Color.parseColor("#0B0C0F"))
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun onLog(msg: String) {
                            onWebLog(msg, false)
                        }

                        @JavascriptInterface
                        fun onError(msg: String) {
                            onWebLog(msg, true)
                        }
                    },
                    "VesperBridge"
                )
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(
                "https://vesper.local/",
                htmlDocument,
                "text/html",
                "UTF-8",
                null
            )
        }
    )
}

@Composable
private fun VisionPreviewBox(
    payload: PreviewPayload.VisionPreview,
    modifier: Modifier = Modifier
) {
    var showOriginal by remember { mutableStateOf(false) }
    val activePath = if (showOriginal && payload.originalBitmapPath != null) {
        payload.originalBitmapPath
    } else {
        payload.processedBitmapPath
    }
    val bitmap = remember(activePath) { BitmapFactory.decodeFile(activePath) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (showOriginal) "Source: ${payload.sourceDatasetName}" else "Processed OpenCV Frame",
                style = MaterialTheme.typography.labelMedium,
                color = VesperTextSecondary
            )
            if (payload.originalBitmapPath != null) {
                Surface(
                    onClick = { showOriginal = !showOriginal },
                    shape = RoundedCornerShape(999.dp),
                    color = VesperSurfaceCard,
                    border = BorderStroke(1.dp, VesperBorderBright)
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Compare, contentDescription = "Compare original", tint = VesperBlueGlow, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (showOriginal) "Show Filtered" else "Show Original",
                            style = MaterialTheme.typography.labelMedium,
                            color = VesperTextPrimary
                        )
                    }
                }
            }
        }

        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "OpenCV processed output",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black)
            )
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            payload.metrics.forEach { (k, v) ->
                MetricPill(label = k, value = v)
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = VesperSurfaceCard,
            border = BorderStroke(1.dp, VesperBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Pipeline Stages", style = MaterialTheme.typography.labelMedium, color = VesperBlueGlow)
                payload.pipelineSteps.forEach { step ->
                    Text(
                        text = "• $step",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = VesperTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun PytestPreviewBox(
    payload: PreviewPayload.PytestPreview,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("Passed", "${payload.passedCount}", VesperEmerald)
            MetricPill("Failed", "${payload.failedCount}", if (payload.failedCount > 0) VesperCrimson else VesperTextSecondary)
            MetricPill("Time", "${payload.durationMs} ms")
        }

        payload.testCases.forEach { tc ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (tc.passed) VesperEmeraldContainer.copy(alpha = 0.45f) else VesperCrimsonContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, if (tc.passed) VesperEmerald.copy(alpha = 0.4f) else VesperCrimson.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (tc.passed) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                        contentDescription = if (tc.passed) "Passed" else "Failed",
                        tint = if (tc.passed) VesperEmerald else VesperCrimson,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tc.name, style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                        Text(tc.detail, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = VesperTextSecondary)
                    }
                    Text("${tc.durationMs}ms", style = MaterialTheme.typography.labelSmall, color = VesperTextSecondary)
                }
            }
        }
    }
}

@Composable
private fun CnnPreviewBox(
    payload: PreviewPayload.CnnPreview,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("Epochs", "${payload.epochs}")
            MetricPill("Final Acc", "${(payload.accuracyHistory.lastOrNull()?.times(100f) ?: 0f).roundToInt()}%", VesperEmerald)
            MetricPill("Loss", String.format("%.3f", payload.lossHistory.lastOrNull() ?: 0f), VesperAmber)
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = VesperSurfaceCard,
            border = BorderStroke(1.dp, VesperBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Training Curve", style = MaterialTheme.typography.labelMedium, color = VesperTextPrimary)
                    Text("Green: Acc • Amber: Loss", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val count = payload.accuracyHistory.size.coerceAtLeast(2)
                    val stepX = size.width / (count - 1).coerceAtLeast(1)

                    // Grid lines
                    for (g in 1..3) {
                        val y = size.height * (g / 4f)
                        drawLine(
                            color = Color(0xFF2B2F3A),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.5f
                        )
                    }

                    val accPath = Path()
                    payload.accuracyHistory.forEachIndexed { idx, v ->
                        val x = idx * stepX
                        val y = size.height * (1f - v.coerceIn(0f, 1f))
                        if (idx == 0) accPath.moveTo(x, y) else accPath.lineTo(x, y)
                    }
                    drawPath(accPath, color = VesperEmerald, style = Stroke(width = 5f, cap = StrokeCap.Round))

                    val lossPath = Path()
                    val maxLoss = (payload.lossHistory.maxOrNull() ?: 1.2f).coerceAtLeast(1f)
                    payload.lossHistory.forEachIndexed { idx, v ->
                        val x = idx * stepX
                        val y = size.height * (1f - (v / maxLoss).coerceIn(0f, 1f))
                        if (idx == 0) lossPath.moveTo(x, y) else lossPath.lineTo(x, y)
                    }
                    drawPath(lossPath, color = VesperAmber, style = Stroke(width = 4f, cap = StrokeCap.Round))
                }

                Text(
                    text = payload.architectureSummary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = VesperTextSecondary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = VesperSurfaceCard,
            border = BorderStroke(1.dp, VesperBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Class Inference Confidence", style = MaterialTheme.typography.labelMedium, color = VesperTextPrimary)
                payload.classConfidences.forEach { (cls, conf) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cls, style = MaterialTheme.typography.bodySmall, color = VesperTextPrimary)
                            Text("${(conf * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = VesperBlueGlow)
                        }
                        LinearProgressIndicator(
                            progress = { conf },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = VesperBlueBright,
                            trackColor = VesperBorder
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleVisualBox(
    payload: PreviewPayload.ConsoleVisualPreview,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            payload.metrics.forEach { (k, v) ->
                MetricPill(k, v)
            }
            MetricPill("Time", "${payload.durationMs} ms")
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = VesperSurfaceCard,
            border = BorderStroke(1.dp, VesperBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "$ ${payload.compileCommand}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = VesperBlueGlow
                )
                payload.stdoutLines.forEach { line ->
                    Text(
                        text = line,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = VesperTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String,
    accent: Color = VesperTextPrimary
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = VesperSurfaceCard,
        border = BorderStroke(1.dp, VesperBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
            Text(value, style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.SemiBold)
        }
    }
}
