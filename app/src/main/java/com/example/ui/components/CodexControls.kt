package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Dataset
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LayoutMode
import com.example.model.PrimarySection
import com.example.model.SingleFocusPane
import com.example.ui.theme.JetBrainsMonoFontFamily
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

@Composable
fun CodexToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String = "codex_toggle"
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) VesperIndigoBorder else VesperBorderBright,
        label = "toggle_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 2.dp,
        animationSpec = spring(),
        label = "toggle_thumb"
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable { onCheckedChange(!checked) }
            .testTag(testTagName),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(20.dp)
                .clip(CircleShape)
                .background(trackColor),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun VesperCodexTopBar(
    primarySection: PrimarySection,
    isWideScreen: Boolean,
    isDesktopMode: Boolean,
    isRunning: Boolean,
    layoutMode: LayoutMode,
    singleFocusPane: SingleFocusPane,
    packageShowInstalledOnly: Boolean,
    importShowProjectsTab: Boolean,
    datasetShowMountedOnly: Boolean,
    onOpenMenu: () -> Unit,
    onToggleViewportMode: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectWorkspaceTab: (LayoutMode, SingleFocusPane) -> Unit,
    onSelectPackagesTab: (Boolean) -> Unit,
    onSelectImportTab: (Boolean) -> Unit,
    onSelectDatasetsTab: (Boolean) -> Unit,
    onRunClick: () -> Unit,
    onCreateNewFile: () -> Unit,
    onCreateNewProject: () -> Unit,
    onJumpSection: (PrimarySection) -> Unit
) {
    var showCreateMenu by remember { mutableStateOf(false) }

    val glowColor = VesperIndigoGlow

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(VesperSidebarBg)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.35f, 0f),
                        radius = size.width * 0.7f
                    )
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (!isDesktopMode) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Open menu",
                            tint = VesperTextPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(6.dp))
                }

                // Exact Codex Mobile indigo segmented pill ([Plugins | Skills] style)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VesperSurface,
                    border = BorderStroke(1.dp, VesperBorder),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (primarySection) {
                            PrimarySection.WORKSPACE -> {
                                val isCode = layoutMode == LayoutMode.SINGLE_FOCUS && singleFocusPane == SingleFocusPane.EDITOR
                                val isPreview = layoutMode == LayoutMode.SINGLE_FOCUS && singleFocusPane == SingleFocusPane.PREVIEW
                                val isMulti = layoutMode != LayoutMode.SINGLE_FOCUS

                                CodexTopPillTab("Code", isCode) {
                                    onSelectWorkspaceTab(LayoutMode.SINGLE_FOCUS, SingleFocusPane.EDITOR)
                                }
                                CodexTopPillTab("Preview", isPreview) {
                                    onSelectWorkspaceTab(LayoutMode.SINGLE_FOCUS, SingleFocusPane.PREVIEW)
                                }
                                CodexTopPillTab("Multi", isMulti) {
                                    onSelectWorkspaceTab(LayoutMode.CUSTOM_MULTIVIEW, SingleFocusPane.EDITOR)
                                }
                            }

                            PrimarySection.PACKAGES -> {
                                CodexTopPillTab("Packages", !packageShowInstalledOnly) {
                                    onSelectPackagesTab(false)
                                }
                                CodexTopPillTab("Installed", packageShowInstalledOnly) {
                                    onSelectPackagesTab(true)
                                }
                            }

                            PrimarySection.IMPORT -> {
                                CodexTopPillTab("Files", !importShowProjectsTab) {
                                    onSelectImportTab(false)
                                }
                                CodexTopPillTab("Projects", importShowProjectsTab) {
                                    onSelectImportTab(true)
                                }
                            }

                            PrimarySection.DATASETS -> {
                                CodexTopPillTab("Datasets", !datasetShowMountedOnly) {
                                    onSelectDatasetsTab(false)
                                }
                                CodexTopPillTab("Mounted", datasetShowMountedOnly) {
                                    onSelectDatasetsTab(true)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Dedicated Desktop / Phone mode toggle icon
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onToggleViewportMode)
                        .testTag("viewport_mode_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isDesktopMode) VesperIndigoPill else VesperSurfaceElevated,
                        border = BorderStroke(1.dp, if (isDesktopMode) VesperIndigoBorder else VesperBorderBright)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDesktopMode) Icons.Rounded.LaptopMac else Icons.Rounded.PhoneAndroid,
                                contentDescription = if (isDesktopMode) "Desktop view active, tap for Phone mode" else "Phone view active, tap for Desktop mode",
                                tint = if (isDesktopMode) Color.White else VesperTextPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Exact Codex "Manage" pill button (opens full Settings & Customization)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenSettings)
                        .testTag("connectors_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = VesperSurfaceElevated,
                        border = BorderStroke(1.dp, VesperBorderBright)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = if (isWideScreen) 10.dp else 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Manage settings",
                                tint = VesperTextPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            if (isWideScreen || primarySection != PrimarySection.WORKSPACE) {
                                Text(
                                    text = "Manage",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = VesperTextPrimary
                                )
                            }
                        }
                    }
                }

                // Exact Codex high-contrast primary pill CTA ("Run" on Workspace, "Create v" elsewhere)
                if (primarySection == PrimarySection.WORKSPACE) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onRunClick)
                            .testTag("run_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VesperPrimaryBtnBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (isRunning) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(13.dp),
                                        strokeWidth = 2.dp,
                                        color = VesperPrimaryBtnFg
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Run program",
                                        tint = VesperPrimaryBtnFg,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = "Run",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VesperPrimaryBtnFg
                                )
                            }
                        }
                    }
                } else {
                    Box {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showCreateMenu = true }
                                .testTag("create_dropdown_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = VesperPrimaryBtnBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Create",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = VesperPrimaryBtnFg
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Create options",
                                        tint = VesperPrimaryBtnFg,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = showCreateMenu,
                            onDismissRequest = { showCreateMenu = false },
                            containerColor = VesperSurfaceElevated
                        ) {
                            DropdownMenuItem(
                                text = { Text("New File", color = VesperTextPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Rounded.Code, contentDescription = null, tint = VesperTextSecondary) },
                                onClick = {
                                    showCreateMenu = false
                                    onCreateNewFile()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("New Project", color = VesperTextPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = VesperTextSecondary) },
                                onClick = {
                                    showCreateMenu = false
                                    onCreateNewProject()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Import Files", color = VesperTextPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = VesperTextSecondary) },
                                onClick = {
                                    showCreateMenu = false
                                    onJumpSection(PrimarySection.IMPORT)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Add Dataset", color = VesperTextPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Rounded.Dataset, contentDescription = null, tint = VesperTextSecondary) },
                                onClick = {
                                    showCreateMenu = false
                                    onJumpSection(PrimarySection.DATASETS)
                                }
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = VesperBorder.copy(alpha = 0.7f))
    }
}

@Composable
private fun CodexTopPillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val pillBg by animateColorAsState(
        targetValue = if (selected) VesperIndigoPill else Color.Transparent,
        label = "top_pill_bg"
    )
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = pillBg,
            border = if (selected) BorderStroke(1.dp, VesperIndigoBorder) else null
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) Color.White else VesperTextSecondary,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun CodexWorkspaceContextStrip(
    projectName: String,
    activeFileName: String,
    attachedDatasetsCount: Int,
    installedPackagesCount: Int,
    onOpenProjects: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenPackages: () -> Unit,
    onOpenDatasets: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = VesperSidebarBg.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, VesperBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 1.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StripActionChip(
                label = "$projectName / $activeFileName",
                trailingChevron = true,
                highlighted = true,
                onClick = onOpenProjects,
                testTag = "strip_project_chip"
            )
            StripActionChip(
                label = "Import",
                icon = Icons.Rounded.FileUpload,
                onClick = onOpenImport,
                testTag = "nav_import"
            )
            StripActionChip(
                label = "Packages ($installedPackagesCount)",
                icon = Icons.Rounded.Extension,
                onClick = onOpenPackages,
                testTag = "nav_packages"
            )
            StripActionChip(
                label = "Datasets ($attachedDatasetsCount)",
                icon = Icons.Rounded.Dataset,
                onClick = onOpenDatasets,
                testTag = "nav_datasets"
            )
        }
    }
}

@Composable
private fun StripActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingChevron: Boolean = false,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (highlighted) VesperSurfaceElevated else VesperSurface,
            border = BorderStroke(1.dp, if (highlighted) VesperIndigoBorder.copy(alpha = 0.7f) else VesperBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (highlighted && icon == null) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(VesperEmerald)
                    )
                }
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = VesperTextSecondary, modifier = Modifier.size(13.dp))
                }
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (highlighted) FontWeight.Medium else FontWeight.Normal,
                    color = if (highlighted) VesperTextPrimary else VesperTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (trailingChevron) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = VesperTextSecondary, modifier = Modifier.size(13.dp))
                }
            }
        }
    }
}

@Composable
fun CodexComposerBar(
    worktreeLabel: String,
    isPreviewOn: Boolean,
    isTerminalOn: Boolean,
    onOpenNewFileOrImport: () -> Unit,
    onOpenContinueIn: () -> Unit,
    onTogglePreview: (Boolean) -> Unit,
    onToggleTerminal: (Boolean) -> Unit,
    onSubmitCliOrRun: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var commandText by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VesperSurfaceElevated,
        border = BorderStroke(1.dp, if (commandText.isNotBlank()) VesperIndigoBorder else VesperBorderBright),
        tonalElevation = 3.dp,
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 3.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Terminal,
                    contentDescription = null,
                    tint = if (commandText.isNotBlank()) VesperIndigoGlow else VesperTextMuted,
                    modifier = Modifier.size(16.dp)
                )
                BasicTextField(
                    value = commandText,
                    onValueChange = { commandText = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.5.sp,
                        color = VesperTextPrimary
                    ),
                    cursorBrush = SolidColor(VesperTextPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            onSubmitCliOrRun(commandText)
                            commandText = ""
                        }
                    ),
                    decorationBox = { inner ->
                        if (commandText.isEmpty()) {
                            Text(
                                text = "Run CLI (pip, cargo, npm, pytest) or tap arrow...",
                                fontSize = 12.sp,
                                color = VesperTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        inner()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp)
                        .testTag("codex_composer_input")
                )
                if (commandText.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { commandText = "" }
                            .testTag("codex_composer_clear"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear command",
                            tint = VesperTextMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onOpenNewFileOrImport)
                            .testTag("composer_add_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = VesperSurfaceCard,
                            border = BorderStroke(1.dp, VesperBorder),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add file or import",
                                    tint = VesperTextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenContinueIn)
                            .testTag("composer_worktree_chip"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VesperSurfaceCard,
                            border = BorderStroke(1.dp, VesperBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = worktreeLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = VesperTextSecondary
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Switch context",
                                    tint = VesperTextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    CodexMiniToggleChip(
                        label = "Output",
                        isOn = isPreviewOn,
                        dotColor = VesperBlueBright,
                        onToggle = { onTogglePreview(!isPreviewOn) },
                        testTag = "toggle_output_preview"
                    )

                    CodexMiniToggleChip(
                        label = "CMD",
                        isOn = isTerminalOn,
                        dotColor = VesperEmerald,
                        onToggle = { onToggleTerminal(!isTerminalOn) },
                        testTag = "toggle_terminal_cmd"
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable {
                            onSubmitCliOrRun(commandText)
                            commandText = ""
                        }
                        .testTag("composer_submit_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VesperPrimaryBtnBg,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Execute",
                                tint = VesperPrimaryBtnFg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodexMiniToggleChip(
    label: String,
    isOn: Boolean,
    dotColor: Color,
    onToggle: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onToggle)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (isOn) VesperSurfaceCard else VesperSurface,
            border = BorderStroke(1.dp, if (isOn) VesperBorderBright else VesperBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isOn) dotColor else VesperTextMuted)
                )
                Text(
                    text = "$label ${if (isOn) "ON" else "OFF"}",
                    fontSize = 10.sp,
                    color = if (isOn) VesperTextPrimary else VesperTextMuted
                )
            }
        }
    }
}
