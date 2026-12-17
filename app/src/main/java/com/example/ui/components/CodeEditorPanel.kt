package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CodeDiagnostic
import com.example.model.DiagnosticSeverity
import com.example.model.IdeFile
import com.example.model.IdeSettings
import com.example.model.SupportedLanguage
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperAmber
import com.example.ui.theme.VesperAmberContainer
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCrimson
import com.example.ui.theme.VesperCrimsonContainer
import com.example.ui.theme.VesperCyan
import com.example.ui.theme.VesperEmerald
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
import com.example.ui.theme.VesperViolet

private val QuickCodingKeys = listOf(
    "TAB" to "Tab",
    "{" to "{",
    "}" to "}",
    "(" to "(",
    ")" to ")",
    "[" to "[",
    "]" to "]",
    ";" to ";",
    ":" to ":",
    "=" to "=",
    "->" to "->",
    "=>" to "=>",
    "\"" to "\"",
    "#" to "#",
    "//" to "//",
    "FMT" to "Fmt"
)

private class CodeSyntaxVisualTransformation(
    private val language: SupportedLanguage,
    private val keywordColor: Color,
    private val stringColor: Color,
    private val numberColor: Color,
    private val commentColor: Color,
    private val symbolColor: Color
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            text = highlightCode(text.text),
            offsetMapping = OffsetMapping.Identity
        )
    }

    private fun highlightCode(source: String): AnnotatedString = buildAnnotatedString {
        append(source)
        if (source.isEmpty()) return@buildAnnotatedString

        // Numbers
        NUMBER_REGEX.findAll(source).forEach { match ->
            addStyle(SpanStyle(color = numberColor), match.range.first, match.range.last + 1)
        }

        // Keywords
        val keywords = when (language) {
            SupportedLanguage.PYTHON -> PYTHON_KEYWORDS
            SupportedLanguage.RUST -> RUST_KEYWORDS
            SupportedLanguage.C, SupportedLanguage.CPP -> C_KEYWORDS
            SupportedLanguage.JAVASCRIPT, SupportedLanguage.REACT_JSX, SupportedLanguage.REACT_TSX -> JS_KEYWORDS
            SupportedLanguage.CSS -> CSS_KEYWORDS
            else -> COMMON_KEYWORDS
        }
        WORD_REGEX.findAll(source).forEach { match ->
            if (match.value in keywords) {
                addStyle(SpanStyle(color = keywordColor, fontWeight = FontWeight.Medium), match.range.first, match.range.last + 1)
            }
        }

        // HTML / JSX tags & decorators / preprocessor
        if (language in setOf(SupportedLanguage.HTML, SupportedLanguage.REACT_JSX, SupportedLanguage.REACT_TSX)) {
            TAG_REGEX.findAll(source).forEach { match ->
                addStyle(SpanStyle(color = symbolColor, fontWeight = FontWeight.Medium), match.range.first, match.range.last + 1)
            }
        }
        DECORATOR_REGEX.findAll(source).forEach { match ->
            addStyle(SpanStyle(color = symbolColor), match.range.first, match.range.last + 1)
        }

        // Strings (overwrite inner keyword/number styling cleanly)
        STRING_REGEX.findAll(source).forEach { match ->
            addStyle(SpanStyle(color = stringColor), match.range.first, match.range.last + 1)
        }

        // Comments (highest visual precedence)
        val commentPattern = if (language == SupportedLanguage.PYTHON) PY_COMMENT_REGEX else C_COMMENT_REGEX
        commentPattern.findAll(source).forEach { match ->
            addStyle(
                SpanStyle(color = commentColor, fontStyle = FontStyle.Italic),
                match.range.first,
                match.range.last + 1
            )
        }
    }

    companion object {
        private val NUMBER_REGEX = Regex("\\b\\d+(?:\\.\\d+)?\\b")
        private val WORD_REGEX = Regex("\\b[A-Za-z_][A-Za-z0-9_]*\\b")
        private val TAG_REGEX = Regex("</?[A-Za-z][A-Za-z0-9._-]*")
        private val DECORATOR_REGEX = Regex("(?:@[A-Za-z_][A-Za-z0-9_]*|#include|#define|println!)")
        private val STRING_REGEX = Regex("\"(?:\\\\.|[^\"\\\\\\n])*\"|'(?:\\\\.|[^'\\\\\\n])*'|`[^`]*`")
        private val PY_COMMENT_REGEX = Regex("#[^\\n]*")
        private val C_COMMENT_REGEX = Regex("//[^\\n]*|/\\*[\\s\\S]*?\\*/|<!--[\\s\\S]*?-->")

        private val PYTHON_KEYWORDS = setOf(
            "def", "class", "import", "from", "as", "return", "if", "elif", "else",
            "for", "while", "in", "not", "and", "or", "True", "False", "None",
            "try", "except", "with", "assert", "yield", "lambda", "pass", "print"
        )
        private val RUST_KEYWORDS = setOf(
            "fn", "let", "mut", "pub", "struct", "enum", "impl", "trait", "use",
            "mod", "match", "if", "else", "for", "while", "loop", "return", "const",
            "true", "false", "Some", "None", "Ok", "Err", "String", "Vec"
        )
        private val C_KEYWORDS = setOf(
            "int", "float", "double", "char", "void", "bool", "long", "unsigned",
            "const", "struct", "class", "namespace", "using", "return", "if", "else",
            "for", "while", "switch", "case", "break", "auto", "std", "cout", "printf",
            "true", "false", "nullptr"
        )
        private val JS_KEYWORDS = setOf(
            "const", "let", "var", "function", "return", "import", "export", "default",
            "from", "if", "else", "for", "while", "async", "await", "try", "catch",
            "true", "false", "null", "undefined", "class", "extends", "new", "useState", "useEffect"
        )
        private val CSS_KEYWORDS = setOf(
            "display", "flex", "grid", "color", "background", "border", "padding",
            "margin", "font", "width", "height", "position", "gap", "align", "justify"
        )
        private val COMMON_KEYWORDS = PYTHON_KEYWORDS + JS_KEYWORDS + C_KEYWORDS
    }
}

@Composable
fun CodeEditorPanel(
    files: List<IdeFile>,
    activeFile: IdeFile?,
    diagnostics: List<CodeDiagnostic>,
    settings: IdeSettings,
    canUndo: Boolean,
    onSelectFile: (String) -> Unit,
    onAddFileClick: () -> Unit,
    onDeleteFile: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onQuickKey: (String) -> Unit,
    onUndo: () -> Unit,
    onApplyQuickFix: (CodeDiagnostic) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLang = activeFile?.language ?: SupportedLanguage.PYTHON
    val syntaxTransform = remember(activeLang, VesperTextMuted) {
        CodeSyntaxVisualTransformation(
            language = activeLang,
            keywordColor = VesperViolet,
            stringColor = VesperEmerald,
            numberColor = VesperAmber,
            commentColor = VesperTextMuted,
            symbolColor = VesperCyan
        )
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, VesperBorderBright),
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Desktop-proportioned file tab bar with active accent underline
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(VesperSidebarBg)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    files.forEach { file ->
                        val selected = file.id == activeFile?.id
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectFile(file.id) }
                                    .testTag("file_tab_${file.name}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) VesperSurfaceCard else Color.Transparent,
                                    border = if (selected) BorderStroke(1.dp, VesperBorderBright) else null
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.padding(
                                                start = 9.dp,
                                                end = if (files.size > 1) 7.dp else 9.dp,
                                                top = 5.dp,
                                                bottom = 4.dp
                                            ),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(file.language.badgeColor)
                                            )
                                            Text(
                                                text = file.name,
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (selected) VesperTextPrimary else VesperTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (file.isModified) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(VesperIndigoGlow)
                                                )
                                            }
                                        }
                                        if (selected) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(2.dp)
                                                    .background(VesperIndigoGlow)
                                            )
                                        }
                                    }
                                }
                            }
                            if (files.size > 1) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable { onDeleteFile(file.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close ${file.name}",
                                        tint = VesperTextMuted,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onAddFileClick,
                    modifier = Modifier.testTag("add_file_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New file",
                        tint = VesperTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = VesperBorder)

            // Diagnostics quick-fix strip
            if (diagnostics.isNotEmpty()) {
                val topDiag = diagnostics.first()
                val isErr = topDiag.severity == DiagnosticSeverity.ERROR
                Surface(
                    color = if (isErr) VesperCrimsonContainer else VesperAmberContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, (if (isErr) VesperCrimson else VesperAmber).copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Diagnostic",
                            tint = if (isErr) VesperCrimson else VesperAmber,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (diagnostics.size > 1) "${topDiag.message} (+${diagnostics.size - 1})" else topDiag.message,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = VesperTextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (topDiag.quickFixLabel != null) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onApplyQuickFix(topDiag) }
                                    .testTag("quick_fix_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = VesperPrimaryBtnBg
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = "Fix", tint = VesperPrimaryBtnFg, modifier = Modifier.size(12.dp))
                                        Text(topDiag.quickFixLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VesperPrimaryBtnFg)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Customizable line-numbered syntax-highlighted monospace code editor
            val content = activeFile?.content.orEmpty()
            val lines = content.lines().ifEmpty { listOf("") }
            val verticalScroll = rememberScrollState()
            val horizontalScroll = rememberScrollState()
            val fontSize = settings.editorFontSizeSp.sp
            val lineHeight = (settings.editorFontSizeSp + 7).sp
            val gutterWidth = if (lines.size >= 100) 44.dp else 36.dp

            var fieldValue by remember(activeFile?.id) {
                mutableStateOf(TextFieldValue(text = content, selection = TextRange(0)))
            }
            LaunchedEffect(content) {
                if (fieldValue.text != content) {
                    val clampedSel = fieldValue.selection.start.coerceIn(0, content.length)
                    fieldValue = TextFieldValue(text = content, selection = TextRange(clampedSel))
                }
            }

            val cursorPos = fieldValue.selection.start.coerceIn(0, content.length)
            val beforeCursor = content.substring(0, cursorPos)
            val activeLineIndex = beforeCursor.count { it == '\n' }
            val activeCol = cursorPos - (beforeCursor.lastIndexOf('\n') + 1) + 1

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(verticalScroll)
            ) {
                if (settings.showLineNumbers) {
                    Column(
                        modifier = Modifier
                            .width(gutterWidth)
                            .background(VesperSidebarBg.copy(alpha = 0.55f))
                            .padding(top = 12.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        lines.forEachIndexed { index, _ ->
                            val isActiveLine = index == activeLineIndex
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isActiveLine) VesperIndigoPill.copy(alpha = 0.35f) else Color.Transparent)
                                    .padding(end = 8.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = (settings.editorFontSizeSp - 1).coerceAtLeast(10).sp,
                                    fontWeight = if (isActiveLine) FontWeight.Bold else FontWeight.Normal,
                                    lineHeight = lineHeight,
                                    color = if (isActiveLine) VesperIndigoGlow else VesperTextMuted,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }

                    VerticalDivider(thickness = 1.dp, color = VesperBorder, modifier = Modifier.fillMaxHeight())
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(if (settings.wordWrapEnabled) Modifier else Modifier.horizontalScroll(horizontalScroll))
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    BasicTextField(
                        value = fieldValue,
                        onValueChange = { updated ->
                            fieldValue = updated
                            if (updated.text != content) {
                                onContentChange(updated.text)
                            }
                        },
                        visualTransformation = syntaxTransform,
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            color = VesperTextPrimary
                        ),
                        cursorBrush = SolidColor(VesperBlueBright),
                        decorationBox = { inner ->
                            if (content.isEmpty()) {
                                Text(
                                    text = "// Start coding in ${activeLang.displayName}...",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = fontSize,
                                    lineHeight = lineHeight,
                                    color = VesperTextMuted
                                )
                            }
                            inner()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("code_editor_input")
                    )
                }
            }

            // Sleek IDE Status Footer
            HorizontalDivider(thickness = 1.dp, color = VesperBorder.copy(alpha = 0.7f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VesperSidebarBg.copy(alpha = 0.75f))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(activeLang.badgeColor))
                    Text(
                        text = "${activeLang.displayName} • Ln ${activeLineIndex + 1}, Col $activeCol",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = VesperTextSecondary
                    )
                }
                Text(
                    text = "${lines.size}L • ${settings.editorFontSizeSp}sp • ${if (activeFile?.isModified == true) "Modified" else "Saved"}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = if (activeFile?.isModified == true) VesperIndigoGlow else VesperTextMuted
                )
            }

            if (settings.showQuickKeysBar) {
                HorizontalDivider(thickness = 1.dp, color = VesperBorder)
                // Sleek compact Quick Coding Keys bar with full 48dp touch comfort
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(VesperSidebarBg)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onUndo,
                        enabled = canUndo,
                        modifier = Modifier.testTag("editor_undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Undo",
                            tint = if (canUndo) VesperTextPrimary else VesperTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    QuickCodingKeys.forEach { (token, label) ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(7.dp))
                                .clickable { onQuickKey(token) },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = VesperSurfaceElevated,
                                border = BorderStroke(1.dp, VesperBorder)
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = VesperTextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
