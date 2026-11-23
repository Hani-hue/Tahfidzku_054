package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class SantriProgressData(
    @SerializedName("santri") val santri: SantriProfile,
    @SerializedName("ringkasan") val ringkasan: RingkasanProgress,
    @SerializedName("peta_30_juz") val peta30Juz: List<JuzStatus>,
    @SerializedName("grafik_perkembangan") val grafikPerkembangan: List<GrafikItem>
)

data class SantriProfile(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("nis") val nis: String,
    @SerializedName("halaqah") val halaqah: String
)

data class RingkasanProgress(
    @SerializedName("total_juz") val total_juz: Float,
    @SerializedName("total_surah") val total_surah: Int,
    @SerializedName("total_ayat") val total_ayat: Int,
    @SerializedName("total_halaman") val total_halaman: Float,
    @SerializedName("rata_rata_nilai") val rata_rata_nilai: Float,
    @SerializedName("total_setoran") val total_setoran: Int
)

data class JuzStatus(
    @SerializedName("juz") val juz: Int,
    @SerializedName("status") val status: String, // BELUM, SEDANG, SUDAH
    @SerializedName("ayat_terhafal") val ayatTerhafal: Int,
    @SerializedName("total_ayat") val totalAyat: Int
)

data class GrafikItem(
    @SerializedName("bulan") val bulan: String,
    @SerializedName("total_ayat") val totalAyat: Int,
    @SerializedName("setoran_count") val setoranCount: Int
)

data class SantriPerluPerhatian(
    @SerializedName("santri_id") val santriId: Int,
    @SerializedName("nis") val nis: String,
    @SerializedName("nama") val nama: String,
    @SerializedName("halaqah") val halaqah: String,
    @SerializedName("hari_tanpa_setoran") val hariTanpaSetoran: String,
    @SerializedName("tanggal_terakhir") val tanggalTerakhir: String
)
