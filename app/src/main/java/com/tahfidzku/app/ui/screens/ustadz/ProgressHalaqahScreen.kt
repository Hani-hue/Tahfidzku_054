package com.tahfidzku.app.ui.screens.ustadz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Warning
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
import com.tahfidzku.app.ui.viewmodel.*

@Composable
fun ProgressHalaqahScreen(
    progressViewModel: ProgressViewModel,
    santriViewModel: SantriViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToPeta: (santriId: Int) -> Unit,
    onNavigate: (String) -> Unit
) {
    val santriListState by santriViewModel.listState.collectAsState()
    val perhatianState by progressViewModel.perluPerhatianState.collectAsState()

    LaunchedEffect(Unit) {
        santriViewModel.loadSantri()
        progressViewModel.loadSantriPerluPerhatian()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Progress & Monitoring Halaqah",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.ProgressHalaqah.route,
                role = "USTADZ",
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Santri Perlu Perhatian (FR-25, FR-33)
            val perhatianList = if (perhatianState is PerhatianListUiState.Success) {
                (perhatianState as PerhatianListUiState.Success).list
            } else emptyList()

            if (perhatianList.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = StatusError, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Perhatian: ${perhatianList.size} Santri Belum Setor > 7 Hari",
                                fontWeight = FontWeight.Bold,
                                color = StatusError,
                                fontSize = 13.sp
                            )
                        }
                        perhatianList.forEach { p ->
                            Text(
                                text = "• ${p.nama} (${p.hariTanpaSetoran})",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusError
                            )
                        }
                    }
                }
            }

            Text(
                text = "Peta Capaian Hafalan Santri",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            when (val state = santriListState) {
                is SantriListUiState.Loading -> LoadingView()
                is SantriListUiState.Error -> ErrorRetryView(
                    message = state.message,
                    onRetry = { santriViewModel.loadSantri() }
                )
                is SantriListUiState.Success -> {
                    if (state.list.isEmpty()) {
                        EmptyView("Belum ada santri terdaftar.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { santri ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(santri.namaLengkap, fontWeight = FontWeight.Bold)
                                            Text("NIS: ${santri.nis}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                        }

                                        Button(
                                            onClick = { onNavigateToPeta(santri.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                        ) {
                                            Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Peta 30 Juz", fontSize = 12.sp)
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
