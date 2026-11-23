package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id") val id: Int,
    @SerializedName("username") val username: String,
    @SerializedName("role") val role: String, // ADMIN, USTADZ, SANTRI, WALI
    @SerializedName("nama_tampil") val namaTampil: String,
    @SerializedName("status") val status: String = "AKTIF",
    @SerializedName("wajib_ganti_sandi") val wajibGantiSandi: Boolean = false,
    @SerializedName("santri_id") val santriId: Int? = null,
    @SerializedName("wali_id") val waliId: Int? = null
)

data class LoginData(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
    @SerializedName("user") val user: User
)

data class RefreshData(
    @SerializedName("accessToken") val accessToken: String
)

data class LoginRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

data class RefreshTokenRequest(
    @SerializedName("refreshToken") val refreshToken: String
)

data class RegisterWaliRequest(
    @SerializedName("kode_undangan") val kodeUndangan: String,
    @SerializedName("nama") val nama: String,
    @SerializedName("kontak") val kontak: String,
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

data class ChangePasswordRequest(
    @SerializedName("password_lama") val passwordLama: String,
    @SerializedName("password_baru") val passwordBaru: String
)

data class ResetPasswordRequest(
    @SerializedName("password_baru") val passwordBaru: String? = null
)

data class UpdateStatusRequest(
    @SerializedName("status") val status: String
)
