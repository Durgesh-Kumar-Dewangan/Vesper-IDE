package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.IdeDataset
import com.example.model.IdeProject
import com.example.model.PreviewPayload
import com.example.tryEnterPictureInPicture
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperBlack
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCanvas
import com.example.ui.theme.VesperEmerald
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeFolderExplorerSheet(
    workspaceRootPath: String,
    projects: List<IdeProject>,
    activeProjectId: String,
    activeFileId: String?,
    datasets: List<IdeDataset>,
    onDismiss: () -> Unit,
    onSelectFile: (String, String) -> Unit,
    onNewFile: () -> Unit,
    onNewProject: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var copiedPath by remember { mutableStateOf(false) }
    val activeProject = projects.firstOrNull { it.id == activeProjectId } ?: projects.firstOrNull()
    val resolvedProjectPath = remember(workspaceRootPath, activeProject) {
        val base = workspaceRootPath.ifBlank { "/data/user/0/com.aistudio.vesperide/files/vesper_projects" }
        if (activeProject != null) "$base/${activeProject.id}" else base
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VesperSidebarBg,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = VesperIndigoGlow, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Code Folder & Saved Paths", style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary)
                        Text("Desktop-style workspace directory tree", fontSize = 11.sp, color = VesperTextSecondary)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = {
                            onDismiss()
                            onNewFile()
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = VesperSurfaceCard,
                        border = BorderStroke(1.dp, VesperBorderBright)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = VesperTextPrimary, modifier = Modifier.size(14.dp))
                            Text("File", fontSize = 11.sp, color = VesperTextPrimary)
                        }
                    }
                    Surface(
                        onClick = {
                            onDismiss()
                            onNewProject()
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = VesperPrimaryBtnBg
                    ) {
                        Text(
                            text = "+ Project",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VesperPrimaryBtnFg,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Saved Disk Path Card (like Codex Desktop path bar)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("SAVED WORKSPACE PATH", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = VesperTextMuted)
                        Text(
                            text = resolvedProjectPath,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = VesperTextPrimary
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(resolvedProjectPath))
                            copiedPath = true
                        },
                        modifier = Modifier.testTag("copy_workspace_path")
                    ) {
                        Icon(
                            imageVector = if (copiedPath) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Copy saved path",
                            tint = if (copiedPath) VesperEmerald else VesperTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Full Project Folder Tree
            projects.forEach { proj ->
                val isCurrent = proj.id == activeProjectId
                var expanded by remember(proj.id) { mutableStateOf(isCurrent) }
                val projPath = "${workspaceRootPath.ifBlank { "/vesper_projects" }}/${proj.id}"

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, if (isCurrent) VesperIndigoBorder else VesperBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded = !expanded }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.FolderOpen else Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = if (isCurrent) VesperIndigoGlow else VesperTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(proj.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = VesperTextPrimary)
                                    if (isCurrent) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = VesperIndigoPill) {
                                            Text("OPEN", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                        }
                                    }
                                }
                                Text(
                                    text = "$projPath • ${proj.files.size} file(s)",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = VesperTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Toggle folder",
                                tint = VesperTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (expanded) {
                            HorizontalDivider(thickness = 1.dp, color = VesperBorder)
                            proj.files.forEachIndexed { idx, file ->
                                val isActiveFile = isCurrent && file.id == activeFileId
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isActiveFile) VesperSurfaceCard else Color.Transparent)
                                        .clickable {
                                            onSelectFile(proj.id, file.id)
                                            onDismiss()
                                        }
                                        .padding(start = 24.dp, end = 12.dp, top = 9.dp, bottom = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(file.language.badgeColor))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = file.name,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = if (isActiveFile) FontWeight.SemiBold else FontWeight.Normal,
                                            color = VesperTextPrimary
                                        )
                                        Text(
                                            text = "./${proj.name}/${file.name} • ${file.content.lines().size} lines • ${file.content.length} B",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            color = VesperTextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = if (isActiveFile) "Editing" else "Open",
                                        fontSize = 11.sp,
                                        color = if (isActiveFile) VesperIndigoGlow else VesperTextSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                if (idx < proj.files.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = VesperBorder.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                }
            }

            // Mounted datasets folder preview
            if (datasets.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, VesperBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Mounted Datasets (${datasets.count { it.isAttachedToRun }}/${datasets.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VesperTextSecondary)
                        datasets.take(4).forEach { ds ->
                            Text(
                                text = "• ${ds.name} -> ${ds.localPath}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = VesperTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
fun AboutVesperDialog(
    projectName: String,
    activeFileName: String,
    isRunning: Boolean,
    isPreviewOn: Boolean,
    isTerminalOn: Boolean,
    isDesktopMode: Boolean,
    isFloatingTabOn: Boolean,
    previewPayload: PreviewPayload,
    installedPackagesCount: Int,
    attachedDatasetsCount: Int,
    onRunNow: () -> Unit,
    onTogglePreview: () -> Unit,
    onToggleTerminal: () -> Unit,
    onNextFile: () -> Unit,
    onToggleViewportMode: () -> Unit,
    onToggleFloatingTab: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = VesperSidebarBg,
            border = BorderStroke(1.dp, VesperBorderBright),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .widthIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.vesper_icon),
                            contentDescription = "Vesper IDE",
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text("About Vesper IDE", style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary)
                            Text("Developed by Zach ArizVed", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VesperIndigoGlow)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_about_dialog")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close About", tint = VesperTextSecondary)
                    }
                }

                // Creator & Capability Summary Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, VesperBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("What Vesper IDE Does", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = VesperTextPrimary)
                        Text(
                            text = "Vesper IDE is a mobile-first & desktop-mode multi-language studio built by Zach ArizVed. It runs multi-file Python, C, C++, Rust, HTML/CSS/JS, and React JSX/TSX projects alongside a Smart Package Manager, Dataset Bridge, Worktree sandboxes, and real-time floating controls.",
                            fontSize = 12.sp,
                            color = VesperTextSecondary,
                            lineHeight = 17.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AboutMetricBadge("Developer", "Zach ArizVed", Modifier.weight(1f))
                            AboutMetricBadge("Packages", "$installedPackagesCount active", Modifier.weight(1f))
                            AboutMetricBadge("Datasets", "$attachedDatasetsCount mounted", Modifier.weight(1f))
                        }
                    }
                }

                // Interactive Mini Phone Live Control Frame
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Interactive Mini Phone Controller (Live Realtime Control)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VesperTextPrimary
                    )

                    // Phone Bezel
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = VesperBlack,
                        border = BorderStroke(2.dp, VesperBorderBright),
                        modifier = Modifier.width(268.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Mini Dynamic Island + Status Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("9:41", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = VesperTextMuted)
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1A1A20))
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (isRunning) VesperBlueBright else VesperEmerald)
                                    )
                                    Text(if (isDesktopMode) "DSK" else "PHN", fontSize = 9.sp, color = VesperTextSecondary)
                                }
                            }

                            // Mini Top Bar Inside Phone
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VesperSidebarBg,
                                border = BorderStroke(1.dp, VesperBorder)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(projectName, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = VesperTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(activeFileName, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = VesperIndigoGlow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Surface(
                                        onClick = onRunNow,
                                        shape = RoundedCornerShape(999.dp),
                                        color = VesperPrimaryBtnBg
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Mini Run", tint = VesperPrimaryBtnFg, modifier = Modifier.size(11.dp))
                                            Text("Run", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = VesperPrimaryBtnFg)
                                        }
                                    }
                                }
                            }

                            // Live Mini Output Screen
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VesperCanvas,
                                border = BorderStroke(1.dp, VesperBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val summaryText = when (previewPayload) {
                                    is PreviewPayload.WebPreview -> "Web Preview: ${previewPayload.title} (${previewPayload.runtimeLabel})"
                                    is PreviewPayload.VisionPreview -> "OpenCV: ${previewPayload.sourceDatasetName} • ${previewPayload.pipelineSteps.size} ops"
                                    is PreviewPayload.PytestPreview -> "Pytest: ${previewPayload.passedCount} passed, ${previewPayload.failedCount} failed"
                                    is PreviewPayload.CnnPreview -> "CNN: ${previewPayload.modelName} (${previewPayload.epochs} epochs)"
                                    is PreviewPayload.ConsoleVisualPreview -> previewPayload.stdoutLines.firstOrNull() ?: "Exit ${previewPayload.exitCode}"
                                    PreviewPayload.Idle -> "Ready to execute $activeFileName"
                                }
                                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("LIVE WORKSPACE SCREEN", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = VesperTextMuted)
                                    Text(
                                        text = summaryText,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = VesperTextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Mini Live Action Grid (operates real app state in real time!)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                MiniPhoneControlBtn(
                                    label = if (isPreviewOn) "Out:ON" else "Out:OFF",
                                    active = isPreviewOn,
                                    onClick = onTogglePreview,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniPhoneControlBtn(
                                    label = if (isTerminalOn) "CMD:ON" else "CMD:OFF",
                                    active = isTerminalOn,
                                    onClick = onToggleTerminal,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniPhoneControlBtn(
                                    label = "Next File",
                                    active = false,
                                    onClick = onNextFile,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                MiniPhoneControlBtn(
                                    label = if (isDesktopMode) "Desktop" else "Phone",
                                    active = isDesktopMode,
                                    onClick = onToggleViewportMode,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniPhoneControlBtn(
                                    label = if (isFloatingTabOn) "Float:ON" else "Float:OFF",
                                    active = isFloatingTabOn,
                                    onClick = onToggleFloatingTab,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniPhoneControlBtn(
                                    label = "Sys PiP",
                                    active = false,
                                    onClick = { context.tryEnterPictureInPicture() },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Mini Home Indicator
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(top = 2.dp)
                                    .width(64.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(VesperBorderBright)
                            )
                        }
                    }
                }

                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(999.dp),
                    color = VesperPrimaryBtnBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                        Text("Back to Vesper IDE", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = VesperPrimaryBtnFg)
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutMetricBadge(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = VesperSurfaceElevated,
        border = BorderStroke(1.dp, VesperBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 9.sp, color = VesperTextMuted)
            Text(value, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VesperTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MiniPhoneControlBtn(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (active) VesperIndigoPill else VesperSurfaceElevated,
        border = BorderStroke(1.dp, if (active) VesperIndigoBorder else VesperBorder),
        modifier = modifier
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = if (active) Color.White else VesperTextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun FloatingVesperTabOverlay(
    projectName: String,
    activeFileName: String,
    isRunning: Boolean,
    isPreviewOn: Boolean,
    isTerminalOn: Boolean,
    isDesktopMode: Boolean,
    onRunNow: () -> Unit,
    onTogglePreview: () -> Unit,
    onToggleTerminal: () -> Unit,
    onNextFile: () -> Unit,
    onToggleViewportMode: () -> Unit,
    onCloseFloatingTab: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var expanded by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        val containerWidthPx = with(density) { maxWidth.toPx() }
        val containerHeightPx = with(density) { maxHeight.toPx() }
        var cardWidthPx by remember { mutableIntStateOf(with(density) { 180.dp.roundToPx() }) }
        var cardHeightPx by remember { mutableIntStateOf(with(density) { 48.dp.roundToPx() }) }
        val maxXPx = (containerWidthPx - cardWidthPx).coerceAtLeast(0f)
        val maxYPx = (containerHeightPx - cardHeightPx).coerceAtLeast(0f)
        var offsetX by remember { mutableFloatStateOf(with(density) { 12.dp.toPx() }) }
        var offsetY by remember { mutableFloatStateOf(with(density) { 112.dp.toPx() }) }

        val clampedX = offsetX.coerceIn(0f, maxXPx)
        val clampedY = offsetY.coerceIn(0f, maxYPx)

        Surface(
            shape = RoundedCornerShape(if (expanded) 18.dp else 999.dp),
            color = VesperSurfaceElevated.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, VesperIndigoBorder),
            shadowElevation = 10.dp,
            modifier = Modifier
                .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                .onSizeChanged { size ->
                    cardWidthPx = size.width
                    cardHeightPx = size.height
                }
                .pointerInput(maxXPx, maxYPx) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX = (offsetX + dragAmount.x).coerceIn(0f, maxXPx)
                        offsetY = (offsetY + dragAmount.y).coerceIn(0f, maxYPx)
                    }
                }
                .animateContentSize()
                .testTag("floating_vesper_tab")
        ) {
            if (!expanded) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragIndicator,
                        contentDescription = "Drag floating tab",
                        tint = VesperTextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.vesper_icon),
                        contentDescription = "Vesper Floating Tab",
                        modifier = Modifier.size(22.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = activeFileName,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = VesperTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 88.dp).padding(horizontal = 2.dp)
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onRunNow),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = VesperPrimaryBtnBg,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Quick Run",
                                    tint = VesperPrimaryBtnFg,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { expanded = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = VesperIndigoPill,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInFull,
                                    contentDescription = "Expand floating mini controller",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .width(224.dp)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.DragIndicator, contentDescription = "Drag", tint = VesperTextMuted, modifier = Modifier.size(14.dp))
                            Image(
                                painter = painterResource(id = R.drawable.vesper_icon),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp).clip(RoundedCornerShape(5.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column {
                                Text("Vesper Float", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VesperTextPrimary)
                                Text("$projectName • $activeFileName", fontSize = 9.sp, color = VesperTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { expanded = false },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.ExpandLess, contentDescription = "Minimize", tint = VesperTextSecondary, modifier = Modifier.size(16.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(onClick = onCloseFloatingTab),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close float tab", tint = VesperTextSecondary, modifier = Modifier.size(15.dp))
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FloatActionChip(
                            icon = Icons.Rounded.PlayArrow,
                            label = if (isRunning) "Running" else "Run",
                            highlighted = true,
                            onClick = onRunNow,
                            modifier = Modifier.weight(1f)
                        )
                        FloatActionChip(
                            icon = Icons.Rounded.SkipNext,
                            label = "File",
                            highlighted = false,
                            onClick = onNextFile,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FloatActionChip(
                            icon = Icons.Rounded.Visibility,
                            label = if (isPreviewOn) "Out ON" else "Out OFF",
                            highlighted = isPreviewOn,
                            onClick = onTogglePreview,
                            modifier = Modifier.weight(1f)
                        )
                        FloatActionChip(
                            icon = Icons.Rounded.Terminal,
                            label = if (isTerminalOn) "CMD ON" else "CMD OFF",
                            highlighted = isTerminalOn,
                            onClick = onToggleTerminal,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FloatActionChip(
                            icon = if (isDesktopMode) Icons.Rounded.PhoneAndroid else Icons.Rounded.LaptopMac,
                            label = if (isDesktopMode) "Phone" else "Desktop",
                            highlighted = isDesktopMode,
                            onClick = onToggleViewportMode,
                            modifier = Modifier.weight(1f)
                        )
                        FloatActionChip(
                            icon = Icons.Rounded.PictureInPictureAlt,
                            label = "OS PiP",
                            highlighted = false,
                            onClick = { context.tryEnterPictureInPicture() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatActionChip(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = if (highlighted) VesperIndigoPill else VesperSurface,
        border = BorderStroke(1.dp, if (highlighted) VesperIndigoBorder else VesperBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (highlighted) Color.White else VesperTextSecondary, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = if (highlighted) Color.White else VesperTextPrimary, maxLines = 1)
        }
    }
}
