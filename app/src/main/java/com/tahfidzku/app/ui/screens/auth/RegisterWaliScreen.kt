package com.tahfidzku.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.tahfidzku.app.ui.components.AppTextField
import com.tahfidzku.app.ui.components.AppTopBar
import com.tahfidzku.app.ui.theme.BackgroundLight
import com.tahfidzku.app.ui.theme.PrimaryGreen
import com.tahfidzku.app.ui.theme.StatusError
import com.tahfidzku.app.ui.theme.SurfaceWhite
import com.tahfidzku.app.ui.viewmodel.AuthUiState
import com.tahfidzku.app.ui.viewmodel.AuthViewModel

@Composable
fun RegisterWaliScreen(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onRegisterSuccess: (role: String) -> Unit
) {
    var kodeUndangan by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var kontak by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val registerState by viewModel.registerState.collectAsState()

    LaunchedEffect(registerState) {
        if (registerState is AuthUiState.Success) {
            val user = (registerState as AuthUiState.Success).user
            onRegisterSuccess(user.role)
            viewModel.resetState()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Daftar Akun Wali Santri",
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
            Text(
                text = "Pendaftaran Wali dengan Kode Undangan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Kode undangan didapatkan dari pihak pengurus pesantren/Admin untuk menautkan akun dengan santri.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AppTextField(
                        value = kodeUndangan,
                        onValueChange = { kodeUndangan = it.uppercase() },
                        label = "Kode Undangan (cth: WALI-001A9F)"
                    )

                    AppTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = "Nama Lengkap Wali"
                    )

                    AppTextField(
                        value = kontak,
                        onValueChange = { kontak = it },
                        label = "Nomor WhatsApp / Kontak",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    AppTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = "Username Pilihan"
                    )

                    AppTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Kata Sandi (min. 8 karakter)",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    if (registerState is AuthUiState.Error) {
                        Text(
                            text = (registerState as AuthUiState.Error).message,
                            color = StatusError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            viewModel.registerWali(kodeUndangan, nama, kontak, username, password)
                        },
                        enabled = registerState !is AuthUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        if (registerState is AuthUiState.Loading) {
                            CircularProgressIndicator(color = SurfaceWhite, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Daftar & Hubungkan Santri", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
