package com.aitrade.app.data.remote

import com.aitrade.app.data.local.datastore.TokenDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenDataStore: TokenDataStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val token = runBlocking {
            tokenDataStore.getTokens()?.accessToken
        }

        if (token == null) {
            return chain.proceed(originalRequest)
        }

        val authRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(authRequest)
    }
}
