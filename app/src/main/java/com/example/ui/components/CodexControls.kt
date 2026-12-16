package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Dataset
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LayoutMode
import com.example.model.PrimarySection
import com.example.ui.theme.VesperBlue
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperBlueContainer
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperEmerald
import com.example.ui.theme.VesperEmeraldContainer
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperSurfaceCard
import com.example.ui.theme.VesperSurfaceElevated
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
        targetValue = if (checked) VesperBlueBright else VesperSurfaceCard,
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
            .width(42.dp)
            .height(24.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable { onCheckedChange(!checked) }
            .testTag(testTagName),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun VesperTopBar(
    projectName: String,
    worktreeLabel: String,
    isRunning: Boolean,
    isCompactWidth: Boolean,
    isPreviewOn: Boolean,
    isTerminalOn: Boolean,
    layoutMode: LayoutMode,
    onOpenDrawer: () -> Unit,
    onOpenConnectors: () -> Unit,
    onTogglePreview: (Boolean) -> Unit,
    onToggleTerminal: (Boolean) -> Unit,
    onCycleLayoutMode: () -> Unit,
    onRunClick: () -> Unit
) {
    Surface(
        color = VesperSurface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, VesperBorder),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Primary action header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Open projects drawer",
                            tint = VesperTextPrimary
                        )
                    }

                    Image(
                        painter = painterResource(id = R.drawable.vesper_icon),
                        contentDescription = "Vesper IDE icon",
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = projectName,
                            style = MaterialTheme.typography.titleSmall,
                            color = VesperTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = worktreeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = VesperTextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onOpenConnectors,
                        modifier = Modifier.testTag("connectors_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Workspace & Connectors",
                            tint = VesperTextSecondary
                        )
                    }

                    Surface(
                        onClick = onRunClick,
                        shape = RoundedCornerShape(999.dp),
                        color = VesperBlue,
                        modifier = Modifier.testTag("run_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .height(40.dp)
                                .padding(horizontal = if (isCompactWidth) 14.dp else 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isRunning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Run program",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = if (isRunning) "Running" else "Run",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Independent Output/Preview ON/OFF + Terminal/CMD ON/OFF + Multiview strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToggleChip(
                    label = "Output",
                    isOn = isPreviewOn,
                    activeColor = VesperBlueBright,
                    activeContainer = VesperBlueContainer,
                    onToggle = { onTogglePreview(!isPreviewOn) },
                    testTag = "toggle_output_preview"
                )
                ToggleChip(
                    label = "Terminal",
                    isOn = isTerminalOn,
                    activeColor = VesperEmerald,
                    activeContainer = VesperEmeraldContainer,
                    onToggle = { onToggleTerminal(!isTerminalOn) },
                    testTag = "toggle_terminal_cmd"
                )
                Surface(
                    onClick = onCycleLayoutMode,
                    shape = RoundedCornerShape(999.dp),
                    color = VesperSurfaceElevated,
                    border = BorderStroke(1.dp, VesperBorderBright),
                    modifier = Modifier.testTag("layout_mode_chip")
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewQuilt,
                            contentDescription = "Switch layout mode",
                            tint = VesperBlueGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = layoutMode.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = VesperTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleChip(
    label: String,
    isOn: Boolean,
    activeColor: Color,
    activeContainer: Color,
    onToggle: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(999.dp),
        color = if (isOn) activeContainer else VesperSurfaceElevated,
        border = BorderStroke(1.dp, if (isOn) activeColor.copy(alpha = 0.65f) else VesperBorder),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isOn) activeColor else VesperTextSecondary.copy(alpha = 0.4f))
            )
            Text(
                text = "$label: ${if (isOn) "ON" else "OFF"}",
                style = MaterialTheme.typography.labelMedium,
                color = if (isOn) VesperTextPrimary else VesperTextSecondary
            )
        }
    }
}

@Composable
fun VesperBottomNavBar(
    selected: PrimarySection,
    onSelect: (PrimarySection) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VesperSurface,
        border = BorderStroke(1.dp, VesperBorder),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PrimarySection.entries.forEach { section ->
                val active = section == selected
                val icon = when (section) {
                    PrimarySection.WORKSPACE -> Icons.Rounded.Code
                    PrimarySection.IMPORT -> Icons.Rounded.FileUpload
                    PrimarySection.PACKAGES -> Icons.Rounded.Extension
                    PrimarySection.DATASETS -> Icons.Rounded.Dataset
                }
                Surface(
                    onClick = { onSelect(section) },
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) VesperBlueContainer else Color.Transparent,
                    modifier = Modifier.testTag("nav_${section.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = section.label,
                            tint = if (active) VesperBlueGlow else VesperTextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                        if (active) {
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = VesperBlueGlow,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPillBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = VesperSurfaceElevated,
        border = BorderStroke(1.dp, VesperBorderBright),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = VesperTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss status",
                    tint = VesperTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
