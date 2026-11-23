package com.tahfidzku.app.data.remote

import com.tahfidzku.app.data.local.TokenDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenDataStore: TokenDataStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Jangan sisipkan token untuk endpoint autentikasi publik
        val urlPath = originalRequest.url.encodedPath
        if (urlPath.contains("api/auth/login") ||
            urlPath.contains("api/auth/register-wali") ||
            urlPath.contains("api/auth/refresh")
        ) {
            return chain.proceed(originalRequest)
        }

        val token = runBlocking { tokenDataStore.getAccessToken() }

        val requestBuilder = originalRequest.newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        requestBuilder.addHeader("Accept", "application/json")

        return chain.proceed(requestBuilder.build())
    }
}
