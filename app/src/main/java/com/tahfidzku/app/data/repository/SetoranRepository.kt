package com.tahfidzku.app.data.repository

import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.remote.TahfidzkuApiService

interface SetoranRepository {
    suspend fun getSetoranList(
        santriId: Int? = null,
        jenis: String? = null,
        status: String? = null,
        surah: Int? = null,
        tanggalAwal: String? = null,
        tanggalAkhir: String? = null,
        search: String? = null
    ): Result<List<Setoran>>
    suspend fun getSetoranDetail(id: Int): Result<Setoran>
    suspend fun createSetoran(request: CreateSetoranRequest): Result<Setoran>
    suspend fun updateSetoran(id: Int, request: UpdateSetoranRequest): Result<Setoran>
    suspend fun deleteSetoran(id: Int): Result<Unit>
    suspend fun getAllSurah(): Result<List<Surah>>
}

class NetworkSetoranRepository(private val apiService: TahfidzkuApiService) : SetoranRepository {
    override suspend fun getSetoranList(
        santriId: Int?,
        jenis: String?,
        status: String?,
        surah: Int?,
        tanggalAwal: String?,
        tanggalAkhir: String?,
        search: String?
    ): Result<List<Setoran>> {
        return try {
            val response = apiService.getAllSetoran(
                santriId = santriId,
                jenis = jenis,
                status = status,
                surah = surah,
                tanggalAwal = tanggalAwal,
                tanggalAkhir = tanggalAkhir,
                search = search
            )
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat setoran"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSetoranDetail(id: Int): Result<Setoran> {
        return try {
            val response = apiService.getSetoranById(id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Setoran tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createSetoran(request: CreateSetoranRequest): Result<Setoran> {
        return try {
            val response = apiService.createSetoran(request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mencatat setoran"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateSetoran(id: Int, request: UpdateSetoranRequest): Result<Setoran> {
        return try {
            val response = apiService.updateSetoran(id, request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memperbarui setoran"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteSetoran(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteSetoran(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menghapus setoran"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAllSurah(): Result<List<Surah>> {
        return try {
            val response = apiService.getAllSurah()
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat surah"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
