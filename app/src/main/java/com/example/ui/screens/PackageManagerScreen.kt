package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.PackageCatalog
import com.example.model.IdePackage
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperBlue
import com.example.ui.theme.VesperBlueBright
import com.example.ui.theme.VesperBlueContainer
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCrimson
import com.example.ui.theme.VesperEmerald
import com.example.ui.theme.VesperEmeraldContainer
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperSurfaceCard
import com.example.ui.theme.VesperSurfaceElevated
import com.example.ui.theme.VesperTextMuted
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary

private enum class PackageTab {
    INSTALLED,
    DISCOVER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageManagerScreen(
    packages: List<IdePackage>,
    searchQuery: String,
    installingIds: Set<String>,
    inspectedPackage: IdePackage?,
    isWideScreen: Boolean,
    onSearchChange: (String) -> Unit,
    onInstall: (IdePackage) -> Unit,
    onUninstall: (IdePackage) -> Unit,
    onInspect: (IdePackage?) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(PackageTab.INSTALLED) }
    val uriHandler = LocalUriHandler.current

    val installedPackages = remember(packages, searchQuery) {
        val base = packages.filter { it.isInstalled }
        if (searchQuery.isBlank()) base else base.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.displayTitle.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
        }
    }

    val discoverPackages = remember(packages, searchQuery) {
        PackageCatalog.searchDiscoverable(searchQuery, packages)
    }

    val displayedList = if (activeTab == PackageTab.INSTALLED) installedPackages else discoverPackages

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Codex-inspired header with + Add/Discover shortcut
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Smart Package Manager",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VesperTextPrimary
                )
                Text(
                    text = "Strict separation between Installed & Discover/Search",
                    style = MaterialTheme.typography.bodySmall,
                    color = VesperTextSecondary
                )
            }

            Surface(
                onClick = { activeTab = PackageTab.DISCOVER },
                shape = RoundedCornerShape(999.dp),
                color = VesperBlue,
                modifier = Modifier.testTag("smart_add_package_button")
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add package", tint = Color.White, modifier = Modifier.size(18.dp))
                    Text("Discover", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }

        // Strict Separation Tab Switcher: Installed | Discover / Search
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabPill(
                label = "Installed (${packages.count { it.isInstalled }})",
                selected = activeTab == PackageTab.INSTALLED,
                onClick = { activeTab = PackageTab.INSTALLED },
                modifier = Modifier.weight(1f).testTag("packages_tab_installed")
            )
            TabPill(
                label = "Discover / Search",
                selected = activeTab == PackageTab.DISCOVER,
                onClick = { activeTab = PackageTab.DISCOVER },
                modifier = Modifier.weight(1f).testTag("packages_tab_discover")
            )
        }

        // Codex Search Input + quick suggestions (rust, opencv, pytest, cnn)
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = VesperSurfaceElevated,
            border = BorderStroke(1.dp, VesperBorderBright),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = "Search packages", tint = VesperTextSecondary, modifier = Modifier.size(18.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = {
                        onSearchChange(it)
                        if (it.isNotBlank() && activeTab == PackageTab.INSTALLED &&
                            packages.none { p -> p.isInstalled && p.name.contains(it, ignoreCase = true) }
                        ) {
                            activeTab = PackageTab.DISCOVER
                        }
                    },
                    singleLine = true,
                    textStyle = TextStyle(color = VesperTextPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(VesperBlueBright),
                    decorationBox = { inner ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Try rust, opencv, pytest, cnn, or any package...",
                                color = VesperTextMuted,
                                fontSize = 13.sp
                            )
                        }
                        inner()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("package_search_input")
                )
            }
        }

        // Package cards grid (1 column on phone portrait, 2 columns on landscape/tablet like Codex reference!)
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isWideScreen) 2 else 1),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(displayedList, key = { it.id }) { pkg ->
                PackageCardItem(
                    pkg = pkg,
                    isInstalling = pkg.id in installingIds,
                    onInstall = { onInstall(pkg) },
                    onUninstall = { onUninstall(pkg) },
                    onInfo = { onInspect(pkg) },
                    onOpenOfficialUrl = {
                        runCatching { uriHandler.openUri(pkg.officialUrl) }
                    }
                )
            }
        }
    }

    // Info (i) Bottom Sheet with suitability, use case, official link & CLI command
    if (inspectedPackage != null) {
        ModalBottomSheet(
            onDismissRequest = { onInspect(null) },
            containerColor = VesperSurfaceElevated,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PackageLogoBadge(pkg = inspectedPackage, sizeDp = 48)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(inspectedPackage.displayTitle, style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary)
                        Text("${inspectedPackage.category} • ${inspectedPackage.ecosystem.label}", style = MaterialTheme.typography.bodySmall, color = VesperBlueGlow)
                    }
                    IconButton(onClick = { runCatching { uriHandler.openUri(inspectedPackage.officialUrl) } }) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Official website", tint = VesperBlueGlow)
                    }
                }

                InfoSectionBlock("Use Case", inspectedPackage.shortUseCase)
                InfoSectionBlock("Suitability & Recommendation", inspectedPackage.suitabilityInfo)
                InfoSectionBlock("CLI Install Command", inspectedPackage.installCommand, mono = true)
                InfoSectionBlock("Sample Code", inspectedPackage.sampleSnippet, mono = true)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { runCatching { uriHandler.openUri(inspectedPackage.officialUrl) } },
                        shape = RoundedCornerShape(999.dp),
                        color = VesperSurfaceCard,
                        border = BorderStroke(1.dp, VesperBorderBright),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = VesperTextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Official Docs", color = VesperTextPrimary, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Surface(
                        onClick = {
                            if (inspectedPackage.isInstalled) onUninstall(inspectedPackage) else onInstall(inspectedPackage)
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = if (inspectedPackage.isInstalled) VesperSurfaceCard else VesperBlue,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (inspectedPackage.isInstalled) "Uninstall" else "Install Package",
                                color = if (inspectedPackage.isInstalled) VesperCrimson else Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun TabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) VesperBlueContainer else VesperSurface,
        border = BorderStroke(1.dp, if (selected) VesperBlueBright else VesperBorder),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) VesperBlueGlow else VesperTextSecondary,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun PackageCardItem(
    pkg: IdePackage,
    isInstalling: Boolean,
    onInstall: () -> Unit,
    onUninstall: () -> Unit,
    onInfo: () -> Unit,
    onOpenOfficialUrl: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, VesperBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pkg_card_${pkg.name}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PackageLogoBadge(pkg = pkg, sizeDp = 42)

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = pkg.displayTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = VesperTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = VesperSurfaceCard
                    ) {
                        Text(
                            text = pkg.category,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp,
                            color = VesperTextSecondary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            maxLines = 1
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = pkg.shortUseCase,
                    style = MaterialTheme.typography.bodySmall,
                    color = VesperTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Info (i), Official website link, and 1-click Install / Remove
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onInfo, modifier = Modifier.testTag("pkg_info_${pkg.name}")) {
                    Icon(Icons.Rounded.Info, contentDescription = "Suitability info for ${pkg.displayTitle}", tint = VesperTextSecondary, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onOpenOfficialUrl, modifier = Modifier.testTag("pkg_link_${pkg.name}")) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Official site for ${pkg.displayTitle}", tint = VesperTextSecondary, modifier = Modifier.size(18.dp))
                }

                if (isInstalling) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = VesperBlueBright)
                    }
                } else if (pkg.isInstalled) {
                    IconButton(onClick = onUninstall, modifier = Modifier.testTag("pkg_uninstall_${pkg.name}")) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Uninstall ${pkg.displayTitle}", tint = VesperTextSecondary, modifier = Modifier.size(19.dp))
                    }
                } else {
                    Surface(
                        onClick = onInstall,
                        shape = CircleShape,
                        color = VesperBlueContainer,
                        border = BorderStroke(1.dp, VesperBlueBright),
                        modifier = Modifier.testTag("pkg_install_${pkg.name}")
                    ) {
                        Box(
                            modifier = Modifier.minimumInteractiveComponentSize().size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = "Install ${pkg.displayTitle}", tint = VesperBlueGlow, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PackageLogoBadge(pkg: IdePackage, sizeDp: Int) {
    val accent = Color(pkg.accentHex)
    val fallback: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = pkg.badgeText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = accent,
                fontSize = (sizeDp * 0.34f).sp
            )
        }
    }

    if (pkg.iconUrl != null) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = VesperSurfaceCard,
            border = BorderStroke(1.dp, VesperBorder),
            modifier = Modifier.size(sizeDp.dp)
        ) {
            SubcomposeAsyncImage(
                model = pkg.iconUrl,
                contentDescription = "${pkg.displayTitle} icon",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(7.dp),
                loading = { fallback() },
                error = { fallback() }
            )
        }
    } else {
        fallback()
    }
}

@Composable
private fun InfoSectionBlock(
    title: String,
    body: String,
    mono: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, VesperBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = VesperBlueGlow)
            Text(
                text = body,
                fontFamily = if (mono) JetBrainsMonoFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                fontSize = if (mono) 12.sp else 13.sp,
                color = VesperTextPrimary
            )
        }
    }
}
