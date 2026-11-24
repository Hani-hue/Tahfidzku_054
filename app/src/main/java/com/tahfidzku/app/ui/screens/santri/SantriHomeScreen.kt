package com.tahfidzku.app.ui.screens.santri

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.AuthViewModel
import com.tahfidzku.app.ui.viewmodel.ExportActionState
import com.tahfidzku.app.ui.viewmodel.LaporanViewModel
import com.tahfidzku.app.ui.viewmodel.ProgressUiState
import com.tahfidzku.app.ui.viewmodel.ProgressViewModel
import com.tahfidzku.app.ui.viewmodel.SantriListUiState
import com.tahfidzku.app.ui.viewmodel.SantriViewModel

@Composable
fun SantriHomeScreen(
    progressViewModel: ProgressViewModel,
    authViewModel: AuthViewModel,
    laporanViewModel: LaporanViewModel,
    santriViewModel: SantriViewModel,
    onNavigate: (String) -> Unit
) {
    val session by authViewModel.userSession.collectAsState()
    val progressState by progressViewModel.progressState.collectAsState()
    val exportState by laporanViewModel.exportState.collectAsState()
    val santriListState by santriViewModel.listState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(session) {
        val santriId = session?.santriId ?: 1
        progressViewModel.loadSantriProgress(santriId)
        santriViewModel.loadSantri()
    }

    LaunchedEffect(exportState) {
        if (exportState is ExportActionState.Success) {
            snackbarHostState.showSnackbar((exportState as ExportActionState.Success).message)
            laporanViewModel.resetExportState()
        } else if (exportState is ExportActionState.Error) {
            snackbarHostState.showSnackbar((exportState as ExportActionState.Error).message)
            laporanViewModel.resetExportState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Beranda Santri",
                actions = {
                    IconButton(onClick = { onNavigate(Screen.Profil.route) }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil", tint = SurfaceWhite)
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.SantriHome.route,
                role = "SANTRI",
                onNavigate = onNavigate
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Sambutan
            Card(
                colors = CardDefaults.cardColors(containerColor = PrimaryGreen),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Assalamu'alaikum, ${session?.namaTampil ?: "Santri"}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SurfaceWhite
                    )
                    Text(
                        text = "Istiqomah menghafal dan mengamalkan kalam Ilahi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SurfaceWhite.copy(alpha = 0.85f)
                    )
                }
            }

            when (val state = progressState) {
                is ProgressUiState.Loading -> LoadingView(modifier = Modifier.height(200.dp))
                is ProgressUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = {
                        val sId = session?.santriId ?: 1
                        progressViewModel.loadSantriProgress(sId)
                    }
                )
                is ProgressUiState.Success -> {
                    val r = state.data.ringkasan
                    val halaqahNama = state.data.santri.halaqah

                    // --- Card Info Halaqah dari data progress ---
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(14.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Groups,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text("Halaqah Saya", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Text(
                                    halaqahNama.ifBlank { "Belum ditugaskan" },
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen
                                )
                            }
                        }
                    }

                    Text(
                        text = "Pencapaian Hafalan Saya",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // 4 Kartu Metrik Utama
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricBox(
                            title = "Total Hafalan",
                            value = "${r.total_juz} Juz",
                            subValue = "${r.total_ayat} Ayat",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            title = "Surah Selesai",
                            value = "${r.total_surah} Surah",
                            subValue = "~${r.total_halaman} Halaman",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricBox(
                            title = "Nilai Rata-rata",
                            value = "${r.rata_rata_nilai}",
                            subValue = "Skala 1 - 100",
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            title = "Total Setoran",
                            value = "${r.total_setoran} Kali",
                            subValue = "Ziyadah & Muraja'ah",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // --- Tombol Unduh Rapor PDF Santri ---
                    OutlinedButton(
                        onClick = {
                            val sId = session?.santriId ?: 1
                            laporanViewModel.loadLaporan(santriId = sId)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen)
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Unduh Rapor PDF Saya", fontWeight = FontWeight.SemiBold)
                    }

                    // Shortcut ke Peta 30 Juz
                    Button(
                        onClick = { onNavigate(Screen.PetaHafalan.route) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.AutoStories, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Buka Visualisasi Peta 30 Juz", fontWeight = FontWeight.Bold)
                    }

                    // --- Perbandingan Progress dengan Santri Halaqah yang Sama ---
                    val allSantri = if (santriListState is SantriListUiState.Success)
                        (santriListState as SantriListUiState.Success).list
                    else emptyList()

                    // Filter santri halaqah yang sama berdasarkan nama halaqah
                    val rekanHalaqah = allSantri.filter {
                        it.halaqahNama.equals(halaqahNama, ignoreCase = true) && halaqahNama.isNotBlank()
                    }

                    if (rekanHalaqah.isNotEmpty()) {
                        Text(
                            text = "Peringkat di Halaqah: $halaqahNama",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                rekanHalaqah
                                    .sortedByDescending { it.totalAyatZiyadah }
                                    .forEachIndexed { index, santri ->
                                        val isMe = santri.id == (session?.santriId ?: -1)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = "#${index + 1}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = when (index) {
                                                        0 -> Color(0xFFF59E0B)
                                                        1 -> Color(0xFF9CA3AF)
                                                        2 -> Color(0xFFCD7C32)
                                                        else -> TextMuted
                                                    },
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = if (isMe) "${santri.namaLengkap} (Saya)" else santri.namaLengkap,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isMe) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isMe) PrimaryGreen else TextDark
                                                )
                                            }
                                            Text(
                                                text = "${santri.totalAyatZiyadah} Ayat",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isMe) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isMe) PrimaryGreen else TextMuted
                                            )
                                        }
                                        if (index < rekanHalaqah.size - 1) HorizontalDivider()
                                    }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricBox(
    title: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = PrimaryGreen)
            Text(subValue, style = MaterialTheme.typography.bodySmall, color = TextDark)
        }
    }
}
