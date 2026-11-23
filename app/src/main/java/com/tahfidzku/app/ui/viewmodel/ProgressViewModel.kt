package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.model.SantriPerluPerhatian
import com.tahfidzku.app.data.model.SantriProgressData
import com.tahfidzku.app.data.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ProgressUiState {
    object Loading : ProgressUiState
    data class Success(val data: SantriProgressData) : ProgressUiState
    data class Error(val message: String) : ProgressUiState
}

sealed interface PerhatianListUiState {
    object Loading : PerhatianListUiState
    data class Success(val list: List<SantriPerluPerhatian>) : PerhatianListUiState
    data class Error(val message: String) : PerhatianListUiState
}

class ProgressViewModel(private val repository: ProgressRepository) : ViewModel() {

    private val _progressState = MutableStateFlow<ProgressUiState>(ProgressUiState.Loading)
    val progressState: StateFlow<ProgressUiState> = _progressState.asStateFlow()

    private val _perluPerhatianState = MutableStateFlow<PerhatianListUiState>(PerhatianListUiState.Loading)
    val perluPerhatianState: StateFlow<PerhatianListUiState> = _perluPerhatianState.asStateFlow()

    fun loadSantriProgress(santriId: Int) {
        viewModelScope.launch {
            _progressState.value = ProgressUiState.Loading
            val result = repository.getSantriProgress(santriId)
            result.onSuccess {
                _progressState.value = ProgressUiState.Success(it)
            }.onFailure {
                _progressState.value = ProgressUiState.Error(it.message ?: "Gagal memuat progress santri")
            }
        }
    }

    fun loadSantriPerluPerhatian(halaqahId: Int? = null, batasHari: Int = 7) {
        viewModelScope.launch {
            _perluPerhatianState.value = PerhatianListUiState.Loading
            val result = repository.getSantriPerluPerhatian(halaqahId, batasHari)
            result.onSuccess {
                _perluPerhatianState.value = PerhatianListUiState.Success(it)
            }.onFailure {
                _perluPerhatianState.value = PerhatianListUiState.Error(it.message ?: "Gagal memuat data perhatian")
            }
        }
    }
}
