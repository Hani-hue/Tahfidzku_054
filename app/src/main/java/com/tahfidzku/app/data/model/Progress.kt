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

data class HalaqahProgressReport(
    @SerializedName("halaqah") val halaqah: HalaqahReportHeader,
    @SerializedName("agregat") val agregat: HalaqahAgregat,
    @SerializedName("progress_per_juz") val progressPerJuz: List<ProgressPerJuzItem>,
    @SerializedName("santri") val santri: List<SantriHalaqahProgress>
)

data class HalaqahReportHeader(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("target_juz") val targetJuz: String,
    @SerializedName("target_deadline") val targetDeadline: String?,
    @SerializedName("total_santri") val totalSantri: Int
)

data class HalaqahAgregat(
    @SerializedName("rata_rata_persen") val rataRataPersen: Int,
    @SerializedName("santri_khatam_semua") val santriKhatamSemua: Int,
    @SerializedName("santri_perlu_pendampingan") val santriPerluPendampingan: Int
)

data class ProgressPerJuzItem(
    @SerializedName("juz") val juz: Int,
    @SerializedName("santri_selesai") val santriSelesai: Int,
    @SerializedName("santri_proses") val santriProses: Int,
    @SerializedName("santri_belum") val santriBelum: Int,
    @SerializedName("persen_lulus") val persenLulus: Int
)

data class SantriHalaqahProgress(
    @SerializedName("santri_id") val santriId: Int,
    @SerializedName("nis") val nis: String,
    @SerializedName("nama") val nama: String,
    @SerializedName("juz_selesai_count") val juzSelesaiCount: Int,
    @SerializedName("total_target_juz") val totalTargetJuz: Int,
    @SerializedName("persen_keseluruhan") val persenKeseluruhan: Int,
    @SerializedName("butuh_pendampingan") val butuhPendampingan: Boolean,
    @SerializedName("status_per_juz") val statusPerJuz: List<SantriJuzDetail>
)

data class SantriJuzDetail(
    @SerializedName("juz") val juz: Int,
    @SerializedName("status") val status: String,
    @SerializedName("ayat_terhafal") val ayatTerhafal: Int,
    @SerializedName("total_ayat") val totalAyat: Int,
    @SerializedName("persen") val persen: Int
)

