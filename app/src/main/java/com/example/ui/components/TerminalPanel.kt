package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Terminal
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TerminalEntry
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCrimson
import com.example.ui.theme.VesperEmerald
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperSurfaceCard
import com.example.ui.theme.VesperSurfaceElevated
import com.example.ui.theme.VesperTextMuted
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary

private val QuickCliCommands = listOf(
    "pip install opencv",
    "cargo run",
    "npm run build",
    "pytest",
    "datasets",
    "ls",
    "help"
)

@Composable
fun TerminalPanel(
    entries: List<TerminalEntry>,
    onRunCommand: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    var cmdInput by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, VesperBorder),
        modifier = modifier
            .fillMaxSize()
            .testTag("terminal_cmd_panel")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Terminal header + clear button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VesperSurfaceElevated)
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Terminal,
                        contentDescription = "Terminal",
                        tint = VesperEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Terminal / CMD",
                        style = MaterialTheme.typography.titleSmall,
                        color = VesperTextPrimary
                    )
                }

                IconButton(onClick = onClear, modifier = Modifier.testTag("terminal_clear_button")) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear terminal",
                        tint = VesperTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Quick CLI chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickCliCommands.forEach { cmd ->
                    Surface(
                        onClick = { onRunCommand(cmd) },
                        shape = RoundedCornerShape(999.dp),
                        color = VesperSurfaceCard,
                        border = BorderStroke(1.dp, VesperBorder)
                    ) {
                        Text(
                            text = cmd,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = VesperTextSecondary,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Log stream
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(entries, key = { it.id }) { entry ->
                    Column {
                        if (entry.command != null) {
                            Text(
                                text = "[${entry.timestamp}] $ ${entry.command}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = VesperBlueGlow
                            )
                        }
                        Text(
                            text = entry.output,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = when {
                                entry.isError -> VesperCrimson
                                entry.isSystem -> VesperEmerald
                                else -> VesperTextPrimary
                            }
                        )
                    }
                }
            }

            // Command prompt bar
            Surface(
                color = VesperSurfaceElevated,
                border = BorderStroke(1.dp, VesperBorderBright),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        color = VesperEmerald
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    BasicTextField(
                        value = cmdInput,
                        onValueChange = { cmdInput = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = VesperTextPrimary
                        ),
                        cursorBrush = SolidColor(VesperBlueBright),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (cmdInput.isNotBlank()) {
                                    onRunCommand(cmdInput)
                                    cmdInput = ""
                                }
                            }
                        ),
                        decorationBox = { inner ->
                            if (cmdInput.isEmpty()) {
                                Text(
                                    text = "pip install, cargo run, npm run build...",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = VesperTextMuted
                                )
                            }
                            inner()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("terminal_cmd_input")
                    )
                    IconButton(
                        onClick = {
                            if (cmdInput.isNotBlank()) {
                                onRunCommand(cmdInput)
                                cmdInput = ""
                            }
                        },
                        modifier = Modifier.testTag("terminal_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Execute command",
                            tint = VesperBlueBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
