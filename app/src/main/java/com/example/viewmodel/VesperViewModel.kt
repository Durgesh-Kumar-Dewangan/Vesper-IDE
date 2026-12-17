package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PackageCatalog
import com.example.data.WorkspaceRepository
import com.example.model.CodeDiagnostic
import com.example.model.IdeDataset
import com.example.model.IdeFile
import com.example.model.IdePackage
import com.example.model.IdeProject
import com.example.model.IdeSettings
import com.example.model.LayoutMode
import com.example.model.ModularConnector
import com.example.model.MultiviewConfig
import com.example.model.PreviewPayload
import com.example.model.PrimarySection
import com.example.model.RunCheckpoint
import com.example.model.SingleFocusPane
import com.example.model.SupportedLanguage
import com.example.model.TerminalEntry
import com.example.model.WorktreeMode
import com.example.runtime.VesperRuntimeEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class VesperUiState(
    val showSplash: Boolean = true,
    val primarySection: PrimarySection = PrimarySection.WORKSPACE,
    val projects: List<IdeProject> = emptyList(),
    val activeProjectId: String = "",
    val packages: List<IdePackage> = PackageCatalog.initialPackages,
    val packageSearchQuery: String = "",
    val installingPackageIds: Set<String> = emptySet(),
    val inspectedPackage: IdePackage? = null,
    val datasets: List<IdeDataset> = emptyList(),
    val inspectedDataset: IdeDataset? = null,
    val checkpoints: List<RunCheckpoint> = emptyList(),
    val terminalEntries: List<TerminalEntry> = emptyList(),
    val previewPayload: PreviewPayload = PreviewPayload.Idle,
    val diagnostics: List<CodeDiagnostic> = emptyList(),
    // Independent Output/Preview and Terminal/CMD toggles + Multiview
    val isPreviewEnabled: Boolean = true,
    val isTerminalEnabled: Boolean = false,
    val layoutMode: LayoutMode = LayoutMode.SPLIT_VIEW,
    val singleFocusPane: SingleFocusPane = SingleFocusPane.EDITOR,
    val multiviewConfig: MultiviewConfig = MultiviewConfig(),
    val undoStack: List<String> = emptyList(),
    val isRunning: Boolean = false,
    val statusBanner: String? = null,
    val showProjectDrawer: Boolean = false,
    val showCodexMenu: Boolean = false,
    val showFolderExplorer: Boolean = false,
    val showConnectorsModal: Boolean = false,
    val showAboutDialog: Boolean = false,
    val showNewFileDialog: Boolean = false,
    val showNewProjectDialog: Boolean = false,
    val showApkExportDialog: Boolean = false,
    val packageShowInstalledOnly: Boolean = false,
    val importShowProjectsTab: Boolean = false,
    val datasetShowMountedOnly: Boolean = false,
    val workspaceRootPath: String = "",
    val settings: IdeSettings = IdeSettings(),
    val connectors: List<ModularConnector> = listOf(
        ModularConnector("conn_diag", "Auto-Diagnostics", "Live syntax checks & 1-tap quick-fixes", true, "Active"),
        ModularConnector("conn_dataset", "Dataset Bridge", "Expose attached CSV/JSON/images to runtimes", true, "Mounted"),
        ModularConnector("conn_worktree", "Worktree Isolation", "Create isolated project branches for edits", false, "Local"),
        ModularConnector("conn_web", "Connect Web Preview", "Enable responsive dvh/@container WebView", true, "60 Hz"),
        ModularConnector("conn_git", "Git & APK Repo Sync", "Stage builds into ./repo/vesper-ide.apk", true, "Ready")
    )
) {
    val activeProject: IdeProject?
        get() = projects.firstOrNull { it.id == activeProjectId } ?: projects.firstOrNull()

    val activeFile: IdeFile?
        get() {
            val proj = activeProject ?: return null
            return proj.files.firstOrNull { it.id == proj.activeFileId } ?: proj.files.firstOrNull()
        }
}

class VesperViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorkspaceRepository(application)
    private val runtime = VesperRuntimeEngine(application)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _uiState = MutableStateFlow(VesperUiState())
    val uiState: StateFlow<VesperUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val persisted = withContext(Dispatchers.IO) { repository.loadOrSeedWorkspace() }
            val catalog = mergeCatalog(persisted.installedPackageIds, persisted.customPackages)
            val initialProject = persisted.projects.firstOrNull { it.id == persisted.activeProjectId }
                ?: persisted.projects.firstOrNull()
            val initialFile = initialProject?.files?.firstOrNull { it.id == initialProject.activeFileId }
                ?: initialProject?.files?.firstOrNull()

            _uiState.update { state ->
                state.copy(
                    projects = persisted.projects,
                    activeProjectId = persisted.activeProjectId,
                    packages = catalog,
                    datasets = persisted.datasets,
                    checkpoints = persisted.checkpoints,
                    settings = persisted.settings,
                    multiviewConfig = persisted.multiviewConfig,
                    workspaceRootPath = repository.getProjectsRootPath(),
                    diagnostics = initialFile?.let { runtime.analyzeDiagnostics(it) } ?: emptyList(),
                    terminalEntries = listOf(
                        TerminalEntry(
                            id = UUID.randomUUID().toString(),
                            timestamp = nowLabel(),
                            command = null,
                            output = "Vesper IDE runtime initialized • ${persisted.projects.size} projects, ${persisted.datasets.size} datasets mounted.",
                            isSystem = true
                        )
                    )
                )
            }

            // Smooth splash transition
            delay(1350L)
            _uiState.update { it.copy(showSplash = false) }
            // Auto-run initial preview silently so Workspace looks rich immediately
            runActiveFile(autoOpenPreview = true)
        }
    }

    fun dismissSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun selectPrimarySection(section: PrimarySection) {
        _uiState.update { it.copy(primarySection = section, showCodexMenu = false) }
    }

    fun setShowCodexMenu(show: Boolean) {
        _uiState.update { it.copy(showCodexMenu = show) }
    }

    fun setShowFolderExplorer(show: Boolean) {
        _uiState.update { it.copy(showFolderExplorer = show) }
    }

    fun setShowAboutDialog(show: Boolean) {
        _uiState.update { it.copy(showAboutDialog = show) }
    }

    fun setPackageShowInstalledOnly(installedOnly: Boolean) {
        _uiState.update { it.copy(packageShowInstalledOnly = installedOnly) }
    }

    fun setImportShowProjectsTab(projectsTab: Boolean) {
        _uiState.update { it.copy(importShowProjectsTab = projectsTab) }
    }

    fun setDatasetShowMountedOnly(mountedOnly: Boolean) {
        _uiState.update { it.copy(datasetShowMountedOnly = mountedOnly) }
    }

    fun updateSettings(transform: (IdeSettings) -> IdeSettings) {
        _uiState.update { state ->
            val updated = transform(state.settings)
            state.copy(settings = updated)
        }
        persistCurrentState()
    }

    fun toggleViewportMode(isCurrentlyWide: Boolean) {
        _uiState.update { state ->
            val next = when (state.settings.viewportMode) {
                com.example.model.ViewportMode.AUTO ->
                    if (isCurrentlyWide) com.example.model.ViewportMode.PHONE else com.example.model.ViewportMode.DESKTOP
                com.example.model.ViewportMode.PHONE -> com.example.model.ViewportMode.DESKTOP
                com.example.model.ViewportMode.DESKTOP -> com.example.model.ViewportMode.PHONE
            }
            state.copy(
                settings = state.settings.copy(viewportMode = next),
                statusBanner = "View mode: ${next.label}"
            )
        }
        persistCurrentState()
    }

    fun toggleFloatingTab() {
        _uiState.update { state ->
            val next = !state.settings.floatingTabEnabled
            state.copy(
                settings = state.settings.copy(floatingTabEnabled = next),
                statusBanner = if (next) "Floating mini tab active" else "Floating mini tab hidden"
            )
        }
        persistCurrentState()
    }

    fun cycleNextFile() {
        val proj = _uiState.value.activeProject ?: return
        if (proj.files.size <= 1) return
        val idx = proj.files.indexOfFirst { it.id == proj.activeFileId }.coerceAtLeast(0)
        val next = proj.files[(idx + 1) % proj.files.size]
        selectFile(next.id)
    }

    fun resetSettingsToDefaults() {
        _uiState.update {
            it.copy(
                settings = IdeSettings(),
                multiviewConfig = MultiviewConfig(),
                statusBanner = "Settings reset to defaults"
            )
        }
        persistCurrentState()
    }

    fun selectProject(projectId: String) {
        _uiState.update { state ->
            val proj = state.projects.firstOrNull { it.id == projectId }
            val file = proj?.files?.firstOrNull { it.id == proj.activeFileId } ?: proj?.files?.firstOrNull()
            state.copy(
                activeProjectId = projectId,
                showProjectDrawer = false,
                primarySection = PrimarySection.WORKSPACE,
                undoStack = emptyList(),
                diagnostics = file?.let { runtime.analyzeDiagnostics(it) } ?: emptyList()
            )
        }
        persistCurrentState()
        runActiveFile(autoOpenPreview = true)
    }

    fun selectFile(fileId: String) {
        _uiState.update { state ->
            val updatedProjects = state.projects.map { proj ->
                if (proj.id == state.activeProjectId) proj.copy(activeFileId = fileId) else proj
            }
            val newActiveFile = updatedProjects
                .firstOrNull { it.id == state.activeProjectId }
                ?.files?.firstOrNull { it.id == fileId }
            state.copy(
                projects = updatedProjects,
                undoStack = emptyList(),
                diagnostics = newActiveFile?.let { runtime.analyzeDiagnostics(it) } ?: emptyList()
            )
        }
        persistCurrentState()
    }

    fun updateActiveFileContent(newContent: String, pushUndo: Boolean = true) {
        _uiState.update { state ->
            val currentFile = state.activeFile ?: return@update state
            if (currentFile.content == newContent) return@update state
            val nextUndo = if (pushUndo) (state.undoStack + currentFile.content).takeLast(25) else state.undoStack
            val updatedFile = currentFile.copy(
                content = newContent,
                isModified = true,
                lastUpdatedMs = System.currentTimeMillis()
            )
            val updatedProjects = state.projects.map { proj ->
                if (proj.id == state.activeProjectId) {
                    proj.copy(files = proj.files.map { if (it.id == updatedFile.id) updatedFile else it })
                } else proj
            }
            val diagEnabled = state.connectors.firstOrNull { it.id == "conn_diag" }?.enabled ?: true
            state.copy(
                projects = updatedProjects,
                undoStack = nextUndo,
                diagnostics = if (diagEnabled) runtime.analyzeDiagnostics(updatedFile) else emptyList()
            )
        }
        persistCurrentState()
    }

    fun undoEdit() {
        val stack = _uiState.value.undoStack
        if (stack.isEmpty()) return
        val previous = stack.last()
        _uiState.update { it.copy(undoStack = stack.dropLast(1)) }
        updateActiveFileContent(previous, pushUndo = false)
    }

    fun applyQuickFix(diagnostic: CodeDiagnostic) {
        val patched = diagnostic.fixedContent ?: return
        updateActiveFileContent(patched, pushUndo = true)
        appendTerminal(null, "Quick-Fix applied: ${diagnostic.quickFixLabel}", isSystem = true)
    }

    fun insertSnippetAtEnd(token: String) {
        val state = _uiState.value
        val current = state.activeFile?.content ?: return
        val indent = " ".repeat(state.settings.tabWidthSpaces)
        val inserted = when (token) {
            "TAB" -> "$current$indent"
            "FMT" -> formatBasicIndentation(current)
            else -> if (current.endsWith("\n") || current.isEmpty()) "$current$token" else "$current$token"
        }
        updateActiveFileContent(inserted)
    }

    fun createNewFile(fileNameRaw: String, customTemplate: String? = null) {
        val trimmed = fileNameRaw.trim()
        if (trimmed.isEmpty()) return
        val fileName = if (trimmed.contains('.')) trimmed else "$trimmed.py"
        val lang = SupportedLanguage.fromFileName(fileName)
        val template = customTemplate ?: defaultTemplateFor(lang, fileName)

        val newFile = IdeFile(
            id = UUID.randomUUID().toString(),
            name = fileName,
            content = template,
            language = lang
        )

        _uiState.update { state ->
            val updatedProjects = state.projects.map { proj ->
                if (proj.id == state.activeProjectId) {
                    val deduped = proj.files.filterNot { it.name.equals(fileName, ignoreCase = true) }
                    proj.copy(files = deduped + newFile, activeFileId = newFile.id)
                } else proj
            }
            state.copy(
                projects = updatedProjects,
                primarySection = PrimarySection.WORKSPACE,
                showNewFileDialog = false,
                diagnostics = runtime.analyzeDiagnostics(newFile),
                statusBanner = "Created $fileName (${lang.displayName})"
            )
        }
        persistCurrentState()
    }

    fun createNewProject(projectName: String, language: SupportedLanguage, mode: WorktreeMode = WorktreeMode.LOCAL) {
        val cleanName = projectName.trim().ifBlank { "VesperProject-${_uiState.value.projects.size + 1}" }
        val entryFileName = when (language) {
            SupportedLanguage.PYTHON -> "main.py"
            SupportedLanguage.C -> "main.c"
            SupportedLanguage.CPP -> "main.cpp"
            SupportedLanguage.RUST -> "main.rs"
            SupportedLanguage.HTML -> "index.html"
            SupportedLanguage.CSS -> "styles.css"
            SupportedLanguage.JAVASCRIPT -> "main.js"
            SupportedLanguage.REACT_JSX -> "App.jsx"
            SupportedLanguage.REACT_TSX -> "App.tsx"
            SupportedLanguage.CUSTOM -> "notes.txt"
        }
        val starter = IdeFile(
            id = UUID.randomUUID().toString(),
            name = entryFileName,
            content = defaultTemplateFor(language, entryFileName),
            language = language
        )
        val project = IdeProject(
            id = "proj_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            description = "${language.displayName} • ${mode.label}",
            worktreeMode = mode,
            files = listOf(starter),
            activeFileId = starter.id
        )
        _uiState.update { state ->
            state.copy(
                projects = listOf(project) + state.projects,
                activeProjectId = project.id,
                primarySection = PrimarySection.WORKSPACE,
                showNewProjectDialog = false,
                diagnostics = runtime.analyzeDiagnostics(starter),
                statusBanner = "Created project $cleanName"
            )
        }
        persistCurrentState()
        runActiveFile(autoOpenPreview = true)
    }

    fun createWorktreeBranchFromActive() {
        val active = _uiState.value.activeProject ?: return
        val branchName = "${active.name}-wt-${(10..99).random()}"
        val clonedFiles = active.files.map { it.copy(id = UUID.randomUUID().toString()) }
        val wtProject = IdeProject(
            id = "proj_${UUID.randomUUID().toString().take(8)}",
            name = branchName,
            description = "Worktree from ${active.name}",
            worktreeMode = WorktreeMode.WORKTREE,
            files = clonedFiles,
            activeFileId = clonedFiles.firstOrNull()?.id
        )
        _uiState.update { state ->
            state.copy(
                projects = listOf(wtProject) + state.projects,
                activeProjectId = wtProject.id,
                showConnectorsModal = false,
                showProjectDrawer = false,
                statusBanner = "Worktree ready: $branchName"
            )
        }
        appendTerminal(null, "git worktree add ../$branchName", isSystem = true)
        persistCurrentState()
    }

    fun setWorktreeMode(mode: WorktreeMode) {
        _uiState.update { state ->
            val updated = state.projects.map { proj ->
                if (proj.id == state.activeProjectId) proj.copy(worktreeMode = mode) else proj
            }
            state.copy(projects = updated, statusBanner = "Switched context: ${mode.label}")
        }
        persistCurrentState()
    }

    fun deleteFile(fileId: String) {
        _uiState.update { state ->
            val proj = state.activeProject ?: return@update state
            if (proj.files.size <= 1) return@update state.copy(statusBanner = "Keep at least 1 file in project")
            val remaining = proj.files.filterNot { it.id == fileId }
            val nextActive = if (proj.activeFileId == fileId) remaining.first().id else proj.activeFileId
            val updated = state.projects.map {
                if (it.id == proj.id) it.copy(files = remaining, activeFileId = nextActive) else it
            }
            state.copy(projects = updated)
        }
        persistCurrentState()
    }

    fun importFilesFromUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val imported = withContext(Dispatchers.IO) {
                uris.mapNotNull { repository.importFileFromUri(it) }
            }
            if (imported.isEmpty()) return@launch
            imported.forEach { (name, content) ->
                createNewFile(name, content)
            }
            appendTerminal(null, "Imported ${imported.size} file(s) into ${_uiState.value.activeProject?.name}", isSystem = true)
        }
    }

    fun runActiveFile(autoOpenPreview: Boolean = true) {
        val state = _uiState.value
        val project = state.activeProject ?: return
        val initialFile = state.activeFile ?: return
        val file = if (state.settings.autoFormatOnRun) {
            val formatted = formatBasicIndentation(initialFile.content)
            if (formatted != initialFile.content) {
                updateActiveFileContent(formatted, pushUndo = true)
                initialFile.copy(content = formatted)
            } else initialFile
        } else initialFile

        val shouldOpenPreview = autoOpenPreview && state.settings.autoOpenPreviewOnRun
        _uiState.update {
            it.copy(
                isRunning = true,
                // Output/Preview opens by default on run unless user turned off Auto-Open Output in Settings
                isPreviewEnabled = if (shouldOpenPreview) true else it.isPreviewEnabled
            )
        }

        viewModelScope.launch {
            val datasetBridgeOn = state.connectors.firstOrNull { it.id == "conn_dataset" }?.enabled ?: true
            val attached = if (datasetBridgeOn) state.datasets.filter { it.isAttachedToRun } else emptyList()
            val installedNames = state.packages.filter { it.isInstalled }.map { it.name }.toSet()

            val result = withContext(Dispatchers.Default) {
                runtime.runFile(project, file, attached, installedNames)
            }

            val checkpoint = RunCheckpoint(
                id = UUID.randomUUID().toString(),
                timestampLabel = nowLabel(),
                projectName = project.name,
                fileName = file.name,
                summary = result.summary,
                contentSnapshot = file.content,
                succeeded = !result.isError
            )

            _uiState.update { current ->
                current.copy(
                    isRunning = false,
                    previewPayload = result.preview,
                    checkpoints = (listOf(checkpoint) + current.checkpoints).take(25),
                    statusBanner = result.summary,
                    singleFocusPane = if (current.layoutMode == LayoutMode.SINGLE_FOCUS && autoOpenPreview) {
                        SingleFocusPane.PREVIEW
                    } else current.singleFocusPane
                )
            }
            appendTerminal(file.language.defaultRunCmd + " " + file.name, result.stdout, isError = result.isError)
            persistCurrentState()
        }
    }

    fun restoreCheckpoint(checkpoint: RunCheckpoint) {
        updateActiveFileContent(checkpoint.contentSnapshot, pushUndo = true)
        _uiState.update {
            it.copy(
                showProjectDrawer = false,
                primarySection = PrimarySection.WORKSPACE,
                statusBanner = "Restored ${checkpoint.fileName} (${checkpoint.timestampLabel})"
            )
        }
        appendTerminal(null, "Restored checkpoint from ${checkpoint.timestampLabel} (${checkpoint.fileName})", isSystem = true)
    }

    // Independent toggles for Output/Preview and Terminal/CMD + Multiview
    fun togglePreview(enabled: Boolean) {
        _uiState.update { it.copy(isPreviewEnabled = enabled) }
    }

    fun toggleTerminal(enabled: Boolean) {
        _uiState.update { it.copy(isTerminalEnabled = enabled) }
    }

    fun setLayoutMode(mode: LayoutMode) {
        _uiState.update { state ->
            when (mode) {
                LayoutMode.CUSTOM_MULTIVIEW -> state.copy(
                    layoutMode = mode,
                    isPreviewEnabled = true,
                    isTerminalEnabled = true
                )
                LayoutMode.SPLIT_VIEW -> state.copy(
                    layoutMode = mode,
                    isPreviewEnabled = true
                )
                LayoutMode.SINGLE_FOCUS -> state.copy(layoutMode = mode)
            }
        }
    }

    fun setSingleFocusPane(pane: SingleFocusPane) {
        _uiState.update { it.copy(singleFocusPane = pane) }
    }

    fun setMultiviewPreset(editor: Float, preview: Float, terminal: Float) {
        _uiState.update {
            it.copy(
                layoutMode = LayoutMode.CUSTOM_MULTIVIEW,
                isPreviewEnabled = true,
                isTerminalEnabled = true,
                multiviewConfig = MultiviewConfig(editor, preview, terminal)
            )
        }
        persistCurrentState()
    }

    fun adjustEditorSplitRatio(deltaFraction: Float) {
        _uiState.update { state ->
            val cur = state.multiviewConfig
            val newEditor = (cur.editorWeight + deltaFraction).coerceIn(0.24f, 0.76f)
            val diff = newEditor - cur.editorWeight
            val newPreview = (cur.previewWeight - diff).coerceIn(0.18f, 0.72f)
            state.copy(
                multiviewConfig = cur.copy(
                    editorWeight = newEditor,
                    previewWeight = newPreview
                )
            )
        }
    }

    fun commitWorkspaceLayout() {
        persistCurrentState()
    }

    // Terminal CLI Command Processor
    fun executeTerminalCommand(rawCmd: String) {
        val cmd = rawCmd.trim()
        if (cmd.isEmpty()) return

        if (cmd == "clear") {
            _uiState.update { it.copy(terminalEntries = emptyList()) }
            return
        }

        val state = _uiState.value
        val activeProj = state.activeProject
        val activeFile = state.activeFile

        when {
            cmd == "help" -> appendTerminal(
                cmd,
                "Commands: ls, pwd, cat <file>, datasets, python3 <file>, pytest, gcc <file>, g++ <file>, cargo run, cargo add <pkg>, pip install <pkg>, npm install <pkg>, npm run build, clear"
            )
            cmd == "pwd" -> appendTerminal(cmd, "/data/vesper/workspaces/${activeProj?.name ?: "default"}")
            cmd == "ls" -> {
                val list = activeProj?.files?.joinToString("  ") { it.name } ?: "(empty)"
                appendTerminal(cmd, list)
            }
            cmd == "datasets" -> {
                val list = state.datasets.joinToString("\n") {
                    "${if (it.isAttachedToRun) "[ATTACHED]" else "[STORED]  "} ${it.name} (${it.summary})"
                }
                appendTerminal(cmd, list.ifBlank { "No datasets loaded." })
            }
            cmd.startsWith("cat ") -> {
                val name = cmd.removePrefix("cat ").trim()
                val target = activeProj?.files?.firstOrNull { it.name == name }
                appendTerminal(cmd, target?.content ?: "cat: $name: No such file", isError = target == null)
            }
            cmd.startsWith("pip install ") || cmd.startsWith("cargo add ") || cmd.startsWith("npm install ") -> {
                val pkgName = cmd.split(" ").lastOrNull()?.trim().orEmpty()
                if (pkgName.isBlank()) {
                    appendTerminal(cmd, "Specify a package name.", isError = true)
                } else {
                    installPackageByName(pkgName, cmd)
                }
            }
            cmd == "pytest" || cmd.startsWith("python") || cmd.startsWith("gcc") ||
                cmd.startsWith("g++") || cmd.startsWith("cargo") || cmd.startsWith("npm run") -> {
                if (cmd == "pytest") {
                    val testFile = activeProj?.files?.firstOrNull { it.name.startsWith("test_") } ?: activeFile
                    if (testFile != null) {
                        selectFile(testFile.id)
                    }
                }
                runActiveFile(autoOpenPreview = true)
            }
            else -> appendTerminal(cmd, "vesper-sh: executed '$cmd' (exit 0)")
        }
    }

    fun onWebBridgeLog(msg: String, isError: Boolean) {
        appendTerminal(null, "[WebView] $msg", isError = isError)
    }

    // Smart + Package Manager
    fun updatePackageSearch(query: String) {
        _uiState.update { it.copy(packageSearchQuery = query) }
    }

    fun inspectPackage(pkg: IdePackage?) {
        _uiState.update { it.copy(inspectedPackage = pkg) }
    }

    fun installPackage(pkg: IdePackage) {
        _uiState.update { it.copy(installingPackageIds = it.installingPackageIds + pkg.id) }
        viewModelScope.launch {
            delay(550L)
            _uiState.update { state ->
                val exists = state.packages.any { it.id == pkg.id }
                val nextPackages = if (exists) {
                    state.packages.map { if (it.id == pkg.id) it.copy(isInstalled = true) else it }
                } else {
                    state.packages + pkg.copy(isInstalled = true)
                }
                state.copy(
                    packages = nextPackages,
                    installingPackageIds = state.installingPackageIds - pkg.id,
                    inspectedPackage = if (state.inspectedPackage?.id == pkg.id) pkg.copy(isInstalled = true) else state.inspectedPackage,
                    statusBanner = "Installed ${pkg.displayTitle}"
                )
            }
            appendTerminal(pkg.installCommand, "Successfully installed ${pkg.displayTitle} (${pkg.version})", isSystem = true)
            persistCurrentState()
        }
    }

    fun uninstallPackage(pkg: IdePackage) {
        _uiState.update { state ->
            val nextPackages = state.packages.map {
                if (it.id == pkg.id) it.copy(isInstalled = false) else it
            }
            state.copy(
                packages = nextPackages,
                inspectedPackage = if (state.inspectedPackage?.id == pkg.id) pkg.copy(isInstalled = false) else state.inspectedPackage,
                statusBanner = "Removed ${pkg.displayTitle}"
            )
        }
        appendTerminal(null, "Uninstalled ${pkg.displayTitle}", isSystem = true)
        persistCurrentState()
    }

    private fun installPackageByName(name: String, rawCmd: String) {
        val state = _uiState.value
        val match = state.packages.firstOrNull {
            it.name.equals(name, ignoreCase = true) || it.displayTitle.equals(name, ignoreCase = true)
        } ?: PackageCatalog.synthesizeSmartPackage(name)
        appendTerminal(rawCmd, "Resolving ${match.displayTitle} via ${match.ecosystem.label}...", isSystem = true)
        installPackage(match)
    }

    // Dataset Manager
    fun importDatasetsFromUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val imported = withContext(Dispatchers.IO) {
                uris.mapNotNull { repository.importDatasetFromUri(it, attached = true) }
            }
            if (imported.isEmpty()) return@launch
            val attachedNames = _uiState.value.datasets.filter { it.isAttachedToRun }.map { it.name }.toSet() +
                imported.map { it.name }
            val refreshed = withContext(Dispatchers.IO) { repository.scanDatasets(attachedNames) }
            _uiState.update {
                it.copy(
                    datasets = refreshed,
                    statusBanner = "Imported ${imported.size} dataset(s)"
                )
            }
            appendTerminal(null, "Mounted dataset(s): ${imported.joinToString { ds -> ds.name }}", isSystem = true)
            persistCurrentState()
        }
    }

    fun toggleDatasetAttached(dataset: IdeDataset) {
        _uiState.update { state ->
            val next = state.datasets.map {
                if (it.id == dataset.id) it.copy(isAttachedToRun = !it.isAttachedToRun) else it
            }
            val updatedInspected = if (state.inspectedDataset?.id == dataset.id) {
                dataset.copy(isAttachedToRun = !dataset.isAttachedToRun)
            } else state.inspectedDataset
            state.copy(datasets = next, inspectedDataset = updatedInspected)
        }
        persistCurrentState()
    }

    fun inspectDataset(dataset: IdeDataset?) {
        _uiState.update { it.copy(inspectedDataset = dataset) }
    }

    fun deleteDataset(dataset: IdeDataset) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.deleteDatasetFile(dataset) }
            _uiState.update { state ->
                state.copy(
                    datasets = state.datasets.filterNot { it.id == dataset.id },
                    inspectedDataset = if (state.inspectedDataset?.id == dataset.id) null else state.inspectedDataset,
                    statusBanner = "Deleted dataset ${dataset.name}"
                )
            }
            persistCurrentState()
        }
    }

    // UI Controls & Modular Connectors
    fun setShowProjectDrawer(show: Boolean) = _uiState.update { it.copy(showProjectDrawer = show) }
    fun setShowConnectorsModal(show: Boolean) = _uiState.update { it.copy(showConnectorsModal = show) }
    fun setShowNewFileDialog(show: Boolean) = _uiState.update { it.copy(showNewFileDialog = show) }
    fun setShowNewProjectDialog(show: Boolean) = _uiState.update { it.copy(showNewProjectDialog = show) }
    fun setShowApkExportDialog(show: Boolean) = _uiState.update { it.copy(showApkExportDialog = show) }
    fun clearStatusBanner() = _uiState.update { it.copy(statusBanner = null) }

    fun toggleConnector(connectorId: String) {
        _uiState.update { state ->
            val updated = state.connectors.map { c ->
                if (c.id == connectorId) c.copy(enabled = !c.enabled) else c
            }
            state.copy(connectors = updated)
        }
    }

    private fun appendTerminal(cmd: String?, output: String, isError: Boolean = false, isSystem: Boolean = false) {
        val entry = TerminalEntry(
            id = UUID.randomUUID().toString(),
            timestamp = nowLabel(),
            command = cmd,
            output = output,
            isError = isError,
            isSystem = isSystem
        )
        _uiState.update { it.copy(terminalEntries = (it.terminalEntries + entry).takeLast(80)) }
    }

    private fun persistCurrentState() {
        val s = _uiState.value
        val installedIds = s.packages.filter { it.isInstalled }.map { it.id }.toSet()
        val customPkgs = s.packages.filter { it.isCustomResolved }
        val snapshot = WorkspaceRepository.PersistedWorkspace(
            projects = s.projects,
            activeProjectId = s.activeProjectId,
            installedPackageIds = installedIds,
            customPackages = customPkgs,
            datasets = s.datasets,
            checkpoints = s.checkpoints,
            settings = s.settings,
            multiviewConfig = s.multiviewConfig
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveState(snapshot)
        }
    }

    private fun mergeCatalog(installedIds: Set<String>, customPkgs: List<IdePackage>): List<IdePackage> {
        val base = PackageCatalog.initialPackages.map { pkg ->
            pkg.copy(isInstalled = pkg.id in installedIds || pkg.isInstalled && installedIds.isEmpty())
        }
        val extra = customPkgs.filter { c -> base.none { it.id == c.id } }.map {
            it.copy(isInstalled = it.id in installedIds)
        }
        return base + extra
    }

    private fun nowLabel(): String = timeFormat.format(Date())

    private fun formatBasicIndentation(src: String): String {
        return src.lines().joinToString("\n") { it.trimEnd() }
    }

    private fun defaultTemplateFor(lang: SupportedLanguage, fileName: String): String = when (lang) {
        SupportedLanguage.PYTHON -> """
            # $fileName
            def main():
                items = [10, 20, 30]
                print("Vesper Python:", len(items))

            main()
        """.trimIndent()
        SupportedLanguage.C -> """
            #include <stdio.h>

            int main() {
                int x = 42;
                printf("Vesper C output: %d\n", x);
                return 0;
            }
        """.trimIndent()
        SupportedLanguage.CPP -> """
            #include <iostream>

            int main() {
                int units = 8;
                std::cout << "Vesper C++17 units=" << units << std::endl;
                return 0;
            }
        """.trimIndent()
        SupportedLanguage.RUST -> """
            fn main() {
                let target = "vesper-arm64";
                println!("Rust ready on {}", target);
            }
        """.trimIndent()
        SupportedLanguage.HTML -> """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <style>
                body { min-height: 100dvh; display: grid; place-items: center; background: #0b0c0f; color: #f8fafc; font-family: system-ui; }
                .card { background: #181a1f; border: 1px solid #2b2f3a; border-radius: 24px; padding: 24px; text-align: center; }
              </style>
            </head>
            <body>
              <div class="card">
                <h2>$fileName</h2>
                <p>Live responsive preview</p>
              </div>
            </body>
            </html>
        """.trimIndent()
        SupportedLanguage.CSS -> """
            .panel {
              display: grid;
              gap: 12px;
              min-height: 50dvh;
              border-radius: 24px;
              background: #181a1f;
              padding: 16px;
            }
        """.trimIndent()
        SupportedLanguage.JAVASCRIPT -> """
            const metrics = { fps: 60, mode: "mobile" };
            console.log("Vesper JS:", JSON.stringify(metrics));
        """.trimIndent()
        SupportedLanguage.REACT_JSX, SupportedLanguage.REACT_TSX -> """
            function App() {
              const [active, setActive] = React.useState(true);
              return (
                <div style={{ padding: "18px", borderRadius: "24px", background: "#181a1f", border: "1px solid #2b2f3a" }}>
                  <h2>Vesper React Component</h2>
                  <p>Status: {active ? "Online" : "Paused"}</p>
                  <button onClick={() => setActive(!active)}>Toggle State</button>
                </div>
              );
            }
        """.trimIndent()
        SupportedLanguage.CUSTOM -> "{\n  \"file\": \"$fileName\",\n  \"status\": \"ready\"\n}"
    }
}
