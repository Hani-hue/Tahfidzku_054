package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.model.CreateSantriRequest
import com.tahfidzku.app.data.model.CsvSantriItem
import com.tahfidzku.app.data.model.Santri
import com.tahfidzku.app.data.model.UpdateSantriRequest
import com.tahfidzku.app.data.repository.SantriRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SantriListUiState {
    object Loading : SantriListUiState
    data class Success(val list: List<Santri>) : SantriListUiState
    data class Error(val message: String) : SantriListUiState
}

sealed interface FormActionUiState {
    object Idle : FormActionUiState
    object Loading : FormActionUiState
    data class Success(val message: String) : FormActionUiState
    data class Error(val message: String) : FormActionUiState
}

class SantriViewModel(private val repository: SantriRepository) : ViewModel() {

    private val _listState = MutableStateFlow<SantriListUiState>(SantriListUiState.Loading)
    val listState: StateFlow<SantriListUiState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow<FormActionUiState>(FormActionUiState.Idle)
    val formState: StateFlow<FormActionUiState> = _formState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedHalaqahId = MutableStateFlow<Int?>(null)
    val selectedHalaqahId: StateFlow<Int?> = _selectedHalaqahId.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadSantri()
    }

    fun loadSantri() {
        viewModelScope.launch {
            _listState.value = SantriListUiState.Loading
            val result = repository.getSantriList(
                search = _searchQuery.value.ifBlank { null },
                halaqahId = _selectedHalaqahId.value
            )
            result.onSuccess {
                _listState.value = SantriListUiState.Success(it)
            }.onFailure {
                _listState.value = SantriListUiState.Error(it.message ?: "Gagal memuat data santri")
            }
        }
    }

    // NFR-04: Debounce pencarian sekitar 300 ms
    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadSantri()
        }
    }

    fun onHalaqahFilterChange(halaqahId: Int?) {
        _selectedHalaqahId.value = halaqahId
        loadSantri()
    }

    fun createSantri(request: CreateSantriRequest) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.createSantri(request)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Santri ${it.namaLengkap} berhasil ditambahkan")
                loadSantri()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal menambahkan santri")
            }
        }
    }

    fun updateSantri(id: Int, request: UpdateSantriRequest) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.updateSantri(id, request)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Data santri berhasil diperbarui")
                loadSantri()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal memperbarui santri")
            }
        }
    }

    fun deleteSantri(id: Int) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.deleteSantri(id)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Santri berhasil dihapus")
                loadSantri()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal menghapus santri")
            }
        }
    }

    // FR-21: Impor santri dari berkas CSV
    fun importCsv(csvItems: List<CsvSantriItem>) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.importCsv(csvItems)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Berhasil mengimpor data santri dari CSV")
                loadSantri()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal mengimpor CSV")
            }
        }
    }

    fun resetFormState() {
        _formState.value = FormActionUiState.Idle
    }
}
