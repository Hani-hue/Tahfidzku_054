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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.data.model.CreateUstadzRequest
import com.tahfidzku.app.data.model.UpdateUstadzRequest
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.theme.BackgroundLight
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.StatusError
import com.tahfidzku.app.ui.theme.SurfaceWhite
import com.tahfidzku.app.ui.viewmodel.FormActionUiState
import com.tahfidzku.app.ui.viewmodel.UstadzListUiState
import com.tahfidzku.app.ui.viewmodel.UstadzViewModel

@Composable
fun FormUstadzScreen(
    ustadzId: Int?,
    viewModel: UstadzViewModel,
    onNavigateBack: () -> Unit
) {
    val isEdit = ustadzId != null
    val ustadzListState by viewModel.listState.collectAsState()
    val formState by viewModel.formState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var kontak by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorKontak by remember { mutableStateOf<String?>(null) }
    var errorUsername by remember { mutableStateOf<String?>(null) }
    var errorPassword by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(ustadzId, ustadzListState) {
        if (isEdit && ustadzListState is UstadzListUiState.Success) {
            val u = (ustadzListState as UstadzListUiState.Success).list.find { it.id == ustadzId }
            if (u != null) {
                nama = u.namaLengkap
                kontak = u.kontak ?: ""
                username = u.user?.username ?: ""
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
                title = if (isEdit) "Ubah Data Ustadz" else "Tambah Ustadz Baru",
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
                        value = nama,
                        onValueChange = {
                            nama = it
                            errorNama = if (it.isBlank()) "Nama lengkap wajib diisi" else null
                        },
                        label = "Nama Lengkap Ustadz *",
                        error = errorNama
                    )

                    AppTextField(
                        value = kontak,
                        onValueChange = {
                            kontak = it
                            errorKontak = if (it.isBlank()) "Nomor kontak / WhatsApp wajib diisi *" else null
                        },
                        label = "Nomor Telepon / WhatsApp *",
                        placeholder = "081234567890",
                        error = errorKontak,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    if (!isEdit) {
                        AppTextField(
                            value = username,
                            onValueChange = {
                                username = it
                                errorUsername = if (it.isBlank()) "Username wajib diisi *" else null
                            },
                            label = "Username Akun Login *",
                            error = errorUsername
                        )

                        AppTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                errorPassword = if (it.isBlank()) "Kata sandi wajib diisi *" else null
                            },
                            label = "Kata Sandi Akun *",
                            placeholder = "Minimal 6 karakter",
                            error = errorPassword,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                    }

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
                                errorNama = "Nama lengkap wajib diisi"
                                valid = false
                            }
                            if (kontak.isBlank()) {
                                errorKontak = "Nomor kontak wajib diisi"
                                valid = false
                            }
                            if (!isEdit && username.isBlank()) {
                                errorUsername = "Username wajib diisi"
                                valid = false
                            }
                            if (!isEdit && password.isBlank()) {
                                errorPassword = "Kata sandi wajib diisi"
                                valid = false
                            }

                            if (!valid) return@Button

                            if (isEdit) {
                                viewModel.updateUstadz(
                                    id = ustadzId!!,
                                    request = UpdateUstadzRequest(
                                        namaLengkap = nama.trim(),
                                        kontak = kontak.trim()
                                    )
                                )
                            } else {
                                viewModel.createUstadz(
                                    CreateUstadzRequest(
                                        namaLengkap = nama.trim(),
                                        kontak = kontak.trim(),
                                        username = username.trim(),
                                        password = password.ifBlank { null }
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
                            Text(if (isEdit) "Simpan Perubahan" else "Tambah Ustadz", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
