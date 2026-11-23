package com.tahfidzku.app.ui.screens.ustadz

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.data.model.Santri
import com.tahfidzku.app.ui.components.*
import com.tahfidzku.app.ui.navigation.Screen
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.*

@Composable
fun UstadzHomeScreen(
    santriViewModel: SantriViewModel,
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit
) {
    val session by authViewModel.userSession.collectAsState()
    val santriListState by santriViewModel.listState.collectAsState()
    val searchQuery by santriViewModel.searchQuery.collectAsState()

    LaunchedEffect(Unit) {
        santriViewModel.loadSantri()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Beranda Ustadz",
                actions = {
                    IconButton(onClick = { onNavigate(Screen.Profil.route) }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil", tint = SurfaceWhite)
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentRoute = Screen.UstadzHome.route,
                role = "USTADZ",
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate(Screen.InputSetoran.createRoute(null)) },
                containerColor = PrimaryGreen,
                contentColor = SurfaceWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Input Setoran Cepat")
            }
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
            // Header Card
            Card(
                colors = CardDefaults.cardColors(containerColor = PrimaryGreen),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Ahlan wa Sahlan, ${session?.namaTampil ?: "Ustadz"}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SurfaceWhite
                    )
                    Text(
                        text = "Kelompok Halaqah Binaan Anda",
                        style = MaterialTheme.typography.bodySmall,
                        color = SurfaceWhite.copy(alpha = 0.85f)
                    )
                }
            }

            SearchFilterBar(
                query = searchQuery,
                onQueryChange = { santriViewModel.onSearchQueryChange(it) },
                placeholder = "Cari nama santri di halaqah..."
            )

            Text(
                text = "Daftar Santri Halaqah",
                style = MaterialTheme.typography.titleSmall,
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
                        EmptyView("Belum ada santri di halaqah ini.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.list) { santri ->
                                UstadzSantriCard(
                                    santri = santri,
                                    onInputSetoran = {
                                        onNavigate(Screen.InputSetoran.createRoute(santri.id))
                                    },
                                    onViewPeta = {
                                        onNavigate(Screen.PetaHafalan.createRoute(santri.id))
                                    }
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
fun UstadzSantriCard(
    santri: Santri,
    onInputSetoran: () -> Unit,
    onViewPeta: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = santri.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NIS: ${santri.nis} • Halaqah: ${santri.halaqah?.nama ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onInputSetoran,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Input Setoran", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onViewPeta,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen),
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp)
                ) {
                    Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Peta 30 Juz", fontSize = 12.sp)
                }
            }
        }
    }
}
