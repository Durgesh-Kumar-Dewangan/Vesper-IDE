package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.IdeProject
import com.example.model.SupportedLanguage
import com.example.ui.theme.VesperBlue
import com.example.ui.theme.VesperBlueContainer
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperSurfaceCard
import com.example.ui.theme.VesperSurfaceElevated
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImportHubScreen(
    projects: List<IdeProject>,
    activeProjectId: String,
    onCreateNewFile: () -> Unit,
    onCreateNewProject: () -> Unit,
    onQuickCreateExtensionFile: (SupportedLanguage) -> Unit,
    onImportDeviceFiles: (List<Uri>) -> Unit,
    onSelectProjectAndFile: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onImportDeviceFiles(uris)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Import & Project Hub",
                style = MaterialTheme.typography.headlineSmall,
                color = VesperTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Create or import Python, C/C++, Rust, HTML/CSS/JS, React JSX/TSX, or custom files.",
                style = MaterialTheme.typography.bodySmall,
                color = VesperTextSecondary
            )
        }

        // Primary Import & + Add Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onCreateNewFile,
                    shape = RoundedCornerShape(22.dp),
                    color = VesperBlue,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_add_file_card")
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add file", tint = Color.White)
                        Column {
                            Text("+ Add File", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Any extension", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }

                Surface(
                    onClick = { filePicker.launch(arrayOf("*/*")) },
                    shape = RoundedCornerShape(22.dp),
                    color = VesperSurfaceCard,
                    border = BorderStroke(1.dp, VesperBorderBright),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_device_files_card")
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = "Import from device", tint = VesperBlueGlow)
                        Column {
                            Text("Import File", color = VesperTextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("From storage", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                    }
                }
            }
        }

        // Quick-Create by Supported Language
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Quick Create Template", style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                        Surface(
                            onClick = onCreateNewProject,
                            shape = RoundedCornerShape(999.dp),
                            color = VesperBlueContainer,
                            modifier = Modifier.testTag("new_project_chip")
                        ) {
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.CreateNewFolder, contentDescription = "New project", tint = VesperBlueGlow, modifier = Modifier.size(16.dp))
                                Text("New Project", style = MaterialTheme.typography.labelMedium, color = VesperBlueGlow)
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SupportedLanguage.entries.forEach { lang ->
                            Surface(
                                onClick = { onQuickCreateExtensionFile(lang) },
                                shape = RoundedCornerShape(999.dp),
                                color = VesperSurfaceElevated,
                                border = BorderStroke(1.dp, VesperBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(lang.badgeColor)
                                    )
                                    Text(
                                        text = "${lang.displayName} (.${lang.primaryExt})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = VesperTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved Projects & Files
        item {
            Text(
                text = "Saved Projects & Files",
                style = MaterialTheme.typography.titleSmall,
                color = VesperTextSecondary
            )
        }

        items(projects, key = { it.id }) { project ->
            val isActive = project.id == activeProjectId
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = VesperSurface,
                border = BorderStroke(1.dp, if (isActive) VesperBlueGlow.copy(alpha = 0.6f) else VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = project.name, tint = VesperBlueGlow)
                            Column {
                                Text(project.name, style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                                Text(project.description, style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                            }
                        }
                        if (isActive) {
                            Surface(shape = RoundedCornerShape(999.dp), color = VesperBlueContainer) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VesperBlueGlow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    project.files.forEach { file ->
                        Surface(
                            onClick = { onSelectProjectAndFile(project.id, file.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = VesperSurfaceElevated,
                            border = BorderStroke(1.dp, VesperBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Description, contentDescription = file.name, tint = file.language.badgeColor, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = VesperTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${file.content.lines().size} lines",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VesperTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
