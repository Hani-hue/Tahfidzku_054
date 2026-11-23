package com.tahfidzku.app.ui.screens.ustadz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.Setoran
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.FormActionUiState
import com.tahfidzku.app.ui.viewmodel.SetoranListUiState
import com.tahfidzku.app.ui.viewmodel.SetoranViewModel

@Composable
fun RiwayatSetoranScreen(
    viewModel: SetoranViewModel,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterJenis by viewModel.filterJenis.collectAsState()
    val actionState by viewModel.actionState.collectAsState()

    var showDeleteDialog by remember { mutableStateOf<Setoran?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionState) {
        if (actionState is FormActionUiState.Success) {
            snackbarHostState.showSnackbar((actionState as FormActionUiState.Success).message)
            viewModel.resetActionState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Riwayat Setoran Hafalan",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.RiwayatSetoran.route,
                role = "USTADZ",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SearchFilterBar(
                query = searchQuery,
                onQueryChange = { viewModel.onSearchChange(it) },
                placeholder = "Cari berdasarkan nama santri..."
            )

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    null to "Semua",
                    "ZIYADAH" to "Ziyadah",
                    "SABQI" to "Sabqi",
                    "MANZIL" to "Manzil"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = filterJenis == key,
                        onClick = { viewModel.onFilterJenisChange(key) },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }

            when (val state = listState) {
                is SetoranListUiState.Loading -> LoadingView()
                is SetoranListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { viewModel.loadSetoran() }
                )
                is SetoranListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView("Belum ada riwayat setoran.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { item ->
                                SetoranCard(
                                    setoran = item,
                                    canDelete = true,
                                    onDelete = { showDeleteDialog = item }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    showDeleteDialog?.let { setoran ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Hapus Catatan Setoran") },
            text = { Text("Yakin ingin menghapus setoran ${setoran.jenis} santri ${setoran.santri?.namaLengkap ?: ""}? Data ini akan dihapus secara soft-delete.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSetoran(setoran.id)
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

@Composable
fun SetoranCard(
    setoran: Setoran,
    canDelete: Boolean = false,
    onDelete: () -> Unit = {}
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = setoran.santri?.namaLengkap ?: "Santri ID ${setoran.santriId}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${setoran.tanggal} • ${setoran.jenis}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                StatusBadge(status = setoran.predikat)
            }

            val surahNama = setoran.surahAwalRef?.namaLatin ?: "Surah ${setoran.surahAwal}"
            Text(
                text = "$surahNama (Ayat ${setoran.ayatAwal} - ${setoran.ayatAkhir})",
                fontWeight = FontWeight.SemiBold,
                color = PrimaryGreen
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Kelancaran: ${setoran.nilaiKelancaran}", style = MaterialTheme.typography.labelSmall)
                Text("Tajwid: ${setoran.nilaiTajwid}", style = MaterialTheme.typography.labelSmall)
                Text("Makhraj: ${setoran.nilaiMakhraj}", style = MaterialTheme.typography.labelSmall)
                Text("Rata-rata: ${setoran.nilaiRataRata}", fontWeight = FontWeight.Bold, color = PrimaryGreen, style = MaterialTheme.typography.labelSmall)
            }

            if (!setoran.catatan.isNullOrBlank()) {
                Text(
                    text = "Catatan: \"${setoran.catatan}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }

            if (canDelete) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = StatusError)
                    }
                }
            }
        }
    }
}
