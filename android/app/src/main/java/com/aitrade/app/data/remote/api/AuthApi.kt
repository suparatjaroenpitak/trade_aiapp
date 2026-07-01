package com.aitrade.app.data.remote.api

import com.aitrade.app.data.remote.dto.AuthResponse
import com.aitrade.app.data.remote.dto.LoginRequest
import com.aitrade.app.data.remote.dto.RefreshTokenRequest
import com.aitrade.app.data.remote.dto.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<AuthResponse>
}
