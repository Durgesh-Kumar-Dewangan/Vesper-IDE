package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.LayoutMode
import com.example.model.PrimarySection
import com.example.model.SingleFocusPane
import com.example.ui.components.ApkExportDialog
import com.example.ui.components.CodeEditorPanel
import com.example.ui.components.ConnectorsAndMultiviewSheet
import com.example.ui.components.FrontendPreviewPanel
import com.example.ui.components.NewFileDialog
import com.example.ui.components.NewProjectDialog
import com.example.ui.components.ProjectAndCheckpointSheet
import com.example.ui.components.SplashOverlay
import com.example.ui.components.StatusPillBanner
import com.example.ui.components.TerminalPanel
import com.example.ui.components.VesperBottomNavBar
import com.example.ui.components.VesperTopBar
import com.example.ui.screens.DatasetManagerScreen
import com.example.ui.screens.ImportHubScreen
import com.example.ui.screens.PackageManagerScreen
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperBlueContainer
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperCanvas
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperTextSecondary
import com.example.viewmodel.VesperUiState
import com.example.viewmodel.VesperViewModel

@Composable
fun VesperIdeApp(
    viewModel: VesperViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.primarySection != PrimarySection.WORKSPACE) {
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
            val isCompactWidth = maxWidth < 400.dp

            Scaffold(
                containerColor = VesperCanvas,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    VesperTopBar(
                        projectName = state.activeProject?.name ?: "Vesper IDE",
                        worktreeLabel = "${state.activeFile?.name ?: "main"} • ${state.activeProject?.worktreeMode?.label ?: "Local"}",
                        isRunning = state.isRunning,
                        isCompactWidth = isCompactWidth,
                        isPreviewOn = state.isPreviewEnabled,
                        isTerminalOn = state.isTerminalEnabled,
                        layoutMode = state.layoutMode,
                        onOpenDrawer = { viewModel.setShowProjectDrawer(true) },
                        onOpenConnectors = { viewModel.setShowConnectorsModal(true) },
                        onTogglePreview = { viewModel.togglePreview(it) },
                        onToggleTerminal = { viewModel.toggleTerminal(it) },
                        onCycleLayoutMode = {
                            val next = when (state.layoutMode) {
                                LayoutMode.SPLIT_VIEW -> LayoutMode.CUSTOM_MULTIVIEW
                                LayoutMode.CUSTOM_MULTIVIEW -> LayoutMode.SINGLE_FOCUS
                                LayoutMode.SINGLE_FOCUS -> LayoutMode.SPLIT_VIEW
                            }
                            viewModel.setLayoutMode(next)
                        },
                        onRunClick = { viewModel.runActiveFile(autoOpenPreview = true) }
                    )
                },
                bottomBar = {
                    VesperBottomNavBar(
                        selected = state.primarySection,
                        onSelect = { viewModel.selectPrimarySection(it) },
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                ) {
                    when (state.primarySection) {
                        PrimarySection.WORKSPACE -> {
                            WorkspaceAdaptiveLayout(
                                state = state,
                                isWideScreen = isWideScreen,
                                viewModel = viewModel
                            )
                        }

                        PrimarySection.IMPORT -> {
                            ImportHubScreen(
                                projects = state.projects,
                                activeProjectId = state.activeProjectId,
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
                                installingIds = state.installingPackageIds,
                                inspectedPackage = state.inspectedPackage,
                                isWideScreen = isWideScreen,
                                onSearchChange = { viewModel.updatePackageSearch(it) },
                                onInstall = { viewModel.installPackage(it) },
                                onUninstall = { viewModel.uninstallPackage(it) },
                                onInspect = { viewModel.inspectPackage(it) }
                            )
                        }

                        PrimarySection.DATASETS -> {
                            DatasetManagerScreen(
                                datasets = state.datasets,
                                inspectedDataset = state.inspectedDataset,
                                onImportDatasets = { uris -> viewModel.importDatasetsFromUris(uris) },
                                onToggleAttach = { viewModel.toggleDatasetAttached(it) },
                                onInspect = { viewModel.inspectDataset(it) },
                                onDelete = { viewModel.deleteDataset(it) }
                            )
                        }
                    }

                    if (state.statusBanner != null) {
                        StatusPillBanner(
                            message = state.statusBanner!!,
                            onDismiss = { viewModel.clearStatusBanner() },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Modals & Drawers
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
                activeWorktreeMode = state.activeProject?.worktreeMode ?: com.example.model.WorktreeMode.LOCAL,
                connectors = state.connectors,
                multiviewConfig = state.multiviewConfig,
                onDismiss = { viewModel.setShowConnectorsModal(false) },
                onSelectWorktreeMode = { viewModel.setWorktreeMode(it) },
                onCreateWorktreeBranch = { viewModel.createWorktreeBranchFromActive() },
                onToggleConnector = { viewModel.toggleConnector(it) },
                onApplyMultiviewPreset = { e, p, t -> viewModel.setMultiviewPreset(e, p, t) }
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

        // Launch Splash Screen (user's logo splash.png + icon.png) transitioning smoothly into Workspace
        SplashOverlay(
            visible = state.showSplash,
            onSkip = { viewModel.dismissSplash() }
        )
    }
}

@Composable
private fun WorkspaceAdaptiveLayout(
    state: VesperUiState,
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

    // Wide screen / Landscape split adaptive layout
    if (isWideScreen && state.layoutMode != LayoutMode.SINGLE_FOCUS) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val hasSidePanel = state.isPreviewEnabled || state.isTerminalEnabled
            editorComposable(
                Modifier
                    .weight(if (hasSidePanel) 0.52f else 1f)
                    .fillMaxHeight()
            )
            if (hasSidePanel) {
                Column(
                    modifier = Modifier
                        .weight(0.48f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.isPreviewEnabled) {
                        previewComposable(
                            Modifier
                                .weight(if (state.isTerminalEnabled) 0.58f else 1f)
                                .fillMaxWidth()
                        )
                    }
                    if (state.isTerminalEnabled) {
                        terminalComposable(
                            Modifier
                                .weight(if (state.isPreviewEnabled) 0.42f else 1f)
                                .fillMaxWidth()
                        )
                    }
                }
            }
        }
        return
    }

    // Portrait Phone Layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (state.layoutMode) {
            LayoutMode.SINGLE_FOCUS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SingleFocusPane.entries.forEach { pane ->
                        val active = state.singleFocusPane == pane
                        Surface(
                            onClick = { viewModel.setSingleFocusPane(pane) },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) VesperBlueContainer else VesperSurface,
                            border = BorderStroke(1.dp, if (active) VesperBlueBright else VesperBorder),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("focus_pane_${pane.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = pane.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (active) VesperBlueGlow else VesperTextSecondary
                                )
                            }
                        }
                    }
                }

                when (state.singleFocusPane) {
                    SingleFocusPane.EDITOR -> editorComposable(Modifier.weight(1f))
                    SingleFocusPane.PREVIEW -> previewComposable(Modifier.weight(1f))
                    SingleFocusPane.TERMINAL -> terminalComposable(Modifier.weight(1f))
                }
            }

            LayoutMode.SPLIT_VIEW -> {
                val showPreview = state.isPreviewEnabled
                val showTerm = state.isTerminalEnabled

                if (!showPreview && !showTerm) {
                    editorComposable(Modifier.weight(1f))
                } else if (showPreview && showTerm) {
                    editorComposable(Modifier.weight(0.45f))
                    previewComposable(Modifier.weight(0.32f))
                    terminalComposable(Modifier.weight(0.23f))
                } else if (showPreview) {
                    editorComposable(Modifier.weight(0.54f))
                    previewComposable(Modifier.weight(0.46f))
                } else {
                    editorComposable(Modifier.weight(0.60f))
                    terminalComposable(Modifier.weight(0.40f))
                }
            }

            LayoutMode.CUSTOM_MULTIVIEW -> {
                val cfg = state.multiviewConfig
                val pOn = state.isPreviewEnabled
                val tOn = state.isTerminalEnabled
                if (!pOn && !tOn) {
                    editorComposable(Modifier.weight(1f))
                } else {
                    editorComposable(Modifier.weight(cfg.editorWeight))
                    if (pOn) previewComposable(Modifier.weight(cfg.previewWeight))
                    if (tOn) terminalComposable(Modifier.weight(cfg.terminalWeight))
                }
            }
        }
        Spacer(modifier = Modifier.height(0.dp))
    }
}
