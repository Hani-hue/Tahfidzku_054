package com.tahfidzku.app.data.repository

import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.remote.TahfidzkuApiService

interface SantriRepository {
    suspend fun getSantriList(search: String? = null, halaqahId: Int? = null): Result<List<Santri>>
    suspend fun getSantriDetail(id: Int): Result<Santri>
    suspend fun createSantri(request: CreateSantriRequest): Result<Santri>
    suspend fun updateSantri(id: Int, request: UpdateSantriRequest): Result<Santri>
    suspend fun deleteSantri(id: Int): Result<Unit>
    suspend fun importCsv(items: List<CsvSantriItem>): Result<Unit>
}

class NetworkSantriRepository(private val apiService: TahfidzkuApiService) : SantriRepository {
    override suspend fun getSantriList(search: String?, halaqahId: Int?): Result<List<Santri>> {
        return try {
            val response = apiService.getAllSantri(search, halaqahId)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat data santri"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSantriDetail(id: Int): Result<Santri> {
        return try {
            val response = apiService.getSantriById(id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Santri tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createSantri(request: CreateSantriRequest): Result<Santri> {
        return try {
            val response = apiService.createSantri(request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal membuat santri"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateSantri(id: Int, request: UpdateSantriRequest): Result<Santri> {
        return try {
            val response = apiService.updateSantri(id, request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memperbarui santri"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteSantri(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteSantri(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menghapus santri"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun importCsv(items: List<CsvSantriItem>): Result<Unit> {
        return try {
            val response = apiService.importCsvSantri(ImportCsvRequest(items))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mengimpor CSV"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
