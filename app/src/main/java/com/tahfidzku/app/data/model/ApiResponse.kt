package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: T? = null,
    @SerializedName("total") val total: Int? = null,
    @SerializedName("page") val page: Int? = null,
    @SerializedName("totalPages") val totalPages: Int? = null,
    @SerializedName("errors") val errors: List<String>? = null,
    @SerializedName("kredensial") val kredensial: KredensialBaru? = null
)

data class KredensialBaru(
    @SerializedName("username") val username: String,
    @SerializedName("password_sementara") val passwordSementara: String
)
