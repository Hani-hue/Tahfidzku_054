package com.tahfidzku.app.ui.screens.admin

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.model.Santri
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.components.EmptyView
import com.tahfidzku.app.ui.components.StatusBadge
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.LaporanViewModel
import com.tahfidzku.app.ui.viewmodel.SantriListUiState
import com.tahfidzku.app.ui.viewmodel.SantriViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KodeUndanganScreen(
    laporanViewModel: LaporanViewModel,
    santriViewModel: SantriViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val kodeList by laporanViewModel.kodeUndanganList.collectAsState()
    val santriListState by santriViewModel.listState.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedSantriId by remember { mutableStateOf<Int?>(null) }
    var santriDropdownExpanded by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        laporanViewModel.loadKodeUndangan()
        santriViewModel.loadSantri()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Kode Undangan Wali Santri",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = PrimaryGreen,
                contentColor = SurfaceWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Buat Kode")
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
            Text(
                text = "Kelola Kode Pendaftaran Wali",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Kode ini dibagikan ke orang tua/wali santri untuk mendaftarkan akun wali mereka.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            if (kodeList.isEmpty()) {
                EmptyView("Belum ada kode undangan yang dibuat.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(kodeList) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.kode,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PrimaryGreen
                                    )
                                    Text(
                                        text = "Untuk: ${item.santri?.namaLengkap ?: item.santriNama ?: "Santri ID ${item.santriId}"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Berlaku hingga: ${item.berlakuHingga.take(10)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StatusBadge(status = item.status)

                                    if (item.status == "AKTIF") {
                                        IconButton(onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Kode Undangan", item.kode)
                                            clipboard.setPrimaryClip(clip)
                                        }) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Salin", tint = PrimaryGreen)
                                        }

                                        IconButton(onClick = {
                                            laporanViewModel.revokeKodeUndangan(item.id)
                                        }) {
                                            Icon(Icons.Default.Block, contentDescription = "Cabut", tint = StatusError)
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

    if (showCreateDialog) {
        val santriList = if (santriListState is SantriListUiState.Success) {
            (santriListState as SantriListUiState.Success).list
        } else emptyList()

        val selectedSantri = santriList.find { it.id == selectedSantriId }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Buat Kode Undangan Wali") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pilih santri yang akan dihubungkan dengan akun wali baru:", style = MaterialTheme.typography.bodyMedium)

                    ExposedDropdownMenuBox(
                        expanded = santriDropdownExpanded,
                        onExpandedChange = { santriDropdownExpanded = !santriDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedSantri?.namaLengkap ?: "Pilih Santri",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = santriDropdownExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = santriDropdownExpanded,
                            onDismissRequest = { santriDropdownExpanded = false }
                        ) {
                            santriList.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.namaLengkap} (${s.nis})") },
                                    onClick = {
                                        selectedSantriId = s.id
                                        santriDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedSantriId != null) {
                            laporanViewModel.createKodeUndangan(selectedSantriId!!) {
                                showCreateDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Generate Kode")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
