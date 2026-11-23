package com.tahfidzku.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.LaporanSantri
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.ExportActionState
import com.tahfidzku.app.ui.viewmodel.LaporanListUiState
import com.tahfidzku.app.ui.viewmodel.LaporanViewModel

@Composable
fun AdminLaporanScreen(
    viewModel: LaporanViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToBerkas: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val exportState by viewModel.exportState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadLaporan()
    }

    LaunchedEffect(exportState) {
        if (exportState is ExportActionState.Success) {
            snackbarHostState.showSnackbar((exportState as ExportActionState.Success).message)
            viewModel.resetExportState()
        } else if (exportState is ExportActionState.Error) {
            snackbarHostState.showSnackbar((exportState as ExportActionState.Error).message)
            viewModel.resetExportState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Laporan & Rapor Tahfidz",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
                actions = {
                    IconButton(onClick = onNavigateToBerkas) {
                        Icon(Icons.Default.Folder, contentDescription = "Berkas Tersimpan", tint = SurfaceWhite)
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.AdminLaporan.route,
                role = "ADMIN",
                onNavigate = onNavigate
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Baris dengan Tombol Berkas Lokal yang Responsif
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Rekap Progress Santri",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ekspor Rapor PDF dan CSV ke Penyimpanan Lokal",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                Spacer(Modifier.width(8.dp))

                FilledTonalButton(
                    onClick = onNavigateToBerkas,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = PrimaryGreen.copy(alpha = 0.12f),
                        contentColor = PrimaryGreen
                    ),
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Berkas Lokal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Fitur Pencarian Real-Time (Nama Santri / NIS / Halaqah)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Cari santri berdasarkan nama / NIS / halaqah...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Cari", tint = TextMuted)
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus", tint = TextMuted)
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen,
                    focusedLabelColor = PrimaryGreen,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedContainerColor = SurfaceWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            when (val state = listState) {
                is LaporanListUiState.Loading -> LoadingView()
                is LaporanListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { viewModel.loadLaporan() }
                )
                is LaporanListUiState.Success -> {
                    val filteredList = state.list.filter { item ->
                        item.nama.contains(searchQuery.trim(), ignoreCase = true) ||
                        item.nis.contains(searchQuery.trim(), ignoreCase = true) ||
                        item.halaqah.contains(searchQuery.trim(), ignoreCase = true)
                    }

                    if (state.list.isEmpty()) {
                        EmptyView("Belum ada data laporan.")
                    } else if (filteredList.isEmpty()) {
                        EmptyView("Tidak ditemukan santri dengan kata kunci \"$searchQuery\".")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredList) { item ->
                                LaporanItemCard(
                                    item = item,
                                    onExportPdf = { viewModel.exportRaporPdf(item) },
                                    onExportCsv = { viewModel.exportSetoranCsv(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LaporanItemCard(
    item: LaporanSantri,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = item.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NIS: ${item.nis} • Halaqah: ${item.halaqah}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                StatusBadge(status = "${item.rataRataNilai} / 100")
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Ziyadah", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("${item.totalAyatZiyadah} Ayat (~${item.estimasiJuz} Juz)", fontWeight = FontWeight.Bold, color = PrimaryGreen)
                }
                Column {
                    Text("Total Setoran", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("${item.totalSetoran} Kali", fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Presensi Hadir", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("${item.kehadiran.hadir} Sesi", fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Rapor PDF", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Rekap CSV", fontSize = 12.sp)
                }
            }
        }
    }
}
