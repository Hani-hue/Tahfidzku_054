package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.repository.KehadiranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface KehadiranListUiState {
    object Loading : KehadiranListUiState
    data class Success(val list: List<Kehadiran>, val rekap: RekapKehadiran?) : KehadiranListUiState
    data class Error(val message: String) : KehadiranListUiState
}

class KehadiranViewModel(private val repository: KehadiranRepository) : ViewModel() {

    private val _listState = MutableStateFlow<KehadiranListUiState>(KehadiranListUiState.Loading)
    val listState: StateFlow<KehadiranListUiState> = _listState.asStateFlow()

    private val _actionState = MutableStateFlow<FormActionUiState>(FormActionUiState.Idle)
    val actionState: StateFlow<FormActionUiState> = _actionState.asStateFlow()

    private val _selectedTanggal = MutableStateFlow(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    val selectedTanggal: StateFlow<String> = _selectedTanggal.asStateFlow()

    fun loadKehadiran(halaqahId: Int? = null, santriId: Int? = null) {
        viewModelScope.launch {
            _listState.value = KehadiranListUiState.Loading
            val listRes = repository.getKehadiranList(
                santriId = santriId,
                halaqahId = halaqahId,
                tanggal = _selectedTanggal.value
            )
            val rekapRes = repository.getRekapKehadiran(halaqahId, santriId)

            if (listRes.isSuccess) {
                _listState.value = KehadiranListUiState.Success(
                    list = listRes.getOrDefault(emptyList()),
                    rekap = rekapRes.getOrNull()
                )
            } else {
                _listState.value = KehadiranListUiState.Error(listRes.exceptionOrNull()?.message ?: "Gagal memuat presensi")
            }
        }
    }

    fun setTanggal(newTanggal: String, halaqahId: Int? = null, santriId: Int? = null) {
        _selectedTanggal.value = newTanggal
        loadKehadiran(halaqahId, santriId)
    }

    fun recordPresensi(santriId: Int, halaqahId: Int, status: String, keterangan: String? = null) {
        viewModelScope.launch {
            val req = CreateKehadiranRequest(santriId, halaqahId, _selectedTanggal.value, status, keterangan)
            val result = repository.createKehadiran(req)
            result.onSuccess {
                loadKehadiran(halaqahId, null)
            }.onFailure {
                _actionState.value = FormActionUiState.Error(it.message ?: "Gagal mencatat presensi")
            }
        }
    }

    fun recordBatchPresensi(halaqahId: Int, items: List<BatchPresensiItem>) {
        viewModelScope.launch {
            _actionState.value = FormActionUiState.Loading
            val req = BatchKehadiranRequest(halaqahId, _selectedTanggal.value, items)
            val result = repository.createBatchKehadiran(req)
            result.onSuccess {
                _actionState.value = FormActionUiState.Success("Presensi berhasil disimpan")
                loadKehadiran(halaqahId, null)
            }.onFailure {
                _actionState.value = FormActionUiState.Error(it.message ?: "Gagal menyimpan presensi")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = FormActionUiState.Idle
    }
}
