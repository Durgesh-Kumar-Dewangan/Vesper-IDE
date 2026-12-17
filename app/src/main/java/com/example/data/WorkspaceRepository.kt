package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.AccentPreset
import com.example.model.DatasetType
import com.example.model.IdeDataset
import com.example.model.IdeFile
import com.example.model.IdePackage
import com.example.model.IdeProject
import com.example.model.IdeSettings
import com.example.model.MultiviewConfig
import com.example.model.RunCheckpoint
import com.example.model.SupportedLanguage
import com.example.model.ThemeMode
import com.example.model.ViewportMode
import com.example.model.WorktreeMode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class WorkspaceRepository(private val context: Context) {

    private val projectsRoot = File(context.filesDir, "vesper_projects").apply { mkdirs() }
    private val datasetsRoot = File(context.filesDir, "vesper_datasets").apply { mkdirs() }
    private val stateFile = File(context.filesDir, "vesper_workspace_state.json")

    fun getProjectsRootPath(): String = projectsRoot.absolutePath

    data class PersistedWorkspace(
        val projects: List<IdeProject>,
        val activeProjectId: String,
        val installedPackageIds: Set<String>,
        val customPackages: List<IdePackage>,
        val datasets: List<IdeDataset>,
        val checkpoints: List<RunCheckpoint>,
        val settings: IdeSettings = IdeSettings(),
        val multiviewConfig: MultiviewConfig = MultiviewConfig()
    )

    fun loadOrSeedWorkspace(): PersistedWorkspace {
        if (!stateFile.exists()) {
            seedDatasets()
            val seededProjects = seedProjects()
            val datasets = scanDatasets(setOf("street_scene.png", "iris_features.csv"))
            val initialInstalled = PackageCatalog.initialPackages
                .filter { it.isInstalled }
                .map { it.id }
                .toSet()

            val state = PersistedWorkspace(
                projects = seededProjects,
                activeProjectId = seededProjects.first().id,
                installedPackageIds = initialInstalled,
                customPackages = emptyList(),
                datasets = datasets,
                checkpoints = listOf(
                    RunCheckpoint(
                        id = "cp_seed_1",
                        timestampLabel = "Initial",
                        projectName = "VisionLab-CV",
                        fileName = "main_cv.py",
                        summary = "Starter OpenCV + CNN + pytest workspace ready",
                        contentSnapshot = seededProjects.first().files.first().content,
                        succeeded = true
                    )
                )
            )
            saveState(state)
            return state
        }

        return runCatching {
            val root = JSONObject(stateFile.readText())
            val activeProjectId = root.optString("activeProjectId", "")
            val installedSet = mutableSetOf<String>()
            val instArr = root.optJSONArray("installedPackageIds") ?: JSONArray()
            for (i in 0 until instArr.length()) {
                installedSet += instArr.getString(i)
            }

            val attachedDatasets = mutableSetOf<String>()
            val attArr = root.optJSONArray("attachedDatasets") ?: JSONArray()
            for (i in 0 until attArr.length()) {
                attachedDatasets += attArr.getString(i)
            }

            val customPkgs = mutableListOf<IdePackage>()
            val customArr = root.optJSONArray("customPackages") ?: JSONArray()
            for (i in 0 until customArr.length()) {
                val obj = customArr.getJSONObject(i)
                val pkg = PackageCatalog.synthesizeSmartPackage(obj.getString("name")).copy(
                    id = obj.getString("id"),
                    isInstalled = obj.optBoolean("isInstalled", false)
                )
                customPkgs += pkg
            }

            val projects = mutableListOf<IdeProject>()
            val projArr = root.optJSONArray("projects") ?: JSONArray()
            for (i in 0 until projArr.length()) {
                val pObj = projArr.getJSONObject(i)
                val pid = pObj.getString("id")
                val pDir = File(projectsRoot, pid)
                val filesArr = pObj.optJSONArray("files") ?: JSONArray()
                val files = mutableListOf<IdeFile>()
                for (j in 0 until filesArr.length()) {
                    val fObj = filesArr.getJSONObject(j)
                    val fname = fObj.getString("name")
                    val diskFile = File(pDir, fname)
                    val content = if (diskFile.exists()) diskFile.readText() else fObj.optString("content", "")
                    files += IdeFile(
                        id = fObj.getString("id"),
                        name = fname,
                        content = content,
                        language = SupportedLanguage.fromFileName(fname),
                        lastUpdatedMs = fObj.optLong("lastUpdatedMs", System.currentTimeMillis())
                    )
                }
                if (files.isNotEmpty()) {
                    projects += IdeProject(
                        id = pid,
                        name = pObj.getString("name"),
                        description = pObj.optString("description", ""),
                        worktreeMode = WorktreeMode.entries.firstOrNull {
                            it.name == pObj.optString("worktreeMode")
                        } ?: WorktreeMode.LOCAL,
                        files = files,
                        activeFileId = pObj.optString("activeFileId", files.first().id)
                    )
                }
            }

            val checkpoints = mutableListOf<RunCheckpoint>()
            val cpArr = root.optJSONArray("checkpoints") ?: JSONArray()
            for (i in 0 until cpArr.length()) {
                val c = cpArr.getJSONObject(i)
                checkpoints += RunCheckpoint(
                    id = c.getString("id"),
                    timestampLabel = c.getString("timestampLabel"),
                    projectName = c.getString("projectName"),
                    fileName = c.getString("fileName"),
                    summary = c.getString("summary"),
                    contentSnapshot = c.getString("contentSnapshot"),
                    succeeded = c.optBoolean("succeeded", true)
                )
            }

            val settingsObj = root.optJSONObject("settings")
            val loadedSettings = if (settingsObj != null) {
                IdeSettings(
                    editorFontSizeSp = settingsObj.optInt("editorFontSizeSp", 12).coerceIn(10, 20),
                    tabWidthSpaces = settingsObj.optInt("tabWidthSpaces", 4).coerceIn(2, 8),
                    showLineNumbers = settingsObj.optBoolean("showLineNumbers", true),
                    wordWrapEnabled = settingsObj.optBoolean("wordWrapEnabled", false),
                    showQuickKeysBar = settingsObj.optBoolean("showQuickKeysBar", true),
                    autoOpenPreviewOnRun = settingsObj.optBoolean("autoOpenPreviewOnRun", true),
                    autoFormatOnRun = settingsObj.optBoolean("autoFormatOnRun", false),
                    showWebConsoleOverlay = settingsObj.optBoolean("showWebConsoleOverlay", true),
                    compactUiDensity = settingsObj.optBoolean("compactUiDensity", true),
                    themeMode = ThemeMode.entries.firstOrNull { it.name == settingsObj.optString("themeMode") } ?: ThemeMode.DARK,
                    accentPreset = AccentPreset.entries.firstOrNull { it.name == settingsObj.optString("accentPreset") } ?: AccentPreset.INDIGO,
                    viewportMode = ViewportMode.entries.firstOrNull { it.name == settingsObj.optString("viewportMode") } ?: ViewportMode.AUTO,
                    floatingTabEnabled = settingsObj.optBoolean("floatingTabEnabled", false)
                )
            } else IdeSettings()

            val mvObj = root.optJSONObject("multiviewConfig")
            val loadedMultiview = if (mvObj != null) {
                MultiviewConfig(
                    editorWeight = mvObj.optDouble("editorWeight", 0.45).toFloat().coerceIn(0.2f, 0.78f),
                    previewWeight = mvObj.optDouble("previewWeight", 0.35).toFloat().coerceIn(0.15f, 0.75f),
                    terminalWeight = mvObj.optDouble("terminalWeight", 0.20).toFloat().coerceIn(0.12f, 0.65f)
                )
            } else MultiviewConfig()

            if (projects.isEmpty()) {
                seedDatasets()
                val fallback = seedProjects()
                PersistedWorkspace(
                    projects = fallback,
                    activeProjectId = fallback.first().id,
                    installedPackageIds = installedSet,
                    customPackages = customPkgs,
                    datasets = scanDatasets(attachedDatasets),
                    checkpoints = checkpoints,
                    settings = loadedSettings,
                    multiviewConfig = loadedMultiview
                )
            } else {
                PersistedWorkspace(
                    projects = projects,
                    activeProjectId = activeProjectId.ifBlank { projects.first().id },
                    installedPackageIds = installedSet,
                    customPackages = customPkgs,
                    datasets = scanDatasets(attachedDatasets),
                    checkpoints = checkpoints,
                    settings = loadedSettings,
                    multiviewConfig = loadedMultiview
                )
            }
        }.getOrElse {
            stateFile.delete()
            loadOrSeedWorkspace()
        }
    }

    fun saveState(state: PersistedWorkspace) {
        val root = JSONObject()
        root.put("activeProjectId", state.activeProjectId)

        val instArr = JSONArray()
        state.installedPackageIds.forEach { instArr.put(it) }
        root.put("installedPackageIds", instArr)

        val attArr = JSONArray()
        state.datasets.filter { it.isAttachedToRun }.forEach { attArr.put(it.name) }
        root.put("attachedDatasets", attArr)

        val customArr = JSONArray()
        state.customPackages.forEach { pkg ->
            customArr.put(
                JSONObject().apply {
                    put("id", pkg.id)
                    put("name", pkg.name)
                    put("isInstalled", pkg.isInstalled)
                }
            )
        }
        root.put("customPackages", customArr)

        val projArr = JSONArray()
        state.projects.forEach { project ->
            val pDir = File(projectsRoot, project.id).apply { mkdirs() }
            val filesArr = JSONArray()
            project.files.forEach { f ->
                File(pDir, f.name).writeText(f.content)
                filesArr.put(
                    JSONObject().apply {
                        put("id", f.id)
                        put("name", f.name)
                        put("lastUpdatedMs", f.lastUpdatedMs)
                    }
                )
            }
            projArr.put(
                JSONObject().apply {
                    put("id", project.id)
                    put("name", project.name)
                    put("description", project.description)
                    put("worktreeMode", project.worktreeMode.name)
                    put("activeFileId", project.activeFileId ?: "")
                    put("files", filesArr)
                }
            )
        }
        root.put("projects", projArr)

        val cpArr = JSONArray()
        state.checkpoints.take(25).forEach { cp ->
            cpArr.put(
                JSONObject().apply {
                    put("id", cp.id)
                    put("timestampLabel", cp.timestampLabel)
                    put("projectName", cp.projectName)
                    put("fileName", cp.fileName)
                    put("summary", cp.summary)
                    put("contentSnapshot", cp.contentSnapshot)
                    put("succeeded", cp.succeeded)
                }
            )
        }
        root.put("checkpoints", cpArr)

        root.put("settings", JSONObject().apply {
            put("editorFontSizeSp", state.settings.editorFontSizeSp)
            put("tabWidthSpaces", state.settings.tabWidthSpaces)
            put("showLineNumbers", state.settings.showLineNumbers)
            put("wordWrapEnabled", state.settings.wordWrapEnabled)
            put("showQuickKeysBar", state.settings.showQuickKeysBar)
            put("autoOpenPreviewOnRun", state.settings.autoOpenPreviewOnRun)
            put("autoFormatOnRun", state.settings.autoFormatOnRun)
            put("showWebConsoleOverlay", state.settings.showWebConsoleOverlay)
            put("compactUiDensity", state.settings.compactUiDensity)
            put("themeMode", state.settings.themeMode.name)
            put("accentPreset", state.settings.accentPreset.name)
            put("viewportMode", state.settings.viewportMode.name)
            put("floatingTabEnabled", state.settings.floatingTabEnabled)
        })

        root.put("multiviewConfig", JSONObject().apply {
            put("editorWeight", state.multiviewConfig.editorWeight.toDouble())
            put("previewWeight", state.multiviewConfig.previewWeight.toDouble())
            put("terminalWeight", state.multiviewConfig.terminalWeight.toDouble())
        })

        stateFile.writeText(root.toString(2))
    }

    fun importFileFromUri(uri: Uri): Pair<String, String>? {
        val resolver = context.contentResolver
        val fileName = queryFileName(uri) ?: "imported_${System.currentTimeMillis().toString().takeLast(4)}.txt"
        val content = resolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: return null
        return fileName to content
    }

    fun importDatasetFromUri(uri: Uri, attached: Boolean = true): IdeDataset? {
        val resolver = context.contentResolver
        val fileName = queryFileName(uri) ?: "dataset_${System.currentTimeMillis().toString().takeLast(4)}"
        val destFile = File(datasetsRoot, fileName)
        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        } ?: return null
        return buildDatasetModel(destFile, attached)
    }

    fun scanDatasets(attachedNames: Set<String>): List<IdeDataset> {
        val files = datasetsRoot.listFiles()?.sortedBy { it.name.lowercase() } ?: emptyList()
        return files.map { file ->
            buildDatasetModel(file, file.name in attachedNames)
        }
    }

    fun deleteDatasetFile(dataset: IdeDataset) {
        File(dataset.localPath).delete()
    }

    private fun buildDatasetModel(file: File, attached: Boolean): IdeDataset {
        val ext = file.extension.lowercase()
        val type = when (ext) {
            "png", "jpg", "jpeg", "webp", "bmp" -> DatasetType.IMAGE
            "csv", "tsv" -> DatasetType.CSV
            "json" -> DatasetType.JSON
            "zip", "tar", "gz", "npz", "pt" -> DatasetType.ARCHIVE
            else -> DatasetType.TEXT
        }

        var width = 0
        var height = 0
        var previewText = ""
        var csvRows = emptyList<List<String>>()
        val summary: String

        when (type) {
            DatasetType.IMAGE -> {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, opts)
                width = opts.outWidth.coerceAtLeast(0)
                height = opts.outHeight.coerceAtLeast(0)
                summary = "${width}x${height} RGB image • ${formatBytes(file.length())}"
            }
            DatasetType.CSV -> {
                val lines = runCatching { file.readLines() }.getOrDefault(emptyList())
                csvRows = lines.take(24).map { line -> line.split(",").map { it.trim() } }
                previewText = lines.take(20).joinToString("\n")
                summary = "${lines.size} rows • ${csvRows.firstOrNull()?.size ?: 0} cols"
            }
            DatasetType.JSON -> {
                val raw = runCatching { file.readText() }.getOrDefault("")
                previewText = raw.take(2500)
                summary = "JSON payload • ${formatBytes(file.length())}"
            }
            DatasetType.ARCHIVE -> {
                previewText = "Binary/archive dataset stored at ${file.name}"
                summary = "${ext.uppercase()} archive • ${formatBytes(file.length())}"
            }
            DatasetType.TEXT -> {
                val raw = runCatching { file.readText() }.getOrDefault("")
                previewText = raw.take(2500)
                summary = "${raw.lines().size} lines • ${formatBytes(file.length())}"
            }
        }

        return IdeDataset(
            id = "ds_${file.name}",
            name = file.name,
            type = type,
            localPath = file.absolutePath,
            sizeBytes = file.length(),
            summary = summary,
            textPreview = previewText,
            csvRows = csvRows,
            imageWidth = width,
            imageHeight = height,
            isAttachedToRun = attached
        )
    }

    private fun queryFileName(uri: Uri): String? {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                return cursor.getString(idx)
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')
    }

    private fun seedDatasets() {
        val sampleImg = File(datasetsRoot, "street_scene.png")
        if (!sampleImg.exists()) {
            val bmp = Bitmap.createBitmap(640, 400, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.rgb(12, 16, 26))

            val gridPaint = Paint().apply {
                color = Color.rgb(28, 36, 56)
                strokeWidth = 2f
            }
            for (x in 0..640 step 40) canvas.drawLine(x.toFloat(), 0f, x.toFloat(), 400f, gridPaint)
            for (y in 0..400 step 40) canvas.drawLine(0f, y.toFloat(), 640f, y.toFloat(), gridPaint)

            val lanePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(37, 99, 235)
                strokeWidth = 8f
                style = Paint.Style.STROKE
            }
            canvas.drawLine(80f, 380f, 250f, 160f, lanePaint)
            canvas.drawLine(560f, 380f, 390f, 160f, lanePaint)

            val objPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(34, 197, 94)
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(RectF(230f, 185f, 410f, 295f), 20f, 20f, objPaint)

            val signPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(245, 158, 11)
                style = Paint.Style.FILL
            }
            canvas.drawCircle(500f, 120f, 42f, signPaint)

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 26f
                isFakeBoldText = true
            }
            canvas.drawText("VESPER VISION SAMPLE", 24f, 44f, labelPaint)

            FileOutputStream(sampleImg).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        }

        val csvFile = File(datasetsRoot, "iris_features.csv")
        if (!csvFile.exists()) {
            csvFile.writeText(
                """
                sepal_len,sepal_wid,petal_len,petal_wid,label
                5.1,3.5,1.4,0.2,setosa
                4.9,3.0,1.4,0.2,setosa
                7.0,3.2,4.7,1.4,versicolor
                6.4,3.2,4.5,1.5,versicolor
                6.3,3.3,6.0,2.5,virginica
                5.8,2.7,5.1,1.9,virginica
                """.trimIndent()
            )
        }

        val jsonFile = File(datasetsRoot, "cnn_labels.json")
        if (!jsonFile.exists()) {
            jsonFile.writeText(
                """
                {
                  "dataset": "vesper-vision-v1",
                  "num_classes": 4,
                  "classes": ["vehicle", "lane_marker", "traffic_sign", "pedestrian"],
                  "image_size": [224, 224],
                  "mean": [0.485, 0.456, 0.406]
                }
                """.trimIndent()
            )
        }
    }

    private fun seedProjects(): List<IdeProject> {
        val p1Id = "proj_vision_lab"
        val p2Id = "proj_web_rwd"
        val p3Id = "proj_systems_core"

        val p1Files = listOf(
            IdeFile(
                id = UUID.randomUUID().toString(),
                name = "main_cv.py",
                language = SupportedLanguage.PYTHON,
                content = """
                    import cv2

                    # Uses attached dataset: street_scene.png
                    img = cv2.imread("street_scene.png")
                    gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)
                    blur = cv2.GaussianBlur(gray, (5, 5), 1.4)
                    edges = cv2.Canny(blur, 80, 180)
                    contours = cv2.findContours(edges)

                    print("Frame shape:", img.shape)
                    print("Detected regions:", len(contours))
                """.trimIndent()
            ),
            IdeFile(
                id = UUID.randomUUID().toString(),
                name = "train_cnn.py",
                language = SupportedLanguage.PYTHON,
                content = """
                    import torch
                    import torch.nn as nn

                    # CNN Vision Trainer bound to iris_features.csv & cnn_labels.json
                    epochs = 12
                    lr = 0.001

                    model = nn.Sequential(
                        nn.Conv2d(3, 16, kernel_size=3),
                        nn.ReLU(),
                        nn.MaxPool2d(2),
                        nn.Conv2d(16, 32, kernel_size=3),
                        nn.Linear(32, 4)
                    )

                    print("Training VesperCNN for", epochs, "epochs")
                """.trimIndent()
            ),
            IdeFile(
                id = UUID.randomUUID().toString(),
                name = "test_pipeline.py",
                language = SupportedLanguage.PYTHON,
                content = """
                    def test_dataset_normalization():
                        pixel = 192
                        norm = pixel / 255.0
                        assert norm > 0.7

                    def test_tensor_batch_size():
                        batch = 16
                        channels = 3
                        assert batch * channels == 48

                    def test_learning_rate_bounds():
                        lr = 0.001
                        assert lr > 0.0001
                """.trimIndent()
            )
        )

        val p2Files = listOf(
            IdeFile(
                id = UUID.randomUUID().toString(),
                name = "App.jsx",
                language = SupportedLanguage.REACT_JSX,
                content = """
                    function App() {
                      const [runs, setRuns] = React.useState(4);
                      const [mode, setMode] = React.useState("Multiview");

                      return (
                        <div className="vesper-shell">
                          <header className="hero-card">
                            <span className="pill">REACT 18 • LIVE</span>
                            <h1>Vesper Mobile UI</h1>
                            <p>Fluid RWD with dvh, @container queries &amp; Grid.</p>
                            <div className="actions">
                              <button onClick={() => setRuns(runs + 1)}>
                                Run Build ({runs})
                              </button>
                              <button className="ghost" onClick={() => setMode(mode === "Multiview" ? "Focus" : "Multiview")}>
                                Layout: {mode}
                              </button>
                            </div>
                          </header>
                          <section className="kpi-grid">
                            <div className="stat-card"><span>FPS</span><strong>60 Hz</strong></div>
                            <div className="stat-card"><span>Viewport</span><strong>100dvh</strong></div>
                            <div className="stat-card"><span>Mode</span><strong>{mode}</strong></div>
                          </section>
                        </div>
                      );
                    }
                """.trimIndent()
            ),
            IdeFile(
                id = UUID.randomUUID().toString(),
                name = "styles.css",
                language = SupportedLanguage.CSS,
                content = """
                    * { box-sizing: border-box; margin: 0; padding: 0; }
                    body {
                      min-height: 100dvh;
                      background: #0b0c0f;
                      color: #f8fafc;
                      font-family: system-ui, -apple-system, sans-serif;
                      padding: 16px;
                    }
                    .vesper-shell {
                      container-type: inline-size;
                      display: flex;
                      flex-direction: column;
                      gap: 14px;
                    }
                    .hero-card {
                      background: linear-gradient(145deg, #161922, #111318);
                      border: 1px solid #2b2f3a;
                      border-radius: 24px;
                      padding: 20px;
                    }
                    .pill {
                      display: inline-block;
                      font-size: 11px;
                      font-weight: 700;
                      color: #60a5fa;
                      background: #132247;
                      padding: 5px 12px;
                      border-radius: 999px;
                      margin-bottom: 10px;
                    }
                    h1 { font-size: 22px; margin-bottom: 6px; }
                    p { color: #9ca3af; font-size: 13px; margin-bottom: 14px; }
                    .actions { display: flex; flex-wrap: wrap; gap: 8px; }
                    button {
                      background: #2563eb;
                      color: #fff;
                      border: none;
                      border-radius: 999px;
                      padding: 10px 16px;
                      font-weight: 600;
                    }
                    button.ghost {
                      background: #1f232c;
                      border: 1px solid #3a4050;
                    }
                    .kpi-grid {
                      display: grid;
                      grid-template-columns: repeat(3, 1fr);
                      gap: 10px;
                    }
                    @container (max-width: 340px) {
                      .kpi-grid { grid-template-columns: 1fr; }
                    }
                    .stat-card {
                      background: #181a1f;
                      border: 1px solid #2b2f3a;
                      border-radius: 20px;
                      padding: 14px;
                      display: flex;
                      flex-direction: column;
                      gap: 4px;
                    }
                    .stat-card span { font-size: 11px; color: #9ca3af; }
                    .stat-card strong { font-size: 16px; color: #f8fafc; }
                """.trimIndent()
            ),
            IdeFile(
                id = UUID.randomUUID().toString(),
                name = "index.html",
                language = SupportedLanguage.HTML,
                content = """
                    <!DOCTYPE html>
                    <html lang="en">
                    <head>
                      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                      <title>Vesper Responsive Preview</title>
                    </head>
                    <body>
                      <div id="root"></div>
                    </body>
                    </html>
                """.trimIndent()
            )
        )

        val p3Files = listOf(
            IdeFile(
                id = UUID.randomUUID().toString(),
                name = "main.rs",
                language = SupportedLanguage.RUST,
                content = """
                    fn main() {
                        let samples = [12, 24, 36, 48];
                        let total = 120;
                        println!("Vesper Rust Cargo Runner");
                        println!("Batch sum = {}", total);
                        for i in 0..3 {
                            println!("Shard index -> {}", i);
                        }
                    }
                """.trimIndent()
            ),
            IdeFile(
                id = UUID.randomUUID().toString(),
                name = "matrix.cpp",
                language = SupportedLanguage.CPP,
                content = """
                    #include <iostream>
                    int main() {
                        int rows = 4;
                        int cols = 4;
                        std::cout << "C++17 Matrix Kernel Initialized" << std::endl;
                        std::cout << "Grid elements: " << rows * cols << std::endl;
                        return 0;
                    }
                """.trimIndent()
            ),
            IdeFile(
                id = UUID.randomUUID().toString(),
                name = "kernel.c",
                language = SupportedLanguage.C,
                content = """
                    #include <stdio.h>
                    #include "kernel.h"

                    int main() {
                        int gain = 4;
                        printf("C99 Signal Filter Gain=%d\n", gain);
                        return 0;
                    }
                """.trimIndent()
            ),
            IdeFile(
                id = UUID.randomUUID().toString(),
                name = "kernel.h",
                language = SupportedLanguage.C,
                content = """
                    #ifndef VESPER_KERNEL_H
                    #define VESPER_KERNEL_H
                    #define VESPER_BUFFER_SIZE 256
                    #endif
                """.trimIndent()
            )
        )

        val projects = listOf(
            IdeProject(
                id = p1Id,
                name = "VisionLab-CV",
                description = "Python • OpenCV • CNN • pytest",
                files = p1Files,
                activeFileId = p1Files.first().id
            ),
            IdeProject(
                id = p2Id,
                name = "WebResponsive-React",
                description = "React JSX • CSS Grid • dvh & @container",
                files = p2Files,
                activeFileId = p2Files.first().id
            ),
            IdeProject(
                id = p3Id,
                name = "Systems-Core",
                description = "Rust • C++17 • C99",
                files = p3Files,
                activeFileId = p3Files.first().id
            )
        )

        projects.forEach { project ->
            val dir = File(projectsRoot, project.id).apply { mkdirs() }
            project.files.forEach { file ->
                File(dir, file.name).writeText(file.content)
            }
        }
        return projects
    }

    companion object {
        fun formatBytes(bytes: Long): String {
            return when {
                bytes < 1024 -> "$bytes B"
                bytes < 1024 * 1024 -> "${bytes / 1024} KB"
                else -> String.format("%.1f MB", bytes / (1024f * 1024f))
            }
        }
    }
}
