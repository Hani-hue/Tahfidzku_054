package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.local.FileStorageManager
import com.tahfidzku.app.data.model.KodeUndangan
import com.tahfidzku.app.data.model.LaporanSantri
import com.tahfidzku.app.data.model.Setoran
import com.tahfidzku.app.data.repository.LaporanRepository
import com.tahfidzku.app.data.repository.SetoranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed interface LaporanListUiState {
    object Loading : LaporanListUiState
    data class Success(val list: List<LaporanSantri>) : LaporanListUiState
    data class Error(val message: String) : LaporanListUiState
}

sealed interface ExportActionState {
    object Idle : ExportActionState
    object Loading : ExportActionState
    data class Success(val file: File, val message: String) : ExportActionState
    data class Error(val message: String) : ExportActionState
}

class LaporanViewModel(
    private val repository: LaporanRepository,
    private val setoranRepository: SetoranRepository,
    private val fileStorageManager: FileStorageManager
) : ViewModel() {

    private val _listState = MutableStateFlow<LaporanListUiState>(LaporanListUiState.Loading)
    val listState: StateFlow<LaporanListUiState> = _listState.asStateFlow()

    private val _exportState = MutableStateFlow<ExportActionState>(ExportActionState.Idle)
    val exportState: StateFlow<ExportActionState> = _exportState.asStateFlow()

    private val _kodeUndanganList = MutableStateFlow<List<KodeUndangan>>(emptyList())
    val kodeUndanganList: StateFlow<List<KodeUndangan>> = _kodeUndanganList.asStateFlow()

    init {
        loadLaporan()
    }

    fun loadLaporan(santriId: Int? = null, halaqahId: Int? = null) {
        viewModelScope.launch {
            _listState.value = LaporanListUiState.Loading
            val result = repository.getLaporan(santriId, halaqahId)
            result.onSuccess {
                _listState.value = LaporanListUiState.Success(it)
            }.onFailure {
                _listState.value = LaporanListUiState.Error(it.message ?: "Gagal memuat laporan")
            }
        }
    }

    // FR-41: Export Rapor Tahfidz PDF & Simpan ke Penyimpanan Lokal
    fun exportRaporPdf(laporan: LaporanSantri) {
        viewModelScope.launch {
            _exportState.value = ExportActionState.Loading
            try {
                val setoranResult = setoranRepository.getSetoranList(santriId = laporan.santriId)
                val setoranList = setoranResult.getOrDefault(emptyList())
                val pdfFile = fileStorageManager.generateRaporPdf(laporan, setoranList)
                _exportState.value = ExportActionState.Success(
                    pdfFile,
                    "Rapor PDF berhasil disimpan di berkas lokal: ${pdfFile.name}"
                )
            } catch (e: Exception) {
                _exportState.value = ExportActionState.Error("Gagal membuat PDF: ${e.message}")
            }
        }
    }

    // FR-39: Export Rekap CSV
    fun exportSetoranCsv(laporan: LaporanSantri) {
        viewModelScope.launch {
            _exportState.value = ExportActionState.Loading
            try {
                val setoranResult = setoranRepository.getSetoranList(santriId = laporan.santriId)
                val setoranList = setoranResult.getOrDefault(emptyList())
                val csvFile = fileStorageManager.exportSetoranToCsv(laporan.nama, laporan.nis, setoranList)
                _exportState.value = ExportActionState.Success(
                    csvFile,
                    "Rekap CSV berhasil disimpan di berkas lokal: ${csvFile.name}"
                )
            } catch (e: Exception) {
                _exportState.value = ExportActionState.Error("Gagal membuat CSV: ${e.message}")
            }
        }
    }

    // Kode Undangan
    fun loadKodeUndangan() {
        viewModelScope.launch {
            val result = repository.getKodeUndanganList()
            result.onSuccess { _kodeUndanganList.value = it }
        }
    }

    fun createKodeUndangan(santriId: Int, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.createKodeUndangan(santriId)
            result.onSuccess {
                loadKodeUndangan()
                onResult("Kode Undangan dibuat: ${it.kode}")
            }.onFailure {
                onResult("Gagal: ${it.message}")
            }
        }
    }

    fun revokeKodeUndangan(id: Int) {
        viewModelScope.launch {
            repository.revokeKodeUndangan(id)
            loadKodeUndangan()
        }
    }

    fun tambahAnakWali(kode: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.tambahAnakWali(kode)
            result.onSuccess {
                onResult(true, "Santri ${it.namaLengkap} berhasil ditautkan")
            }.onFailure {
                onResult(false, it.message ?: "Gagal menautkan santri")
            }
        }
    }

    fun resetPasswordUser(userId: Int, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.resetSandiUser(userId)
            result.onSuccess {
                onResult("Kata sandi berhasil di-reset ke password1234")
            }.onFailure {
                onResult("Gagal: ${it.message}")
            }
        }
    }

    fun updateStatusUser(userId: Int, status: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.updateStatusUser(userId, status)
            result.onSuccess {
                onResult("Status pengguna diubah menjadi $status")
            }.onFailure {
                onResult("Gagal: ${it.message}")
            }
        }
    }

    fun resetExportState() {
        _exportState.value = ExportActionState.Idle
    }
}
