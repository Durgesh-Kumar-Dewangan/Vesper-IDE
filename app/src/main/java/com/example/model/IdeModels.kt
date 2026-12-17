package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.VesperAmber
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperCyan
import com.example.ui.theme.VesperEmerald
import com.example.ui.theme.VesperNeutralBadge
import com.example.ui.theme.VesperViolet

enum class SupportedLanguage(
    val displayName: String,
    val primaryExt: String,
    val extensions: List<String>,
    val defaultRunCmd: String,
    val badgeColor: Color
) {
    PYTHON("Python", "py", listOf("py"), "python3", VesperBlueBright),
    C("C", "c", listOf("c", "h"), "gcc -O2 -o app && ./app", VesperCyan),
    CPP("C++", "cpp", listOf("cpp", "hpp", "cc"), "g++ -std=c++17 -O2 -o app && ./app", VesperViolet),
    RUST("Rust", "rs", listOf("rs"), "cargo run --release", VesperAmber),
    HTML("HTML", "html", listOf("html", "htm"), "serve --preview", VesperAmber),
    CSS("CSS", "css", listOf("css"), "bundle --css", VesperBlueBright),
    JAVASCRIPT("JavaScript", "js", listOf("js", "mjs"), "node", VesperEmerald),
    REACT_JSX("React JSX", "jsx", listOf("jsx"), "npm run dev", VesperCyan),
    REACT_TSX("React TSX", "tsx", listOf("tsx"), "npm run dev", VesperBlueBright),
    CUSTOM("Data / Config", "txt", listOf("json", "csv", "md", "toml", "yaml", "txt"), "inspect", VesperNeutralBadge);

    companion object {
        fun fromFileName(fileName: String): SupportedLanguage {
            val ext = fileName.substringAfterLast('.', "").lowercase()
            return entries.firstOrNull { it != CUSTOM && ext in it.extensions } ?: CUSTOM
        }
    }
}

data class IdeFile(
    val id: String,
    val name: String,
    val content: String,
    val language: SupportedLanguage,
    val isModified: Boolean = false,
    val lastUpdatedMs: Long = System.currentTimeMillis()
)

enum class WorktreeMode(val label: String, val subtitle: String) {
    LOCAL("Local project", "Run directly inside device workspace"),
    WORKTREE("New worktree", "Isolated branch sandbox for experiments"),
    CLOUD_WEB("Connect Web", "Bridge preview & live responsive viewport")
}

data class IdeProject(
    val id: String,
    val name: String,
    val description: String,
    val worktreeMode: WorktreeMode = WorktreeMode.LOCAL,
    val files: List<IdeFile> = emptyList(),
    val activeFileId: String? = files.firstOrNull()?.id
)

enum class PackageEcosystem(val label: String, val cliPrefix: String) {
    PYTHON_PIP("PyPI / pip", "pip install"),
    RUST_CARGO("Crates.io / Cargo", "cargo add"),
    JS_NPM("npm Registry", "npm install"),
    SYSTEM_TOOLCHAIN("System Toolchain", "vesper pkg install")
}

data class IdePackage(
    val id: String,
    val name: String,
    val displayTitle: String,
    val ecosystem: PackageEcosystem,
    val category: String,
    val shortUseCase: String,
    val suitabilityInfo: String,
    val officialUrl: String,
    val iconUrl: String?,
    val badgeText: String,
    val accentHex: Long,
    val installCommand: String,
    val version: String,
    val sizeLabel: String,
    val sampleSnippet: String,
    val isInstalled: Boolean = false,
    val isCustomResolved: Boolean = false
)

enum class DatasetType(val label: String) {
    IMAGE("Image"),
    CSV("CSV Table"),
    JSON("JSON"),
    ARCHIVE("Archive / Binary"),
    TEXT("Text / Log")
}

data class IdeDataset(
    val id: String,
    val name: String,
    val type: DatasetType,
    val localPath: String,
    val sizeBytes: Long,
    val summary: String,
    val textPreview: String = "",
    val csvRows: List<List<String>> = emptyList(),
    val imageWidth: Int = 0,
    val imageHeight: Int = 0,
    val isAttachedToRun: Boolean = false
)

enum class DiagnosticSeverity {
    ERROR,
    WARNING,
    INFO
}

data class CodeDiagnostic(
    val id: String,
    val line: Int,
    val severity: DiagnosticSeverity,
    val message: String,
    val quickFixLabel: String? = null,
    val fixedContent: String? = null
)

data class RunCheckpoint(
    val id: String,
    val timestampLabel: String,
    val projectName: String,
    val fileName: String,
    val summary: String,
    val contentSnapshot: String,
    val succeeded: Boolean
)

data class TerminalEntry(
    val id: String,
    val timestamp: String,
    val command: String?,
    val output: String,
    val isError: Boolean = false,
    val isSystem: Boolean = false
)

sealed interface PreviewPayload {
    data object Idle : PreviewPayload

    data class WebPreview(
        val htmlDocument: String,
        val title: String,
        val runtimeLabel: String,
        val viewportMode: String
    ) : PreviewPayload

    data class VisionPreview(
        val title: String,
        val sourceDatasetName: String,
        val processedBitmapPath: String,
        val originalBitmapPath: String?,
        val pipelineSteps: List<String>,
        val metrics: Map<String, String>
    ) : PreviewPayload

    data class PytestPreview(
        val suiteName: String,
        val passedCount: Int,
        val failedCount: Int,
        val durationMs: Long,
        val testCases: List<TestCaseResult>
    ) : PreviewPayload

    data class CnnPreview(
        val modelName: String,
        val datasetName: String,
        val epochs: Int,
        val lossHistory: List<Float>,
        val accuracyHistory: List<Float>,
        val classConfidences: List<Pair<String, Float>>,
        val architectureSummary: String
    ) : PreviewPayload

    data class ConsoleVisualPreview(
        val language: SupportedLanguage,
        val fileName: String,
        val compileCommand: String,
        val durationMs: Long,
        val exitCode: Int,
        val stdoutLines: List<String>,
        val metrics: Map<String, String>
    ) : PreviewPayload
}

data class TestCaseResult(
    val name: String,
    val passed: Boolean,
    val detail: String,
    val durationMs: Long
)

enum class LayoutMode(val label: String) {
    SINGLE_FOCUS("Single"),
    SPLIT_VIEW("Split"),
    CUSTOM_MULTIVIEW("Multiview")
}

enum class SingleFocusPane(val label: String) {
    EDITOR("Editor"),
    PREVIEW("Preview"),
    TERMINAL("Terminal")
}

enum class PrimarySection(val label: String) {
    WORKSPACE("Code"),
    IMPORT("Import"),
    PACKAGES("Packages"),
    DATASETS("Datasets")
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    AMOLED("AMOLED")
}

enum class AccentPreset(
    val label: String,
    val pillHex: Long,
    val borderHex: Long,
    val glowHex: Long
) {
    INDIGO("Indigo", 0xFF2D296E, 0xFF4741A6, 0xFF818CF8),
    COBALT("Cobalt", 0xFF1E3A8A, 0xFF2563EB, 0xFF60A5FA),
    EMERALD("Emerald", 0xFF14532D, 0xFF16A34A, 0xFF4ADE80),
    VIOLET("Violet", 0xFF4C1D95, 0xFF7C3AED, 0xFFA78BFA),
    AMBER("Amber", 0xFF78350F, 0xFFD97706, 0xFFFBBF24)
}

enum class ViewportMode(val label: String) {
    AUTO("Auto"),
    PHONE("Phone"),
    DESKTOP("Desktop")
}

data class ModularConnector(
    val id: String,
    val title: String,
    val subtitle: String,
    val enabled: Boolean,
    val badge: String? = null
)

data class MultiviewConfig(
    val editorWeight: Float = 0.45f,
    val previewWeight: Float = 0.35f,
    val terminalWeight: Float = 0.20f
)

data class IdeSettings(
    val editorFontSizeSp: Int = 12,
    val tabWidthSpaces: Int = 4,
    val showLineNumbers: Boolean = true,
    val wordWrapEnabled: Boolean = false,
    val showQuickKeysBar: Boolean = true,
    val autoOpenPreviewOnRun: Boolean = true,
    val autoFormatOnRun: Boolean = false,
    val showWebConsoleOverlay: Boolean = true,
    val compactUiDensity: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.INDIGO,
    val viewportMode: ViewportMode = ViewportMode.AUTO,
    val floatingTabEnabled: Boolean = false
)
