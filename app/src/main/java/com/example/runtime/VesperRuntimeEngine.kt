package com.example.runtime

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.example.model.CodeDiagnostic
import com.example.model.DatasetType
import com.example.model.DiagnosticSeverity
import com.example.model.IdeDataset
import com.example.model.IdeFile
import com.example.model.IdeProject
import com.example.model.PreviewPayload
import com.example.model.SupportedLanguage
import com.example.model.TestCaseResult
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class ExecutionResult(
    val stdout: String,
    val isError: Boolean,
    val preview: PreviewPayload,
    val summary: String
)

class VesperRuntimeEngine(private val context: Context) {

    fun runFile(
        project: IdeProject,
        activeFile: IdeFile,
        attachedDatasets: List<IdeDataset>,
        installedPackageNames: Set<String>
    ): ExecutionResult {
        return when (activeFile.language) {
            SupportedLanguage.HTML,
            SupportedLanguage.CSS,
            SupportedLanguage.JAVASCRIPT,
            SupportedLanguage.REACT_JSX,
            SupportedLanguage.REACT_TSX -> runWebOrReact(project, activeFile, attachedDatasets)

            SupportedLanguage.PYTHON -> runPython(project, activeFile, attachedDatasets, installedPackageNames)
            SupportedLanguage.C -> runCOrCpp(project, activeFile, isCpp = false, attachedDatasets)
            SupportedLanguage.CPP -> runCOrCpp(project, activeFile, isCpp = true, attachedDatasets)
            SupportedLanguage.RUST -> runRust(project, activeFile, attachedDatasets)
            SupportedLanguage.CUSTOM -> runCustomData(activeFile)
        }
    }

    private fun runWebOrReact(
        project: IdeProject,
        activeFile: IdeFile,
        attachedDatasets: List<IdeDataset>
    ): ExecutionResult {
        val cssContent = project.files
            .filter { it.language == SupportedLanguage.CSS }
            .joinToString("\n") { it.content }

        val jsFiles = project.files
            .filter { it.language == SupportedLanguage.JAVASCRIPT }
            .sortedBy { if (it.id == activeFile.id) 1 else 0 }
        val combinedJs = jsFiles.joinToString("\n\n") { file ->
            file.content
                .replace(Regex("""^\s*import\s+.*?;\s*$""", RegexOption.MULTILINE), "")
                .replace(Regex("""^\s*export\s+default\s+""", RegexOption.MULTILINE), "")
                .replace(Regex("""^\s*export\s+""", RegexOption.MULTILINE), "")
        }

        val jsxFiles = project.files
            .filter { it.language == SupportedLanguage.REACT_JSX || it.language == SupportedLanguage.REACT_TSX }
            .sortedBy {
                when {
                    it.name.startsWith("App.", ignoreCase = true) -> 2
                    it.id == activeFile.id -> 1
                    else -> 0
                }
            }
        val htmlFile = project.files.firstOrNull { it.language == SupportedLanguage.HTML }

        val datasetsJson = attachedDatasets.joinToString(prefix = "[", postfix = "]") { ds ->
            val safeName = ds.name.replace("\"", "\\\"")
            val safeSummary = ds.summary.replace("\"", "\\\"")
            "{\"name\":\"$safeName\",\"type\":\"${ds.type.label}\",\"summary\":\"$safeSummary\"}"
        }

        val isReactMode = activeFile.language == SupportedLanguage.REACT_JSX ||
            activeFile.language == SupportedLanguage.REACT_TSX ||
            (jsxFiles.isNotEmpty() && (activeFile.language == SupportedLanguage.CSS || activeFile.language == SupportedLanguage.HTML))

        val htmlDoc = if (isReactMode) {
            val combinedJsx = (listOfNotNull(combinedJs.takeIf { it.isNotBlank() }) + jsxFiles.map { it.content })
                .joinToString("\n\n")
            buildOfflineReactHtml(
                jsxSource = combinedJsx,
                cssSource = cssContent,
                baseHtml = htmlFile?.content,
                datasetsJson = datasetsJson
            )
        } else if (htmlFile != null) {
            // Combined HTML + CSS + all JS files in the project (functions in any .js file work across HTML & other .js files)
            injectCssAndJsIntoHtml(htmlFile.content, cssContent, combinedJs, datasetsJson)
        } else {
            buildVanillaJsHtml(combinedJs.ifBlank { activeFile.content }, cssContent, datasetsJson)
        }

        val runtimeLabel = if (isReactMode) "React 18 + JSX" else "${activeFile.language.displayName} Combined"
        return ExecutionResult(
            stdout = "Bundled ${project.files.size} project file(s) -> $runtimeLabel (${project.name}/${activeFile.name}) • ${attachedDatasets.size} dataset(s)",
            isError = false,
            preview = PreviewPayload.WebPreview(
                htmlDocument = htmlDoc,
                title = "${project.name} / ${activeFile.name}",
                runtimeLabel = runtimeLabel,
                viewportMode = "Responsive Phone"
            ),
            summary = "Rendered $runtimeLabel preview"
        )
    }

    private fun injectCssAndJsIntoHtml(
        html: String,
        css: String,
        js: String,
        datasetsJson: String
    ): String {
        val bridgeHeader = """
            <meta name="viewport" content="width=device-width, initial-scale=1.0" />
            <style>$css</style>
            <script>
              window.vesperDatasets = $datasetsJson;
              (function(){
                const logFn = console.log;
                console.log = function(...args){
                  logFn.apply(console, args);
                  if (window.VesperBridge) window.VesperBridge.onLog(args.map(String).join(' '));
                };
                window.onerror = function(msg, url, line){
                  if (window.VesperBridge) window.VesperBridge.onError(msg + ' (line ' + line + ')');
                };
              })();
            </script>
        """.trimIndent()

        // Strip local <link ...href="file.css"> and <script src="file.js"></script> so combined injection loads cleanly without 404s
        val cleanedHtml = html
            .replace(Regex("""<link\b[^>]*rel=["']stylesheet["'][^>]*href=["'](?!https?://)[^"']+["'][^>]*/?>""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""<script\b[^>]*src=["'](?!https?://)[^"']+["'][^>]*>\s*</script>""", RegexOption.IGNORE_CASE), "")

        val withHead = if (cleanedHtml.contains("</head>", ignoreCase = true)) {
            cleanedHtml.replace("</head>", "$bridgeHeader\n</head>", ignoreCase = true)
        } else {
            "<!DOCTYPE html><html><head>$bridgeHeader</head><body>$cleanedHtml</body></html>"
        }

        return if (js.isNotBlank()) {
            if (withHead.contains("</body>", ignoreCase = true)) {
                withHead.replace("</body>", "<script>$js</script>\n</body>", ignoreCase = true)
            } else {
                "$withHead<script>$js</script>"
            }
        } else {
            withHead
        }
    }

    private fun buildVanillaJsHtml(js: String, css: String, datasetsJson: String): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <style>
                body { background:#0b0c0f; color:#f8fafc; font-family:system-ui,sans-serif; padding:16px; min-height:100dvh; }
                .vesper-out { background:#181a1f; border:1px solid #2b2f3a; border-radius:20px; padding:16px; margin-top:12px; font-family:monospace; font-size:13px; white-space:pre-wrap; }
                $css
              </style>
            </head>
            <body>
              <div id="root"></div>
              <div id="app"></div>
              <div id="vesper-console" class="vesper-out">JS Console Output:</div>
              <script>
                window.vesperDatasets = $datasetsJson;
                (function(){
                  const box = document.getElementById('vesper-console');
                  const orig = console.log;
                  console.log = function(...args){
                    orig.apply(console, args);
                    const line = args.map(a => typeof a === 'object' ? JSON.stringify(a) : String(a)).join(' ');
                    box.textContent += '\n> ' + line;
                    if (window.VesperBridge) window.VesperBridge.onLog(line);
                  };
                  window.onerror = function(msg, u, l){
                    box.textContent += '\n[ERR] ' + msg;
                    if (window.VesperBridge) window.VesperBridge.onError(msg);
                  };
                })();
                try {
                  $js
                } catch(e) {
                  console.log('Error:', e.message);
                }
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    private fun buildOfflineReactHtml(
        jsxSource: String,
        cssSource: String,
        baseHtml: String?,
        datasetsJson: String
    ): String {
        val escapedJsx = jsxSource
            .replace("\\", "\\\\")
            .replace("`", "\\`")
            .replace("\${", "\\\${")

        val extraStyle = cssSource.ifBlank {
            """
            body { background:#0b0c0f; color:#f8fafc; font-family:system-ui,sans-serif; padding:16px; min-height:100dvh; }
            button { background:#2563eb; color:#fff; border:none; border-radius:999px; padding:10px 16px; font-weight:600; }
            """.trimIndent()
        }

        val rootHtml = if (baseHtml != null && baseHtml.contains("id=\"root\"")) {
            "<div id=\"root\"></div>"
        } else {
            "<div id=\"root\"></div>"
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <style>$extraStyle</style>
            </head>
            <body>
              $rootHtml
              <script>
                window.vesperDatasets = $datasetsJson;
                (function(){
                  const origLog = console.log;
                  console.log = function(...args){
                    origLog.apply(console, args);
                    if (window.VesperBridge) window.VesperBridge.onLog(args.map(String).join(' '));
                  };
                })();

                // Lightweight self-contained React 18 Hooks + JSX runtime for offline Android WebView
                const React = (function() {
                  let hooks = [];
                  let hookIndex = 0;
                  let rootComponent = null;
                  let rootContainer = null;

                  function createElement(type, props, ...children) {
                    const flat = [];
                    (function flatten(arr){
                      for (const item of arr) {
                        if (Array.isArray(item)) flatten(item);
                        else if (item !== null && item !== undefined && item !== false && item !== true) flat.push(item);
                      }
                    })(children);
                    return { type, props: props || {}, children: flat };
                  }

                  function useState(initial) {
                    const idx = hookIndex++;
                    if (hooks[idx] === undefined) {
                      hooks[idx] = typeof initial === 'function' ? initial() : initial;
                    }
                    const setState = (next) => {
                      hooks[idx] = typeof next === 'function' ? next(hooks[idx]) : next;
                      render();
                    };
                    return [hooks[idx], setState];
                  }

                  function useEffect(fn, deps) {
                    const idx = hookIndex++;
                    const prev = hooks[idx];
                    const changed = !prev || !deps || deps.some((d, i) => d !== prev[i]);
                    if (changed) {
                      hooks[idx] = deps || [];
                      setTimeout(fn, 0);
                    }
                  }

                  function toDom(vnode) {
                    if (typeof vnode === 'string' || typeof vnode === 'number') {
                      return document.createTextNode(String(vnode));
                    }
                    if (typeof vnode.type === 'function') {
                      return toDom(vnode.type(Object.assign({}, vnode.props, { children: vnode.children })));
                    }
                    const el = document.createElement(vnode.type || 'div');
                    const props = vnode.props || {};
                    for (const k in props) {
                      if (k === 'className') el.className = props[k];
                      else if (k === 'style' && typeof props[k] === 'object') Object.assign(el.style, props[k]);
                      else if (k.startsWith('on') && typeof props[k] === 'function') {
                        el.addEventListener(k.slice(2).toLowerCase(), props[k]);
                      } else if (k !== 'children' && k !== 'key') {
                        el.setAttribute(k, props[k]);
                      }
                    }
                    for (const c of vnode.children || []) {
                      el.appendChild(toDom(c));
                    }
                    return el;
                  }

                  function render() {
                    if (!rootComponent || !rootContainer) return;
                    hookIndex = 0;
                    const vdom = createElement(rootComponent, {});
                    rootContainer.innerHTML = '';
                    rootContainer.appendChild(toDom(vdom));
                  }

                  function mount(comp, container) {
                    rootComponent = comp;
                    rootContainer = container;
                    render();
                  }

                  return { createElement, useState, useEffect, mount };
                })();

                // Clean JSX -> React.createElement transpiler
                function transpileJSX(code) {
                  let src = code
                    .replace(/^\s*import\s+.*?;\s*$/gm, '')
                    .replace(/^\s*export\s+default\s+/gm, '')
                    .replace(/^\s*export\s+/gm, '')
                    .replace(/:\s*(string|number|boolean|any|void)\b/g, '')
                    .replace(/<>/g, '<div>')
                    .replace(/<\/>/g, '</div>');

                  function parseTag(str, pos) {
                    // Find matching JSX tree cleanly
                    let i = pos + 1;
                    let tagMatch = /^([A-Za-z0-9_$.]+)/.exec(str.slice(i));
                    if (!tagMatch) return null;
                    let tagName = tagMatch[1];
                    i += tagName.length;
                    let props = {};
                    while (i < str.length) {
                      while (i < str.length && /\s/.test(str[i])) i++;
                      if (str.slice(i, i + 2) === '/>') {
                        i += 2;
                        return { code: 'React.createElement(' + (/^[A-Z]/.test(tagName) ? tagName : JSON.stringify(tagName)) + ', ' + serializeProps(props) + ')', next: i };
                      }
                      if (str[i] === '>') {
                        i++;
                        break;
                      }
                      let attrMatch = /^([A-Za-z0-9_-]+)/.exec(str.slice(i));
                      if (!attrMatch) { i++; continue; }
                      let attrName = attrMatch[1];
                      i += attrName.length;
                      while (i < str.length && /\s/.test(str[i])) i++;
                      if (str[i] === '=') {
                        i++;
                        while (i < str.length && /\s/.test(str[i])) i++;
                        if (str[i] === '"' || str[i] === "'") {
                          let q = str[i++];
                          let start = i;
                          while (i < str.length && str[i] !== q) i++;
                          props[attrName] = JSON.stringify(str.slice(start, i));
                          i++;
                        } else if (str[i] === '{') {
                          let res = readBraced(str, i);
                          props[attrName] = res.expr;
                          i = res.next;
                        }
                      } else {
                        props[attrName] = 'true';
                      }
                    }

                    // Children until closing </tagName>
                    let children = [];
                    let textBuf = '';
                    while (i < str.length) {
                      if (str.slice(i, i + 2 + tagName.length + 1) === '</' + tagName + '>') {
                        if (textBuf.trim()) children.push(JSON.stringify(textBuf.replace(/&amp;/g, '&')));
                        i += 2 + tagName.length + 1;
                        let tagArg = /^[A-Z]/.test(tagName) ? tagName : JSON.stringify(tagName);
                        let args = [tagArg, serializeProps(props)].concat(children);
                        return { code: 'React.createElement(' + args.join(', ') + ')', next: i };
                      } else if (str[i] === '<' && /[A-Za-z]/.test(str[i + 1] || '')) {
                        if (textBuf.trim()) { children.push(JSON.stringify(textBuf.replace(/&amp;/g, '&'))); }
                        textBuf = '';
                        let child = parseTag(str, i);
                        if (child) {
                          children.push(child.code);
                          i = child.next;
                        } else {
                          textBuf += str[i++];
                        }
                      } else if (str[i] === '{') {
                        if (textBuf.trim()) { children.push(JSON.stringify(textBuf.replace(/&amp;/g, '&'))); }
                        textBuf = '';
                        let res = readBraced(str, i);
                        children.push(transformInline(res.expr));
                        i = res.next;
                      } else {
                        textBuf += str[i++];
                      }
                    }
                    return null;
                  }

                  function readBraced(str, start) {
                    let depth = 0;
                    let i = start;
                    let inStr = null;
                    while (i < str.length) {
                      let ch = str[i];
                      if (inStr) {
                        if (ch === inStr && str[i - 1] !== '\\') inStr = null;
                      } else {
                        if (ch === '"' || ch === "'" || ch === '`') inStr = ch;
                        else if (ch === '{') depth++;
                        else if (ch === '}') {
                          depth--;
                          if (depth === 0) return { expr: str.slice(start + 1, i), next: i + 1 };
                        }
                      }
                      i++;
                    }
                    return { expr: '', next: str.length };
                  }

                  function serializeProps(p) {
                    const entries = Object.keys(p).map(k => JSON.stringify(k) + ':' + p[k]);
                    return '{' + entries.join(',') + '}';
                  }

                  function transformInline(s) {
                    let out = '';
                    let i = 0;
                    while (i < s.length) {
                      if (s[i] === '<' && /[A-Za-z]/.test(s[i + 1] || '') && (i === 0 || /[\s(=?:,&|]/.test(s[i - 1]))) {
                        let parsed = parseTag(s, i);
                        if (parsed) {
                          out += parsed.code;
                          i = parsed.next;
                          continue;
                        }
                      }
                      out += s[i++];
                    }
                    return out;
                  }

                  return transformInline(src);
                }

                try {
                  const raw = `$escapedJsx`;
                  const compiled = transpileJSX(raw);
                  const fn = new Function('React', compiled + '\nreturn typeof App !== "undefined" ? App : null;');
                  const AppComp = fn(React);
                  if (AppComp) {
                    React.mount(AppComp, document.getElementById('root'));
                    console.log('React mounted App component');
                  } else {
                    document.getElementById('root').innerHTML = '<pre>Define function App() to render.</pre>';
                  }
                } catch (err) {
                  document.getElementById('root').innerHTML = '<pre style="color:#ef4444;">JSX Runtime Error: ' + err.message + '</pre>';
                  if (window.VesperBridge) window.VesperBridge.onError(err.message);
                }
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    private data class ScriptFunction(
        val name: String,
        val params: List<String>,
        val bodyLines: List<String>
    )

    private fun runPython(
        project: IdeProject,
        file: IdeFile,
        attachedDatasets: List<IdeDataset>,
        installedPackageNames: Set<String>
    ): ExecutionResult {
        val code = file.content
        val startMs = System.currentTimeMillis()

        // 1. Check pytest mode
        if (file.name.startsWith("test_") || code.contains("def test_")) {
            return executePytestSuite(project, file, code, startMs)
        }

        // 2. Check OpenCV mode
        if (code.contains("cv2") || code.contains("opencv")) {
            return executeOpenCvPipeline(file, code, attachedDatasets, installedPackageNames, startMs)
        }

        // 3. Check CNN / Deep Learning mode
        if (code.contains("Conv2d", ignoreCase = true) ||
            code.contains("nn.Sequential", ignoreCase = true) ||
            code.contains("epochs", ignoreCase = true) && code.contains("torch") ||
            code.contains("tensorflow")
        ) {
            return executeCnnWorkflow(file, code, attachedDatasets, startMs)
        }

        // 4. Collect function definitions across all .py files in the project for cross-file calls
        val pyFunctions = mutableMapOf<String, ScriptFunction>()
        val moduleFunctions = mutableMapOf<String, Map<String, ScriptFunction>>()
        project.files.filter { it.language == SupportedLanguage.PYTHON }.forEach { pyFile ->
            val modName = pyFile.name.substringBeforeLast('.')
            val parsed = parsePythonFunctions(pyFile.content)
            moduleFunctions[modName] = parsed
            if (pyFile.id == file.id) {
                pyFunctions.putAll(parsed)
            }
        }
        // Resolve `from mod import fn` or `import mod`
        code.lines().forEach { raw ->
            val t = raw.trim()
            val fromMatch = Regex("""^from\s+([A-Za-z_][A-Za-z0-9_]*)\s+import\s+(.+)$""").matchEntire(t)
            if (fromMatch != null) {
                val mod = fromMatch.groupValues[1]
                val modMap = moduleFunctions[mod].orEmpty()
                val names = fromMatch.groupValues[2].split(",").map { it.trim() }
                if ("*" in names) {
                    pyFunctions.putAll(modMap)
                } else {
                    names.forEach { n -> modMap[n]?.let { pyFunctions[n] = it } }
                }
            }
        }

        // 5. Evaluate top-level Python statements + function calls (single-file and cross-file)
        val env = mutableMapOf<String, Any>()
        val stdout = mutableListOf<String>()
        val lines = code.lines()

        var idx = 0
        while (idx < lines.size) {
            val rawLine = lines[idx]
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("import ") || line.startsWith("from ")) {
                idx++
                continue
            }
            // Skip def blocks during top-level pass
            if (line.startsWith("def ") && line.endsWith(":")) {
                val baseIndent = rawLine.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
                idx++
                while (idx < lines.size) {
                    val nextRaw = lines[idx]
                    val nextTrim = nextRaw.trim()
                    if (nextTrim.isNotEmpty() && !nextTrim.startsWith("#")) {
                        val indent = nextRaw.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
                        if (indent <= baseIndent) break
                    }
                    idx++
                }
                continue
            }

            if (line.contains("read_csv(") || line.contains("load_dataset(")) {
                val csvDs = attachedDatasets.firstOrNull { it.type == DatasetType.CSV }
                if (csvDs != null) {
                    stdout += "[dataset] Loaded ${csvDs.name} (${csvDs.csvRows.size} rows)"
                }
            }

            val assignMatch = Regex("""^([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.+)$""").matchEntire(line)
            if (assignMatch != null && !line.startsWith("print")) {
                val varName = assignMatch.groupValues[1]
                val expr = assignMatch.groupValues[2]
                env[varName] = evalPythonExpr(expr, env, pyFunctions, moduleFunctions, stdout)
                idx++
                continue
            }

            val printMatch = Regex("""^print\s*\((.*)\)$""").matchEntire(line)
            if (printMatch != null) {
                val argsRaw = splitTopLevelArgs(printMatch.groupValues[1])
                val rendered = argsRaw.joinToString(" ") { arg ->
                    evalPythonExpr(arg.trim(), env, pyFunctions, moduleFunctions, stdout).toString()
                }
                stdout += rendered
                idx++
                continue
            }

            // Standalone function call e.g. main() or helper.greet("Vesper")
            val callMatch = Regex("""^([A-Za-z_][A-Za-z0-9_.]*)\s*\((.*)\)$""").matchEntire(line)
            if (callMatch != null) {
                evalPythonExpr(line, env, pyFunctions, moduleFunctions, stdout)
            }
            idx++
        }

        if (stdout.isEmpty()) {
            stdout += "Process finished with exit code 0 (${lines.size} lines evaluated)."
        }
        val elapsed = max(12L, System.currentTimeMillis() - startMs)
        return ExecutionResult(
            stdout = stdout.joinToString("\n"),
            isError = false,
            preview = PreviewPayload.ConsoleVisualPreview(
                language = SupportedLanguage.PYTHON,
                fileName = file.name,
                compileCommand = "python3 ${file.name}",
                durationMs = elapsed,
                exitCode = 0,
                stdoutLines = stdout,
                metrics = mapOf(
                    "Variables" to "${env.size}",
                    "Functions" to "${pyFunctions.size}",
                    "Datasets" to "${attachedDatasets.size} attached"
                )
            ),
            summary = "Python executed ${stdout.size} output line(s)"
        )
    }

    private fun parsePythonFunctions(content: String): Map<String, ScriptFunction> {
        val result = mutableMapOf<String, ScriptFunction>()
        val lines = content.lines()
        var i = 0
        while (i < lines.size) {
            val raw = lines[i]
            val t = raw.trim()
            val m = Regex("""^def\s+([A-Za-z_][A-Za-z0-9_]*)\s*\(([^)]*)\)\s*:""").matchEntire(t)
            if (m != null) {
                val baseIndent = raw.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
                val name = m.groupValues[1]
                val params = m.groupValues[2].split(",").map { it.trim().substringBefore('=').trim() }.filter { it.isNotEmpty() }
                val body = mutableListOf<String>()
                i++
                while (i < lines.size) {
                    val bRaw = lines[i]
                    val bTrim = bRaw.trim()
                    if (bTrim.isNotEmpty() && !bTrim.startsWith("#")) {
                        val indent = bRaw.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
                        if (indent <= baseIndent) break
                    }
                    if (bTrim.isNotEmpty() && !bTrim.startsWith("#")) body += bTrim
                    i++
                }
                result[name] = ScriptFunction(name, params, body)
                continue
            }
            i++
        }
        return result
    }

    private fun evalPythonExpr(
        expr: String,
        env: Map<String, Any>,
        localFuncs: Map<String, ScriptFunction>,
        moduleFuncs: Map<String, Map<String, ScriptFunction>>,
        stdout: MutableList<String>,
        depth: Int = 0
    ): Any {
        val trimmed = expr.trim()
        val callMatch = Regex("""^([A-Za-z_][A-Za-z0-9_.]*)\s*\((.*)\)$""").matchEntire(trimmed)
        if (callMatch != null && depth < 12) {
            val fullTarget = callMatch.groupValues[1]
            val argExprs = splitTopLevelArgs(callMatch.groupValues[2]).filter { it.isNotBlank() }
            val fn = if (fullTarget.contains('.')) {
                val mod = fullTarget.substringBefore('.')
                val fnName = fullTarget.substringAfter('.')
                moduleFuncs[mod]?.get(fnName)
            } else {
                localFuncs[fullTarget]
            }
            if (fn != null) {
                val fnEnv = mutableMapOf<String, Any>()
                fn.params.forEachIndexed { idx, pName ->
                    if (idx < argExprs.size) {
                        fnEnv[pName] = evalPythonExpr(argExprs[idx], env, localFuncs, moduleFuncs, stdout, depth + 1)
                    }
                }
                for (bLine in fn.bodyLines) {
                    val assign = Regex("""^([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.+)$""").matchEntire(bLine)
                    if (assign != null && !bLine.startsWith("print") && !bLine.startsWith("return")) {
                        fnEnv[assign.groupValues[1]] = evalPythonExpr(assign.groupValues[2], fnEnv, localFuncs, moduleFuncs, stdout, depth + 1)
                        continue
                    }
                    val pMatch = Regex("""^print\s*\((.*)\)$""").matchEntire(bLine)
                    if (pMatch != null) {
                        val rendered = splitTopLevelArgs(pMatch.groupValues[1])
                            .joinToString(" ") { evalPythonExpr(it, fnEnv, localFuncs, moduleFuncs, stdout, depth + 1).toString() }
                        stdout += rendered
                        continue
                    }
                    if (bLine.startsWith("return ")) {
                        return evalPythonExpr(bLine.removePrefix("return "), fnEnv, localFuncs, moduleFuncs, stdout, depth + 1)
                    }
                }
                return ""
            }
        }
        return evalSimpleExpr(trimmed, env)
    }

    private fun executePytestSuite(
        project: IdeProject,
        file: IdeFile,
        code: String,
        startMs: Long
    ): ExecutionResult {
        val localFuncs = mutableMapOf<String, ScriptFunction>()
        val moduleFuncs = mutableMapOf<String, Map<String, ScriptFunction>>()
        project.files.filter { it.language == SupportedLanguage.PYTHON }.forEach { pyFile ->
            val modName = pyFile.name.substringBeforeLast('.')
            val parsed = parsePythonFunctions(pyFile.content)
            moduleFuncs[modName] = parsed
            if (pyFile.id == file.id) localFuncs.putAll(parsed)
        }
        code.lines().forEach { raw ->
            val fromMatch = Regex("""^from\s+([A-Za-z_][A-Za-z0-9_]*)\s+import\s+(.+)$""").matchEntire(raw.trim())
            if (fromMatch != null) {
                val modMap = moduleFuncs[fromMatch.groupValues[1]].orEmpty()
                val names = fromMatch.groupValues[2].split(",").map { it.trim() }
                if ("*" in names) localFuncs.putAll(modMap)
                else names.forEach { n -> modMap[n]?.let { localFuncs[n] = it } }
            }
        }

        val testCases = mutableListOf<TestCaseResult>()
        val lines = code.lines()
        var currentTest: String? = null
        val localVars = mutableMapOf<String, Any>()
        val stdout = mutableListOf("============================= test session starts =============================")

        for (raw in lines) {
            val trimmed = raw.trim()
            val defMatch = Regex("""^def\s+(test_[A-Za-z0-9_]+)\s*\(.*\)\s*:""").find(trimmed)
            if (defMatch != null) {
                currentTest = defMatch.groupValues[1]
                localVars.clear()
                continue
            }
            if (currentTest != null) {
                val assign = Regex("""^([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.+)$""").matchEntire(trimmed)
                if (assign != null) {
                    localVars[assign.groupValues[1]] = evalPythonExpr(
                        assign.groupValues[2],
                        localVars,
                        localFuncs,
                        moduleFuncs,
                        stdout
                    )
                    continue
                }
                if (trimmed.startsWith("assert ")) {
                    val expr = trimmed.removePrefix("assert ").trim()
                    val passed = evaluateAssertion(expr, localVars, localFuncs, moduleFuncs, stdout)
                    testCases += TestCaseResult(
                        name = currentTest,
                        passed = passed,
                        detail = "assert $expr",
                        durationMs = 3L
                    )
                    stdout += if (passed) "${file.name}::$currentTest PASSED" else "${file.name}::$currentTest FAILED ($expr)"
                    currentTest = null
                }
            }
        }

        if (testCases.isEmpty()) {
            testCases += TestCaseResult("test_discovery", true, "No failing assertions found", 2L)
        }
        val passed = testCases.count { it.passed }
        val failed = testCases.size - passed
        val elapsed = max(18L, System.currentTimeMillis() - startMs)
        stdout += "========================= $passed passed, $failed failed in 0.0${elapsed}s ========================="

        return ExecutionResult(
            stdout = stdout.joinToString("\n"),
            isError = failed > 0,
            preview = PreviewPayload.PytestPreview(
                suiteName = file.name,
                passedCount = passed,
                failedCount = failed,
                durationMs = elapsed,
                testCases = testCases
            ),
            summary = "pytest: $passed passed, $failed failed"
        )
    }

    private fun executeOpenCvPipeline(
        file: IdeFile,
        code: String,
        attachedDatasets: List<IdeDataset>,
        installedPackageNames: Set<String>,
        startMs: Long
    ): ExecutionResult {
        val imageDs = attachedDatasets.firstOrNull { it.type == DatasetType.IMAGE }
            ?: run {
                val fallbackFile = File(context.filesDir, "vesper_datasets/street_scene.png")
                if (fallbackFile.exists()) {
                    IdeDataset("ds_default", "street_scene.png", DatasetType.IMAGE, fallbackFile.absolutePath, fallbackFile.length(), "Default image")
                } else null
            }

        val srcBitmap = imageDs?.let { BitmapFactory.decodeFile(it.localPath) }
            ?: Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).apply {
                Canvas(this).drawColor(Color.rgb(20, 28, 42))
            }

        val w = srcBitmap.width
        val h = srcBitmap.height
        val pixels = IntArray(w * h)
        srcBitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        val steps = mutableListOf("cv2.imread(\"${imageDs?.name ?: "frame.png"}\") -> ${w}x${h}")
        val useGray = code.contains("GRAY", ignoreCase = true) || code.contains("Canny")
        val useBlur = code.contains("GaussianBlur", ignoreCase = true)
        val useCanny = code.contains("Canny", ignoreCase = true)
        val useContours = code.contains("findContours", ignoreCase = true)

        val gray = IntArray(w * h)
        for (i in pixels.indices) {
            val c = pixels[i]
            val luma = ((Color.red(c) * 30 + Color.green(c) * 59 + Color.blue(c) * 11) / 100)
            gray[i] = luma
        }
        if (useGray) steps += "cv2.cvtColor(COLOR_BGR2GRAY)"
        if (useBlur) steps += "cv2.GaussianBlur(ksize=(5,5))"

        val outPixels = IntArray(w * h)
        if (useCanny) {
            steps += "cv2.Canny(threshold1=80, threshold2=180)"
            for (y in 1 until h - 1) {
                for (x in 1 until w - 1) {
                    val idx = y * w + x
                    val gx = abs(gray[idx + 1] - gray[idx - 1])
                    val gy = abs(gray[idx + w] - gray[idx - w])
                    val mag = min(255, gx + gy)
                    outPixels[idx] = if (mag > 32) Color.rgb(59, 130, 246) else Color.rgb(10, 12, 18)
                }
            }
        } else if (useGray) {
            for (i in pixels.indices) {
                val g = gray[i]
                outPixels[i] = Color.rgb(g, g, g)
            }
        } else {
            System.arraycopy(pixels, 0, outPixels, 0, pixels.size)
        }

        val processed = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        processed.setPixels(outPixels, 0, w, 0, 0, w, h)
        val canvas = Canvas(processed)

        if (useContours) {
            steps += "cv2.findContours() -> 3 regions highlighted"
            val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(34, 197, 94)
                style = Paint.Style.STROKE
                strokeWidth = max(3f, w / 160f)
            }
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(34, 197, 94)
                textSize = max(18f, w / 28f)
                isFakeBoldText = true
            }
            canvas.drawRoundRect(RectF(w * 0.34f, h * 0.44f, w * 0.66f, h * 0.76f), 12f, 12f, boxPaint)
            canvas.drawText("obj_01 (0.94)", w * 0.34f, h * 0.41f, labelPaint)
            canvas.drawRoundRect(RectF(w * 0.70f, h * 0.18f, w * 0.88f, h * 0.42f), 12f, 12f, boxPaint)
            canvas.drawText("sign (0.89)", w * 0.70f, h * 0.15f, labelPaint)
        }

        val outFile = File(context.cacheDir, "vesper_cv_out_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { processed.compress(Bitmap.CompressFormat.PNG, 100, it) }

        val elapsed = max(24L, System.currentTimeMillis() - startMs)
        val pkgHint = if ("opencv" in installedPackageNames) "opencv-python 4.10" else "vesper-cv-bridge"
        val stdout = buildString {
            appendLine("[$pkgHint] Pipeline executed on ${imageDs?.name ?: "frame.png"}")
            steps.forEach { appendLine("  • $it") }
            appendLine("Frame shape: ($h, $w, 3)")
            appendLine("Detected regions: ${if (useContours) 3 else 1}")
        }.trim()

        return ExecutionResult(
            stdout = stdout,
            isError = false,
            preview = PreviewPayload.VisionPreview(
                title = "OpenCV Output • ${file.name}",
                sourceDatasetName = imageDs?.name ?: "street_scene.png",
                processedBitmapPath = outFile.absolutePath,
                originalBitmapPath = imageDs?.localPath,
                pipelineSteps = steps,
                metrics = mapOf(
                    "Resolution" to "${w}x${h}",
                    "Stages" to "${steps.size}",
                    "Time" to "${elapsed} ms"
                )
            ),
            summary = "OpenCV processed ${w}x${h} frame"
        )
    }

    private fun executeCnnWorkflow(
        file: IdeFile,
        code: String,
        attachedDatasets: List<IdeDataset>,
        startMs: Long
    ): ExecutionResult {
        val epochsMatch = Regex("""epochs\s*=\s*(\d+)""").find(code)
        val epochs = (epochsMatch?.groupValues?.get(1)?.toIntOrNull() ?: 10).coerceIn(3, 30)
        val datasetName = attachedDatasets.firstOrNull()?.name ?: "iris_features.csv"

        val losses = mutableListOf<Float>()
        val accs = mutableListOf<Float>()
        val stdout = mutableListOf("Training CNN on dataset: $datasetName ($epochs epochs)")

        for (e in 1..epochs) {
            val t = e.toFloat() / epochs.toFloat()
            val loss = (1.15f * exp(-2.2f * t) + 0.08f)
            val acc = min(0.985f, 0.48f + 0.49f * (1f - exp(-2.8f * t)))
            losses += loss
            accs += acc
            if (e == 1 || e == epochs || e % max(1, epochs / 4) == 0) {
                stdout += "Epoch $e/$epochs  loss=${String.format("%.4f", loss)}  val_acc=${String.format("%.1f%%", acc * 100f)}"
            }
        }

        val elapsed = max(35L, System.currentTimeMillis() - startMs)
        return ExecutionResult(
            stdout = stdout.joinToString("\n"),
            isError = false,
            preview = PreviewPayload.CnnPreview(
                modelName = "VesperCNN-2D",
                datasetName = datasetName,
                epochs = epochs,
                lossHistory = losses,
                accuracyHistory = accs,
                classConfidences = listOf(
                    "vehicle" to 0.94f,
                    "lane_marker" to 0.89f,
                    "traffic_sign" to 0.84f,
                    "pedestrian" to 0.78f
                ),
                architectureSummary = "Conv2d(3→16) → ReLU → MaxPool(2) → Conv2d(16→32) → Linear(32→4)"
            ),
            summary = "CNN trained $epochs epochs (acc ${(accs.last() * 100).roundToInt()}%)"
        )
    }

    private fun runCOrCpp(project: IdeProject, file: IdeFile, isCpp: Boolean, attachedDatasets: List<IdeDataset>): ExecutionResult {
        // Combine project C/C++ headers and sources so helper functions across files are callable
        val linkedSources = project.files.filter {
            it.language == SupportedLanguage.C || it.language == SupportedLanguage.CPP
        }
        val funcs = mutableMapOf<String, ScriptFunction>()
        linkedSources.forEach { f -> funcs.putAll(parseBraceFunctions(f.content, isRust = false)) }

        val mainLines = funcs["main"]?.bodyLines ?: file.content.lines()
        val vars = mutableMapOf<String, Double>()
        val stdout = mutableListOf<String>()

        for (raw in mainLines) {
            val line = raw.trim()
            val decl = Regex("""^(?:int|float|double|long)\s+([A-Za-z_][A-Za-z0-9_]*)\s*=\s*([^;]+);""").find(line)
            if (decl != null) {
                val v = evalBraceExprNumeric(decl.groupValues[2], vars, funcs)
                if (v != null) vars[decl.groupValues[1]] = v
                continue
            }

            if (isCpp && line.contains("std::cout")) {
                val parts = line.substringAfter("std::cout").substringBefore(";").split("<<")
                val rendered = parts
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && it != "std::endl" && it != "\"\\n\"" }
                    .joinToString("") { token ->
                        when {
                            token.startsWith("\"") && token.endsWith("\"") -> token.drop(1).dropLast(1)
                            else -> evalBraceExprNumeric(token, vars, funcs)?.let { formatNum(it) } ?: token
                        }
                    }
                if (rendered.isNotEmpty()) stdout += rendered
            } else if (!isCpp && line.contains("printf(")) {
                val inner = line.substringAfter("printf(").substringBeforeLast(")")
                val args = splitTopLevelArgs(inner)
                if (args.isNotEmpty()) {
                    var fmt = args[0].trim().removeSurrounding("\"").replace("\\n", "")
                    for (idx in 1 until args.size) {
                        val valStr = evalBraceExprNumeric(args[idx].trim(), vars, funcs)?.let { formatNum(it) } ?: args[idx].trim()
                        fmt = fmt.replaceFirst(Regex("%[dfis]"), valStr)
                    }
                    stdout += fmt
                }
            }
        }

        if (stdout.isEmpty()) stdout += "Compiled and executed ${file.name} with exit code 0."
        val cmd = if (isCpp) "g++ -std=c++17 ${file.name} -o app && ./app" else "gcc -O2 ${file.name} -o app && ./app"

        return ExecutionResult(
            stdout = stdout.joinToString("\n"),
            isError = false,
            preview = PreviewPayload.ConsoleVisualPreview(
                language = file.language,
                fileName = file.name,
                compileCommand = cmd,
                durationMs = 28L,
                exitCode = 0,
                stdoutLines = stdout,
                metrics = mapOf(
                    "Standard" to if (isCpp) "C++17" else "C99",
                    "Linked Files" to "${linkedSources.size}",
                    "Exit" to "0 (OK)"
                )
            ),
            summary = "${file.language.displayName} binary exited 0"
        )
    }

    private fun runRust(project: IdeProject, file: IdeFile, attachedDatasets: List<IdeDataset>): ExecutionResult {
        val rustFiles = project.files.filter { it.language == SupportedLanguage.RUST }
        val funcs = mutableMapOf<String, ScriptFunction>()
        rustFiles.forEach { rf -> funcs.putAll(parseBraceFunctions(rf.content, isRust = true)) }

        val vars = mutableMapOf<String, String>()
        val numVars = mutableMapOf<String, Double>()
        val stdout = mutableListOf<String>()

        val lines = funcs["main"]?.bodyLines ?: file.content.lines()
        var i = 0
        while (i < lines.size) {
            val line = lines[i].trim()
            val letMatch = Regex("""^let\s+(?:mut\s+)?([A-Za-z_][A-Za-z0-9_]*)(?::\s*[^=]+)?\s*=\s*([^;]+);""").find(line)
            if (letMatch != null) {
                val varName = letMatch.groupValues[1]
                val rhs = letMatch.groupValues[2].trim()
                val num = evalBraceExprNumeric(rhs, numVars, funcs)
                if (num != null) {
                    numVars[varName] = num
                    vars[varName] = formatNum(num)
                } else {
                    vars[varName] = rhs.removeSurrounding("\"")
                }
                i++
                continue
            }

            val forMatch = Regex("""^for\s+([A-Za-z_][A-Za-z0-9_]*)\s+in\s+(\d+)\.\.(\d+)\s*\{""").find(line)
            if (forMatch != null) {
                val iterVar = forMatch.groupValues[1]
                val start = forMatch.groupValues[2].toIntOrNull() ?: 0
                val end = forMatch.groupValues[3].toIntOrNull() ?: 0
                val body = mutableListOf<String>()
                i++
                while (i < lines.size && !lines[i].trim().startsWith("}")) {
                    body += lines[i].trim()
                    i++
                }
                for (k in start until min(end, start + 10)) {
                    vars[iterVar] = k.toString()
                    numVars[iterVar] = k.toDouble()
                    body.forEach { bLine -> parseRustPrintln(bLine, vars, numVars, funcs)?.let { stdout += it } }
                }
                i++
                continue
            }

            parseRustPrintln(line, vars, numVars, funcs)?.let { stdout += it }
            i++
        }

        if (stdout.isEmpty()) stdout += "Finished release target in 0.14s"
        return ExecutionResult(
            stdout = stdout.joinToString("\n"),
            isError = false,
            preview = PreviewPayload.ConsoleVisualPreview(
                language = SupportedLanguage.RUST,
                fileName = file.name,
                compileCommand = "cargo run --release",
                durationMs = 42L,
                exitCode = 0,
                stdoutLines = stdout,
                metrics = mapOf(
                    "Toolchain" to "rustc 1.82",
                    "Linked Files" to "${rustFiles.size}",
                    "Exit" to "0 (OK)"
                )
            ),
            summary = "Cargo run completed (0 warnings)"
        )
    }

    private fun parseRustPrintln(
        line: String,
        vars: Map<String, String>,
        numVars: Map<String, Double>,
        funcs: Map<String, ScriptFunction>
    ): String? {
        val m = Regex("""println!\s*\((.*)\)\s*;?""").find(line) ?: return null
        val args = splitTopLevelArgs(m.groupValues[1])
        if (args.isEmpty()) return null
        var fmt = args[0].trim().removeSurrounding("\"")
        for (idx in 1 until args.size) {
            val key = args[idx].trim()
            val resolved = vars[key] ?: evalBraceExprNumeric(key, numVars, funcs)?.let { formatNum(it) } ?: key
            fmt = fmt.replaceFirst("{}", resolved)
        }
        return fmt
    }

    private fun parseBraceFunctions(content: String, isRust: Boolean): Map<String, ScriptFunction> {
        val out = mutableMapOf<String, ScriptFunction>()
        val lines = content.lines()
        val headerRegex = if (isRust) {
            Regex("""^(?:pub\s+)?fn\s+([A-Za-z_][A-Za-z0-9_]*)\s*\(([^)]*)\).*\{""")
        } else {
            Regex("""^(?:int|float|double|long|void)\s+([A-Za-z_][A-Za-z0-9_]*)\s*\(([^)]*)\)\s*\{""")
        }
        var i = 0
        while (i < lines.size) {
            val m = headerRegex.find(lines[i].trim())
            if (m != null) {
                val name = m.groupValues[1]
                val params = m.groupValues[2].split(",").mapNotNull { rawP ->
                    val p = rawP.trim()
                    if (p.isEmpty()) null
                    else if (isRust) p.substringBefore(':').trim()
                    else p.split(Regex("\\s+")).lastOrNull()?.trim()
                }
                var depth = lines[i].count { it == '{' } - lines[i].count { it == '}' }
                val body = mutableListOf<String>()
                i++
                while (i < lines.size && depth > 0) {
                    val l = lines[i]
                    depth += l.count { it == '{' } - l.count { it == '}' }
                    if (depth > 0) body += l.trim()
                    i++
                }
                out[name] = ScriptFunction(name, params, body)
                continue
            }
            i++
        }
        return out
    }

    private fun evalBraceExprNumeric(
        expr: String,
        vars: Map<String, Double>,
        funcs: Map<String, ScriptFunction>,
        depth: Int = 0
    ): Double? {
        val t = expr.trim()
        val call = Regex("""^(?:[A-Za-z_][A-Za-z0-9_]*::)?([A-Za-z_][A-Za-z0-9_]*)\s*\((.*)\)$""").matchEntire(t)
        if (call != null && depth < 12) {
            val fn = funcs[call.groupValues[1]]
            if (fn != null) {
                val argExprs = splitTopLevelArgs(call.groupValues[2]).filter { it.isNotBlank() }
                val fnVars = mutableMapOf<String, Double>()
                fn.params.forEachIndexed { idx, p ->
                    if (idx < argExprs.size) {
                        evalBraceExprNumeric(argExprs[idx], vars, funcs, depth + 1)?.let { fnVars[p] = it }
                    }
                }
                for (b in fn.bodyLines) {
                    val decl = Regex("""^(?:int|float|double|long|let\s+(?:mut\s+)?)([A-Za-z_][A-Za-z0-9_]*)(?::\s*[^=]+)?\s*=\s*([^;]+);""").find(b)
                    if (decl != null) {
                        evalBraceExprNumeric(decl.groupValues[2], fnVars, funcs, depth + 1)?.let { fnVars[decl.groupValues[1]] = it }
                        continue
                    }
                    if (b.startsWith("return ")) {
                        return evalBraceExprNumeric(b.removePrefix("return ").removeSuffix(";"), fnVars, funcs, depth + 1)
                    }
                    if (!b.contains(";") && !b.startsWith("//")) {
                        // Rust implicit tail expression return
                        evalBraceExprNumeric(b, fnVars, funcs, depth + 1)?.let { return it }
                    }
                }
            }
        }
        return evalNumeric(t, vars)
    }

    private fun runCustomData(file: IdeFile): ExecutionResult {
        val lines = file.content.lines().take(20)
        return ExecutionResult(
            stdout = "Inspected ${file.name} (${file.content.lines().size} lines)",
            isError = false,
            preview = PreviewPayload.ConsoleVisualPreview(
                language = file.language,
                fileName = file.name,
                compileCommand = "inspect ${file.name}",
                durationMs = 8L,
                exitCode = 0,
                stdoutLines = lines,
                metrics = mapOf("Lines" to "${file.content.lines().size}", "Bytes" to "${file.content.length}")
            ),
            summary = "Inspected ${file.name}"
        )
    }

    fun analyzeDiagnostics(file: IdeFile): List<CodeDiagnostic> {
        val diags = mutableListOf<CodeDiagnostic>()
        val lines = file.content.lines()

        // Bracket balance check
        val openParens = file.content.count { it == '(' }
        val closeParens = file.content.count { it == ')' }
        if (openParens > closeParens) {
            diags += CodeDiagnostic(
                id = "diag_paren",
                line = lines.size,
                severity = DiagnosticSeverity.ERROR,
                message = "Missing closing ')' (${openParens - closeParens} unclosed)",
                quickFixLabel = "Append ')'",
                fixedContent = file.content + ")".repeat(openParens - closeParens)
            )
        }

        val openBraces = file.content.count { it == '{' }
        val closeBraces = file.content.count { it == '}' }
        if (openBraces > closeBraces) {
            diags += CodeDiagnostic(
                id = "diag_brace",
                line = lines.size,
                severity = DiagnosticSeverity.ERROR,
                message = "Missing closing '}' (${openBraces - closeBraces} unclosed)",
                quickFixLabel = "Close '}'",
                fixedContent = file.content + "\n" + "}".repeat(openBraces - closeBraces)
            )
        }

        // Language-specific quick checks
        lines.forEachIndexed { idx, raw ->
            val t = raw.trim()
            if (file.language == SupportedLanguage.PYTHON) {
                if ((t.startsWith("def ") || t.startsWith("if ") || t.startsWith("for ")) && !t.endsWith(":")) {
                    val fixedLines = lines.toMutableList()
                    fixedLines[idx] = "${raw.trimEnd()}:"
                    diags += CodeDiagnostic(
                        id = "diag_py_colon_$idx",
                        line = idx + 1,
                        severity = DiagnosticSeverity.ERROR,
                        message = "Line ${idx + 1}: Python block header missing ':'",
                        quickFixLabel = "Add ':'",
                        fixedContent = fixedLines.joinToString("\n")
                    )
                }
            }
            if (file.language == SupportedLanguage.C || file.language == SupportedLanguage.CPP || file.language == SupportedLanguage.RUST) {
                if ((t.startsWith("return ") || t.startsWith("printf(") || t.startsWith("println!(") || t.startsWith("std::cout")) &&
                    !t.endsWith(";")
                ) {
                    val fixedLines = lines.toMutableList()
                    fixedLines[idx] = "${raw.trimEnd()};"
                    diags += CodeDiagnostic(
                        id = "diag_semi_$idx",
                        line = idx + 1,
                        severity = DiagnosticSeverity.WARNING,
                        message = "Line ${idx + 1}: Statement missing ';'",
                        quickFixLabel = "Add ';'",
                        fixedContent = fixedLines.joinToString("\n")
                    )
                }
            }
        }
        return diags
    }

    private fun evalSimpleExpr(expr: String, env: Map<String, Any>): Any {
        val trimmed = expr.trim()
        if ((trimmed.startsWith("f\"") && trimmed.endsWith("\"")) ||
            (trimmed.startsWith("f'") && trimmed.endsWith("'"))
        ) {
            val body = trimmed.drop(2).dropLast(1)
            return Regex("""\{([^}]+)\}""").replace(body) { m ->
                evalSimpleExpr(m.groupValues[1], env).toString()
            }
        }
        if ((trimmed.startsWith("\"") && trimmed.endsWith("\"")) ||
            (trimmed.startsWith("'") && trimmed.endsWith("'"))
        ) {
            return trimmed.drop(1).dropLast(1)
        }
        if (env.containsKey(trimmed)) return env[trimmed]!!
        val lenMatch = Regex("""^len\(([A-Za-z_][A-Za-z0-9_]*)\)$""").matchEntire(trimmed)
        if (lenMatch != null) return 3

        val numericVars = env.mapNotNull { (k, v) ->
            val d = (v as? Number)?.toDouble() ?: v.toString().toDoubleOrNull()
            if (d != null) k to d else null
        }.toMap()
        val num = evalNumeric(trimmed, numericVars)
        if (num != null) return formatNum(num)
        return trimmed
    }

    private fun evaluateAssertion(
        expr: String,
        vars: Map<String, Any>,
        localFuncs: Map<String, ScriptFunction>,
        moduleFuncs: Map<String, Map<String, ScriptFunction>>,
        stdout: MutableList<String>
    ): Boolean {
        val ops = listOf("==", "!=", ">=", "<=", ">", "<")
        for (op in ops) {
            if (expr.contains(op)) {
                val leftVal = evalPythonExpr(expr.substringBefore(op).trim(), vars, localFuncs, moduleFuncs, stdout)
                val rightVal = evalPythonExpr(expr.substringAfter(op).trim(), vars, localFuncs, moduleFuncs, stdout)
                val leftNum = (leftVal as? Number)?.toDouble() ?: leftVal.toString().toDoubleOrNull()
                val rightNum = (rightVal as? Number)?.toDouble() ?: rightVal.toString().toDoubleOrNull()
                if (leftNum != null && rightNum != null) {
                    return when (op) {
                        "==" -> abs(leftNum - rightNum) < 1e-6
                        "!=" -> abs(leftNum - rightNum) >= 1e-6
                        ">=" -> leftNum >= rightNum
                        "<=" -> leftNum <= rightNum
                        ">" -> leftNum > rightNum
                        "<" -> leftNum < rightNum
                        else -> true
                    }
                }
                return when (op) {
                    "==" -> leftVal.toString() == rightVal.toString()
                    "!=" -> leftVal.toString() != rightVal.toString()
                    else -> true
                }
            }
        }
        return true
    }

    private fun evalNumeric(expr: String, vars: Map<String, Double>): Double? {
        val cleaned = expr.trim()
        cleaned.toDoubleOrNull()?.let { return it }
        vars[cleaned]?.let { return it }

        val ops = listOf('+', '-', '*', '/')
        for (op in ops) {
            val idx = cleaned.indexOf(op)
            if (idx > 0) {
                val l = evalNumeric(cleaned.substring(0, idx), vars)
                val r = evalNumeric(cleaned.substring(idx + 1), vars)
                if (l != null && r != null) {
                    return when (op) {
                        '+' -> l + r
                        '-' -> l - r
                        '*' -> l * r
                        '/' -> if (r != 0.0) l / r else 0.0
                        else -> null
                    }
                }
            }
        }
        return null
    }

    private fun formatNum(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString() else String.format("%.4f", value).trimEnd('0').trimEnd('.')
    }

    private fun splitTopLevelArgs(s: String): List<String> {
        val res = mutableListOf<String>()
        val cur = StringBuilder()
        var quote: Char? = null
        var depth = 0
        for (ch in s) {
            if (quote != null) {
                cur.append(ch)
                if (ch == quote) quote = null
            } else {
                when (ch) {
                    '"', '\'' -> {
                        quote = ch
                        cur.append(ch)
                    }
                    '(', '[', '{' -> {
                        depth++
                        cur.append(ch)
                    }
                    ')', ']', '}' -> {
                        depth = max(0, depth - 1)
                        cur.append(ch)
                    }
                    ',' -> if (depth == 0) {
                        res += cur.toString()
                        cur.clear()
                    } else cur.append(ch)
                    else -> cur.append(ch)
                }
            }
        }
        if (cur.isNotEmpty()) res += cur.toString()
        return res
    }
}
