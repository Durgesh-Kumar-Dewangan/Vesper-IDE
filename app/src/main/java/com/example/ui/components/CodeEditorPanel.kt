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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CodeDiagnostic
import com.example.model.DiagnosticSeverity
import com.example.model.IdeFile
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperAmber
import com.example.ui.theme.VesperAmberContainer
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperBlueContainer
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCrimson
import com.example.ui.theme.VesperCrimsonContainer
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperSurfaceCard
import com.example.ui.theme.VesperSurfaceElevated
import com.example.ui.theme.VesperTextMuted
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary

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

@Composable
fun CodeEditorPanel(
    files: List<IdeFile>,
    activeFile: IdeFile?,
    diagnostics: List<CodeDiagnostic>,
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
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, VesperBorder),
        modifier = modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // File tabs + Add (+) button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VesperSurfaceElevated)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    files.forEach { file ->
                        val selected = file.id == activeFile?.id
                        Surface(
                            onClick = { onSelectFile(file.id) },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) VesperSurfaceCard else VesperSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) VesperBlueBright.copy(alpha = 0.7f) else VesperBorder
                            ),
                            modifier = Modifier.testTag("file_tab_${file.name}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .padding(start = 12.dp, end = if (files.size > 1) 6.dp else 12.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(file.language.badgeColor)
                                )
                                Text(
                                    text = file.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) VesperTextPrimary else VesperTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (files.size > 1) {
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(20.dp)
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
                }

                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onAddFileClick,
                    modifier = Modifier.testTag("add_file_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New file or project",
                        tint = VesperTextPrimary
                    )
                }
            }

            // Inline Diagnostics & 1-Tap Quick-Fix banner
            if (diagnostics.isNotEmpty()) {
                val topDiag = diagnostics.first()
                val isErr = topDiag.severity == DiagnosticSeverity.ERROR
                Surface(
                    color = if (isErr) VesperCrimsonContainer else VesperAmberContainer,
                    border = BorderStroke(1.dp, if (isErr) VesperCrimson.copy(alpha = 0.4f) else VesperAmber.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Diagnostic warning",
                            tint = if (isErr) VesperCrimson else VesperAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = topDiag.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = VesperTextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (topDiag.quickFixLabel != null) {
                            Surface(
                                onClick = { onApplyQuickFix(topDiag) },
                                shape = RoundedCornerShape(999.dp),
                                color = VesperBlueContainer,
                                border = BorderStroke(1.dp, VesperBlueBright),
                                modifier = Modifier.testTag("quick_fix_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoFixHigh,
                                        contentDescription = "Apply quick fix",
                                        tint = VesperBlueBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = topDiag.quickFixLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = VesperTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Line-numbered monospace code editor
            val content = activeFile?.content.orEmpty()
            val lines = content.lines().ifEmpty { listOf("") }
            val scrollState = rememberScrollState()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    // Line gutter
                    Column(
                        modifier = Modifier
                            .width(34.dp)
                            .padding(end = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        lines.forEachIndexed { index, _ ->
                            Text(
                                text = "${index + 1}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 20.sp,
                                color = VesperTextMuted,
                                textAlign = TextAlign.End
                            )
                        }
                    }

                    BasicTextField(
                        value = content,
                        onValueChange = onContentChange,
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = VesperTextPrimary
                        ),
                        cursorBrush = SolidColor(VesperBlueBright),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("code_editor_input")
                    )
                }
            }

            // Quick Coding Keys + Undo strip
            Surface(
                color = VesperSurfaceElevated,
                border = BorderStroke(1.dp, VesperBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onUndo,
                        enabled = canUndo,
                        modifier = Modifier.testTag("editor_undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Undo edit",
                            tint = if (canUndo) VesperTextPrimary else VesperTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    QuickCodingKeys.forEach { (token, label) ->
                        Surface(
                            onClick = { onQuickKey(token) },
                            shape = RoundedCornerShape(10.dp),
                            color = VesperSurfaceCard,
                            border = BorderStroke(1.dp, VesperBorderBright)
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .padding(horizontal = 11.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = VesperTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
