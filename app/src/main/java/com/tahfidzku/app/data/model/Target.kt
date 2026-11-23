package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class TargetHafalan(
    @SerializedName("id") val id: Int,
    @SerializedName("tipe") val tipe: String, // SANTRI, HALAQAH
    @SerializedName("subjek_id") val subjekId: Int,
    @SerializedName("periode_mulai") val periode_mulai: String,
    @SerializedName("periode_akhir") val periode_akhir: String,
    @SerializedName("target_ayat") val target_ayat: Int,
    @SerializedName("target_halaman") val targetHalaman: Int,
    @SerializedName("target_juz") val target_juz: Float,
    @SerializedName("subjek_nama") val subjekNama: String?,
    @SerializedName("capaian_ayat") val capaian_ayat: Int,
    @SerializedName("persentase_capaian") val persentase_capaian: Int,
    @SerializedName("status_capaian") val status_capaian: String // Tercapai, Sesuai Jalur, Tertinggal
)

data class CreateTargetRequest(
    @SerializedName("tipe") val tipe: String,
    @SerializedName("subjek_id") val subjekId: Int,
    @SerializedName("periode_mulai") val periodeMulai: String,
    @SerializedName("periode_akhir") val periodeAkhir: String,
    @SerializedName("target_ayat") val targetAyat: Int,
    @SerializedName("target_halaman") val targetHalaman: Int,
    @SerializedName("target_juz") val targetJuz: Float
)
