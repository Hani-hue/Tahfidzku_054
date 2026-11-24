package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class Halaqah(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("ustadz_id") val ustadzId: Int?,
    @SerializedName("tahun_ajaran") val tahunAjaran: String,
    @SerializedName("jadwal") val jadwal: String?,
    @SerializedName("target_juz") val targetJuz: String? = null,
    @SerializedName("target_deadline") val targetDeadline: String? = null,
    @SerializedName("ustadz") val ustadz: UstadzSimple? = null,
    @SerializedName("santri") val santri: List<SantriSimple>? = null
)

data class UstadzSimple(
    @SerializedName("id") val id: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("kontak") val kontak: String?
)

data class SantriSimple(
    @SerializedName("id") val id: Int,
    @SerializedName("nis") val nis: String,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("angkatan") val angkatan: String?
)

data class CreateHalaqahRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("ustadz_id") val ustadzId: Int?,
    @SerializedName("tahun_ajaran") val tahunAjaran: String = "2026/2027",
    @SerializedName("jadwal") val jadwal: String? = null,
    @SerializedName("target_juz") val targetJuz: String? = null,
    @SerializedName("target_deadline") val targetDeadline: String? = null
)

data class AssignSantriRequest(
    @SerializedName("santri_ids") val santriIds: List<Int>
)
