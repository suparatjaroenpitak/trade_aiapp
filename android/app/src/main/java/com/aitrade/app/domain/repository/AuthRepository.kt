package com.aitrade.app.domain.repository

import com.aitrade.app.domain.model.AuthTokens
import com.aitrade.app.domain.model.User
import com.aitrade.app.util.Resource

interface AuthRepository {
    suspend fun login(email: String, password: String): Resource<Pair<User, AuthTokens>>
    suspend fun register(email: String, username: String, password: String): Resource<Pair<User, AuthTokens>>
    suspend fun refreshToken(): Resource<AuthTokens>
    suspend fun getSavedTokens(): AuthTokens?
    suspend fun saveTokens(tokens: AuthTokens)
    suspend fun clearSession()
    suspend fun getSavedUser(): User?
    suspend fun saveUser(user: User)
}
