package com.tahfidzku.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.CsvSantriItem
import com.tahfidzku.app.data.model.Santri
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.FormActionUiState
import com.tahfidzku.app.ui.viewmodel.SantriListUiState
import com.tahfidzku.app.ui.viewmodel.SantriViewModel

@Composable
fun KelolaSantriScreen(
    viewModel: SantriViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (santriId: Int?) -> Unit,
    onNavigate: (String) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val formState by viewModel.formState.collectAsState()

    var showDeleteDialog by remember { mutableStateOf<Santri?>(null) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var csvTextInput by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(formState) {
        if (formState is FormActionUiState.Success) {
            snackbarHostState.showSnackbar((formState as FormActionUiState.Success).message)
            viewModel.resetFormState()
        } else if (formState is FormActionUiState.Error) {
            snackbarHostState.showSnackbar((formState as FormActionUiState.Error).message)
            viewModel.resetFormState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Kelola Santri (CRUDS)",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
                actions = {
                    IconButton(onClick = { showCsvDialog = true }) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Impor CSV", tint = SurfaceWhite)
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.KelolaSantri.route,
                role = "ADMIN",
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToForm(null) },
                containerColor = PrimaryGreen,
                contentColor = SurfaceWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Santri")
            }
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
                onQueryChange = { viewModel.onSearchQueryChange(it) },
                placeholder = "Cari berdasarkan NIS atau Nama Santri..."
            )

            when (val state = listState) {
                is SantriListUiState.Loading -> LoadingView()
                is SantriListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { viewModel.loadSantri() }
                )
                is SantriListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView(message = "Tidak ada data santri yang ditemukan.")
                    } else {
                        Text(
                            text = "Menampilkan ${state.list.size} santri",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { santri ->
                                SantriItemCard(
                                    santri = santri,
                                    onEdit = { onNavigateToForm(santri.id) },
                                    onDelete = { showDeleteDialog = santri }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Konfirmasi Hapus
    showDeleteDialog?.let { santri ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Konfirmasi Hapus Santri") },
            text = { Text("Apakah Anda yakin ingin menghapus santri ${santri.namaLengkap} (NIS: ${santri.nis})?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSantri(santri.id)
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

    // Dialog Impor CSV (FR-21)
    if (showCsvDialog) {
        AlertDialog(
            onDismissRequest = { showCsvDialog = false },
            title = { Text("Impor Data Santri (CSV)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Format: NIS,Nama Lengkap,Angkatan,Nama Wali,Kontak Wali (satu baris per santri):",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = csvTextInput,
                        onValueChange = { csvTextInput = it },
                        placeholder = { Text("2026010,Hamzah Fansuri,2026,Pak Usman,081234567\n2026011,Zaid bin Haritsah,2026,Pak Ali,081234568") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val lines = csvTextInput.split("\n")
                        val items = lines.mapNotNull { line ->
                            val parts = line.split(",").map { it.trim() }
                            if (parts.size >= 2 && parts[0].isNotEmpty()) {
                                CsvSantriItem(
                                    nis = parts[0],
                                    namaLengkap = parts[1],
                                    angkatan = parts.getOrNull(2) ?: "2026",
                                    namaWali = parts.getOrNull(3),
                                    kontakWali = parts.getOrNull(4)
                                )
                            } else null
                        }
                        if (items.isNotEmpty()) {
                            viewModel.importCsv(items)
                            showCsvDialog = false
                            csvTextInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Impor")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCsvDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun SantriItemCard(
    santri: Santri,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = santri.namaLengkap,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "NIS: ${santri.nis} • Angkatan: ${santri.angkatan ?: "2026"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Text(
                    text = "Halaqah: ${santri.halaqah?.nama ?: "Belum Ditentukan"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryGreen,
                    fontWeight = FontWeight.Medium
                )
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryGreen)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = StatusError)
                }
            }
        }
    }
}
