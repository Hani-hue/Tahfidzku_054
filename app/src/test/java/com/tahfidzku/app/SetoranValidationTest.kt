package com.tahfidzku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit Test untuk validasi logika Setoran Hafalan sesuai SRS v1.1 Seksi 3.2 & 7.5.
 * Menguji:
 * 1. Validasi rentang ayat (ayatAwal <= ayatAkhir).
 * 2. Perhitungan jumlah ayat yang disetorkan.
 * 3. Logika kelayakan predikat (MUMTAZ, JAYYID_JIDDAN, JAYYID, MAQBUL, ROSIB).
 * 4. Penentuan status kelulusan setoran (LULUS vs MENGULANG).
 */
class SetoranValidationTest {

    private fun hitungJumlahAyat(ayatAwal: Int, ayatAkhir: Int): Int {
        require(ayatAwal in 1..ayatAkhir) { "Rentang ayat tidak valid" }
        return (ayatAkhir - ayatAwal) + 1
    }

    private fun tentukanStatusKelulusan(predikat: String): String {
        return when (predikat.uppercase()) {
            "MUMTAZ", "JAYYID_JIDDAN", "JAYYID" -> "LULUS"
            "MAQBUL", "ROSIB" -> "MENGULANG"
            else -> "MENGULANG"
        }
    }

    private fun validasiFormSetoran(
        santriId: Long,
        surahId: Int,
        ayatAwal: Int,
        ayatAkhir: Int,
        totalAyatSurah: Int,
        predikat: String
    ): Pair<Boolean, String?> {
        if (santriId <= 0) return Pair(false, "Santri wajib dipilih")
        if (surahId !in 1..114) return Pair(false, "Surah harus berada dalam rentang 1 - 114")
        if (ayatAwal < 1) return Pair(false, "Ayat awal minimal 1")
        if (ayatAkhir < ayatAwal) return Pair(false, "Ayat akhir tidak boleh lebih kecil dari ayat awal")
        if (ayatAkhir > totalAyatSurah) return Pair(false, "Ayat akhir melebihi total ayat pada surah ini ($totalAyatSurah)")
        val validPredikat = listOf("MUMTAZ", "JAYYID_JIDDAN", "JAYYID", "MAQBUL", "ROSIB")
        if (predikat.uppercase() !in validPredikat) return Pair(false, "Predikat tidak valid")
        return Pair(true, null)
    }

    @Test
    fun testHitungJumlahAyat_rentangValid() {
        // Al-Baqarah ayat 1 - 5 -> 5 ayat
        val total = hitungJumlahAyat(1, 5)
        assertEquals(5, total)

        // Surah An-Nas ayat 1 - 6 -> 6 ayat
        val totalNas = hitungJumlahAyat(1, 6)
        assertEquals(6, totalNas)

        // Satu ayat saja: ayat 255 - 255 -> 1 ayat
        val ayatKursi = hitungJumlahAyat(255, 255)
        assertEquals(1, ayatKursi)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testHitungJumlahAyat_ayatAkhirLebihKecil_harusThrowException() {
        hitungJumlahAyat(10, 5)
    }

    @Test
    fun testTentukanStatusKelulusan_mumtazDanJayyid_harusLulus() {
        assertEquals("LULUS", tentukanStatusKelulusan("MUMTAZ"))
        assertEquals("LULUS", tentukanStatusKelulusan("JAYYID_JIDDAN"))
        assertEquals("LULUS", tentukanStatusKelulusan("JAYYID"))
    }

    @Test
    fun testTentukanStatusKelulusan_maqbulDanRosib_harusMengulang() {
        assertEquals("MENGULANG", tentukanStatusKelulusan("MAQBUL"))
        assertEquals("MENGULANG", tentukanStatusKelulusan("ROSIB"))
    }

    @Test
    fun testValidasiFormSetoran_dataLengkapValid_harusBerhasil() {
        // Al-Fatihah (7 ayat), setoran ayat 1-7, Mumtaz
        val (sukses, pesan) = validasiFormSetoran(
            santriId = 1L,
            surahId = 1,
            ayatAwal = 1,
            ayatAkhir = 7,
            totalAyatSurah = 7,
            predikat = "MUMTAZ"
        )
        assertTrue(sukses)
        assertEquals(null, pesan)
    }

    @Test
    fun testValidasiFormSetoran_ayatAkhirMelebihiTotalAyatSurah_harusGagal() {
        // Al-Fatihah (7 ayat), setoran sampai ayat 8 -> invalid
        val (sukses, pesan) = validasiFormSetoran(
            santriId = 1L,
            surahId = 1,
            ayatAwal = 1,
            ayatAkhir = 8,
            totalAyatSurah = 7,
            predikat = "JAYYID"
        )
        assertFalse(sukses)
        assertTrue(pesan?.contains("melebihi total ayat") == true)
    }

    @Test
    fun testValidasiFormSetoran_ayatAwalLebihBesarDariAkhir_harusGagal() {
        val (sukses, pesan) = validasiFormSetoran(
            santriId = 1L,
            surahId = 2,
            ayatAwal = 50,
            ayatAkhir = 40,
            totalAyatSurah = 286,
            predikat = "MUMTAZ"
        )
        assertFalse(sukses)
        assertTrue(pesan?.contains("tidak boleh lebih kecil") == true)
    }
}
