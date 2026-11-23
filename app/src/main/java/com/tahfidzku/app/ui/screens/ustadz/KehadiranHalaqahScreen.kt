package com.tahfidzku.app.ui.screens.ustadz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.BatchPresensiItem
import com.tahfidzku.app.data.model.Santri
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun KehadiranHalaqahScreen(
    kehadiranViewModel: KehadiranViewModel,
    santriViewModel: SantriViewModel,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val santriListState by santriViewModel.listState.collectAsState()
    val kehadiranState by kehadiranViewModel.listState.collectAsState()
    val selectedTanggal by kehadiranViewModel.selectedTanggal.collectAsState()
    val actionState by kehadiranViewModel.actionState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    // Map santriId -> status ('HADIR', 'IZIN', 'SAKIT', 'ALPA')
    val presensiStatusMap = remember { mutableStateMapOf<Int, String>() }

    LaunchedEffect(Unit) {
        santriViewModel.loadSantri()
        kehadiranViewModel.loadKehadiran()
    }

    LaunchedEffect(kehadiranState) {
        if (kehadiranState is KehadiranListUiState.Success) {
            val list = (kehadiranState as KehadiranListUiState.Success).list
            list.forEach { k ->
                presensiStatusMap[k.santriId] = k.status
            }
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is FormActionUiState.Success) {
            snackbarHostState.showSnackbar((actionState as FormActionUiState.Success).message)
            kehadiranViewModel.resetActionState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Presensi Kehadiran Halaqah",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.KehadiranHalaqah.route,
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
            // Rekap Card
            if (kehadiranState is KehadiranListUiState.Success) {
                val rekap = (kehadiranState as KehadiranListUiState.Success).rekap
                if (rekap != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Hadir", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                                Text("${rekap.hadir}", fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Izin", style = MaterialTheme.typography.labelSmall, color = StatusWarning)
                                Text("${rekap.izin}", fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Sakit", style = MaterialTheme.typography.labelSmall, color = StatusInfo)
                                Text("${rekap.sakit}", fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Alpa", style = MaterialTheme.typography.labelSmall, color = StatusError)
                                Text("${rekap.alpa}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Text(
                text = "Tanggal Sesi: $selectedTanggal",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            val santriList = if (santriListState is SantriListUiState.Success) {
                (santriListState as SantriListUiState.Success).list
            } else emptyList()

            if (santriList.isEmpty()) {
                EmptyView("Belum ada santri terdaftar di halaqah.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(santriList) { santri ->
                        val currentStatus = presensiStatusMap[santri.id] ?: "HADIR"
                        PresensiSantriCard(
                            santri = santri,
                            currentStatus = currentStatus,
                            onStatusSelected = { status ->
                                presensiStatusMap[santri.id] = status
                            }
                        )
                    }
                }

                Button(
                    onClick = {
                        val halaqahId = santriList.firstOrNull()?.halaqahId ?: 1
                        val items = santriList.map { s ->
                            BatchPresensiItem(
                                santriId = s.id,
                                status = presensiStatusMap[s.id] ?: "HADIR"
                            )
                        }
                        kehadiranViewModel.recordBatchPresensi(halaqahId, items)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Simpan Seluruh Presensi", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PresensiSantriCard(
    santri: Santri,
    currentStatus: String,
    onStatusSelected: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = santri.namaLengkap,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("HADIR", "IZIN", "SAKIT", "ALPA").forEach { status ->
                    FilterChip(
                        selected = currentStatus == status,
                        onClick = { onStatusSelected(status) },
                        label = { Text(status, fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
