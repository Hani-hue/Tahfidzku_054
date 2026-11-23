package com.tahfidzku.app.ui.navigation

sealed class Screen(val route: String) {
    // Auth & Profil
    object Splash : Screen("splash")
    object Login : Screen("login")
    object RegisterWali : Screen("register_wali")
    object GantiPassword : Screen("ganti_password")
    object Profil : Screen("profil")

    // Admin Screens
    object AdminDashboard : Screen("admin_dashboard")
    object KelolaSantri : Screen("kelola_santri")
    object FormSantri : Screen("form_santri?santriId={santriId}") {
        fun createRoute(santriId: Int? = null) = if (santriId != null) "form_santri?santriId=$santriId" else "form_santri"
    }
    object KelolaUstadz : Screen("kelola_ustadz")
    object FormUstadz : Screen("form_ustadz?ustadzId={ustadzId}") {
        fun createRoute(ustadzId: Int? = null) = if (ustadzId != null) "form_ustadz?ustadzId=$ustadzId" else "form_ustadz"
    }
    object KelolaHalaqah : Screen("kelola_halaqah")
    object FormHalaqah : Screen("form_halaqah?halaqahId={halaqahId}") {
        fun createRoute(halaqahId: Int? = null) = if (halaqahId != null) "form_halaqah?halaqahId=$halaqahId" else "form_halaqah"
    }
    object KodeUndangan : Screen("kode_undangan")
    object AdminLaporan : Screen("admin_laporan")

    // Ustadz Screens
    object UstadzHome : Screen("ustadz_home")
    object InputSetoran : Screen("input_setoran?santriId={santriId}") {
        fun createRoute(santriId: Int? = null) = if (santriId != null) "input_setoran?santriId=$santriId" else "input_setoran"
    }
    object RiwayatSetoran : Screen("riwayat_setoran")
    object KehadiranHalaqah : Screen("kehadiran_halaqah")
    object ProgressHalaqah : Screen("progress_halaqah")

    // Santri Screens
    object SantriHome : Screen("santri_home")
    object PetaHafalan : Screen("peta_hafalan?santriId={santriId}") {
        fun createRoute(santriId: Int? = null) = if (santriId != null) "peta_hafalan?santriId=$santriId" else "peta_hafalan"
    }
    object RiwayatSetoranSantri : Screen("riwayat_setoran_santri")
    object TargetSantri : Screen("target_santri")

    // Wali Screens
    object WaliHome : Screen("wali_home")
    object RiwayatAnak : Screen("riwayat_anak")
    object TambahAnak : Screen("tambah_anak")

    // File Storage Screen
    object BerkasLaporan : Screen("berkas_laporan")
}
