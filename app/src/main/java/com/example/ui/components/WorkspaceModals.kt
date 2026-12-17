package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AccentPreset
import com.example.model.IdeProject
import com.example.model.IdeSettings
import com.example.model.ModularConnector
import com.example.model.MultiviewConfig
import com.example.model.RunCheckpoint
import com.example.model.SupportedLanguage
import com.example.model.ThemeMode
import com.example.model.ViewportMode
import com.example.model.WorktreeMode
import com.example.tryEnterPictureInPicture
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperBlue
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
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
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectAndCheckpointSheet(
    projects: List<IdeProject>,
    activeProjectId: String,
    checkpoints: List<RunCheckpoint>,
    onDismiss: () -> Unit,
    onSelectProject: (String) -> Unit,
    onNewProject: () -> Unit,
    onRestoreCheckpoint: (RunCheckpoint) -> Unit,
    onOpenApkExport: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VesperSidebarBg,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.vesper_icon),
                    contentDescription = "Vesper",
                    modifier = Modifier.size(26.dp).clip(RoundedCornerShape(7.dp))
                )
                Text("Projects & History", style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary, modifier = Modifier.weight(1f))
                Surface(
                    onClick = onOpenApkExport,
                    shape = RoundedCornerShape(999.dp),
                    color = VesperPrimaryBtnBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = "Export APK", tint = VesperPrimaryBtnFg, modifier = Modifier.size(14.dp))
                        Text("APK", color = VesperPrimaryBtnFg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Workspaces", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
                TextButton(onClick = onNewProject) {
                    Text("+ New Project", color = VesperTextPrimary, fontSize = 12.sp)
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    projects.forEachIndexed { idx, proj ->
                        val selected = proj.id == activeProjectId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectProject(proj.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Folder, contentDescription = proj.name, tint = VesperTextPrimary, modifier = Modifier.size(17.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(proj.name, style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                                Text("${proj.files.size} files • ${proj.worktreeMode.label}", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                            }
                            if (selected) Icon(Icons.Rounded.Check, contentDescription = "Active", tint = VesperBlueGlow, modifier = Modifier.size(16.dp))
                        }
                        if (idx < projects.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = VesperBorder)
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.History, contentDescription = "Recents", tint = VesperTextSecondary, modifier = Modifier.size(15.dp))
                Text("Checkpoints", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
            }

            checkpoints.take(6).forEach { cp ->
                Surface(
                    onClick = { onRestoreCheckpoint(cp) },
                    shape = RoundedCornerShape(12.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, VesperBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${cp.fileName} • ${cp.timestampLabel}", style = MaterialTheme.typography.labelMedium, color = VesperTextPrimary)
                            Text(cp.summary, style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                        Icon(Icons.Rounded.Restore, contentDescription = "Restore", tint = VesperEmerald, modifier = Modifier.size(17.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectorsAndMultiviewSheet(
    activeWorktreeMode: WorktreeMode,
    connectors: List<ModularConnector>,
    multiviewConfig: MultiviewConfig,
    settings: IdeSettings,
    onDismiss: () -> Unit,
    onSelectWorktreeMode: (WorktreeMode) -> Unit,
    onCreateWorktreeBranch: () -> Unit,
    onToggleConnector: (String) -> Unit,
    onApplyMultiviewPreset: (Float, Float, Float) -> Unit,
    onUpdateSettings: ((IdeSettings) -> IdeSettings) -> Unit,
    onResetSettings: () -> Unit,
    onClearTerminal: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenApkExport: () -> Unit
) {
    val context = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VesperSidebarBg,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Settings & Custom", style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary)
                Surface(
                    onClick = onOpenApkExport,
                    shape = RoundedCornerShape(999.dp),
                    color = VesperPrimaryBtnBg
                ) {
                    Text(
                        text = "Export APK",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VesperPrimaryBtnFg,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }

            // 0. About Vesper IDE (Zach ArizVed) + Mini Phone Live Controller
            Surface(
                onClick = {
                    onDismiss()
                    onOpenAbout()
                },
                shape = RoundedCornerShape(14.dp),
                color = VesperIndigoPill.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, VesperIndigoBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_about_vesper_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.vesper_icon),
                        contentDescription = "About Vesper IDE",
                        modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("About Vesper IDE", style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                        Text("By Zach ArizVed • Mini Phone Live Controller", fontSize = 11.sp, color = VesperIndigoGlow)
                    }
                    Icon(Icons.Rounded.Info, contentDescription = "Open About", tint = VesperIndigoGlow, modifier = Modifier.size(18.dp))
                }
            }

            // 1. Theme, Colors, Viewport & Floating Mode
            Text("Theme, View & Floating Tab", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Theme Mode (Dark / Light / AMOLED) stacked cleanly for generous spacing
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column {
                            Text("Theme Mode", style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                            Text("Dark, Light, or AMOLED", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = settings.themeMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onUpdateSettings { it.copy(themeMode = mode) } }
                                        .testTag("setting_theme_${mode.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) VesperIndigoPill else VesperSurfaceElevated,
                                        border = BorderStroke(1.dp, if (selected) VesperIndigoBorder else VesperBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mode.label,
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (selected) Color.White else VesperTextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    // Accent Color Swatches
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Accent Color", style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                            Text(settings.accentPreset.label, style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            AccentPreset.entries.forEach { preset ->
                                val selected = settings.accentPreset == preset
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable { onUpdateSettings { it.copy(accentPreset = preset) } }
                                        .testTag("setting_accent_${preset.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.glowHex))
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) VesperTextPrimary else VesperBorder,
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    // Viewport Mode (Auto / Phone / Desktop) stacked cleanly
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column {
                            Text("Layout Mode", style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                            Text("Phone or Desktop sidebar view", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ViewportMode.entries.forEach { mode ->
                                val selected = settings.viewportMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onUpdateSettings { it.copy(viewportMode = mode) } }
                                        .testTag("setting_viewport_${mode.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) VesperIndigoPill else VesperSurfaceElevated,
                                        border = BorderStroke(1.dp, if (selected) VesperIndigoBorder else VesperBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mode.label,
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (selected) Color.White else VesperTextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    SettingSwitchRow(
                        title = "Floating Mini Tab",
                        subtitle = "Draggable mini IDE tab over workspace",
                        checked = settings.floatingTabEnabled,
                        testTag = "setting_floating_tab",
                        onToggle = { onUpdateSettings { s -> s.copy(floatingTabEnabled = it) } }
                    )
                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDismiss()
                                context.tryEnterPictureInPicture()
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = null, tint = VesperIndigoGlow, modifier = Modifier.size(18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Launch Android Floating Window (PiP)", style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                            Text("Float Vesper IDE mini window over other apps", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = VesperTextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // 2. Editor Customization
            Text("Editor Customization", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Font size options stacked cleanly
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column {
                            Text("Font Size", style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                            Text("Code editor monospace size", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(11, 12, 13, 15).forEach { spSize ->
                                val selected = settings.editorFontSizeSp == spSize
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onUpdateSettings { it.copy(editorFontSizeSp = spSize) } }
                                        .testTag("setting_font_$spSize"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) VesperIndigoPill else VesperSurfaceElevated,
                                        border = BorderStroke(1.dp, if (selected) VesperIndigoBorder else VesperBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${spSize}sp",
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (selected) Color.White else VesperTextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    // Tab indent width
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Tab Indent", style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                            Text("Spaces inserted by TAB key", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(2, 4).forEach { spaces ->
                                val selected = settings.tabWidthSpaces == spaces
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onUpdateSettings { it.copy(tabWidthSpaces = spaces) } },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selected) VesperIndigoPill else VesperSurfaceElevated,
                                        border = BorderStroke(1.dp, if (selected) VesperIndigoBorder else VesperBorder)
                                    ) {
                                        Text(
                                            text = "${spaces}sp",
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) Color.White else VesperTextSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    SettingSwitchRow(
                        title = "Line Numbers",
                        subtitle = "Display numbered code gutter",
                        checked = settings.showLineNumbers,
                        testTag = "setting_line_numbers",
                        onToggle = { onUpdateSettings { s -> s.copy(showLineNumbers = it) } }
                    )
                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    SettingSwitchRow(
                        title = "Word Wrap",
                        subtitle = "Wrap long lines instead of horizontal scroll",
                        checked = settings.wordWrapEnabled,
                        testTag = "setting_word_wrap",
                        onToggle = { onUpdateSettings { s -> s.copy(wordWrapEnabled = it) } }
                    )
                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    SettingSwitchRow(
                        title = "Quick Coding Keys",
                        subtitle = "Show bracket & symbol bar below editor",
                        checked = settings.showQuickKeysBar,
                        testTag = "setting_quick_keys",
                        onToggle = { onUpdateSettings { s -> s.copy(showQuickKeysBar = it) } }
                    )
                }
            }

            // 2. Runtime & Preview Behavior
            Text("Execution & Preview", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingSwitchRow(
                        title = "Auto-Open Output on Run",
                        subtitle = "Enable Output/Preview automatically when executing",
                        checked = settings.autoOpenPreviewOnRun,
                        testTag = "setting_auto_preview",
                        onToggle = { onUpdateSettings { s -> s.copy(autoOpenPreviewOnRun = it) } }
                    )
                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    SettingSwitchRow(
                        title = "Auto-Format Before Run",
                        subtitle = "Normalize tabs and line spacing on Run",
                        checked = settings.autoFormatOnRun,
                        testTag = "setting_auto_format",
                        onToggle = { onUpdateSettings { s -> s.copy(autoFormatOnRun = it) } }
                    )
                    HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                    SettingSwitchRow(
                        title = "Context Quick Strip",
                        subtitle = "Show quick Import/Packages/Datasets chips in editor",
                        checked = settings.compactUiDensity,
                        testTag = "setting_context_strip",
                        onToggle = { onUpdateSettings { s -> s.copy(compactUiDensity = it) } }
                    )
                }
            }

            // 3. Continue in (Worktree / Cloud Web)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Continue in", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
                TextButton(onClick = onCreateWorktreeBranch) {
                    Text("+ New worktree branch", color = VesperBlueGlow, fontSize = 12.sp)
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    WorktreeMode.entries.forEachIndexed { idx, mode ->
                        val active = mode == activeWorktreeMode
                        val icon = when (mode) {
                            WorktreeMode.LOCAL -> Icons.Rounded.Folder
                            WorktreeMode.WORKTREE -> Icons.Rounded.AccountTree
                            WorktreeMode.CLOUD_WEB -> Icons.Rounded.CloudQueue
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectWorktreeMode(mode) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(icon, contentDescription = mode.label, tint = VesperTextPrimary, modifier = Modifier.size(17.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mode.label, style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                                Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                            }
                            if (mode == WorktreeMode.CLOUD_WEB) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = VesperTextSecondary, modifier = Modifier.size(16.dp))
                            } else if (active) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = VesperBlueGlow, modifier = Modifier.size(16.dp))
                            }
                        }
                        if (idx < WorktreeMode.entries.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = VesperBorder)
                        }
                    }
                }
            }

            // 4. Custom Multiview Ratios
            Text("Custom Multiview Ratios", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PresetChip("Balanced", 0.44f, 0.34f, 0.22f, multiviewConfig, onApplyMultiviewPreset, Modifier.weight(1f))
                PresetChip("Code Focus", 0.56f, 0.26f, 0.18f, multiviewConfig, onApplyMultiviewPreset, Modifier.weight(1f))
                PresetChip("Preview", 0.30f, 0.50f, 0.20f, multiviewConfig, onApplyMultiviewPreset, Modifier.weight(1f))
                PresetChip("CMD Focus", 0.34f, 0.24f, 0.42f, multiviewConfig, onApplyMultiviewPreset, Modifier.weight(1f))
            }

            // 5. Modular Control & Connectors
            Text("Modular Control", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    connectors.forEachIndexed { idx, conn ->
                        SettingSwitchRow(
                            title = conn.title,
                            subtitle = conn.subtitle,
                            checked = conn.enabled,
                            testTag = "connector_switch_${conn.id}",
                            onToggle = { onToggleConnector(conn.id) }
                        )
                        if (idx < connectors.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = VesperBorder)
                        }
                    }
                }
            }

            // 6. Quick maintenance buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onClearTerminal,
                    shape = RoundedCornerShape(999.dp),
                    color = VesperSurfaceElevated,
                    border = BorderStroke(1.dp, VesperBorderBright),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = VesperTextSecondary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.size(5.dp))
                        Text("Clear Logs", fontSize = 12.sp, color = VesperTextPrimary)
                    }
                }
                Surface(
                    onClick = onResetSettings,
                    shape = RoundedCornerShape(999.dp),
                    color = VesperSurfaceElevated,
                    border = BorderStroke(1.dp, VesperBorderBright),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = VesperTextSecondary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.size(5.dp))
                        Text("Reset Defaults", fontSize = 12.sp, color = VesperTextPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontSize = 13.sp, color = VesperTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = VesperTextSecondary)
        }
        CodexToggleSwitch(
            checked = checked,
            onCheckedChange = onToggle,
            testTagName = testTag
        )
    }
}

@Composable
private fun PresetChip(
    label: String,
    e: Float,
    p: Float,
    t: Float,
    current: MultiviewConfig,
    onApply: (Float, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = current.editorWeight == e && current.previewWeight == p
    Surface(
        onClick = { onApply(e, p, t) },
        shape = RoundedCornerShape(10.dp),
        color = if (active) VesperPrimaryBtnBg else VesperSurfaceElevated,
        border = BorderStroke(1.dp, if (active) VesperPrimaryBtnBg else VesperBorder),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (active) VesperPrimaryBtnFg else VesperTextSecondary
            )
        }
    }
}

@Composable
fun NewFileDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var fileName by remember { mutableStateOf("script.py") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VesperSurfaceElevated,
        shape = RoundedCornerShape(22.dp),
        title = { Text("New File", style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Supports .py, .c, .h, .cpp, .hpp, .rs, .html, .css, .js, .jsx, .tsx, or any custom extension.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VesperTextSecondary
                )
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    singleLine = true,
                    label = { Text("Filename") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = VesperTextPrimary,
                        unfocusedTextColor = VesperTextPrimary,
                        focusedBorderColor = VesperIndigoGlow,
                        unfocusedBorderColor = VesperBorderBright,
                        focusedLabelColor = VesperIndigoGlow,
                        unfocusedLabelColor = VesperTextSecondary,
                        cursorColor = VesperIndigoGlow
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onCreate(fileName) },
                contentAlignment = Alignment.Center
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = VesperPrimaryBtnBg) {
                    Text(
                        text = "Create",
                        color = VesperPrimaryBtnFg,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = VesperTextSecondary) }
        }
    )
}

@Composable
fun NewProjectDialog(
    onDismiss: () -> Unit,
    onCreate: (String, SupportedLanguage) -> Unit
) {
    var projectName by remember { mutableStateOf("VesperApp") }
    var selectedLang by remember { mutableStateOf(SupportedLanguage.PYTHON) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VesperSurfaceElevated,
        shape = RoundedCornerShape(22.dp),
        title = { Text("New Project", style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = projectName,
                    onValueChange = { projectName = it },
                    singleLine = true,
                    label = { Text("Project Name") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = VesperTextPrimary,
                        unfocusedTextColor = VesperTextPrimary,
                        focusedBorderColor = VesperIndigoGlow,
                        unfocusedBorderColor = VesperBorderBright,
                        focusedLabelColor = VesperIndigoGlow,
                        unfocusedLabelColor = VesperTextSecondary,
                        cursorColor = VesperIndigoGlow
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Starter Runtime", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
                listOf(
                    SupportedLanguage.PYTHON,
                    SupportedLanguage.REACT_JSX,
                    SupportedLanguage.RUST,
                    SupportedLanguage.CPP,
                    SupportedLanguage.C
                ).forEach { lang ->
                    Surface(
                        onClick = { selectedLang = lang },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedLang == lang) VesperSurfaceCard else VesperSurface,
                        border = BorderStroke(1.dp, if (selectedLang == lang) VesperIndigoBorder else VesperBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${lang.displayName} (.${lang.primaryExt})", color = VesperTextPrimary, fontSize = 13.sp)
                            if (selectedLang == lang) Icon(Icons.Rounded.Check, contentDescription = null, tint = VesperIndigoGlow, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onCreate(projectName, selectedLang) },
                contentAlignment = Alignment.Center
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = VesperPrimaryBtnBg) {
                    Text(
                        text = "Create",
                        color = VesperPrimaryBtnFg,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = VesperTextSecondary) }
        }
    )
}

@Composable
fun ApkExportDialog(
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val buildCmd = "bash scripts/build-apk.sh debug"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VesperSurfaceElevated,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Publish & Export APK", style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Build and package Vesper IDE into ./repo/vesper-ide.apk using the included Gradle build script.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VesperTextSecondary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, VesperBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "$buildCmd\n# Output -> ./repo/vesper-ide.apk",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = VesperTextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = VesperPrimaryBtnBg) {
                    Text(
                        text = "Done",
                        color = VesperPrimaryBtnFg,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    clipboard.setText(AnnotatedString(buildCmd))
                    copied = true
                }
            ) {
                Icon(
                    imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                    contentDescription = null,
                    tint = if (copied) VesperEmerald else VesperIndigoGlow,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.size(5.dp))
                Text(
                    text = if (copied) "Copied" else "Copy Command",
                    color = if (copied) VesperEmerald else VesperIndigoGlow
                )
            }
        }
    )
}
