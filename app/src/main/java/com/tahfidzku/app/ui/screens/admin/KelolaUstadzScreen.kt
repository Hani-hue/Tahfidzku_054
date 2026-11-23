package com.tahfidzku.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.model.Ustadz
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.*

@Composable
fun KelolaUstadzScreen(
    viewModel: UstadzViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (ustadzId: Int?) -> Unit,
    onNavigate: (String) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val formState by viewModel.formState.collectAsState()

    var showDeleteDialog by remember { mutableStateOf<Ustadz?>(null) }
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
                title = "Kelola Ustadz Penyimak",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.KelolaUstadz.route,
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
                Icon(Icons.Default.Add, contentDescription = "Tambah Ustadz")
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
                placeholder = "Cari berdasarkan nama ustadz..."
            )

            when (val state = listState) {
                is UstadzListUiState.Loading -> LoadingView()
                is UstadzListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { viewModel.loadUstadz() }
                )
                is UstadzListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView(message = "Tidak ada data ustadz yang ditemukan.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { ustadz ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ustadz.namaLengkap,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Kontak: ${ustadz.kontak ?: "-"} • Akun: @${ustadz.user?.username ?: "-"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                            val halaqahNames = ustadz.halaqah?.joinToString { it.nama } ?: "-"
                                            Text(
                                                text = "Membimbing: $halaqahNames",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PrimaryGreen
                                            )
                                        }

                                        Row {
                                            IconButton(onClick = { onNavigateToForm(ustadz.id) }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryGreen)
                                            }
                                            IconButton(onClick = { showDeleteDialog = ustadz }) {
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
        }
    }

    showDeleteDialog?.let { ustadz ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Hapus Ustadz") },
            text = { Text("Yakin ingin menghapus ${ustadz.namaLengkap}?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteUstadz(ustadz.id)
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
