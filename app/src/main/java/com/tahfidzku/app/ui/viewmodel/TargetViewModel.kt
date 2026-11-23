package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.model.CreateTargetRequest
import com.tahfidzku.app.data.model.TargetHafalan
import com.tahfidzku.app.data.repository.TargetRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TargetListUiState {
    object Loading : TargetListUiState
    data class Success(val list: List<TargetHafalan>) : TargetListUiState
    data class Error(val message: String) : TargetListUiState
}

class TargetViewModel(private val repository: TargetRepository) : ViewModel() {

    private val _listState = MutableStateFlow<TargetListUiState>(TargetListUiState.Loading)
    val listState: StateFlow<TargetListUiState> = _listState.asStateFlow()

    private val _actionState = MutableStateFlow<FormActionUiState>(FormActionUiState.Idle)
    val actionState: StateFlow<FormActionUiState> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadTarget()
    }

    fun loadTarget(tipe: String? = null, subjekId: Int? = null) {
        viewModelScope.launch {
            _listState.value = TargetListUiState.Loading
            val result = repository.getTargetList(
                tipe = tipe,
                subjekId = subjekId,
                search = _searchQuery.value.ifBlank { null }
            )
            result.onSuccess {
                _listState.value = TargetListUiState.Success(it)
            }.onFailure {
                _listState.value = TargetListUiState.Error(it.message ?: "Gagal memuat target hafalan")
            }
        }
    }

    fun onSearchChange(newQuery: String, tipe: String? = null, subjekId: Int? = null) {
        _searchQuery.value = newQuery
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadTarget(tipe, subjekId)
        }
    }

    fun createTarget(request: CreateTargetRequest) {
        viewModelScope.launch {
            _actionState.value = FormActionUiState.Loading
            val result = repository.createTarget(request)
            result.onSuccess {
                _actionState.value = FormActionUiState.Success("Target hafalan berhasil ditetapkan")
                loadTarget()
            }.onFailure {
                _actionState.value = FormActionUiState.Error(it.message ?: "Gagal membuat target")
            }
        }
    }

    fun deleteTarget(id: Int) {
        viewModelScope.launch {
            _actionState.value = FormActionUiState.Loading
            val result = repository.deleteTarget(id)
            result.onSuccess {
                _actionState.value = FormActionUiState.Success("Target berhasil dihapus")
                loadTarget()
            }.onFailure {
                _actionState.value = FormActionUiState.Error(it.message ?: "Gagal menghapus target")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = FormActionUiState.Idle
    }
}
