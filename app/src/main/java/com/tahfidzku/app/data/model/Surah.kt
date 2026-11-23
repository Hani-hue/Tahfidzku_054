package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class Surah(
    @SerializedName("nomor") val nomor: Int,
    @SerializedName("nama_arab") val namaArab: String,
    @SerializedName("nama_latin") val namaLatin: String,
    @SerializedName("jumlah_ayat") val jumlahAyat: Int,
    @SerializedName("juz_awal") val juzAwal: Int
)
