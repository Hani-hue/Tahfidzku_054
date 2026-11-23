package com.tahfidzku.app.data.repository

import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.remote.TahfidzkuApiService

interface KehadiranRepository {
    suspend fun getKehadiranList(santriId: Int? = null, halaqahId: Int? = null, tanggal: String? = null, search: String? = null): Result<List<Kehadiran>>
    suspend fun getRekapKehadiran(halaqahId: Int? = null, santriId: Int? = null): Result<RekapKehadiran>
    suspend fun createKehadiran(request: CreateKehadiranRequest): Result<Kehadiran>
    suspend fun createBatchKehadiran(request: BatchKehadiranRequest): Result<Unit>
    suspend fun deleteKehadiran(id: Int): Result<Unit>
}

class NetworkKehadiranRepository(private val apiService: TahfidzkuApiService) : KehadiranRepository {
    override suspend fun getKehadiranList(santriId: Int?, halaqahId: Int?, tanggal: String?, search: String?): Result<List<Kehadiran>> {
        return try {
            val response = apiService.getAllKehadiran(santriId, halaqahId, tanggal, search)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat kehadiran"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getRekapKehadiran(halaqahId: Int?, santriId: Int?): Result<RekapKehadiran> {
        return try {
            val response = apiService.getRekapKehadiran(halaqahId, santriId)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal merekap kehadiran"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createKehadiran(request: CreateKehadiranRequest): Result<Kehadiran> {
        return try {
            val response = apiService.createKehadiran(request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mencatat kehadiran"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createBatchKehadiran(request: BatchKehadiranRequest): Result<Unit> {
        return try {
            val response = apiService.createBatchKehadiran(request)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menyimpan batch kehadiran"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteKehadiran(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteKehadiran(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menghapus data kehadiran"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
