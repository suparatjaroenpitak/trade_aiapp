package com.aitrade.app.data.repository

import com.aitrade.app.data.local.datastore.TokenDataStore
import com.aitrade.app.data.remote.api.AuthApi
import com.aitrade.app.data.remote.dto.LoginRequest
import com.aitrade.app.data.remote.dto.RefreshTokenRequest
import com.aitrade.app.data.remote.dto.RegisterRequest
import com.aitrade.app.domain.model.AuthTokens
import com.aitrade.app.domain.model.User
import com.aitrade.app.domain.repository.AuthRepository
import com.aitrade.app.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenDataStore: TokenDataStore,
) : AuthRepository {

    override suspend fun login(email: String, password: String): Resource<Pair<User, AuthTokens>> {
        return try {
            val response = authApi.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()!!
                val user = User(
                    id = body.user!!.id,
                    email = body.user.email,
                    username = body.user.username,
                    role = body.user.role,
                    avatarUrl = body.user.avatarUrl,
                    preferredLanguage = body.user.preferredLanguage,
                    createdAt = body.user.createdAt,
                )
                val tokens = AuthTokens(
                    accessToken = body.accessToken!!,
                    refreshToken = body.refreshToken!!,
                    expiresAt = body.expiresAt!!,
                )
                tokenDataStore.saveTokens(tokens)
                tokenDataStore.saveUser(user)
                Resource.Success(Pair(user, tokens))
            } else {
                Resource.Error(response.body()?.message ?: "Login failed")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error")
        }
    }

    override suspend fun register(
        email: String,
        username: String,
        password: String,
    ): Resource<Pair<User, AuthTokens>> {
        return try {
            val response = authApi.register(RegisterRequest(email, username, password))
            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()!!
                val user = User(
                    id = body.user!!.id,
                    email = body.user.email,
                    username = body.user.username,
                    role = body.user.role,
                    avatarUrl = body.user.avatarUrl,
                    preferredLanguage = body.user.preferredLanguage,
                    createdAt = body.user.createdAt,
                )
                val tokens = AuthTokens(
                    accessToken = body.accessToken!!,
                    refreshToken = body.refreshToken!!,
                    expiresAt = body.expiresAt!!,
                )
                tokenDataStore.saveTokens(tokens)
                tokenDataStore.saveUser(user)
                Resource.Success(Pair(user, tokens))
            } else {
                Resource.Error(response.body()?.message ?: "Registration failed")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error")
        }
    }

    override suspend fun refreshToken(): Resource<AuthTokens> {
        return try {
            val saved = tokenDataStore.getTokens() ?: return Resource.Error("No saved tokens")
            val response = authApi.refreshToken(RefreshTokenRequest(saved.refreshToken))
            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()!!
                val tokens = AuthTokens(
                    accessToken = body.accessToken!!,
                    refreshToken = body.refreshToken!!,
                    expiresAt = body.expiresAt!!,
                )
                tokenDataStore.saveTokens(tokens)
                Resource.Success(tokens)
            } else {
                tokenDataStore.clear()
                Resource.Error("Session expired")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error")
        }
    }

    override suspend fun getSavedTokens(): AuthTokens? {
        return tokenDataStore.getTokens()
    }

    override suspend fun saveTokens(tokens: AuthTokens) {
        tokenDataStore.saveTokens(tokens)
    }

    override suspend fun clearSession() {
        tokenDataStore.clear()
    }

    override suspend fun getSavedUser(): User? {
        return tokenDataStore.getUser()
    }

    override suspend fun saveUser(user: User) {
        tokenDataStore.saveUser(user)
    }
}
