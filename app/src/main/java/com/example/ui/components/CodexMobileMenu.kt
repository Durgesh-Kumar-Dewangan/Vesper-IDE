package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Dataset
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.IdeProject
import com.example.model.PrimarySection
import com.example.model.RunCheckpoint
import com.example.ui.theme.JetBrainsMonoFontFamily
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
import com.example.ui.theme.VesperTextMuted
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary

@Composable
fun CodexMobileMenu(
    primarySection: PrimarySection,
    projects: List<IdeProject>,
    activeProject: IdeProject?,
    activeFileId: String?,
    workspaceRootPath: String,
    checkpoints: List<RunCheckpoint>,
    installedPackagesCount: Int,
    attachedDatasetsCount: Int,
    isDesktopMode: Boolean,
    isFloatingTabOn: Boolean,
    onDismiss: () -> Unit,
    onSelectSection: (PrimarySection) -> Unit,
    onOpenPreview: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenFolderExplorer: () -> Unit,
    onToggleViewportMode: () -> Unit,
    onToggleFloatingTab: () -> Unit,
    onOpenNewProject: () -> Unit,
    onSelectProject: (String) -> Unit,
    onSelectProjectFile: (String, String) -> Unit,
    onOpenProjectSheet: () -> Unit,
    onOpenApkExport: () -> Unit,
    onContinueInWorkspace: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var showInlineCodeFolder by remember { mutableStateOf(false) }
    var copiedPath by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    val resolvedProjectPath = remember(workspaceRootPath, activeProject) {
        val base = workspaceRootPath.ifBlank { "/data/user/0/com.aistudio.vesperide/files/vesper_projects" }
        if (activeProject != null) "$base/${activeProject.id}" else base
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VesperSidebarBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Exact top header from Codex Mobile menu screen ([ ≡ ] ... [ Project v ])
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("codex_menu_close")) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Close menu", tint = VesperTextPrimary, modifier = Modifier.size(20.dp))
                }
                Image(
                    painter = painterResource(id = R.drawable.vesper_icon),
                    contentDescription = "Vesper IDE",
                    modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)),
                    contentScale = ContentScale.Crop
                )
                Text("Vesper IDE", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = VesperTextPrimary)
            }

            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Collapse", tint = VesperTextSecondary, modifier = Modifier.size(20.dp))
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Dedicated Codex-style button to inspect Code Folder & Saved Path directly
            Surface(
                onClick = { showInlineCodeFolder = !showInlineCodeFolder },
                shape = RoundedCornerShape(12.dp),
                color = if (showInlineCodeFolder) VesperIndigoPill else VesperSurfaceElevated,
                border = BorderStroke(1.dp, if (showInlineCodeFolder) VesperIndigoBorder else VesperBorderBright),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("menu_code_folder_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = "Code Folder",
                        tint = if (showInlineCodeFolder) Color.White else VesperIndigoGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Code Folder & Saved Path",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (showInlineCodeFolder) Color.White else VesperTextPrimary
                        )
                        Text(
                            text = "${activeProject?.name ?: "Workspace"} • ${activeProject?.files?.size ?: 0} saved files",
                            fontSize = 11.sp,
                            color = if (showInlineCodeFolder) Color.White.copy(alpha = 0.8f) else VesperTextSecondary
                        )
                    }
                    Icon(
                        imageVector = if (showInlineCodeFolder) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = if (showInlineCodeFolder) Color.White else VesperTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Expandable Desktop-style Code Folder Tree + Exact Saved Path directly inside hidden side panel
            AnimatedVisibility(visible = showInlineCodeFolder) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, VesperBorderBright),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SAVED DISK PATH", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = VesperTextMuted)
                                Text(
                                    text = resolvedProjectPath,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = VesperTextPrimary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(resolvedProjectPath))
                                        copiedPath = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (copiedPath) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy path",
                                        tint = if (copiedPath) VesperEmerald else VesperTextSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onDismiss()
                                        onOpenFolderExplorer()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.OpenInNew,
                                        contentDescription = "Full folder explorer",
                                        tint = VesperIndigoGlow,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(thickness = 1.dp, color = VesperBorder)

                        projects.forEach { proj ->
                            val isProjActive = proj.id == activeProject?.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectProject(proj.id) }
                                    .padding(horizontal = 6.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = if (isProjActive) Icons.Rounded.FolderOpen else Icons.Rounded.Folder,
                                    contentDescription = null,
                                    tint = if (isProjActive) VesperIndigoGlow else VesperTextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = proj.name,
                                    fontSize = 12.sp,
                                    fontWeight = if (isProjActive) FontWeight.SemiBold else FontWeight.Medium,
                                    color = VesperTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("./${proj.id.take(10)}", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = VesperTextMuted)
                            }

                            proj.files.forEach { file ->
                                val isActiveFile = isProjActive && file.id == activeFileId
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isActiveFile) VesperSurfaceCard else Color.Transparent)
                                        .clickable {
                                            onSelectProjectFile(proj.id, file.id)
                                            onDismiss()
                                        }
                                        .padding(start = 22.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(file.language.badgeColor))
                                    Text(
                                        text = file.name,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = if (isActiveFile) VesperTextPrimary else VesperTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text("${file.content.lines().size}L", fontSize = 10.sp, color = VesperTextMuted)
                                }
                            }
                        }
                    }
                }
            }

            // Quick 2-column Mode & Floating Tab controls directly accessible
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuQuickToggleCard(
                    icon = if (isDesktopMode) Icons.Rounded.LaptopMac else Icons.Rounded.PhoneAndroid,
                    title = if (isDesktopMode) "Desktop View" else "Phone View",
                    subtitle = "Tap to switch",
                    active = isDesktopMode,
                    onClick = {
                        onToggleViewportMode()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                MenuQuickToggleCard(
                    icon = Icons.Rounded.PictureInPictureAlt,
                    title = "Float Tab",
                    subtitle = if (isFloatingTabOn) "Active overlay" else "Tap to enable",
                    active = isFloatingTabOn,
                    onClick = {
                        onToggleFloatingTab()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "WORKSPACE & TOOLS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = VesperTextMuted,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
            )

            CodexMenuRow(
                icon = Icons.Rounded.Code,
                label = "Code Workspace",
                selected = primarySection == PrimarySection.WORKSPACE,
                onClick = { onSelectSection(PrimarySection.WORKSPACE) }
            )
            CodexMenuRow(
                icon = Icons.Rounded.FileUpload,
                label = "Import & Files",
                selected = primarySection == PrimarySection.IMPORT,
                onClick = { onSelectSection(PrimarySection.IMPORT) }
            )
            CodexMenuRow(
                icon = Icons.Rounded.Extension,
                label = "Packages",
                selected = primarySection == PrimarySection.PACKAGES,
                onClick = { onSelectSection(PrimarySection.PACKAGES) }
            )
            CodexMenuRow(
                icon = Icons.Rounded.Dataset,
                label = "Datasets",
                selected = primarySection == PrimarySection.DATASETS,
                onClick = { onSelectSection(PrimarySection.DATASETS) }
            )
            CodexMenuRow(
                icon = Icons.Rounded.PlayCircleOutline,
                label = "Live Preview",
                selected = false,
                onClick = onOpenPreview
            )
            CodexMenuRow(
                icon = Icons.Rounded.Settings,
                label = "Settings & Theme Custom",
                selected = false,
                onClick = {
                    onDismiss()
                    onOpenSettings()
                }
            )
            CodexMenuRow(
                icon = Icons.Rounded.Info,
                label = "About Vesper IDE",
                selected = false,
                onClick = {
                    onDismiss()
                    onOpenAbout()
                }
            )
            CodexMenuRow(
                icon = Icons.Rounded.Devices,
                label = "Vesper mobile",
                selected = true,
                onClick = onDismiss
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Exact Codex Mobile bridge visual & summary card block (Reference Right Screen)
            val bridgeGlow = VesperIndigoGlow
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(bridgeGlow.copy(alpha = 0.16f), Color.Transparent),
                                center = Offset(size.width / 2f, 32f),
                                radius = size.width * 0.48f
                            ),
                            radius = size.width * 0.48f,
                            center = Offset(size.width / 2f, 32f)
                        )
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = VesperIndigoGlow,
                        modifier = Modifier.size(30.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(4) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(VesperIndigoGlow.copy(alpha = 0.7f))
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.LaptopMac,
                        contentDescription = null,
                        tint = VesperIndigoGlow,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = "Run full projects on your phone",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VesperTextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Build multi-file web, Python, C/C++, and Rust apps anywhere with live preview & datasets.",
                    fontSize = 13.sp,
                    color = VesperTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

                // Exact 3-row grouped summary card with hairline dividers
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, VesperBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        CodexBridgeFeatureRow(
                            icon = Icons.Rounded.History,
                            title = "Pick up where you left off",
                            subtitle = "${activeProject?.name ?: "Workspace"} • ${checkpoints.size} checkpoint(s) saved",
                            onClick = {
                                onDismiss()
                                onOpenProjectSheet()
                            }
                        )
                        HorizontalDivider(thickness = 1.dp, color = VesperBorder)
                        CodexBridgeFeatureRow(
                            icon = Icons.Rounded.Bolt,
                            title = "Packages & datasets ready",
                            subtitle = "$installedPackagesCount packages installed • $attachedDatasetsCount dataset(s) mounted",
                            onClick = { onSelectSection(PrimarySection.PACKAGES) }
                        )
                        HorizontalDivider(thickness = 1.dp, color = VesperBorder)
                        CodexBridgeFeatureRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "Build & export APK",
                            subtitle = "Package debug or release build into ./repo/vesper-ide.apk",
                            onClick = {
                                onDismiss()
                                onOpenApkExport()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Exact full-width high-contrast primary pill CTA button
                Surface(
                    onClick = onContinueInWorkspace,
                    shape = RoundedCornerShape(999.dp),
                    color = VesperPrimaryBtnBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Continue in ${activeProject?.name ?: "Workspace"}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VesperPrimaryBtnFg
                        )
                    }
                }

                Text(
                    text = "Vesper IDE by Zach ArizVed • Local multi-file runtime & responsive WebView execute safely.",
                    fontSize = 11.sp,
                    color = VesperTextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = VesperBorder)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved Projects", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = VesperTextSecondary)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onDismiss()
                            onOpenNewProject()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = "New project", tint = VesperTextPrimary, modifier = Modifier.size(14.dp))
                        Text("New", fontSize = 12.sp, color = VesperTextPrimary)
                    }
                }
            }

            projects.forEach { proj ->
                val isActive = proj.id == activeProject?.id
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            onSelectProject(proj.id)
                            onDismiss()
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isActive) VesperSurfaceCard else Color.Transparent,
                        border = if (isActive) BorderStroke(1.dp, VesperBorderBright) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Folder, contentDescription = null, tint = VesperTextSecondary, modifier = Modifier.size(16.dp))
                            Text(
                                text = proj.name,
                                fontSize = 13.sp,
                                color = VesperTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${proj.files.size} files", fontSize = 11.sp, color = VesperTextMuted)
                            if (isActive) {
                                Icon(Icons.Rounded.Check, contentDescription = "Active", tint = VesperTextPrimary, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CodexMenuRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (selected) VesperSurfaceCard else Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) VesperTextPrimary else VesperTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    color = if (selected) VesperTextPrimary else VesperTextSecondary
                )
            }
        }
    }
}

@Composable
private fun CodexBridgeFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = VesperTextSecondary, modifier = Modifier.size(18.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontSize = 13.sp, color = VesperTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, fontSize = 12.sp, color = VesperTextSecondary)
        }
    }
}

@Composable
private fun MenuQuickToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (active) VesperIndigoPill else VesperSurface,
        border = BorderStroke(1.dp, if (active) VesperIndigoBorder else VesperBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) Color.White else VesperIndigoGlow,
                modifier = Modifier.size(17.dp)
            )
            Column {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (active) Color.White else VesperTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = if (active) Color.White.copy(alpha = 0.8f) else VesperTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
