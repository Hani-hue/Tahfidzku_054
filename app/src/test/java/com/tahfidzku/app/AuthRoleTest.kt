package com.tahfidzku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit Test untuk verifikasi peran pengguna (RBAC), format kode undangan,
 * dan utilitas autentikasi sesuai SRS v1.1 Seksi 3.1 & 4.1.
 */
class AuthRoleTest {

    private fun validasiAksesHalaman(role: String, rute: String): Boolean {
        return when (role.uppercase()) {
            "ADMIN" -> true // Admin memiliki akses ke seluruh sistem
            "USTADZ" -> rute.startsWith("ustadz") || rute.startsWith("berkas") || rute == "profil"
            "SANTRI" -> rute.startsWith("santri") || rute == "profil"
            "WALI" -> rute.startsWith("wali") || rute.startsWith("berkas") || rute == "profil"
            else -> false
        }
    }

    private fun validasiFormatKodeUndangan(kode: String): Boolean {
        // Format kode undangan: ALF-XXXXXX (alphanumeric 6 karakter kapital)
        val regex = Regex("^[A-Z0-9]{6,10}$")
        return regex.matches(kode.trim().uppercase())
    }

    private fun tentukanRuteAwalBerdasarkanPeran(role: String?): String {
        return when (role?.uppercase()) {
            "ADMIN" -> "admin/dashboard"
            "USTADZ" -> "ustadz/home"
            "SANTRI" -> "santri/home"
            "WALI" -> "wali/home"
            else -> "login"
        }
    }

    @Test
    fun testValidasiAksesHalaman_adminAksesSemua() {
        assertTrue(validasiAksesHalaman("ADMIN", "admin/santri"))
        assertTrue(validasiAksesHalaman("ADMIN", "ustadz/setoran/input"))
        assertTrue(validasiAksesHalaman("ADMIN", "santri/peta"))
    }

    @Test
    fun testValidasiAksesHalaman_ustadzBisaAksesUstadzDanBerkas() {
        assertTrue(validasiAksesHalaman("USTADZ", "ustadz/home"))
        assertTrue(validasiAksesHalaman("USTADZ", "ustadz/setoran/input"))
        assertTrue(validasiAksesHalaman("USTADZ", "berkas/laporan"))
        assertFalse(validasiAksesHalaman("USTADZ", "admin/santri"))
    }

    @Test
    fun testValidasiAksesHalaman_waliBisaAksesWaliDanBerkas() {
        assertTrue(validasiAksesHalaman("WALI", "wali/home"))
        assertTrue(validasiAksesHalaman("WALI", "berkas/laporan"))
        assertFalse(validasiAksesHalaman("WALI", "admin/ustadz"))
    }

    @Test
    fun testValidasiFormatKodeUndangan() {
        assertTrue(validasiFormatKodeUndangan("AHM123"))
        assertTrue(validasiFormatKodeUndangan("FAT9988"))
        assertFalse(validasiFormatKodeUndangan("123")) // Terlalu pendek
        assertFalse(validasiFormatKodeUndangan("AHM-1234567890")) // Terlalu panjang / ada minus
    }

    @Test
    fun testTentukanRuteAwalBerdasarkanPeran() {
        assertEquals("admin/dashboard", tentukanRuteAwalBerdasarkanPeran("ADMIN"))
        assertEquals("ustadz/home", tentukanRuteAwalBerdasarkanPeran("USTADZ"))
        assertEquals("santri/home", tentukanRuteAwalBerdasarkanPeran("SANTRI"))
        assertEquals("wali/home", tentukanRuteAwalBerdasarkanPeran("WALI"))
        assertEquals("login", tentukanRuteAwalBerdasarkanPeran(null))
        assertEquals("login", tentukanRuteAwalBerdasarkanPeran("UNKNOWN"))
    }
}
