package com.tahfidzku.app.data.remote

import com.google.gson.Gson
import com.tahfidzku.app.data.local.TokenDataStore
import com.tahfidzku.app.data.model.ApiResponse
import com.tahfidzku.app.data.model.RefreshData
import com.tahfidzku.app.data.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

class TokenAuthenticator(
    private val tokenDataStore: TokenDataStore,
    private val baseUrl: String
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Hindari infinite loop jika endpoint refresh sendiri yang 401
        if (response.request.url.encodedPath.contains("api/auth/refresh")) {
            return null
        }

        synchronized(this) {
            val refreshToken = runBlocking { tokenDataStore.getRefreshToken() } ?: return null

            // Buat HTTP call manual untuk refresh token
            val client = OkHttpClient()
            val jsonBody = Gson().toJson(RefreshTokenRequest(refreshToken))
            val refreshRequest = Request.Builder()
                .url("${baseUrl}api/auth/refresh")
                .post(jsonBody.toRequestBody("application/json".toMediaTypeOrNull()))
                .build()

            try {
                val refreshResponse = client.newCall(refreshRequest).execute()
                if (refreshResponse.isSuccessful) {
                    val responseBody = refreshResponse.body?.string()
                    val result = Gson().fromJson<ApiResponse<RefreshData>>(
                        responseBody,
                        ApiResponse::class.java
                    )
                    val newAccessToken = result.data?.accessToken

                    if (!newAccessToken.isNullOrBlank()) {
                        runBlocking { tokenDataStore.updateAccessToken(newAccessToken) }
                        return response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .build()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Jika pembaruan token gagal, hapus sesi (FR-05)
            runBlocking { tokenDataStore.clearSession() }
            return null
        }
    }
}
