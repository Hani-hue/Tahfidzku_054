package com.tahfidzku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit Test untuk perhitungan persentase progres dan evaluasi status target hafalan
 * sesuai SRS v1.1 Seksi 3.4 & 7.5.
 */
class TargetProgressTest {

    private fun hitungPersentaseTarget(halamanTercapai: Int, targetHalaman: Int): Double {
        if (targetHalaman <= 0) return 0.0
        val rasio = (halamanTercapai.toDouble() / targetHalaman.toDouble()) * 100.0
        return (Math.round(rasio * 10.0) / 10.0).coerceIn(0.0, 100.0)
    }

    private fun evaluasiStatusTarget(
        halamanTercapai: Int,
        targetHalaman: Int,
        isLewatTenggat: Boolean
    ): String {
        return when {
            halamanTercapai >= targetHalaman -> "TERCAPAI"
            isLewatTenggat -> "TERLAMBAT"
            else -> "BERJALAN"
        }
    }

    private fun hitungTotalJuzTuntas(juzStatusMap: Map<Int, Boolean>): Int {
        return juzStatusMap.count { it.value }
    }

    @Test
    fun testHitungPersentaseTarget_berbagaiKondisi() {
        // Target 20 halaman, tercapai 10 -> 50.0%
        val p1 = hitungPersentaseTarget(10, 20)
        assertEquals(50.0, p1, 0.01)

        // Target 20 halaman, tercapai 5 -> 25.0%
        val p2 = hitungPersentaseTarget(5, 20)
        assertEquals(25.0, p2, 0.01)

        // Target 20 halaman, tercapai 20 -> 100.0%
        val p3 = hitungPersentaseTarget(20, 20)
        assertEquals(100.0, p3, 0.01)

        // Target 20 halaman, tercapai 25 (melebihi) -> dibatasi 100.0%
        val p4 = hitungPersentaseTarget(25, 20)
        assertEquals(100.0, p4, 0.01)

        // Target 0 -> 0.0%
        val p5 = hitungPersentaseTarget(0, 0)
        assertEquals(0.0, p5, 0.01)
    }

    @Test
    fun testEvaluasiStatusTarget_berjalan_tercapai_terlambat() {
        // Belum selesai dan belum lewat tenggat -> BERJALAN
        val s1 = evaluasiStatusTarget(halamanTercapai = 8, targetHalaman = 20, isLewatTenggat = false)
        assertEquals("BERJALAN", s1)

        // Sudah mencapai target -> TERCAPAI
        val s2 = evaluasiStatusTarget(halamanTercapai = 20, targetHalaman = 20, isLewatTenggat = false)
        assertEquals("TERCAPAI", s2)

        // Sudah melebihi target walau lewat tenggat -> tetap TERCAPAI
        val s3 = evaluasiStatusTarget(halamanTercapai = 22, targetHalaman = 20, isLewatTenggat = true)
        assertEquals("TERCAPAI", s3)

        // Belum selesai dan lewat tenggat -> TERLAMBAT
        val s4 = evaluasiStatusTarget(halamanTercapai = 15, targetHalaman = 20, isLewatTenggat = true)
        assertEquals("TERLAMBAT", s4)
    }

    @Test
    fun testHitungTotalJuzTuntas() {
        val petaJuz = (1..30).associateWith { juz ->
            // Juz 1, 2, 3 dan Juz 30 sudah tuntas
            juz in listOf(1, 2, 3, 30)
        }
        val tuntas = hitungTotalJuzTuntas(petaJuz)
        assertEquals(4, tuntas)
        assertTrue(tuntas <= 30)
    }
}
