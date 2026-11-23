package com.tahfidzku.app.ui.screens.ustadz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.components.StatusBadge
import com.tahfidzku.app.ui.theme.*
import com.tahfidzku.app.ui.viewmodel.FormActionUiState
import com.tahfidzku.app.ui.viewmodel.SantriListUiState
import com.tahfidzku.app.ui.viewmodel.SantriViewModel
import com.tahfidzku.app.ui.viewmodel.SetoranViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputSetoranScreen(
    initialSantriId: Int?,
    setoranViewModel: SetoranViewModel,
    santriViewModel: SantriViewModel,
    onNavigateBack: () -> Unit
) {
    val formState by setoranViewModel.formState.collectAsState()
    val actionState by setoranViewModel.actionState.collectAsState()
    val surahList by setoranViewModel.surahList.collectAsState()
    val santriListState by santriViewModel.listState.collectAsState()

    var santriDropdownExpanded by remember { mutableStateOf(false) }
    var surahDropdownExpanded by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(initialSantriId) {
        if (initialSantriId != null && initialSantriId != 0) {
            setoranViewModel.updateForm(santriId = initialSantriId)
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is FormActionUiState.Success) {
            snackbarHostState.showSnackbar((actionState as FormActionUiState.Success).message)
            setoranViewModel.resetActionState()
            onNavigateBack()
        }
    }

    val santriList = if (santriListState is SantriListUiState.Success) {
        (santriListState as SantriListUiState.Success).list
    } else emptyList()

    val selectedSantri = santriList.find { it.id == formState.santriId }
    val selectedSurah = surahList.find { it.nomor == formState.surahAwal }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Input Setoran Cepat (4 Langkah)",
                canNavigateBack = true,
                navigateUp = onNavigateBack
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
            // LANGKAH 1: PILIH SANTRI & JENIS SETORAN
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Langkah 1: Santri & Jenis Setoran",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    ExposedDropdownMenuBox(
                        expanded = santriDropdownExpanded,
                        onExpandedChange = { santriDropdownExpanded = !santriDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedSantri?.namaLengkap ?: "Pilih Santri *",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Nama Santri") },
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
                                        setoranViewModel.updateForm(santriId = s.id)
                                        santriDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Pilihan Jenis Setoran: ZIYADAH / SABQI / MANZIL
                    Text("Jenis Setoran:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("ZIYADAH" to "Ziyadah (Baru)", "SABQI" to "Sabqi (Dekat)", "MANZIL" to "Manzil (Lama)").forEach { (key, label) ->
                            FilterChip(
                                selected = formState.jenis == key,
                                onClick = { setoranViewModel.updateForm(jenis = key) },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // LANGKAH 2: SURAH & RENTANG AYAT (VALIDASI OTOMATIS)
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Langkah 2: Surah & Rentang Ayat",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    // Pilihan Surah
                    ExposedDropdownMenuBox(
                        expanded = surahDropdownExpanded,
                        onExpandedChange = { surahDropdownExpanded = !surahDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedSurah?.let { "${it.nomor}. ${it.namaLatin} (${it.namaArab}) - ${it.jumlahAyat} ayat" } ?: "Pilih Surah",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Surah Al-Qur'an") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = surahDropdownExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = surahDropdownExpanded,
                            onDismissRequest = { surahDropdownExpanded = false }
                        ) {
                            surahList.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.nomor}. ${s.namaLatin} (${s.namaArab}) - ${s.jumlahAyat} ayat") },
                                    onClick = {
                                        setoranViewModel.updateForm(
                                            surahAwal = s.nomor,
                                            surahAkhir = s.nomor,
                                            ayatAwal = 1,
                                            ayatAkhir = minOf(10, s.jumlahAyat)
                                        )
                                        surahDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Input Ayat Awal dan Ayat Akhir
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppTextField(
                            value = formState.ayatAwal.toString(),
                            onValueChange = {
                                val v = it.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 1
                                setoranViewModel.updateForm(ayatAwal = v)
                            },
                            label = "Ayat Awal",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )

                        AppTextField(
                            value = formState.ayatAkhir.toString(),
                            onValueChange = {
                                val v = it.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 1
                                setoranViewModel.updateForm(ayatAkhir = v)
                            },
                            label = "Ayat Akhir",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (formState.errorAyat != null) {
                        Text(
                            text = formState.errorAyat!!,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        val jmlAyat = maxOf(0, formState.ayatAkhir - formState.ayatAwal + 1)
                        Text(
                            text = "Total hafalan yang disetor: $jmlAyat ayat",
                            color = PrimaryGreen,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // LANGKAH 3: PENILAIAN (KELANCARAN, TAJWID, MAKHRAJ)
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Langkah 3: Penilaian Setoran",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                        StatusBadge(status = formState.predikat)
                    }

                    Text(
                        text = "Nilai Rata-rata: ${formState.nilaiRataRata} • Status: ${formState.statusOtomatis}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppTextField(
                            value = formState.nilaiKelancaran.toString(),
                            onValueChange = {
                                val v = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 0
                                setoranViewModel.updateForm(nilaiKelancaran = v.coerceIn(0, 100))
                            },
                            label = "Kelancaran",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        AppTextField(
                            value = formState.nilaiTajwid.toString(),
                            onValueChange = {
                                val v = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 0
                                setoranViewModel.updateForm(nilaiTajwid = v.coerceIn(0, 100))
                            },
                            label = "Tajwid",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        AppTextField(
                            value = formState.nilaiMakhraj.toString(),
                            onValueChange = {
                                val v = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 0
                                setoranViewModel.updateForm(nilaiMakhraj = v.coerceIn(0, 100))
                            },
                            label = "Makhraj",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AppTextField(
                        value = formState.jumlahKesalahan.toString(),
                        onValueChange = {
                            val v = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 0
                            setoranViewModel.updateForm(jumlahKesalahan = v)
                        },
                        label = "Jumlah Kesalahan Bacaan",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }

            // LANGKAH 4: CATATAN & SIMPAN
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Langkah 4: Catatan & Simpan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    AppTextField(
                        value = formState.catatan,
                        onValueChange = { setoranViewModel.updateForm(catatan = it) },
                        label = "Catatan Koreksi (misal: bagian yang perlu diperbaiki)",
                        singleLine = false
                    )

                    if (actionState is FormActionUiState.Error) {
                        Text(
                            text = (actionState as FormActionUiState.Error).message,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            setoranViewModel.submitSetoran {
                                // Handled in LaunchedEffect
                            }
                        },
                        enabled = actionState !is FormActionUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (actionState is FormActionUiState.Loading) {
                            CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Simpan Setoran", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
