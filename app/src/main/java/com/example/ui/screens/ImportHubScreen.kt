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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IdeProject
import com.example.model.SupportedLanguage
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperIndigoBorder
import com.example.ui.theme.VesperIndigoGlow
import com.example.ui.theme.VesperIndigoPill
import com.example.ui.theme.VesperPrimaryBtnBg
import com.example.ui.theme.VesperPrimaryBtnFg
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
    showProjectsOnly: Boolean,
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

    val auraColor = VesperIndigoGlow
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(auraColor.copy(alpha = 0.11f), Color.Transparent),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.85f
                    )
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = if (showProjectsOnly) "Saved Projects & Files" else "Import & Create Files",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = VesperTextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Create or import Python, C/C++, Rust, HTML/CSS/JS, React JSX/TSX, or custom files.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VesperTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!showProjectsOnly) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            onClick = onCreateNewFile,
                            shape = RoundedCornerShape(14.dp),
                            color = VesperPrimaryBtnBg,
                            modifier = Modifier.weight(1f).testTag("import_add_file_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add file", tint = VesperPrimaryBtnFg)
                                Column {
                                    Text("+ Add File", color = VesperPrimaryBtnFg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("Any extension", fontSize = 11.sp, color = VesperPrimaryBtnFg.copy(alpha = 0.72f))
                                }
                            }
                        }

                        Surface(
                            onClick = { filePicker.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(14.dp),
                            color = VesperSurfaceElevated,
                            border = BorderStroke(1.dp, VesperBorderBright),
                            modifier = Modifier.weight(1f).testTag("import_device_files_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.FileUpload, contentDescription = "Import file", tint = VesperTextPrimary)
                                Column {
                                    Text("Import File", color = VesperTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("Device storage", fontSize = 11.sp, color = VesperTextSecondary)
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VesperSurface,
                        border = BorderStroke(1.dp, VesperBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Quick Templates", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = VesperTextPrimary)
                                Surface(
                                    onClick = onCreateNewProject,
                                    shape = RoundedCornerShape(999.dp),
                                    color = VesperSurfaceCard,
                                    border = BorderStroke(1.dp, VesperBorderBright),
                                    modifier = Modifier.testTag("new_project_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = "New project", tint = VesperTextPrimary, modifier = Modifier.size(14.dp))
                                        Text("New Project", fontSize = 11.sp, color = VesperTextPrimary)
                                    }
                                }
                            }

                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SupportedLanguage.entries.forEach { lang ->
                                    Surface(
                                        onClick = { onQuickCreateExtensionFile(lang) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = VesperSurfaceElevated,
                                        border = BorderStroke(1.dp, VesperBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(lang.badgeColor))
                                            Text("${lang.displayName} (.${lang.primaryExt})", fontSize = 11.sp, color = VesperTextPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Saved Projects", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = VesperTextPrimary)
            }

            items(projects, key = { it.id }) { project ->
                val isActive = project.id == activeProjectId
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, if (isActive) VesperIndigoBorder else VesperBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (isActive) VesperIndigoPill else VesperSurfaceElevated,
                                    border = BorderStroke(1.dp, if (isActive) VesperIndigoBorder else VesperBorder)
                                ) {
                                    Box(modifier = Modifier.padding(7.dp), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.FolderOpen, contentDescription = project.name, tint = if (isActive) Color.White else VesperTextPrimary, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Column {
                                    Text(project.name, style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                                    Text(project.description, style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                                }
                            }
                            if (isActive) {
                                Surface(shape = RoundedCornerShape(999.dp), color = VesperIndigoPill.copy(alpha = 0.35f), border = BorderStroke(1.dp, VesperIndigoBorder)) {
                                    Text("Active", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = VesperIndigoGlow, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                        }

                        project.files.forEach { file ->
                            Surface(
                                onClick = { onSelectProjectAndFile(project.id, file.id) },
                                shape = RoundedCornerShape(11.dp),
                                color = VesperSurfaceElevated,
                                border = BorderStroke(1.dp, VesperBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Description, contentDescription = null, tint = file.language.badgeColor, modifier = Modifier.size(15.dp))
                                        Text(file.name, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = VesperTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${file.content.lines().size}L", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = VesperTextSecondary)
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = VesperTextSecondary, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
