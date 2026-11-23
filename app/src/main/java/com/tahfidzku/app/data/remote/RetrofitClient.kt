package com.tahfidzku.app.data.remote

import com.tahfidzku.app.data.local.TokenDataStore
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Default 10.0.2.2:5000 untuk Android Emulator, atau sesuaikan dengan IP laptop untuk perangkat fisik
    var BASE_URL = "http://10.0.2.2:5000/"

    fun createService(tokenDataStore: TokenDataStore): TahfidzkuApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = AuthInterceptor(tokenDataStore)
        val tokenAuthenticator = TokenAuthenticator(tokenDataStore, BASE_URL)

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(TahfidzkuApiService::class.java)
    }
}
