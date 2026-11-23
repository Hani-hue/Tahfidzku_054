package com.tahfidzku.app.data.repository

import android.content.Context
import com.tahfidzku.app.data.local.FileStorageManager
import com.tahfidzku.app.data.local.TokenDataStore
import com.tahfidzku.app.data.remote.RetrofitClient

interface AppContainer {
    val tokenDataStore: TokenDataStore
    val fileStorageManager: FileStorageManager
    val authRepository: AuthRepository
    val santriRepository: SantriRepository
    val ustadzRepository: UstadzRepository
    val halaqahRepository: HalaqahRepository
    val setoranRepository: SetoranRepository
    val targetRepository: TargetRepository
    val kehadiranRepository: KehadiranRepository
    val progressRepository: ProgressRepository
    val laporanRepository: LaporanRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val tokenDataStore: TokenDataStore by lazy {
        TokenDataStore(context)
    }

    override val fileStorageManager: FileStorageManager by lazy {
        FileStorageManager(context)
    }

    private val apiService by lazy {
        RetrofitClient.createService(tokenDataStore)
    }

    override val authRepository: AuthRepository by lazy {
        NetworkAuthRepository(apiService, tokenDataStore)
    }

    override val santriRepository: SantriRepository by lazy {
        NetworkSantriRepository(apiService)
    }

    override val ustadzRepository: UstadzRepository by lazy {
        NetworkUstadzRepository(apiService)
    }

    override val halaqahRepository: HalaqahRepository by lazy {
        NetworkHalaqahRepository(apiService)
    }

    override val setoranRepository: SetoranRepository by lazy {
        NetworkSetoranRepository(apiService)
    }

    override val targetRepository: TargetRepository by lazy {
        NetworkTargetRepository(apiService)
    }

    override val kehadiranRepository: KehadiranRepository by lazy {
        NetworkKehadiranRepository(apiService)
    }

    override val progressRepository: ProgressRepository by lazy {
        NetworkProgressRepository(apiService)
    }

    override val laporanRepository: LaporanRepository by lazy {
        NetworkLaporanRepository(apiService)
    }
}
