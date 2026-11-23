package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.local.UserSession
import com.tahfidzku.app.data.model.ChangePasswordRequest
import com.tahfidzku.app.data.model.LoginRequest
import com.tahfidzku.app.data.model.RegisterWaliRequest
import com.tahfidzku.app.data.model.User
import com.tahfidzku.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val user: User) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    val userSession: StateFlow<UserSession?> = authRepository.sessionStream
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _loginState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val loginState: StateFlow<AuthUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val registerState: StateFlow<AuthUiState> = _registerState.asStateFlow()

    private val _changePassState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val changePassState: StateFlow<AuthUiState> = _changePassState.asStateFlow()

    fun resetState() {
        _loginState.value = AuthUiState.Idle
        _registerState.value = AuthUiState.Idle
        _changePassState.value = AuthUiState.Idle
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _loginState.value = AuthUiState.Error("Username dan kata sandi wajib diisi")
            return
        }

        viewModelScope.launch {
            _loginState.value = AuthUiState.Loading
            val result = authRepository.login(LoginRequest(username.trim(), password))
            result.onSuccess { user ->
                _loginState.value = AuthUiState.Success(user)
            }.onFailure { err ->
                _loginState.value = AuthUiState.Error(err.message ?: "Login gagal")
            }
        }
    }

    fun registerWali(kode: String, nama: String, kontak: String, username: String, pass: String) {
        if (kode.isBlank() || nama.isBlank() || username.isBlank() || pass.isBlank()) {
            _registerState.value = AuthUiState.Error("Seluruh kolom wajib diisi")
            return
        }
        if (pass.length < 8) {
            _registerState.value = AuthUiState.Error("Kata sandi minimal 8 karakter")
            return
        }

        viewModelScope.launch {
            _registerState.value = AuthUiState.Loading
            val request = RegisterWaliRequest(kode.trim(), nama.trim(), kontak.trim(), username.trim(), pass)
            val result = authRepository.registerWali(request)
            result.onSuccess { user ->
                _registerState.value = AuthUiState.Success(user)
            }.onFailure { err ->
                _registerState.value = AuthUiState.Error(err.message ?: "Pendaftaran gagal")
            }
        }
    }

    fun changePassword(passLama: String, passBaru: String, konfirmasi: String) {
        if (passLama.isBlank() || passBaru.isBlank()) {
            _changePassState.value = AuthUiState.Error("Kata sandi lama dan baru wajib diisi")
            return
        }
        if (passBaru.length < 8) {
            _changePassState.value = AuthUiState.Error("Kata sandi baru minimal 8 karakter")
            return
        }
        if (passBaru != konfirmasi) {
            _changePassState.value = AuthUiState.Error("Konfirmasi kata sandi tidak cocok")
            return
        }

        viewModelScope.launch {
            _changePassState.value = AuthUiState.Loading
            val result = authRepository.changePassword(ChangePasswordRequest(passLama, passBaru))
            result.onSuccess {
                _changePassState.value = AuthUiState.Success(User(0, "", "", "", ""))
            }.onFailure { err ->
                _changePassState.value = AuthUiState.Error(err.message ?: "Gagal mengganti kata sandi")
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLoggedOut()
        }
    }
}
