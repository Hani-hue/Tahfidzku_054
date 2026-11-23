package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tahfidzku.app.TahfidzkuApp

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(tahfidzkuApp().container.authRepository)
        }
        initializer {
            SantriViewModel(tahfidzkuApp().container.santriRepository)
        }
        initializer {
            UstadzViewModel(tahfidzkuApp().container.ustadzRepository)
        }
        initializer {
            HalaqahViewModel(tahfidzkuApp().container.halaqahRepository)
        }
        initializer {
            SetoranViewModel(tahfidzkuApp().container.setoranRepository)
        }
        initializer {
            KehadiranViewModel(tahfidzkuApp().container.kehadiranRepository)
        }
        initializer {
            TargetViewModel(tahfidzkuApp().container.targetRepository)
        }
        initializer {
            ProgressViewModel(tahfidzkuApp().container.progressRepository)
        }
        initializer {
            LaporanViewModel(
                tahfidzkuApp().container.laporanRepository,
                tahfidzkuApp().container.setoranRepository,
                tahfidzkuApp().container.fileStorageManager
            )
        }
        initializer {
            BerkasViewModel(tahfidzkuApp().container.fileStorageManager)
        }
    }
}

fun CreationExtras.tahfidzkuApp(): TahfidzkuApp =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TahfidzkuApp)
