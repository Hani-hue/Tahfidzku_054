package com.tahfidzku.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.model.CreateHalaqahRequest
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.theme.BackgroundLight
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.StatusError
import com.tahfidzku.app.ui.theme.SurfaceWhite
import com.tahfidzku.app.ui.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHalaqahScreen(
    halaqahId: Int?,
    halaqahViewModel: HalaqahViewModel,
    ustadzViewModel: UstadzViewModel,
    onNavigateBack: () -> Unit
) {
    val isEdit = halaqahId != null
    val halaqahListState by halaqahViewModel.listState.collectAsState()
    val ustadzListState by ustadzViewModel.listState.collectAsState()
    val formState by halaqahViewModel.formState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var ustadzId by remember { mutableStateOf<Int?>(null) }
    var jadwal by remember { mutableStateOf("") }
    var tahunAjaran by remember { mutableStateOf("2026/2027") }

    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorUstadz by remember { mutableStateOf<String?>(null) }
    var errorJadwal by remember { mutableStateOf<String?>(null) }
    var errorTahunAjaran by remember { mutableStateOf<String?>(null) }

    var ustadzExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(halaqahId, halaqahListState) {
        if (isEdit && halaqahListState is HalaqahListUiState.Success) {
            val h = (halaqahListState as HalaqahListUiState.Success).list.find { it.id == halaqahId }
            if (h != null) {
                nama = h.nama
                ustadzId = h.ustadzId
                jadwal = h.jadwal ?: ""
                tahunAjaran = h.tahunAjaran
            }
        }
    }

    LaunchedEffect(formState) {
        if (formState is FormActionUiState.Success) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) "Ubah Data Halaqah" else "Tambah Halaqah Baru",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Data Halaqah (Wajib Terisi Semua)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    AppTextField(
                        value = nama,
                        onValueChange = {
                            nama = it
                            errorNama = if (it.isBlank()) "Nama halaqah wajib diisi *" else null
                        },
                        label = "Nama Halaqah *",
                        placeholder = "Contoh: Halaqah Abu Bakar",
                        error = errorNama
                    )

                    // Dropdown Pilihan Ustadz (Wajib Dipilih)
                    val ustadzList = if (ustadzListState is UstadzListUiState.Success) {
                        (ustadzListState as UstadzListUiState.Success).list
                    } else emptyList()

                    val selectedUstadzNama = ustadzList.find { it.id == ustadzId }?.namaLengkap ?: "Pilih Ustadz Pembimbing *"

                    Column {
                        ExposedDropdownMenuBox(
                            expanded = ustadzExpanded,
                            onExpandedChange = { ustadzExpanded = !ustadzExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedUstadzNama,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Ustadz Pembimbing *") },
                                isError = errorUstadz != null,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ustadzExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = ustadzExpanded,
                                onDismissRequest = { ustadzExpanded = false }
                            ) {
                                ustadzList.forEach { u ->
                                    DropdownMenuItem(
                                        text = { Text(u.namaLengkap) },
                                        onClick = {
                                            ustadzId = u.id
                                            errorUstadz = null
                                            ustadzExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        if (errorUstadz != null) {
                            Text(
                                text = errorUstadz!!,
                                color = StatusError,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                            )
                        }
                    }

                    AppTextField(
                        value = jadwal,
                        onValueChange = {
                            jadwal = it
                            errorJadwal = if (it.isBlank()) "Jadwal halaqah wajib diisi *" else null
                        },
                        label = "Jadwal Setoran Halaqah *",
                        placeholder = "Ba'da Subuh & Ba'da Maghrib",
                        error = errorJadwal
                    )

                    AppTextField(
                        value = tahunAjaran,
                        onValueChange = {
                            tahunAjaran = it
                            errorTahunAjaran = if (it.isBlank()) "Tahun ajaran wajib diisi *" else null
                        },
                        label = "Tahun Ajaran *",
                        placeholder = "2026/2027",
                        error = errorTahunAjaran
                    )

                    if (formState is FormActionUiState.Error) {
                        Text(
                            text = (formState as FormActionUiState.Error).message,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            var valid = true
                            if (nama.isBlank()) {
                                errorNama = "Nama halaqah wajib diisi"
                                valid = false
                            }
                            if (ustadzId == null) {
                                errorUstadz = "Ustadz pembimbing wajib dipilih"
                                valid = false
                            }
                            if (jadwal.isBlank()) {
                                errorJadwal = "Jadwal halaqah wajib diisi"
                                valid = false
                            }
                            if (tahunAjaran.isBlank()) {
                                errorTahunAjaran = "Tahun ajaran wajib diisi"
                                valid = false
                            }

                            if (!valid) return@Button

                            val req = CreateHalaqahRequest(
                                nama = nama.trim(),
                                ustadzId = ustadzId,
                                jadwal = jadwal.trim(),
                                tahunAjaran = tahunAjaran.trim()
                            )
                            if (isEdit) {
                                halaqahViewModel.updateHalaqah(halaqahId!!, req)
                            } else {
                                halaqahViewModel.createHalaqah(req)
                            }
                        },
                        enabled = formState !is FormActionUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (formState is FormActionUiState.Loading) {
                            CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(20.dp))
                        } else {
                            Text(if (isEdit) "Simpan Perubahan" else "Tambah Halaqah", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
