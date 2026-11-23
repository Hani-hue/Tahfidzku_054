package com.tahfidzku.app.data.repository

import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.remote.TahfidzkuApiService

interface TargetRepository {
    suspend fun getTargetList(tipe: String? = null, subjekId: Int? = null, search: String? = null): Result<List<TargetHafalan>>
    suspend fun createTarget(request: CreateTargetRequest): Result<TargetHafalan>
    suspend fun updateTarget(id: Int, request: CreateTargetRequest): Result<TargetHafalan>
    suspend fun deleteTarget(id: Int): Result<Unit>
}

class NetworkTargetRepository(private val apiService: TahfidzkuApiService) : TargetRepository {
    override suspend fun getTargetList(tipe: String?, subjekId: Int?, search: String?): Result<List<TargetHafalan>> {
        return try {
            val response = apiService.getAllTarget(tipe, subjekId, search)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat target"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createTarget(request: CreateTargetRequest): Result<TargetHafalan> {
        return try {
            val response = apiService.createTarget(request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal membuat target"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTarget(id: Int, request: CreateTargetRequest): Result<TargetHafalan> {
        return try {
            val response = apiService.updateTarget(id, request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memperbarui target"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTarget(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteTarget(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menghapus target"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
