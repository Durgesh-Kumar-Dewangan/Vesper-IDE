package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.IdeProject
import com.example.model.ModularConnector
import com.example.model.MultiviewConfig
import com.example.model.RunCheckpoint
import com.example.model.SupportedLanguage
import com.example.model.WorktreeMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperBlue
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperBlueContainer
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperEmerald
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
        containerColor = VesperSurfaceElevated,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.vesper_icon),
                    contentDescription = "Vesper",
                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vesper Workspace", style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary)
                    Text("Projects, Run Checkpoints & APK Build", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                }
                Surface(
                    onClick = onOpenApkExport,
                    shape = RoundedCornerShape(999.dp),
                    color = VesperBlueContainer,
                    border = BorderStroke(1.dp, VesperBlueBright)
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = "APK Export", tint = VesperBlueGlow, modifier = Modifier.size(16.dp))
                        Text("APK", style = MaterialTheme.typography.labelMedium, color = VesperBlueGlow)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Projects", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
                TextButton(onClick = onNewProject) {
                    Text("+ New Project", color = VesperBlueGlow)
                }
            }

            projects.forEach { proj ->
                val selected = proj.id == activeProjectId
                Surface(
                    onClick = { onSelectProject(proj.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) VesperBlueContainer else VesperSurface,
                    border = BorderStroke(1.dp, if (selected) VesperBlueBright else VesperBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Folder, contentDescription = proj.name, tint = if (selected) VesperBlueGlow else VesperTextSecondary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(proj.name, style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                            Text("${proj.files.size} files • ${proj.worktreeMode.label}", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                        if (selected) Icon(Icons.Rounded.Check, contentDescription = "Active", tint = VesperBlueGlow)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.History, contentDescription = "Checkpoints", tint = VesperTextSecondary, modifier = Modifier.size(16.dp))
                Text("Run Checkpoints / History", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
            }

            checkpoints.take(6).forEach { cp ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, VesperBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${cp.fileName} • ${cp.timestampLabel}", style = MaterialTheme.typography.labelMedium, color = VesperTextPrimary)
                            Text(cp.summary, style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                        Surface(
                            onClick = { onRestoreCheckpoint(cp) },
                            shape = RoundedCornerShape(999.dp),
                            color = VesperSurfaceCard,
                            border = BorderStroke(1.dp, VesperBorderBright)
                        ) {
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = "Restore", tint = VesperEmerald, modifier = Modifier.size(14.dp))
                                Text("Restore", style = MaterialTheme.typography.labelMedium, color = VesperTextPrimary)
                            }
                        }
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
    onDismiss: () -> Unit,
    onSelectWorktreeMode: (WorktreeMode) -> Unit,
    onCreateWorktreeBranch: () -> Unit,
    onToggleConnector: (String) -> Unit,
    onApplyMultiviewPreset: (Float, Float, Float) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VesperSurfaceElevated,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Continue in & Modular Control", style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary)

            // Codex "Continue in" selector (Reference Image 2)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    WorktreeMode.entries.forEach { mode ->
                        val active = mode == activeWorktreeMode
                        val icon = when (mode) {
                            WorktreeMode.LOCAL -> Icons.Rounded.Folder
                            WorktreeMode.WORKTREE -> Icons.Rounded.AccountTree
                            WorktreeMode.CLOUD_WEB -> Icons.Rounded.CloudQueue
                        }
                        Surface(
                            onClick = { onSelectWorktreeMode(mode) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) VesperSurfaceCard else Color.Transparent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(icon, contentDescription = mode.label, tint = if (active) VesperBlueGlow else VesperTextSecondary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mode.label, style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                                    Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                                }
                                if (active) Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = VesperBlueGlow)
                            }
                        }
                    }
                    TextButton(
                        onClick = onCreateWorktreeBranch,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("+ Fork New Worktree Copy", color = VesperBlueGlow)
                    }
                }
            }

            // Custom Multiview Ratio Presets
            Text("Custom Multiview Proportions", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PresetChip("Balanced", 0.44f, 0.34f, 0.22f, multiviewConfig, onApplyMultiviewPreset, Modifier.weight(1f))
                PresetChip("Code Focus", 0.56f, 0.26f, 0.18f, multiviewConfig, onApplyMultiviewPreset, Modifier.weight(1f))
                PresetChip("Preview", 0.30f, 0.50f, 0.20f, multiviewConfig, onApplyMultiviewPreset, Modifier.weight(1f))
            }

            // Codex Control Toggles (Reference Image 1)
            Text("Modular Connectors", style = MaterialTheme.typography.labelMedium, color = VesperTextSecondary)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    connectors.forEach { conn ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(conn.title, style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                                Text(conn.subtitle, style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                            }
                            CodexToggleSwitch(
                                checked = conn.enabled,
                                onCheckedChange = { onToggleConnector(conn.id) },
                                testTagName = "connector_switch_${conn.id}"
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
        shape = RoundedCornerShape(999.dp),
        color = if (active) VesperBlueContainer else VesperSurface,
        border = BorderStroke(1.dp, if (active) VesperBlueBright else VesperBorder),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) VesperBlueGlow else VesperTextSecondary,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        )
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
        shape = RoundedCornerShape(24.dp),
        title = { Text("Create File", color = VesperTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Supports .py, .c, .h, .cpp, .hpp, .rs, .html, .css, .js, .jsx, .tsx, or any custom extension.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VesperTextSecondary
                )
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    singleLine = true,
                    label = { Text("Filename") }
                )
            }
        },
        confirmButton = {
            Surface(
                onClick = { onCreate(fileName) },
                shape = RoundedCornerShape(999.dp),
                color = VesperBlue
            ) {
                Text("Create", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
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
        shape = RoundedCornerShape(24.dp),
        title = { Text("New Project", color = VesperTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = projectName,
                    onValueChange = { projectName = it },
                    singleLine = true,
                    label = { Text("Project Name") }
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
                        shape = RoundedCornerShape(14.dp),
                        color = if (selectedLang == lang) VesperBlueContainer else VesperSurface,
                        border = BorderStroke(1.dp, if (selectedLang == lang) VesperBlueBright else VesperBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${lang.displayName} (.${lang.primaryExt})", color = VesperTextPrimary)
                            if (selectedLang == lang) Icon(Icons.Rounded.Check, contentDescription = null, tint = VesperBlueGlow, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Surface(
                onClick = { onCreate(projectName, selectedLang) },
                shape = RoundedCornerShape(999.dp),
                color = VesperBlue
            ) {
                Text("Create Project", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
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
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VesperSurfaceElevated,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Build & Export APK", color = VesperTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Vesper IDE includes a Gradle packaging script to build and place the signed APK directly into ./repo/vesper-ide.apk.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VesperTextSecondary
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, VesperBorder)
                ) {
                    Text(
                        text = "./scripts/build-apk.sh\n# Output: ./repo/vesper-ide.apk",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = VesperBlueGlow,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = VesperBlueGlow) }
        }
    )
}
