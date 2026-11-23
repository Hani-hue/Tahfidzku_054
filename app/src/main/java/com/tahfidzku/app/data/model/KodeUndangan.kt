package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class KodeUndangan(
    @SerializedName("id") val id: Int,
    @SerializedName("kode") val kode: String,
    @SerializedName("santri_id") val santriId: Int,
    @SerializedName("dibuat_oleh") val dibuatOleh: Int?,
    @SerializedName("berlaku_hingga") val berlakuHingga: String,
    @SerializedName("status") val status: String, // AKTIF, TERPAKAI, DICABUT
    @SerializedName("dipakai_oleh") val dipakaiOleh: Int?,
    @SerializedName("santri") val santri: SantriSimple? = null,
    @SerializedName("santri_nama") val santriNama: String? = null
)

data class CreateKodeRequest(
    @SerializedName("santri_id") val santriId: Int,
    @SerializedName("masa_berlaku_hari") val masaBerlakuHari: Int = 7
)

data class TambahAnakRequest(
    @SerializedName("kode_undangan") val kodeUndangan: String
)
