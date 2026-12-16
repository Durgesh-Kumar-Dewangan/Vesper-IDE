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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DatasetType
import com.example.model.IdeDataset
import com.example.ui.components.CodexToggleSwitch
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VesperAmber
import com.example.ui.theme.VesperBlue
import com.example.ui.theme.VesperBlueContainer
import com.example.ui.theme.VesperBlueGlow
import com.example.ui.theme.VesperBorder
import com.example.ui.theme.VesperBorderBright
import com.example.ui.theme.VesperCyan
import com.example.ui.theme.VesperEmerald
import com.example.ui.theme.VesperSurface
import com.example.ui.theme.VesperSurfaceCard
import com.example.ui.theme.VesperSurfaceElevated
import com.example.ui.theme.VesperTextPrimary
import com.example.ui.theme.VesperTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatasetManagerScreen(
    datasets: List<IdeDataset>,
    inspectedDataset: IdeDataset?,
    onImportDatasets: (List<Uri>) -> Unit,
    onToggleAttach: (IdeDataset) -> Unit,
    onInspect: (IdeDataset?) -> Unit,
    onDelete: (IdeDataset) -> Unit,
    modifier: Modifier = Modifier
) {
    // Zero-permission Android Photo Picker for image datasets
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) onImportDatasets(uris)
    }

    // Document picker for CSV / JSON / Archives
    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onImportDatasets(uris)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Dataset System",
                style = MaterialTheme.typography.headlineSmall,
                color = VesperTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Import images, CSV tables, JSON, or archives and attach them to program execution.",
                style = MaterialTheme.typography.bodySmall,
                color = VesperTextSecondary
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(22.dp),
                    color = VesperBlue,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_image_dataset_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Pick image", tint = Color.White)
                        Column {
                            Text("Import Image", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Photo Picker", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }

                Surface(
                    onClick = { docPicker.launch(arrayOf("*/*")) },
                    shape = RoundedCornerShape(22.dp),
                    color = VesperSurfaceCard,
                    border = BorderStroke(1.dp, VesperBorderBright),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_data_dataset_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = "Import CSV or JSON", tint = VesperBlueGlow)
                        Column {
                            Text("Import Data", color = VesperTextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("CSV / JSON / Zip", style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                        }
                    }
                }
            }
        }

        items(datasets, key = { it.id }) { ds ->
            DatasetCard(
                dataset = ds,
                onToggleAttach = { onToggleAttach(ds) },
                onInspect = { onInspect(ds) },
                onDelete = { onDelete(ds) }
            )
        }
    }

    if (inspectedDataset != null) {
        ModalBottomSheet(
            onDismissRequest = { onInspect(null) },
            containerColor = VesperSurfaceElevated,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(inspectedDataset.name, style = MaterialTheme.typography.titleMedium, color = VesperTextPrimary)
                Text("${inspectedDataset.type.label} • ${inspectedDataset.summary}", style = MaterialTheme.typography.bodySmall, color = VesperBlueGlow)

                when (inspectedDataset.type) {
                    DatasetType.IMAGE -> {
                        val bmp = remember(inspectedDataset.localPath) {
                            BitmapFactory.decodeFile(inspectedDataset.localPath)
                        }
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = inspectedDataset.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.Black)
                            )
                        }
                    }
                    DatasetType.CSV -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = VesperSurface,
                            border = BorderStroke(1.dp, VesperBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp),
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
                            shape = RoundedCornerShape(18.dp),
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
private fun DatasetCard(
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
        shape = RoundedCornerShape(22.dp),
        color = VesperSurface,
        border = BorderStroke(1.dp, if (dataset.isAttachedToRun) VesperBlueGlow.copy(alpha = 0.55f) else VesperBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dataset_card_${dataset.name}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = dataset.type.label, tint = tint, modifier = Modifier.size(22.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(dataset.name, style = MaterialTheme.typography.titleSmall, color = VesperTextPrimary)
                Text(dataset.summary, style = MaterialTheme.typography.bodySmall, color = VesperTextSecondary)
                if (dataset.isAttachedToRun) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Surface(shape = RoundedCornerShape(999.dp), color = VesperBlueContainer) {
                        Text(
                            text = "Attached to Run",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp,
                            color = VesperBlueGlow,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            IconButton(onClick = onInspect) {
                Icon(Icons.Rounded.Visibility, contentDescription = "Inspect ${dataset.name}", tint = VesperTextSecondary)
            }
            CodexToggleSwitch(
                checked = dataset.isAttachedToRun,
                onCheckedChange = { onToggleAttach() },
                testTagName = "attach_dataset_${dataset.name}"
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${dataset.name}", tint = VesperTextSecondary)
            }
        }
    }
}
