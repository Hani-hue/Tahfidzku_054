package com.tahfidzku.app.data.repository

import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.remote.TahfidzkuApiService

interface HalaqahRepository {
    suspend fun getHalaqahList(search: String? = null): Result<List<Halaqah>>
    suspend fun getHalaqahDetail(id: Int): Result<Halaqah>
    suspend fun createHalaqah(request: CreateHalaqahRequest): Result<Halaqah>
    suspend fun updateHalaqah(id: Int, request: CreateHalaqahRequest): Result<Halaqah>
    suspend fun deleteHalaqah(id: Int): Result<Unit>
    suspend fun assignSantri(halaqahId: Int, santriIds: List<Int>): Result<Unit>
}

class NetworkHalaqahRepository(private val apiService: TahfidzkuApiService) : HalaqahRepository {
    override suspend fun getHalaqahList(search: String?): Result<List<Halaqah>> {
        return try {
            val response = apiService.getAllHalaqah(search)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat halaqah"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getHalaqahDetail(id: Int): Result<Halaqah> {
        return try {
            val response = apiService.getHalaqahById(id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Halaqah tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createHalaqah(request: CreateHalaqahRequest): Result<Halaqah> {
        return try {
            val response = apiService.createHalaqah(request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal membuat halaqah"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateHalaqah(id: Int, request: CreateHalaqahRequest): Result<Halaqah> {
        return try {
            val response = apiService.updateHalaqah(id, request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memperbarui halaqah"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteHalaqah(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteHalaqah(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menghapus halaqah"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun assignSantri(halaqahId: Int, santriIds: List<Int>): Result<Unit> {
        return try {
            val response = apiService.assignSantri(halaqahId, AssignSantriRequest(santriIds))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menempatkan santri"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
