package com.tahfidzku.app.data.local

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.tahfidzku.app.data.model.LaporanSantri
import com.tahfidzku.app.data.model.Setoran
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocalReportFile(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val lastModified: Long,
    val isPdf: Boolean
) {
    val sizeFormatted: String
        get() = if (sizeBytes > 1024 * 1024) {
            String.format(Locale.getDefault(), "%.1f MB", sizeBytes / (1024f * 1024f))
        } else {
            String.format(Locale.getDefault(), "%.1f KB", sizeBytes / 1024f)
        }

    val dateFormatted: String
        get() = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(lastModified))
}

class FileStorageManager(private val context: Context) {

    private val reportDir: File
        get() {
            val dir = File(context.getExternalFilesDir(null), "laporan_tahfidz")
            if (!dir.exists()) dir.mkdirs()
            return dir
        }

    // FR-41: Hasilkan Rapor Tahfidz Santri dalam format PDF menggunakan Android PdfDocument
    fun generateRaporPdf(laporan: LaporanSantri, setoranList: List<Setoran>): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 portrait (595x842 pt)
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val paintTitle = Paint().apply {
            color = Color.rgb(27, 94, 32) // PrimaryGreen
            textSize = 18f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val paintSub = Paint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 11f
            textAlign = Paint.Align.CENTER
        }
        val paintHeader = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 12f
            isFakeBoldText = true
        }
        val paintBody = Paint().apply {
            color = Color.rgb(51, 65, 85)
            textSize = 10f
        }
        val paintLine = Paint().apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 1.5f
        }

        var y = 50f
        // KOP
        canvas.drawText("PESANTREN TAHFIDZ AL-QUR'AN", 297.5f, y, paintTitle)
        y += 18f
        canvas.drawText("RAPOR PROGRESS HAFALAN SANTRI", 297.5f, y, paintHeader.apply { textAlign = Paint.Align.CENTER })
        y += 15f
        canvas.drawText("Tanggal Cetak: " + SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date()), 297.5f, y, paintSub)
        y += 20f
        canvas.drawLine(40f, y, 555f, y, paintLine.apply { color = Color.rgb(27, 94, 32); strokeWidth = 2.5f })
        y += 25f

        // Data Santri
        paintHeader.textAlign = Paint.Align.LEFT
        canvas.drawText("Nama Santri       : ${laporan.nama}", 45f, y, paintHeader)
        canvas.drawText("NIS / Angkatan : ${laporan.nis} / ${laporan.angkatan ?: "2026"}", 320f, y, paintBody)
        y += 18f
        canvas.drawText("Halaqah             : ${laporan.halaqah}", 45f, y, paintBody)
        canvas.drawText("Pembimbing      : ${laporan.ustadzPembimbing}", 320f, y, paintBody)
        y += 25f

        // Box Ringkasan Capaian
        val paintBox = Paint().apply {
            color = Color.rgb(241, 245, 249)
            style = Paint.Style.FILL
        }
        canvas.drawRect(40f, y, 555f, y + 65f, paintBox)
        val boxY = y + 25f
        canvas.drawText("Total Ziyadah Lulus", 60f, boxY, paintSub.apply { textAlign = Paint.Align.LEFT })
        canvas.drawText("${laporan.total_ayat_ziyadah} Ayat (~${laporan.estimasi_juz} Juz)", 60f, boxY + 20f, paintHeader)

        canvas.drawText("Nilai Rata-Rata", 240f, boxY, paintSub)
        canvas.drawText("${laporan.rata_rata_nilai} / 100", 240f, boxY + 20f, paintHeader)

        canvas.drawText("Kehadiran Halaqah", 400f, boxY, paintSub)
        val totalHadir = laporan.kehadiran.hadir
        val totalSesi = laporan.kehadiran.hadir + laporan.kehadiran.izin + laporan.kehadiran.sakit + laporan.kehadiran.alpa
        val persenHadir = if (totalSesi > 0) (totalHadir * 100) / totalSesi else 100
        canvas.drawText("$totalHadir Sesi ($persenHadir%)", 400f, boxY + 20f, paintHeader)
        y += 85f

        // Riwayat Setoran Terbaru
        canvas.drawText("Riwayat Setoran Terbaru", 45f, y, paintHeader)
        y += 15f
        canvas.drawLine(40f, y, 555f, y, paintLine)
        y += 18f

        // Table Header
        canvas.drawText("Tanggal", 45f, y, paintHeader.apply { textSize = 10f })
        canvas.drawText("Jenis", 130f, y, paintHeader)
        canvas.drawText("Surah & Ayat", 210f, y, paintHeader)
        canvas.drawText("Nilai", 390f, y, paintHeader)
        canvas.drawText("Predikat", 460f, y, paintHeader)
        y += 10f
        canvas.drawLine(40f, y, 555f, y, paintLine)
        y += 15f

        val recentSetoran = setoranList.take(12)
        if (recentSetoran.isEmpty()) {
            canvas.drawText("- Belum ada data setoran -", 220f, y + 20f, paintSub)
            y += 40f
        } else {
            recentSetoran.forEach { s ->
                val surahName = s.surahAwalRef?.namaLatin ?: "Surah ${s.surahAwal}"
                canvas.drawText(s.tanggal, 45f, y, paintBody)
                canvas.drawText(s.jenis, 130f, y, paintBody)
                canvas.drawText("$surahName (${s.ayatAwal}-${s.ayatAkhir})", 210f, y, paintBody)
                canvas.drawText(String.format(Locale.getDefault(), "%.1f", s.nilaiRataRata), 390f, y, paintBody)
                canvas.drawText(s.predikat, 460f, y, paintBody)
                y += 18f
                if (y > 720f) return@forEach
            }
        }

        y += 20f
        canvas.drawLine(40f, y, 555f, y, paintLine)
        y += 20f

        // Catatan Ustadz
        canvas.drawText("Catatan Ustadz Pembimbing:", 45f, y, paintHeader)
        y += 18f
        canvas.drawText(laporan.catatanUstadz, 45f, y, paintBody)
        y += 35f

        // Tanda Tangan
        val ttdY = 750f
        canvas.drawText("Mengetahui,", 80f, ttdY, paintBody)
        canvas.drawText("Orang Tua / Wali Santri", 80f, ttdY + 15f, paintBody)
        canvas.drawText("( ................................. )", 80f, ttdY + 55f, paintBody)

        canvas.drawText("Pengasuh Tahfidz,", 400f, ttdY, paintBody)
        canvas.drawText(laporan.ustadzPembimbing, 400f, ttdY + 15f, paintBody)
        canvas.drawText("( ................................. )", 400f, ttdY + 55f, paintBody)

        pdfDocument.finishPage(page)

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Rapor_Tahfidz_${laporan.nis}_$timeStamp.pdf"
        val outFile = File(reportDir, fileName)
        FileOutputStream(outFile).use { fos ->
            pdfDocument.writeTo(fos)
        }
        pdfDocument.close()

        return outFile
    }

    // FR-39: Ekspor Rekap Setoran Santri ke CSV
    fun exportSetoranToCsv(santriNama: String, nis: String, setoranList: List<Setoran>): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Setoran_${nis}_$timeStamp.csv"
        val file = File(reportDir, fileName)

        FileWriter(file).use { writer ->
            writer.append("Tanggal,Jenis,Surah,Ayat Awal,Ayat Akhir,Jumlah Ayat,Nilai Kelancaran,Nilai Tajwid,Nilai Makhraj,Rata-rata,Predikat,Status,Catatan\n")
            setoranList.forEach { s ->
                val surahName = s.surahAwalRef?.namaLatin ?: "Surah ${s.surahAwal}"
                writer.append("${s.tanggal},${s.jenis},\"$surahName\",${s.ayatAwal},${s.ayatAkhir},${s.jumlahAyat},${s.nilaiKelancaran},${s.nilaiTajwid},${s.nilaiMakhraj},${s.nilaiRataRata},\"${s.predikat}\",${s.status},\"${s.catatan ?: ""}\"\n")
            }
        }
        return file
    }

    // FR-40: Dapatkan daftar seluruh berkas laporan yang tersimpan
    fun getSavedReportFiles(): List<LocalReportFile> {
        val files = reportDir.listFiles() ?: return emptyList()
        return files
            .filter { it.isFile && (it.extension.equals("pdf", true) || it.extension.equals("csv", true)) }
            .sortedByDescending { it.lastModified() }
            .map {
                LocalReportFile(
                    name = it.name,
                    path = it.absolutePath,
                    sizeBytes = it.length(),
                    lastModified = it.lastModified(),
                    isPdf = it.extension.equals("pdf", true)
                )
            }
    }

    // Buka berkas dengan aplikasi eksternal (PDF viewer / Excel)
    fun openFile(filePath: String): Intent? {
        val file = File(filePath)
        if (!file.exists()) return null
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val mimeType = if (file.extension.equals("pdf", true)) "application/pdf" else "text/csv"
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    // Bagikan berkas via Android Share Sheet (FR-40)
    fun shareFile(filePath: String): Intent? {
        val file = File(filePath)
        if (!file.exists()) return null
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val mimeType = if (file.extension.equals("pdf", true)) "application/pdf" else "text/csv"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Laporan Tahfidz: ${file.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(shareIntent, "Bagikan Laporan Tahfidz").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    // Hapus berkas lokal (FR-40)
    fun deleteFile(filePath: String): Boolean {
        val file = File(filePath)
        return file.exists() && file.delete()
    }
}
