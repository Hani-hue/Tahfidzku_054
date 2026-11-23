package com.tahfidzku.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.model.CreateSantriRequest
import com.tahfidzku.app.data.model.UpdateSantriRequest
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.theme.BackgroundLight
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.StatusError
import com.tahfidzku.app.ui.theme.SurfaceWhite
import com.tahfidzku.app.ui.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSantriScreen(
    santriId: Int?,
    santriViewModel: SantriViewModel,
    halaqahViewModel: HalaqahViewModel,
    onNavigateBack: () -> Unit
) {
    val isEdit = santriId != null
    val santriListState by santriViewModel.listState.collectAsState()
    val halaqahListState by halaqahViewModel.listState.collectAsState()
    val formState by santriViewModel.formState.collectAsState()

    var nis by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var angkatan by remember { mutableStateOf("2026") }
    var tanggalLahir by remember { mutableStateOf("") }
    var halaqahId by remember { mutableStateOf<Int?>(null) }
    var namaWali by remember { mutableStateOf("") }
    var kontakWali by remember { mutableStateOf("") }

    var errorNis by remember { mutableStateOf<String?>(null) }
    var errorNama by remember { mutableStateOf<String?>(null) }
    var halaqahExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(santriId, santriListState) {
        if (isEdit && santriListState is SantriListUiState.Success) {
            val s = (santriListState as SantriListUiState.Success).list.find { it.id == santriId }
            if (s != null) {
                nis = s.nis
                nama = s.namaLengkap
                angkatan = s.angkatan ?: "2026"
                tanggalLahir = s.tanggalLahir ?: ""
                halaqahId = s.halaqahId
                namaWali = s.namaWali ?: ""
                kontakWali = s.kontakWali ?: ""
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
                title = if (isEdit) "Ubah Data Santri" else "Tambah Santri Baru",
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
                    AppTextField(
                        value = nis,
                        onValueChange = {
                            nis = it
                            errorNis = if (it.isBlank()) "NIS tidak boleh kosong" else null
                        },
                        label = "NIS (Nomor Induk Santri) *",
                        error = errorNis,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    AppTextField(
                        value = nama,
                        onValueChange = {
                            nama = it
                            errorNama = if (it.isBlank()) "Nama lengkap wajib diisi" else null
                        },
                        label = "Nama Lengkap Santri *",
                        error = errorNama
                    )

                    AppTextField(
                        value = angkatan,
                        onValueChange = { angkatan = it },
                        label = "Angkatan / Kelas"
                    )

                    AppTextField(
                        value = tanggalLahir,
                        onValueChange = { tanggalLahir = it },
                        label = "Tanggal Lahir (YYYY-MM-DD)",
                        placeholder = "2010-05-15"
                    )

                    // Dropdown Pilihan Halaqah
                    val halaqahList = if (halaqahListState is HalaqahListUiState.Success) {
                        (halaqahListState as HalaqahListUiState.Success).list
                    } else emptyList()

                    val selectedHalaqahNama = halaqahList.find { it.id == halaqahId }?.nama ?: "Pilih Halaqah (Opsional)"

                    ExposedDropdownMenuBox(
                        expanded = halaqahExpanded,
                        onExpandedChange = { halaqahExpanded = !halaqahExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedHalaqahNama,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Penempatan Halaqah") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = halaqahExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = halaqahExpanded,
                            onDismissRequest = { halaqahExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("- Belum Ditentukan -") },
                                onClick = {
                                    halaqahId = null
                                    halaqahExpanded = false
                                }
                            )
                            halaqahList.forEach { h ->
                                DropdownMenuItem(
                                    text = { Text(h.nama) },
                                    onClick = {
                                        halaqahId = h.id
                                        halaqahExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = "Data Kontak Wali",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    AppTextField(
                        value = namaWali,
                        onValueChange = { namaWali = it },
                        label = "Nama Orang Tua / Wali"
                    )

                    AppTextField(
                        value = kontakWali,
                        onValueChange = { kontakWali = it },
                        label = "Nomor Kontak / WhatsApp Wali",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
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
                            if (nis.isBlank()) {
                                errorNis = "NIS tidak boleh kosong"
                                return@Button
                            }
                            if (nama.isBlank()) {
                                errorNama = "Nama lengkap wajib diisi"
                                return@Button
                            }

                            if (isEdit) {
                                santriViewModel.updateSantri(
                                    id = santriId!!,
                                    request = UpdateSantriRequest(
                                        namaLengkap = nama.trim(),
                                        tanggalLahir = tanggalLahir.ifBlank { null },
                                        angkatan = angkatan.trim(),
                                        halaqahId = halaqahId,
                                        namaWali = namaWali.trim(),
                                        kontakWali = kontakWali.trim()
                                    )
                                )
                            } else {
                                santriViewModel.createSantri(
                                    CreateSantriRequest(
                                        nis = nis.trim(),
                                        namaLengkap = nama.trim(),
                                        tanggalLahir = tanggalLahir.ifBlank { null },
                                        angkatan = angkatan.trim(),
                                        halaqahId = halaqahId,
                                        namaWali = namaWali.trim(),
                                        kontakWali = kontakWali.trim()
                                    )
                                )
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
                            Text(if (isEdit) "Simpan Perubahan" else "Tambah Santri", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
