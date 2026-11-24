package com.tahfidzku.app.data.repository

import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.remote.TahfidzkuApiService

interface ProgressRepository {
    suspend fun getSantriProgress(santriId: Int): Result<SantriProgressData>
    suspend fun getHalaqahProgressReport(halaqahId: Int): Result<HalaqahProgressReport>
    suspend fun getSantriPerluPerhatian(halaqahId: Int? = null, batasHari: Int = 7): Result<List<SantriPerluPerhatian>>
}

class NetworkProgressRepository(private val apiService: TahfidzkuApiService) : ProgressRepository {
    override suspend fun getSantriProgress(santriId: Int): Result<SantriProgressData> {
        return try {
            val response = apiService.getSantriProgress(santriId)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat progress santri"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getHalaqahProgressReport(halaqahId: Int): Result<HalaqahProgressReport> {
        return try {
            val response = apiService.getHalaqahProgressReport(halaqahId)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat rekap progress halaqah"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSantriPerluPerhatian(halaqahId: Int?, batasHari: Int): Result<List<SantriPerluPerhatian>> {
        return try {
            val response = apiService.getSantriPerluPerhatian(halaqahId, batasHari)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat santri perlu perhatian"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
