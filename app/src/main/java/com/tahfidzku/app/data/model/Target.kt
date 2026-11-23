package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class TargetHafalan(
    @SerializedName("id") val id: Int,
    @SerializedName("tipe") val tipe: String, // SANTRI, HALAQAH
    @SerializedName("subjek_id") val subjekId: Int,
    @SerializedName("periode_mulai") val periodeMulai: String,
    @SerializedName("periode_akhir") val periodeAkhir: String,
    @SerializedName("target_ayat") val targetAyat: Int,
    @SerializedName("target_halaman") val targetHalaman: Int,
    @SerializedName("target_juz") val targetJuz: Float,
    @SerializedName("subjek_nama") val subjekNama: String?,
    @SerializedName("capaian_ayat") val capaianAyat: Int,
    @SerializedName("persentase_capaian") val persentaseCapaian: Int,
    @SerializedName("status_capaian") val statusCapaian: String // Tercapai, Sesuai Jalur, Tertinggal
) {
    val target_ayat: Int get() = targetAyat
    val target_juz: Float get() = targetJuz
    val periode_mulai: String get() = periodeMulai
    val periode_akhir: String get() = periodeAkhir
    val capaian_ayat: Int get() = capaianAyat
    val persentase_capaian: Int get() = persentaseCapaian
    val status_capaian: String get() = statusCapaian
}

data class CreateTargetRequest(
    @SerializedName("tipe") val tipe: String,
    @SerializedName("subjek_id") val subjekId: Int,
    @SerializedName("periode_mulai") val periodeMulai: String,
    @SerializedName("periode_akhir") val periodeAkhir: String,
    @SerializedName("target_ayat") val targetAyat: Int,
    @SerializedName("target_halaman") val targetHalaman: Int,
    @SerializedName("target_juz") val targetJuz: Float
)
