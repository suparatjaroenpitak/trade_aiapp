package com.aitrade.app.domain.model

data class User(
    val id: String,
    val email: String,
    val username: String,
    val role: String,
    val avatarUrl: String?,
    val preferredLanguage: String?,
    val createdAt: String,
)
