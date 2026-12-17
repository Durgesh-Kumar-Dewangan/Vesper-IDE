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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WebAsset
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.PreviewPayload
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperAmber
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCrimson
import com.example.ui.theme.VesperCrimsonContainer
import com.example.ui.theme.VesperEmerald
import com.example.ui.theme.VesperEmeraldContainer
import androidx.compose.foundation.clickable
import com.example.ui.theme.VesperIndigoBorder
import com.example.ui.theme.VesperIndigoGlow
import com.example.ui.theme.VesperIndigoPill
import com.example.ui.theme.VesperPrimaryBtnBg
import com.example.ui.theme.VesperPrimaryBtnFg
import com.example.ui.theme.VesperSidebarBg
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperSurfaceCard
import com.example.ui.theme.VesperSurfaceElevated
import com.example.ui.theme.VesperTextMuted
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
    var constrainPhonePreview by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, VesperBorderBright),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxSize()
            .testTag("frontend_preview_panel")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Replit/Codex-inspired slim desktop browser toolbar (< > ↻ + address pill)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(VesperSidebarBg)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = { webViewRef?.goBack() },
                    enabled = payload is PreviewPayload.WebPreview && canGoBack
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Preview back",
                        tint = if (payload is PreviewPayload.WebPreview && canGoBack) VesperTextPrimary else VesperTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = { webViewRef?.goForward() },
                    enabled = payload is PreviewPayload.WebPreview && canGoForward
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Preview forward",
                        tint = if (payload is PreviewPayload.WebPreview && canGoForward) VesperTextPrimary else VesperTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onQuickRun) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Rerun preview",
                        tint = VesperTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Browser-style address pill
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VesperSurfaceElevated,
                    border = BorderStroke(1.dp, VesperBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = VesperEmerald,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = when (payload) {
                                is PreviewPayload.WebPreview -> "vesper.local/${payload.runtimeLabel.lowercase().replace(" ", "-")}"
                                is PreviewPayload.VisionPreview -> "vesper.local/cv/${payload.sourceDatasetName}"
                                is PreviewPayload.PytestPreview -> "vesper.local/pytest/${payload.suiteName}"
                                is PreviewPayload.CnnPreview -> "vesper.local/cnn/${payload.modelName}"
                                is PreviewPayload.ConsoleVisualPreview -> "vesper.local/out/${payload.fileName}"
                                PreviewPayload.Idle -> "vesper.local/preview"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = VesperTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (payload is PreviewPayload.WebPreview) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { constrainPhonePreview = !constrainPhonePreview },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (constrainPhonePreview) VesperIndigoPill else VesperSurfaceElevated,
                            border = BorderStroke(1.dp, if (constrainPhonePreview) VesperIndigoBorder else VesperBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (constrainPhonePreview) Icons.Rounded.PhoneAndroid else Icons.Rounded.Devices,
                                    contentDescription = "Toggle preview viewport width",
                                    tint = if (constrainPhonePreview) Color.White else VesperTextSecondary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (constrainPhonePreview) "360" else "Fit",
                                    fontSize = 10.sp,
                                    color = if (constrainPhonePreview) Color.White else VesperTextSecondary
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = VesperSurfaceElevated,
                        border = BorderStroke(1.dp, VesperBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(VesperEmerald)
                            )
                            Text("Live", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = VesperTextSecondary)
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = VesperBorder)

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
                            Surface(
                                shape = CircleShape,
                                color = VesperIndigoPill.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, VesperIndigoBorder)
                            ) {
                                Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.WebAsset, contentDescription = null, tint = VesperIndigoGlow, modifier = Modifier.size(24.dp))
                                }
                            }
                            Text(
                                text = "No preview yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = VesperTextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Press Run to render HTML/CSS/React, OpenCV frames, pytest suites, CNN charts, or compiled output.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VesperTextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 280.dp)
                            )
                            Surface(
                                onClick = onQuickRun,
                                shape = RoundedCornerShape(999.dp),
                                color = VesperPrimaryBtnBg
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Run", tint = VesperPrimaryBtnFg, modifier = Modifier.size(17.dp))
                                    Text("Run File", color = VesperPrimaryBtnFg, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                is PreviewPayload.WebPreview -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LiveWebPreviewBox(
                            htmlDocument = payload.htmlDocument,
                            surfaceArgb = VesperSurface.toArgb(),
                            onWebLog = onWebLog,
                            onWebViewReady = { webViewRef = it },
                            onHistoryChanged = { back, fwd ->
                                canGoBack = back
                                canGoForward = fwd
                            },
                            modifier = if (constrainPhonePreview) {
                                Modifier.widthIn(max = 360.dp).fillMaxSize()
                            } else {
                                Modifier.fillMaxSize()
                            }
                        )
                    }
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
    surfaceArgb: Int,
    onWebLog: (String, Boolean) -> Unit,
    onWebViewReady: (WebView) -> Unit,
    onHistoryChanged: (Boolean, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .padding(6.dp)
            .clip(RoundedCornerShape(12.dp)),
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                setBackgroundColor(surfaceArgb)
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (view != null) {
                            onHistoryChanged(view.canGoBack(), view.canGoForward())
                        }
                    }

                    override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                        super.doUpdateVisitedHistory(view, url, isReload)
                        if (view != null) {
                            onHistoryChanged(view.canGoBack(), view.canGoForward())
                        }
                    }
                }
                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun onLog(msg: String) = onWebLog(msg, false)

                        @JavascriptInterface
                        fun onError(msg: String) = onWebLog(msg, true)
                    },
                    "VesperBridge"
                )
                onWebViewReady(this)
            }
        },
        update = { webView ->
            webView.setBackgroundColor(surfaceArgb)
            onWebViewReady(webView)
            webView.loadDataWithBaseURL("https://vesper.local/", htmlDocument, "text/html", "UTF-8", null)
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
                text = if (showOriginal) "Original • ${payload.sourceDatasetName}" else "Processed OpenCV Output",
                style = MaterialTheme.typography.labelMedium,
                color = VesperTextSecondary
            )
            if (payload.originalBitmapPath != null) {
                Surface(
                    onClick = { showOriginal = !showOriginal },
                    shape = RoundedCornerShape(999.dp),
                    color = VesperSurfaceElevated,
                    border = BorderStroke(1.dp, VesperBorderBright)
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Compare, contentDescription = "Compare", tint = VesperTextPrimary, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (showOriginal) "Filtered" else "Original",
                            fontSize = 11.sp,
                            color = VesperTextPrimary
                        )
                    }
                }
            }
        }

        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "OpenCV processed frame",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black)
            )
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            payload.metrics.forEach { (k, v) -> MetricPill(label = k, value = v) }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = VesperSurfaceElevated,
            border = BorderStroke(1.dp, VesperBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Pipeline Stages", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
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
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill("Passed", "${payload.passedCount}", VesperEmerald)
            MetricPill("Failed", "${payload.failedCount}", if (payload.failedCount > 0) VesperCrimson else VesperTextSecondary)
            MetricPill("Time", "${payload.durationMs} ms")
        }

        payload.testCases.forEach { tc ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (tc.passed) VesperEmeraldContainer.copy(alpha = 0.45f) else VesperCrimsonContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, if (tc.passed) VesperEmerald.copy(alpha = 0.35f) else VesperCrimson.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (tc.passed) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                        contentDescription = null,
                        tint = if (tc.passed) VesperEmerald else VesperCrimson,
                        modifier = Modifier.size(18.dp)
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
            MetricPill("Acc", "${(payload.accuracyHistory.lastOrNull()?.times(100f) ?: 0f).roundToInt()}%", VesperEmerald)
            MetricPill("Loss", String.format("%.3f", payload.lossHistory.lastOrNull() ?: 0f), VesperAmber)
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = VesperSurfaceElevated,
            border = BorderStroke(1.dp, VesperBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Training Curve", style = MaterialTheme.typography.labelMedium, color = VesperTextPrimary)
                    Text("Acc (Green) • Loss (Amber)", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    val count = payload.accuracyHistory.size.coerceAtLeast(2)
                    val stepX = size.width / (count - 1).coerceAtLeast(1)
                    val gridColor = VesperBorder
                    for (g in 1..3) {
                        val y = size.height * (g / 4f)
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                    }
                    val accPath = Path()
                    payload.accuracyHistory.forEachIndexed { idx, v ->
                        val x = idx * stepX
                        val y = size.height * (1f - v.coerceIn(0f, 1f))
                        if (idx == 0) accPath.moveTo(x, y) else accPath.lineTo(x, y)
                    }
                    drawPath(accPath, color = VesperEmerald, style = Stroke(width = 4.5f, cap = StrokeCap.Round))

                    val lossPath = Path()
                    val maxLoss = (payload.lossHistory.maxOrNull() ?: 1.2f).coerceAtLeast(1f)
                    payload.lossHistory.forEachIndexed { idx, v ->
                        val x = idx * stepX
                        val y = size.height * (1f - (v / maxLoss).coerceIn(0f, 1f))
                        if (idx == 0) lossPath.moveTo(x, y) else lossPath.lineTo(x, y)
                    }
                    drawPath(lossPath, color = VesperAmber, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
                }
                Text(payload.architectureSummary, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = VesperTextSecondary)
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = VesperSurfaceElevated,
            border = BorderStroke(1.dp, VesperBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Class Inference", style = MaterialTheme.typography.labelMedium, color = VesperTextPrimary)
                payload.classConfidences.forEach { (cls, conf) ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cls, style = MaterialTheme.typography.bodySmall, color = VesperTextPrimary)
                            Text("${(conf * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = VesperBlueGlow)
                        }
                        LinearProgressIndicator(
                            progress = { conf },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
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
            payload.metrics.forEach { (k, v) -> MetricPill(k, v) }
            MetricPill("Time", "${payload.durationMs} ms")
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = VesperSurfaceElevated,
            border = BorderStroke(1.dp, VesperBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("$ ${payload.compileCommand}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = VesperBlueGlow)
                payload.stdoutLines.forEach { line ->
                    Text(line, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = VesperTextPrimary)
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
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 11.sp, color = VesperTextSecondary)
            Text(value, fontSize = 11.sp, color = accent, fontWeight = FontWeight.SemiBold)
        }
    }
}
