package com.example.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Dataset
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.LayoutMode
import com.example.model.PrimarySection
import com.example.model.SingleFocusPane
import com.example.model.ThemeMode
import com.example.model.ViewportMode
import com.example.model.WorktreeMode
import com.example.ui.components.AboutVesperDialog
import com.example.ui.components.ApkExportDialog
import com.example.ui.components.CodeEditorPanel
import com.example.ui.components.CodeFolderExplorerSheet
import com.example.ui.components.CodexComposerBar
import com.example.ui.components.CodexMobileMenu
import com.example.ui.components.CodexWorkspaceContextStrip
import com.example.ui.components.ConnectorsAndMultiviewSheet
import com.example.ui.components.FloatingVesperTabOverlay
import com.example.ui.components.FrontendPreviewPanel
import com.example.ui.components.NewFileDialog
import com.example.ui.components.NewProjectDialog
import com.example.ui.components.ProjectAndCheckpointSheet
import com.example.ui.components.SplashOverlay
import com.example.ui.components.TerminalPanel
import com.example.ui.components.VesperCodexTopBar
import com.example.ui.screens.DatasetManagerScreen
import com.example.ui.screens.ImportHubScreen
import com.example.ui.screens.PackageManagerScreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCanvas
import com.example.ui.theme.VesperEmerald
import com.example.ui.theme.VesperIndigoBorder
import com.example.ui.theme.VesperIndigoGlow
import com.example.ui.theme.VesperSidebarBg
import com.example.ui.theme.VesperSurfaceCard
import com.example.ui.theme.VesperSurfaceElevated
import com.example.ui.theme.VesperTextMuted
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary
import com.example.ui.theme.VesperTheme
import com.example.viewmodel.VesperUiState
import com.example.viewmodel.VesperViewModel
import kotlinx.coroutines.delay

@Composable
fun VesperIdeApp(
    viewModel: VesperViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current
    val isLightTheme = state.settings.themeMode == ThemeMode.LIGHT

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = isLightTheme
            insetsController.isAppearanceLightNavigationBars = isLightTheme
        }
    }

    VesperTheme(
        themeMode = state.settings.themeMode,
        accentPreset = state.settings.accentPreset
    ) {
        if (state.primarySection != PrimarySection.WORKSPACE && !state.showCodexMenu) {
            BackHandler {
                viewModel.selectPrimarySection(PrimarySection.WORKSPACE)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VesperCanvas)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                val isWideScreen = maxWidth >= 600.dp
                val isDesktopMode = when (state.settings.viewportMode) {
                    ViewportMode.AUTO -> isWideScreen
                    ViewportMode.PHONE -> false
                    ViewportMode.DESKTOP -> true
                }

                Row(modifier = Modifier.fillMaxSize()) {
                    // Persistent Codex Sidebar on Desktop Mode or Wide/Tablet screens
                    if (isDesktopMode) {
                        CodexDesktopSidebar(
                            state = state,
                            compactWidth = !isWideScreen,
                            onSelectSection = { viewModel.selectPrimarySection(it) },
                            onSelectProject = {
                                viewModel.selectProject(it)
                                viewModel.selectPrimarySection(PrimarySection.WORKSPACE)
                            },
                            onSelectFile = { fileId ->
                                viewModel.selectFile(fileId)
                                viewModel.selectPrimarySection(PrimarySection.WORKSPACE)
                            },
                            onNewProject = { viewModel.setShowNewProjectDialog(true) },
                            onOpenFolderExplorer = { viewModel.setShowFolderExplorer(true) },
                            onToggleFloatingTab = { viewModel.toggleFloatingTab() },
                            onOpenAbout = { viewModel.setShowAboutDialog(true) },
                            onOpenSettings = { viewModel.setShowConnectorsModal(true) },
                            onOpenApkExport = { viewModel.setShowApkExportDialog(true) }
                        )
                        VerticalDivider(thickness = 1.dp, color = VesperBorder)
                    }

                    Scaffold(
                        containerColor = VesperCanvas,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier.weight(1f),
                        topBar = {
                            VesperCodexTopBar(
                                primarySection = state.primarySection,
                                isWideScreen = isWideScreen,
                                isDesktopMode = isDesktopMode,
                                isRunning = state.isRunning,
                                layoutMode = state.layoutMode,
                                singleFocusPane = state.singleFocusPane,
                                packageShowInstalledOnly = state.packageShowInstalledOnly,
                                importShowProjectsTab = state.importShowProjectsTab,
                                datasetShowMountedOnly = state.datasetShowMountedOnly,
                                onOpenMenu = { viewModel.setShowCodexMenu(true) },
                                onToggleViewportMode = { viewModel.toggleViewportMode(isWideScreen) },
                                onOpenSettings = { viewModel.setShowConnectorsModal(true) },
                                onSelectWorkspaceTab = { mode, pane ->
                                    viewModel.setLayoutMode(mode)
                                    viewModel.setSingleFocusPane(pane)
                                },
                                onSelectPackagesTab = { viewModel.setPackageShowInstalledOnly(it) },
                                onSelectImportTab = { viewModel.setImportShowProjectsTab(it) },
                                onSelectDatasetsTab = { viewModel.setDatasetShowMountedOnly(it) },
                                onRunClick = { viewModel.runActiveFile(autoOpenPreview = true) },
                                onCreateNewFile = { viewModel.setShowNewFileDialog(true) },
                                onCreateNewProject = { viewModel.setShowNewProjectDialog(true) },
                                onJumpSection = { viewModel.selectPrimarySection(it) }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .navigationBarsPadding()
                                .imePadding()
                        ) {
                            AnimatedContent(
                                targetState = state.primarySection,
                                transitionSpec = {
                                    (fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 28 })
                                        .togetherWith(fadeOut(tween(150)))
                                },
                                label = "vesper_section_transition"
                            ) { section ->
                                when (section) {
                                    PrimarySection.WORKSPACE -> {
                                        CodexWorkspaceBody(
                                            state = state,
                                            isDesktopMode = isDesktopMode,
                                            isWideScreen = isWideScreen,
                                            viewModel = viewModel
                                        )
                                    }

                                    PrimarySection.IMPORT -> {
                                        ImportHubScreen(
                                            projects = state.projects,
                                            activeProjectId = state.activeProjectId,
                                            showProjectsOnly = state.importShowProjectsTab,
                                            onCreateNewFile = { viewModel.setShowNewFileDialog(true) },
                                            onCreateNewProject = { viewModel.setShowNewProjectDialog(true) },
                                            onQuickCreateExtensionFile = { lang ->
                                                val stamp = (10..99).random()
                                                viewModel.createNewFile("vesper_$stamp.${lang.primaryExt}")
                                            },
                                            onImportDeviceFiles = { uris -> viewModel.importFilesFromUris(uris) },
                                            onSelectProjectAndFile = { projId, fileId ->
                                                viewModel.selectProject(projId)
                                                viewModel.selectFile(fileId)
                                            }
                                        )
                                    }

                                    PrimarySection.PACKAGES -> {
                                        PackageManagerScreen(
                                            packages = state.packages,
                                            searchQuery = state.packageSearchQuery,
                                            showInstalledOnly = state.packageShowInstalledOnly,
                                            installingIds = state.installingPackageIds,
                                            inspectedPackage = state.inspectedPackage,
                                            isWideScreen = isWideScreen || isDesktopMode,
                                            onSearchChange = { viewModel.updatePackageSearch(it) },
                                            onToggleShowInstalled = { viewModel.setPackageShowInstalledOnly(it) },
                                            onInstall = { viewModel.installPackage(it) },
                                            onUninstall = { viewModel.uninstallPackage(it) },
                                            onInspect = { viewModel.inspectPackage(it) }
                                        )
                                    }

                                    PrimarySection.DATASETS -> {
                                        DatasetManagerScreen(
                                            datasets = state.datasets,
                                            showMountedOnly = state.datasetShowMountedOnly,
                                            inspectedDataset = state.inspectedDataset,
                                            onImportDatasets = { uris -> viewModel.importDatasetsFromUris(uris) },
                                            onToggleAttach = { viewModel.toggleDatasetAttached(it) },
                                            onInspect = { viewModel.inspectDataset(it) },
                                            onDelete = { viewModel.deleteDataset(it) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Draggable Floating Mini Tab overlay (if enabled in Settings or Menu)
            if (state.settings.floatingTabEnabled) {
                val isWide = false // Overlay runs in full Box scope
                val isDesktop = when (state.settings.viewportMode) {
                    ViewportMode.DESKTOP -> true
                    ViewportMode.PHONE -> false
                    ViewportMode.AUTO -> false
                }
                FloatingVesperTabOverlay(
                    projectName = state.activeProject?.name ?: "Workspace",
                    activeFileName = state.activeFile?.name ?: "main",
                    isRunning = state.isRunning,
                    isPreviewOn = state.isPreviewEnabled,
                    isTerminalOn = state.isTerminalEnabled,
                    isDesktopMode = isDesktop,
                    onRunNow = { viewModel.runActiveFile(autoOpenPreview = true) },
                    onTogglePreview = { viewModel.togglePreview(!state.isPreviewEnabled) },
                    onToggleTerminal = { viewModel.toggleTerminal(!state.isTerminalEnabled) },
                    onNextFile = { viewModel.cycleNextFile() },
                    onToggleViewportMode = { viewModel.toggleViewportMode(isWide) },
                    onCloseFloatingTab = { viewModel.toggleFloatingTab() }
                )
            }

            if (state.showCodexMenu) {
                val isDesktop = state.settings.viewportMode == ViewportMode.DESKTOP
                CodexMobileMenu(
                    primarySection = state.primarySection,
                    projects = state.projects,
                    activeProject = state.activeProject,
                    activeFileId = state.activeFile?.id,
                    workspaceRootPath = state.workspaceRootPath,
                    checkpoints = state.checkpoints,
                    installedPackagesCount = state.packages.count { it.isInstalled },
                    attachedDatasetsCount = state.datasets.count { it.isAttachedToRun },
                    isDesktopMode = isDesktop,
                    isFloatingTabOn = state.settings.floatingTabEnabled,
                    onDismiss = { viewModel.setShowCodexMenu(false) },
                    onSelectSection = { viewModel.selectPrimarySection(it) },
                    onOpenPreview = {
                        viewModel.setShowCodexMenu(false)
                        viewModel.selectPrimarySection(PrimarySection.WORKSPACE)
                        viewModel.setLayoutMode(LayoutMode.SINGLE_FOCUS)
                        viewModel.setSingleFocusPane(SingleFocusPane.PREVIEW)
                        viewModel.togglePreview(true)
                    },
                    onOpenSettings = { viewModel.setShowConnectorsModal(true) },
                    onOpenAbout = { viewModel.setShowAboutDialog(true) },
                    onOpenFolderExplorer = { viewModel.setShowFolderExplorer(true) },
                    onToggleViewportMode = { viewModel.toggleViewportMode(false) },
                    onToggleFloatingTab = { viewModel.toggleFloatingTab() },
                    onOpenNewProject = { viewModel.setShowNewProjectDialog(true) },
                    onSelectProject = { viewModel.selectProject(it) },
                    onSelectProjectFile = { projId, fileId ->
                        viewModel.selectProject(projId)
                        viewModel.selectFile(fileId)
                    },
                    onOpenProjectSheet = { viewModel.setShowProjectDrawer(true) },
                    onOpenApkExport = { viewModel.setShowApkExportDialog(true) },
                    onContinueInWorkspace = {
                        viewModel.setShowCodexMenu(false)
                        viewModel.selectPrimarySection(PrimarySection.WORKSPACE)
                    }
                )
            }

            if (state.showFolderExplorer) {
                CodeFolderExplorerSheet(
                    workspaceRootPath = state.workspaceRootPath,
                    projects = state.projects,
                    activeProjectId = state.activeProjectId,
                    activeFileId = state.activeFile?.id,
                    datasets = state.datasets,
                    onDismiss = { viewModel.setShowFolderExplorer(false) },
                    onSelectFile = { projId, fileId ->
                        viewModel.selectProject(projId)
                        viewModel.selectFile(fileId)
                    },
                    onNewFile = { viewModel.setShowNewFileDialog(true) },
                    onNewProject = { viewModel.setShowNewProjectDialog(true) }
                )
            }

            if (state.showProjectDrawer) {
                ProjectAndCheckpointSheet(
                    projects = state.projects,
                    activeProjectId = state.activeProjectId,
                    checkpoints = state.checkpoints,
                    onDismiss = { viewModel.setShowProjectDrawer(false) },
                    onSelectProject = { viewModel.selectProject(it) },
                    onNewProject = {
                        viewModel.setShowProjectDrawer(false)
                        viewModel.setShowNewProjectDialog(true)
                    },
                    onRestoreCheckpoint = { viewModel.restoreCheckpoint(it) },
                    onOpenApkExport = {
                        viewModel.setShowProjectDrawer(false)
                        viewModel.setShowApkExportDialog(true)
                    }
                )
            }

            if (state.showConnectorsModal) {
                ConnectorsAndMultiviewSheet(
                    activeWorktreeMode = state.activeProject?.worktreeMode ?: WorktreeMode.LOCAL,
                    connectors = state.connectors,
                    multiviewConfig = state.multiviewConfig,
                    settings = state.settings,
                    onDismiss = { viewModel.setShowConnectorsModal(false) },
                    onSelectWorktreeMode = { viewModel.setWorktreeMode(it) },
                    onCreateWorktreeBranch = { viewModel.createWorktreeBranchFromActive() },
                    onToggleConnector = { viewModel.toggleConnector(it) },
                    onApplyMultiviewPreset = { e, p, t -> viewModel.setMultiviewPreset(e, p, t) },
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onResetSettings = { viewModel.resetSettingsToDefaults() },
                    onClearTerminal = { viewModel.executeTerminalCommand("clear") },
                    onOpenAbout = { viewModel.setShowAboutDialog(true) },
                    onOpenApkExport = {
                        viewModel.setShowConnectorsModal(false)
                        viewModel.setShowApkExportDialog(true)
                    }
                )
            }

            if (state.showAboutDialog) {
                AboutVesperDialog(
                    projectName = state.activeProject?.name ?: "Workspace",
                    activeFileName = state.activeFile?.name ?: "main",
                    isRunning = state.isRunning,
                    isPreviewOn = state.isPreviewEnabled,
                    isTerminalOn = state.isTerminalEnabled,
                    isDesktopMode = state.settings.viewportMode == ViewportMode.DESKTOP,
                    isFloatingTabOn = state.settings.floatingTabEnabled,
                    previewPayload = state.previewPayload,
                    installedPackagesCount = state.packages.count { it.isInstalled },
                    attachedDatasetsCount = state.datasets.count { it.isAttachedToRun },
                    onRunNow = { viewModel.runActiveFile(autoOpenPreview = true) },
                    onTogglePreview = { viewModel.togglePreview(!state.isPreviewEnabled) },
                    onToggleTerminal = { viewModel.toggleTerminal(!state.isTerminalEnabled) },
                    onNextFile = { viewModel.cycleNextFile() },
                    onToggleViewportMode = { viewModel.toggleViewportMode(false) },
                    onToggleFloatingTab = { viewModel.toggleFloatingTab() },
                    onDismiss = { viewModel.setShowAboutDialog(false) }
                )
            }

            if (state.showNewFileDialog) {
                NewFileDialog(
                    onDismiss = { viewModel.setShowNewFileDialog(false) },
                    onCreate = { name -> viewModel.createNewFile(name) }
                )
            }

            if (state.showNewProjectDialog) {
                NewProjectDialog(
                    onDismiss = { viewModel.setShowNewProjectDialog(false) },
                    onCreate = { name, lang -> viewModel.createNewProject(name, lang) }
                )
            }

            if (state.showApkExportDialog) {
                ApkExportDialog(onDismiss = { viewModel.setShowApkExportDialog(false) })
            }

            LaunchedEffect(state.statusBanner) {
                if (state.statusBanner != null) {
                    delay(2400L)
                    viewModel.clearStatusBanner()
                }
            }

            AnimatedVisibility(
                visible = state.statusBanner != null && !state.showSplash,
                enter = fadeIn(tween(180)) + slideInVertically(tween(200)) { -it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 2 },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 58.dp, start = 16.dp, end = 16.dp)
            ) {
                state.statusBanner?.let { banner ->
                    Surface(
                        onClick = { viewModel.clearStatusBanner() },
                        shape = RoundedCornerShape(999.dp),
                        color = VesperSurfaceElevated.copy(alpha = 0.96f),
                        border = BorderStroke(1.dp, VesperBorderBright),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = VesperEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = banner,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = VesperTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            SplashOverlay(
                visible = state.showSplash,
                onSkip = { viewModel.dismissSplash() }
            )
        }
    }
}

@Composable
private fun CodexDesktopSidebar(
    state: VesperUiState,
    compactWidth: Boolean,
    onSelectSection: (PrimarySection) -> Unit,
    onSelectProject: (String) -> Unit,
    onSelectFile: (String) -> Unit,
    onNewProject: () -> Unit,
    onOpenFolderExplorer: () -> Unit,
    onToggleFloatingTab: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenApkExport: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(if (compactWidth) 136.dp else 224.dp)
            .fillMaxHeight()
            .background(VesperSidebarBg)
            .navigationBarsPadding()
            .padding(horizontal = if (compactWidth) 6.dp else 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Brand row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.vesper_icon),
                contentDescription = "Vesper IDE",
                modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )
            Text("Vesper IDE", style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        // Desktop-style Code Folder & Saved Path button
        Surface(
            onClick = onOpenFolderExplorer,
            shape = RoundedCornerShape(8.dp),
            color = VesperSurfaceCard,
            border = BorderStroke(1.dp, VesperBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = "Code folder", tint = VesperIndigoGlow, modifier = Modifier.size(14.dp))
                Text(
                    text = if (compactWidth) "Folder Paths" else "Code Folder & Paths",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = VesperTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Codex-style "New project" quick button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onNewProject),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.CreateNewFolder, contentDescription = "New project", tint = VesperTextSecondary, modifier = Modifier.size(16.dp))
                Text("New project", fontSize = 12.sp, color = VesperTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        // Primary navigation
        PrimarySection.entries.forEach { sec ->
            val selected = state.primarySection == sec
            val icon = when (sec) {
                PrimarySection.WORKSPACE -> Icons.Rounded.Code
                PrimarySection.IMPORT -> Icons.Rounded.FileUpload
                PrimarySection.PACKAGES -> Icons.Rounded.Extension
                PrimarySection.DATASETS -> Icons.Rounded.Dataset
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelectSection(sec) },
                contentAlignment = Alignment.CenterStart
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) VesperSurfaceCard else Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(icon, contentDescription = sec.label, tint = if (selected) VesperTextPrimary else VesperTextSecondary, modifier = Modifier.size(16.dp))
                        Text(sec.label, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal, color = if (selected) VesperTextPrimary else VesperTextSecondary)
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = VesperBorder, modifier = Modifier.padding(vertical = 4.dp))
        Text("Projects", fontSize = 11.sp, color = VesperTextMuted, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))

        // Projects & nested files tree matching Codex desktop Threads list
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            state.projects.forEach { proj ->
                val selected = proj.id == state.activeProjectId
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectProject(proj.id) },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) VesperSurfaceCard else Color.Transparent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) Icons.Rounded.FolderOpen else Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = if (selected) VesperTextPrimary else VesperTextMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = proj.name,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                color = if (selected) VesperTextPrimary else VesperTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Nested files inside active project
                if (selected) {
                    proj.files.forEach { file ->
                        val isActiveFile = file.id == state.activeFile?.id
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectFile(file.id) },
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isActiveFile) VesperSurfaceCard else Color.Transparent,
                                modifier = Modifier.fillMaxWidth().padding(start = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(file.language.badgeColor))
                                    Text(
                                        text = file.name,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = if (isActiveFile) VesperTextPrimary else VesperTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = VesperBorder)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onToggleFloatingTab),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = "Floating Tab", tint = if (state.settings.floatingTabEnabled) VesperIndigoGlow else VesperTextSecondary, modifier = Modifier.size(14.dp))
                Text(if (state.settings.floatingTabEnabled) "Float Tab: ON" else "Float Tab", fontSize = 11.sp, color = VesperTextSecondary, maxLines = 1)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenAbout),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(Icons.Rounded.Info, contentDescription = "About", tint = VesperTextSecondary, modifier = Modifier.size(14.dp))
                Text("About Vesper", fontSize = 11.sp, color = VesperTextSecondary, maxLines = 1)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenSettings),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = VesperTextSecondary, modifier = Modifier.size(14.dp))
                Text("Settings & Custom", fontSize = 11.sp, color = VesperTextSecondary, maxLines = 1)
            }
        }
        Surface(
            onClick = onOpenApkExport,
            shape = RoundedCornerShape(8.dp),
            color = VesperSurfaceCard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                Text(if (compactWidth) "Export APK" else "Export vesper-ide.apk", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = VesperTextPrimary)
            }
        }
    }
}

@Composable
private fun CodexWorkspaceBody(
    state: VesperUiState,
    isDesktopMode: Boolean,
    isWideScreen: Boolean,
    viewModel: VesperViewModel
) {
    val activeFiles = state.activeProject?.files.orEmpty()
    val activeFile = state.activeFile

    val editorComposable: @Composable (Modifier) -> Unit = { mod ->
        CodeEditorPanel(
            files = activeFiles,
            activeFile = activeFile,
            diagnostics = state.diagnostics,
            settings = state.settings,
            canUndo = state.undoStack.isNotEmpty(),
            onSelectFile = { viewModel.selectFile(it) },
            onAddFileClick = { viewModel.setShowNewFileDialog(true) },
            onDeleteFile = { viewModel.deleteFile(it) },
            onContentChange = { viewModel.updateActiveFileContent(it) },
            onQuickKey = { viewModel.insertSnippetAtEnd(it) },
            onUndo = { viewModel.undoEdit() },
            onApplyQuickFix = { viewModel.applyQuickFix(it) },
            modifier = mod
        )
    }

    val previewComposable: @Composable (Modifier) -> Unit = { mod ->
        FrontendPreviewPanel(
            payload = state.previewPayload,
            onWebLog = { msg, isErr -> viewModel.onWebBridgeLog(msg, isErr) },
            onQuickRun = { viewModel.runActiveFile(autoOpenPreview = true) },
            modifier = mod
        )
    }

    val terminalComposable: @Composable (Modifier) -> Unit = { mod ->
        TerminalPanel(
            entries = state.terminalEntries,
            onRunCommand = { viewModel.executeTerminalCommand(it) },
            onClear = { viewModel.executeTerminalCommand("clear") },
            modifier = mod
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (isDesktopMode) 10.dp else 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (state.settings.compactUiDensity) {
            CodexWorkspaceContextStrip(
                projectName = state.activeProject?.name ?: "Workspace",
                activeFileName = activeFile?.name ?: "main",
                attachedDatasetsCount = state.datasets.count { it.isAttachedToRun },
                installedPackagesCount = state.packages.count { it.isInstalled },
                onOpenProjects = { viewModel.setShowFolderExplorer(true) },
                onOpenImport = { viewModel.selectPrimarySection(PrimarySection.IMPORT) },
                onOpenPackages = { viewModel.selectPrimarySection(PrimarySection.PACKAGES) },
                onOpenDatasets = { viewModel.selectPrimarySection(PrimarySection.DATASETS) }
            )
        }

        // Main adaptive workspace panes with draggable resize handle
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val density = LocalDensity.current
            val availWidthPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
            val availHeightPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }
            val cfg = state.multiviewConfig
            val edWeight = cfg.editorWeight.coerceIn(0.24f, 0.76f)
            val prevWeight = cfg.previewWeight.coerceIn(0.18f, 0.72f)
            val termWeight = cfg.terminalWeight.coerceIn(0.14f, 0.60f)

            if (isDesktopMode && isWideScreen && state.layoutMode != LayoutMode.SINGLE_FOCUS) {
                val hasSide = state.isPreviewEnabled || state.isTerminalEnabled
                Row(modifier = Modifier.fillMaxSize()) {
                    editorComposable(Modifier.weight(if (hasSide) edWeight else 1f).fillMaxHeight())
                    if (hasSide) {
                        WorkspaceSplitDragHandle(
                            isHorizontalSplit = true,
                            onDragDeltaPx = { dx -> viewModel.adjustEditorSplitRatio(dx / availWidthPx) },
                            onDragFinish = { viewModel.commitWorkspaceLayout() }
                        )
                        Column(
                            modifier = Modifier.weight((1f - edWeight).coerceAtLeast(0.24f)).fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (state.isPreviewEnabled) {
                                previewComposable(Modifier.weight(if (state.isTerminalEnabled) 0.60f else 1f).fillMaxWidth())
                            }
                            if (state.isTerminalEnabled) {
                                terminalComposable(Modifier.weight(if (state.isPreviewEnabled) 0.40f else 1f).fillMaxWidth())
                            }
                        }
                    }
                }
            } else {
                when (state.layoutMode) {
                    LayoutMode.SINGLE_FOCUS -> {
                        when (state.singleFocusPane) {
                            SingleFocusPane.EDITOR -> editorComposable(Modifier.fillMaxSize())
                            SingleFocusPane.PREVIEW -> previewComposable(Modifier.fillMaxSize())
                            SingleFocusPane.TERMINAL -> terminalComposable(Modifier.fillMaxSize())
                        }
                    }

                    LayoutMode.SPLIT_VIEW -> {
                        val showPreview = state.isPreviewEnabled
                        val showTerm = state.isTerminalEnabled
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (!showPreview && !showTerm) {
                                editorComposable(Modifier.weight(1f))
                            } else if (showPreview && showTerm) {
                                editorComposable(Modifier.weight(edWeight))
                                WorkspaceSplitDragHandle(
                                    isHorizontalSplit = false,
                                    onDragDeltaPx = { dy -> viewModel.adjustEditorSplitRatio(dy / availHeightPx) },
                                    onDragFinish = { viewModel.commitWorkspaceLayout() }
                                )
                                previewComposable(Modifier.weight(prevWeight))
                                Spacer(modifier = Modifier.height(6.dp))
                                terminalComposable(Modifier.weight(termWeight))
                            } else if (showPreview) {
                                editorComposable(Modifier.weight(edWeight))
                                WorkspaceSplitDragHandle(
                                    isHorizontalSplit = false,
                                    onDragDeltaPx = { dy -> viewModel.adjustEditorSplitRatio(dy / availHeightPx) },
                                    onDragFinish = { viewModel.commitWorkspaceLayout() }
                                )
                                previewComposable(Modifier.weight((1f - edWeight).coerceAtLeast(0.24f)))
                            } else {
                                editorComposable(Modifier.weight(edWeight))
                                WorkspaceSplitDragHandle(
                                    isHorizontalSplit = false,
                                    onDragDeltaPx = { dy -> viewModel.adjustEditorSplitRatio(dy / availHeightPx) },
                                    onDragFinish = { viewModel.commitWorkspaceLayout() }
                                )
                                terminalComposable(Modifier.weight((1f - edWeight).coerceAtLeast(0.24f)))
                            }
                        }
                    }

                    LayoutMode.CUSTOM_MULTIVIEW -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            val pOn = state.isPreviewEnabled
                            val tOn = state.isTerminalEnabled
                            if (!pOn && !tOn) {
                                editorComposable(Modifier.weight(1f))
                            } else {
                                editorComposable(Modifier.weight(edWeight))
                                WorkspaceSplitDragHandle(
                                    isHorizontalSplit = false,
                                    onDragDeltaPx = { dy -> viewModel.adjustEditorSplitRatio(dy / availHeightPx) },
                                    onDragFinish = { viewModel.commitWorkspaceLayout() }
                                )
                                if (pOn) previewComposable(Modifier.weight(prevWeight))
                                if (pOn && tOn) Spacer(modifier = Modifier.height(6.dp))
                                if (tOn) terminalComposable(Modifier.weight(termWeight))
                            }
                        }
                    }
                }
            }
        }

        // Signature low-profile Codex Bottom Composer Bar (+ | Local project v | Output ON/OFF | CMD ON/OFF | ->)
        CodexComposerBar(
            worktreeLabel = state.activeProject?.worktreeMode?.label ?: "Local project",
            isPreviewOn = state.isPreviewEnabled,
            isTerminalOn = state.isTerminalEnabled,
            onOpenNewFileOrImport = { viewModel.setShowNewFileDialog(true) },
            onOpenContinueIn = { viewModel.setShowConnectorsModal(true) },
            onTogglePreview = { viewModel.togglePreview(it) },
            onToggleTerminal = { viewModel.toggleTerminal(it) },
            onSubmitCliOrRun = { cmd ->
                if (cmd.isBlank()) {
                    viewModel.runActiveFile(autoOpenPreview = true)
                } else {
                    viewModel.executeTerminalCommand(cmd)
                    viewModel.toggleTerminal(true)
                }
            }
        )
    }
}

@Composable
private fun WorkspaceSplitDragHandle(
    isHorizontalSplit: Boolean,
    onDragDeltaPx: (Float) -> Unit,
    onDragFinish: () -> Unit
) {
    Box(
        modifier = Modifier
            .then(
                if (isHorizontalSplit) {
                    Modifier.width(14.dp).fillMaxHeight()
                } else {
                    Modifier.fillMaxWidth().height(12.dp)
                }
            )
            .pointerInput(isHorizontalSplit) {
                detectDragGestures(
                    onDragEnd = onDragFinish,
                    onDragCancel = onDragFinish
                ) { change, dragAmount ->
                    change.consume()
                    onDragDeltaPx(if (isHorizontalSplit) dragAmount.x else dragAmount.y)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (isHorizontalSplit) {
                        Modifier.width(4.dp).height(34.dp)
                    } else {
                        Modifier.width(38.dp).height(4.dp)
                    }
                )
                .clip(CircleShape)
                .background(VesperBorderBright)
        )
    }
}
