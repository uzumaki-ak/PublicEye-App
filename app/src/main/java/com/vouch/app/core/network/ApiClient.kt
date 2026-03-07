// core/network/ApiClient.kt
// Creates and provides the Retrofit HTTP client.
// Injects the auth token into every request via AuthInterceptor.
// Uses BuildConfig.BASE_URL so it automatically points to
// localhost in debug and your Railway URL in release.

package com.vouch.app.core.network

import com.vouch.app.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiClient @Inject constructor(
    private val authInterceptor: AuthInterceptor
) {
    // Build the OkHttpClient with logging and auth headers
    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY  // full logs in debug
            } else {
                HttpLoggingInterceptor.Level.NONE  // no logs in release
            }
        }

        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)   // adds Bearer token to every request
            .addInterceptor(logging)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS) // longer write timeout for photo uploads
            .build()
    }

    // Create the Retrofit instance with Gson converter
    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL + "/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Create typed API service interface
    fun <T> create(serviceClass: Class<T>): T = retrofit.create(serviceClass)
}
