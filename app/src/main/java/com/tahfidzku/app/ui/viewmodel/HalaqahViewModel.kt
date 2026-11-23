package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.model.CreateHalaqahRequest
import com.tahfidzku.app.data.model.Halaqah
import com.tahfidzku.app.data.repository.HalaqahRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HalaqahListUiState {
    object Loading : HalaqahListUiState
    data class Success(val list: List<Halaqah>) : HalaqahListUiState
    data class Error(val message: String) : HalaqahListUiState
}

class HalaqahViewModel(private val repository: HalaqahRepository) : ViewModel() {

    private val _listState = MutableStateFlow<HalaqahListUiState>(HalaqahListUiState.Loading)
    val listState: StateFlow<HalaqahListUiState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow<FormActionUiState>(FormActionUiState.Idle)
    val formState: StateFlow<FormActionUiState> = _formState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadHalaqah()
    }

    fun loadHalaqah() {
        viewModelScope.launch {
            _listState.value = HalaqahListUiState.Loading
            val result = repository.getHalaqahList(_searchQuery.value.ifBlank { null })
            result.onSuccess {
                _listState.value = HalaqahListUiState.Success(it)
            }.onFailure {
                _listState.value = HalaqahListUiState.Error(it.message ?: "Gagal memuat halaqah")
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadHalaqah()
        }
    }

    fun createHalaqah(request: CreateHalaqahRequest) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.createHalaqah(request)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Halaqah ${it.nama} berhasil dibuat")
                loadHalaqah()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal membuat halaqah")
            }
        }
    }

    fun updateHalaqah(id: Int, request: CreateHalaqahRequest) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.updateHalaqah(id, request)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Data halaqah berhasil diperbarui")
                loadHalaqah()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal memperbarui halaqah")
            }
        }
    }

    fun deleteHalaqah(id: Int) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.deleteHalaqah(id)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Halaqah berhasil dihapus")
                loadHalaqah()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal menghapus halaqah")
            }
        }
    }

    fun assignSantriToHalaqah(halaqahId: Int, santriIds: List<Int>) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.assignSantri(halaqahId, santriIds)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Santri berhasil ditempatkan ke halaqah")
                loadHalaqah()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal menempatkan santri")
            }
        }
    }

    fun resetFormState() {
        _formState.value = FormActionUiState.Idle
    }
}
