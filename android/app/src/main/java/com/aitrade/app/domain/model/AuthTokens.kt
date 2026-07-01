package com.aitrade.app.domain.model

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: String,
)
