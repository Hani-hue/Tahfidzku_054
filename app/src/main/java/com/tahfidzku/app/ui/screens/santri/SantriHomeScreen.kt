package com.tahfidzku.app.ui.screens.santri

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.AuthViewModel
import com.tahfidzku.app.ui.viewmodel.ProgressUiState
import com.tahfidzku.app.ui.viewmodel.ProgressViewModel

@Composable
fun SantriHomeScreen(
    progressViewModel: ProgressViewModel,
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit
) {
    val session by authViewModel.userSession.collectAsState()
    val progressState by progressViewModel.progressState.collectAsState()

    LaunchedEffect(session) {
        val santriId = session?.santriId ?: 1
        progressViewModel.loadSantriProgress(santriId)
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
        }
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

                    Text(
                        text = "Pencapaian Hafalan Anda (FR-20)",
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

                    Spacer(Modifier.height(8.dp))

                    // Shortcut ke Peta 30 Juz
                    Button(
                        onClick = { onNavigate(Screen.PetaHafalan.route) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.AutoStories, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Buka Visualisasi Peta 30 Juz", fontWeight = FontWeight.Bold)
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
