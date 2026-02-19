// core/network/AuthInterceptor.kt
// OkHttp interceptor that reads the JWT from SessionManager and
// adds it as an Authorization header on every API request.

package com.vouch.app.core.network

import com.vouch.app.core.data.prefs.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        // Read token synchronously (Interceptor is not suspend-friendly)
        // runBlocking is acceptable here since OkHttp runs on a background thread
        val token = runBlocking { sessionManager.getToken() }

        val request = if (token != null) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original // No token — send unauthenticated (will get 401 from server)
        }

        return chain.proceed(request)
    }
}
