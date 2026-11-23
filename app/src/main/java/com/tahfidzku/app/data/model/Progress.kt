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
    @SerializedName("total_juz") val totalJuz: Float,
    @SerializedName("total_surah") val totalSurah: Int,
    @SerializedName("total_ayat") val totalAyat: Int,
    @SerializedName("total_halaman") val totalHalaman: Float,
    @SerializedName("rata_rata_nilai") val rataRataNilai: Float,
    @SerializedName("total_setoran") val totalSetoran: Int
) {
    val total_juz: Float get() = totalJuz
    val total_surah: Int get() = totalSurah
    val total_ayat: Int get() = totalAyat
    val total_halaman: Float get() = totalHalaman
    val rata_rata_nilai: Float get() = rataRataNilai
    val total_setoran: Int get() = totalSetoran
}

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
