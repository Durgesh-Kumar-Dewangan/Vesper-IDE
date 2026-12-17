package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.SubcomposeAsyncImage
import coil.decode.SvgDecoder
import com.example.data.PackageCatalog
import com.example.model.IdePackage
import com.example.model.PackageEcosystem
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCrimson
import com.example.ui.theme.VesperEmerald
import com.example.ui.theme.VesperIndigoBorder
import com.example.ui.theme.VesperIndigoGlow
import com.example.ui.theme.VesperIndigoPill
import com.example.ui.theme.VesperPrimaryBtnBg
import com.example.ui.theme.VesperPrimaryBtnFg
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperSurfaceCard
import com.example.ui.theme.VesperSurfaceElevated
import com.example.ui.theme.VesperTextMuted
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageManagerScreen(
    packages: List<IdePackage>,
    searchQuery: String,
    showInstalledOnly: Boolean,
    installingIds: Set<String>,
    inspectedPackage: IdePackage?,
    isWideScreen: Boolean,
    onSearchChange: (String) -> Unit,
    onToggleShowInstalled: (Boolean) -> Unit,
    onInstall: (IdePackage) -> Unit,
    onUninstall: (IdePackage) -> Unit,
    onInspect: (IdePackage?) -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    var selectedEcosystem by remember { mutableStateOf<PackageEcosystem?>(null) }
    var selectedCategoryGroup by remember { mutableStateOf("All") }
    var showEcosystemMenu by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }

    val basePool = remember(packages, searchQuery, showInstalledOnly) {
        if (showInstalledOnly) {
            val base = packages.filter { it.isInstalled }
            if (searchQuery.isBlank()) base else base.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.displayTitle.contains(searchQuery, ignoreCase = true) ||
                    it.category.contains(searchQuery, ignoreCase = true)
            }
        } else {
            PackageCatalog.searchDiscoverable(searchQuery, packages)
        }
    }

    val filteredPool = remember(basePool, selectedEcosystem, selectedCategoryGroup) {
        basePool.filter { pkg ->
            val ecoOk = selectedEcosystem == null || pkg.ecosystem == selectedEcosystem
            val catOk = when (selectedCategoryGroup) {
                "Vision & AI" -> pkg.category.contains("Vision", true) || pkg.category.contains("Learning", true) || pkg.category.contains("Data", true)
                "Systems" -> pkg.category.contains("Rust", true) || pkg.category.contains("Systems", true) || pkg.category.contains("Runtime", true)
                "Web & Test" -> pkg.category.contains("Frontend", true) || pkg.category.contains("CSS", true) || pkg.category.contains("Test", true) || pkg.category.contains("Build", true)
                else -> true
            }
            ecoOk && catOk
        }
    }

    val featuredIds = remember { setOf("pkg_opencv", "pkg_pytest", "pkg_rust", "pkg_cnn", "pkg_python", "pkg_react") }
    val featuredList = remember(filteredPool, showInstalledOnly) {
        if (showInstalledOnly) filteredPool else filteredPool.filter { it.id in featuredIds }
    }
    val codingList = remember(filteredPool, showInstalledOnly) {
        if (showInstalledOnly) emptyList() else filteredPool.filter { it.id !in featuredIds }
    }

    val auraColor = VesperIndigoGlow
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(auraColor.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.85f
                    )
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Codex editorial centered hero header
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Make Vesper work your way",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = VesperTextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (showInstalledOnly) {
                        "${packages.count { it.isInstalled }} active packages & toolchains in workspace"
                    } else {
                        "Runtimes, OpenCV vision, pytest suites, CNN models & smart search"
                    },
                    fontSize = 12.sp,
                    color = VesperTextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            // Search bar (full width on portrait, inline with filters on wide screen like Codex)
            val searchField: @Composable (Modifier) -> Unit = { m ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VesperSurfaceElevated,
                    border = BorderStroke(1.dp, if (searchQuery.isNotBlank()) VesperIndigoBorder else VesperBorderBright),
                    modifier = m
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = if (searchQuery.isNotBlank()) VesperIndigoGlow else VesperTextMuted, modifier = Modifier.size(16.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = {
                                onSearchChange(it)
                                if (it.isNotBlank() && showInstalledOnly &&
                                    packages.none { p -> p.isInstalled && p.name.contains(it, ignoreCase = true) }
                                ) {
                                    onToggleShowInstalled(false)
                                }
                            },
                            singleLine = true,
                            textStyle = TextStyle(color = VesperTextPrimary, fontSize = 13.sp),
                            cursorBrush = SolidColor(VesperTextPrimary),
                            decorationBox = { inner ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search packages (rust, opencv, pytest, cnn...)",
                                        color = VesperTextMuted,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                inner()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 3.dp)
                                .testTag("package_search_input")
                        )
                        if (searchQuery.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSearchChange("") },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = VesperTextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            val filterDropdowns: @Composable () -> Unit = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box {
                        CodexDropdownFilterPill(
                            label = selectedEcosystem?.label?.substringBefore(" /") ?: "All Ecosystems",
                            onClick = { showEcosystemMenu = true }
                        )
                        DropdownMenu(
                            expanded = showEcosystemMenu,
                            onDismissRequest = { showEcosystemMenu = false },
                            containerColor = VesperSurfaceElevated
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Ecosystems", color = VesperTextPrimary, fontSize = 13.sp) },
                                onClick = { selectedEcosystem = null; showEcosystemMenu = false }
                            )
                            PackageEcosystem.entries.forEach { eco ->
                                DropdownMenuItem(
                                    text = { Text(eco.label, color = VesperTextPrimary, fontSize = 13.sp) },
                                    onClick = { selectedEcosystem = eco; showEcosystemMenu = false }
                                )
                            }
                        }
                    }

                    Box {
                        CodexDropdownFilterPill(
                            label = selectedCategoryGroup,
                            onClick = { showCategoryMenu = true }
                        )
                        DropdownMenu(
                            expanded = showCategoryMenu,
                            onDismissRequest = { showCategoryMenu = false },
                            containerColor = VesperSurfaceElevated
                        ) {
                            listOf("All", "Vision & AI", "Systems", "Web & Test").forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat, color = VesperTextPrimary, fontSize = 13.sp) },
                                    onClick = { selectedCategoryGroup = cat; showCategoryMenu = false }
                                )
                            }
                        }
                    }
                }
            }

            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    searchField(Modifier.weight(1f))
                    filterDropdowns()
                }
            } else {
                searchField(Modifier.fillMaxWidth())
                filterDropdowns()
            }

            // Exact Codex Featured + Coding sections
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (isWideScreen) 2 else 1),
                contentPadding = PaddingValues(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (featuredList.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = if (showInstalledOnly) "Installed (${featuredList.size})" else "Featured",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VesperTextPrimary,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }
                    items(featuredList, key = { "feat_${it.id}" }) { pkg ->
                        CodexPackageRowCard(
                            pkg = pkg,
                            isInstalling = pkg.id in installingIds,
                            onInstall = { onInstall(pkg) },
                            onUninstall = { onUninstall(pkg) },
                            onInfo = { onInspect(pkg) },
                            onOpenOfficialUrl = { runCatching { uriHandler.openUri(pkg.officialUrl) } }
                        )
                    }
                }

                if (codingList.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Coding & Toolchains",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VesperTextPrimary,
                            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                        )
                    }
                    items(codingList, key = { "code_${it.id}" }) { pkg ->
                        CodexPackageRowCard(
                            pkg = pkg,
                            isInstalling = pkg.id in installingIds,
                            onInstall = { onInstall(pkg) },
                            onUninstall = { onUninstall(pkg) },
                            onInfo = { onInspect(pkg) },
                            onOpenOfficialUrl = { runCatching { uriHandler.openUri(pkg.officialUrl) } }
                        )
                    }
                }

                if (featuredList.isEmpty() && codingList.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = VesperSurface,
                            border = BorderStroke(1.dp, VesperBorder),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Extension, contentDescription = null, tint = VesperIndigoGlow, modifier = Modifier.size(28.dp))
                                Text(
                                    text = if (showInstalledOnly) "No installed packages match this filter" else "No matching packages found",
                                    color = VesperTextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Try resetting filters or searching any library like rust, opencv, pytest, or cnn.",
                                    color = VesperTextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Surface(
                                    onClick = {
                                        selectedEcosystem = null
                                        selectedCategoryGroup = "All"
                                        onSearchChange("")
                                        if (showInstalledOnly) onToggleShowInstalled(false)
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = VesperPrimaryBtnBg
                                ) {
                                    Text(
                                        text = "Show All Packages",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = VesperPrimaryBtnFg,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Info (i) Bottom Sheet
    if (inspectedPackage != null) {
        ModalBottomSheet(
            onDismissRequest = { onInspect(null) },
            containerColor = VesperSurfaceElevated,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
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
                    PackageLogoSquare(pkg = inspectedPackage, sizeDp = 42)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(inspectedPackage.displayTitle, style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary)
                        Text("${inspectedPackage.category} • ${inspectedPackage.ecosystem.label}", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                    }
                    IconButton(onClick = { runCatching { uriHandler.openUri(inspectedPackage.officialUrl) } }) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Official website", tint = VesperTextPrimary)
                    }
                }

                InfoBlock("Use Case", inspectedPackage.shortUseCase)
                InfoBlock("Suitability", inspectedPackage.suitabilityInfo)
                InfoBlock("CLI Command", inspectedPackage.installCommand, mono = true)
                InfoBlock("Snippet", inspectedPackage.sampleSnippet, mono = true)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = { runCatching { uriHandler.openUri(inspectedPackage.officialUrl) } },
                        shape = RoundedCornerShape(999.dp),
                        color = VesperSurfaceCard,
                        border = BorderStroke(1.dp, VesperBorderBright),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = VesperTextPrimary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Website", color = VesperTextPrimary, fontSize = 13.sp)
                        }
                    }

                    Surface(
                        onClick = {
                            if (inspectedPackage.isInstalled) onUninstall(inspectedPackage) else onInstall(inspectedPackage)
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = if (inspectedPackage.isInstalled) VesperSurfaceCard else VesperPrimaryBtnBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (inspectedPackage.isInstalled) "Uninstall" else "Install",
                                color = if (inspectedPackage.isInstalled) VesperCrimson else VesperPrimaryBtnFg,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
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
private fun CodexDropdownFilterPill(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = VesperSurfaceElevated,
            border = BorderStroke(1.dp, VesperBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(label, fontSize = 12.sp, color = VesperTextPrimary)
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = VesperTextSecondary, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun CodexPackageRowCard(
    pkg: IdePackage,
    isInstalling: Boolean,
    onInstall: () -> Unit,
    onUninstall: () -> Unit,
    onInfo: () -> Unit,
    onOpenOfficialUrl: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, VesperBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pkg_card_${pkg.name}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onInfo)
                .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PackageLogoSquare(pkg = pkg, sizeDp = 38)

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pkg.displayTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VesperTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = pkg.shortUseCase,
                    fontSize = 12.sp,
                    color = VesperTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onInfo, modifier = Modifier.testTag("pkg_info_${pkg.name}")) {
                    Icon(Icons.Rounded.Info, contentDescription = "Info", tint = VesperTextMuted, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onOpenOfficialUrl, modifier = Modifier.testTag("pkg_link_${pkg.name}")) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Official site", tint = VesperTextMuted, modifier = Modifier.size(15.dp))
                }

                if (isInstalling) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(17.dp), strokeWidth = 2.dp, color = VesperTextPrimary)
                    }
                } else if (pkg.isInstalled) {
                    IconButton(onClick = onUninstall, modifier = Modifier.testTag("pkg_uninstall_${pkg.name}")) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Uninstall", tint = VesperTextSecondary, modifier = Modifier.size(17.dp))
                    }
                } else {
                    // Exact Codex Mobile rounded-square (+) tile button
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .clickable(onClick = onInstall)
                            .testTag("pkg_install_${pkg.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = VesperSurfaceCard,
                            border = BorderStroke(1.dp, VesperBorderBright),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, contentDescription = "Install ${pkg.displayTitle}", tint = VesperTextPrimary, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PackageLogoSquare(pkg: IdePackage, sizeDp: Int) {
    val context = LocalContext.current
    val svgImageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }
    val accent = Color(pkg.accentHex)
    val fallback: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f)),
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
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            modifier = Modifier.size(sizeDp.dp)
        ) {
            SubcomposeAsyncImage(
                model = pkg.iconUrl,
                imageLoader = svgImageLoader,
                contentDescription = "${pkg.displayTitle} icon",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                loading = { fallback() },
                error = { fallback() }
            )
        }
    } else {
        fallback()
    }
}

@Composable
private fun InfoBlock(title: String, body: String, mono: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, VesperBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
