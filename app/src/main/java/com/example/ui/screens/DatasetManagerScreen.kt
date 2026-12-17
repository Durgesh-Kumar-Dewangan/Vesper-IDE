package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DatasetType
import com.example.model.IdeDataset
import com.example.ui.components.CodexToggleSwitch
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperAmber
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCyan
import com.example.ui.theme.VesperEmerald
import com.example.ui.theme.VesperIndigoBorder
import com.example.ui.theme.VesperIndigoGlow
import com.example.ui.theme.VesperPrimaryBtnBg
import com.example.ui.theme.VesperPrimaryBtnFg
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperSurfaceElevated
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatasetManagerScreen(
    datasets: List<IdeDataset>,
    showMountedOnly: Boolean,
    inspectedDataset: IdeDataset?,
    onImportDatasets: (List<Uri>) -> Unit,
    onToggleAttach: (IdeDataset) -> Unit,
    onInspect: (IdeDataset?) -> Unit,
    onDelete: (IdeDataset) -> Unit,
    modifier: Modifier = Modifier
) {
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) onImportDatasets(uris)
    }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onImportDatasets(uris)
    }

    val displayed = remember(datasets, showMountedOnly) {
        if (showMountedOnly) datasets.filter { it.isAttachedToRun } else datasets
    }

    val auraColor = VesperIndigoGlow
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(auraColor.copy(alpha = 0.11f), Color.Transparent),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.85f
                    )
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = if (showMountedOnly) "Mounted Datasets" else "Dataset System",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = VesperTextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Import images, CSV, JSON, or archives and mount them to program execution.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VesperTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!showMountedOnly) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            shape = RoundedCornerShape(14.dp),
                            color = VesperPrimaryBtnBg,
                            modifier = Modifier.weight(1f).testTag("import_image_dataset_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Pick image", tint = VesperPrimaryBtnFg)
                                Column {
                                    Text("Import Image", color = VesperPrimaryBtnFg, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("Photo Picker", fontSize = 11.sp, color = VesperPrimaryBtnFg.copy(alpha = 0.72f))
                                }
                            }
                        }

                        Surface(
                            onClick = { docPicker.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(14.dp),
                            color = VesperSurfaceElevated,
                            border = BorderStroke(1.dp, VesperBorderBright),
                            modifier = Modifier.weight(1f).testTag("import_data_dataset_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.FileUpload, contentDescription = "Import data", tint = VesperTextPrimary)
                                Column {
                                    Text("Import Data", color = VesperTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("CSV / JSON / Zip", fontSize = 11.sp, color = VesperTextSecondary)
                                }
                            }
                        }
                    }
                }
            }

            if (displayed.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VesperSurface,
                        border = BorderStroke(1.dp, VesperBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.TableChart, contentDescription = null, tint = VesperIndigoGlow, modifier = Modifier.size(26.dp))
                            Text(
                                text = if (showMountedOnly) "No datasets mounted to runtime" else "No datasets imported yet",
                                style = MaterialTheme.typography.titleSmall,
                                color = VesperTextPrimary
                            )
                            Text(
                                text = "Import images, CSV tables, or JSON datasets and toggle them ON to attach during execution.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VesperTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            items(displayed, key = { it.id }) { ds ->
                CodexDatasetRow(
                    dataset = ds,
                    onToggleAttach = { onToggleAttach(ds) },
                    onInspect = { onInspect(ds) },
                    onDelete = { onDelete(ds) }
                )
            }
        }
    }

    if (inspectedDataset != null) {
        ModalBottomSheet(
            onDismissRequest = { onInspect(null) },
            containerColor = VesperSurfaceElevated,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(inspectedDataset.name, style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary)
                Text("${inspectedDataset.type.label} • ${inspectedDataset.summary}", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)

                when (inspectedDataset.type) {
                    DatasetType.IMAGE -> {
                        val bmp = remember(inspectedDataset.localPath) { BitmapFactory.decodeFile(inspectedDataset.localPath) }
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = inspectedDataset.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(14.dp)).background(Color.Black)
                            )
                        }
                    }
                    DatasetType.CSV -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VesperSurface,
                            border = BorderStroke(1.dp, VesperBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                inspectedDataset.csvRows.forEachIndexed { rIdx, row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        row.forEach { cell ->
                                            Text(
                                                text = cell,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = if (rIdx == 0) FontWeight.Bold else FontWeight.Normal,
                                                color = if (rIdx == 0) VesperBlueGlow else VesperTextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VesperSurface,
                            border = BorderStroke(1.dp, VesperBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = inspectedDataset.textPreview.ifBlank { inspectedDataset.summary },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = VesperTextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CodexDatasetRow(
    dataset: IdeDataset,
    onToggleAttach: () -> Unit,
    onInspect: () -> Unit,
    onDelete: () -> Unit
) {
    val (icon, tint) = when (dataset.type) {
        DatasetType.IMAGE -> Icons.Rounded.Image to VesperEmerald
        DatasetType.CSV -> Icons.Rounded.TableChart to VesperCyan
        DatasetType.JSON -> Icons.Rounded.DataObject to VesperAmber
        DatasetType.ARCHIVE -> Icons.Rounded.Archive to VesperBlueGlow
        DatasetType.TEXT -> Icons.Rounded.DataObject to VesperTextSecondary
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, if (dataset.isAttachedToRun) VesperIndigoBorder else VesperBorder),
        modifier = Modifier.fillMaxWidth().testTag("dataset_card_${dataset.name}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = dataset.type.label, tint = tint, modifier = Modifier.size(20.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(dataset.name, style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                Text(
                    text = if (dataset.isAttachedToRun) "${dataset.summary} • Mounted" else dataset.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = VesperTextSecondary
                )
            }

            IconButton(onClick = onInspect) {
                Icon(Icons.Rounded.Visibility, contentDescription = "Inspect", tint = VesperTextSecondary, modifier = Modifier.size(18.dp))
            }
            CodexToggleSwitch(
                checked = dataset.isAttachedToRun,
                onCheckedChange = { onToggleAttach() },
                testTagName = "attach_dataset_${dataset.name}"
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = VesperTextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}
