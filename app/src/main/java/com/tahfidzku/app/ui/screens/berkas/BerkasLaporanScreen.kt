package com.tahfidzku.app.ui.screens.berkas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.local.LocalReportFile
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.components.EmptyView
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.BerkasViewModel

@Composable
fun BerkasLaporanScreen(
    viewModel: BerkasViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val files by viewModel.filesList.collectAsState()
    val message by viewModel.message.collectAsState()

    var showDeleteDialog by remember { mutableStateOf<LocalReportFile?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadFiles()
    }

    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message!!)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Berkas Laporan Lokal",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Penyimpanan Berkas Rapor & Rekap (FR-40)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Seluruh rapor PDF dan rekap CSV yang Anda ekspor tersimpan di memori perangkat ini dan dapat dibuka atau dibagikan langsung.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            if (files.isEmpty()) {
                EmptyView("Belum ada berkas PDF/CSV yang diekspor.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(files) { fileItem ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (fileItem.isPdf) Icons.Default.Description else Icons.Default.TableChart,
                                        contentDescription = null,
                                        tint = if (fileItem.isPdf) StatusError else PrimaryGreen,
                                        modifier = Modifier.size(36.dp)
                                    )

                                    Column {
                                        Text(
                                            text = fileItem.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${fileItem.sizeFormatted} • ${fileItem.dateFormatted}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                }

                                Row {
                                    // Buka Berkas
                                    IconButton(onClick = { viewModel.openFile(context, fileItem.path) }) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = "Buka", tint = PrimaryGreen)
                                    }

                                    // Bagikan Berkas (Android Share Sheet)
                                    IconButton(onClick = { viewModel.shareFile(context, fileItem.path) }) {
                                        Icon(Icons.Default.Share, contentDescription = "Bagikan", tint = PrimaryGreen)
                                    }

                                    // Hapus Berkas
                                    IconButton(onClick = { showDeleteDialog = fileItem }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = StatusError)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    showDeleteDialog?.let { f ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Hapus Berkas") },
            text = { Text("Yakin ingin menghapus ${f.name} dari memori lokal?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteFile(f.path)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
