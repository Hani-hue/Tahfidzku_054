package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class LaporanSantri(
    @SerializedName("santri_id") val santriId: Int,
    @SerializedName("nis") val nis: String,
    @SerializedName("nama") val nama: String,
    @SerializedName("angkatan") val angkatan: String?,
    @SerializedName("halaqah") val halaqah: String,
    @SerializedName("ustadz_pembimbing") val ustadzPembimbing: String,
    @SerializedName("total_ayat_ziyadah") val total_ayat_ziyadah: Int,
    @SerializedName("estimasi_juz") val estimasi_juz: Float,
    @SerializedName("rata_rata_nilai") val rata_rata_nilai: Float,
    @SerializedName("total_setoran") val total_setoran: Int,
    @SerializedName("kehadiran") val kehadiran: RekapPresensiLaporan,
    @SerializedName("catatan_ustadz") val catatanUstadz: String
)

data class RekapPresensiLaporan(
    @SerializedName("HADIR") val hadir: Int,
    @SerializedName("IZIN") val izin: Int,
    @SerializedName("SAKIT") val sakit: Int,
    @SerializedName("ALPA") val alpa: Int
)
