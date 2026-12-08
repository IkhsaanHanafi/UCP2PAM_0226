package com.example.ucp2pam.data

import android.content.Context
import com.example.ucp2pam.data.local.TokenStore
import com.example.ucp2pam.data.remote.ApiConfig
import com.example.ucp2pam.data.remote.ApiService
import com.example.ucp2pam.data.remote.AuthInterceptor
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.data.repository.KatalogRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** DI sederhana tanpa library tambahan. */
object ServiceLocator {
    lateinit var tokenStore: TokenStore
        private set
    lateinit var authRepo: AuthRepository
        private set
    lateinit var katalogRepo: KatalogRepository
        private set

    fun init(context: Context) {
        tokenStore = TokenStore(context.applicationContext)

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        val api = Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        authRepo = AuthRepository(api, tokenStore)
        katalogRepo = KatalogRepository(api)
    }
}