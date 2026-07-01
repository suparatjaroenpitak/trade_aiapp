package com.aitrade.app.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aitrade.app.domain.model.AuthTokens
import com.aitrade.app.domain.model.User
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class TokenDataStore(private val context: Context) {

    private val gson = Gson()

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val EXPIRES_AT = stringPreferencesKey("expires_at")
        private val USER_DATA = stringPreferencesKey("user_data")
    }

    suspend fun saveTokens(tokens: AuthTokens) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = tokens.accessToken
            prefs[REFRESH_TOKEN] = tokens.refreshToken
            prefs[EXPIRES_AT] = tokens.expiresAt
        }
    }

    suspend fun getTokens(): AuthTokens? {
        return context.dataStore.data.map { prefs ->
            val access = prefs[ACCESS_TOKEN] ?: return@map null
            val refresh = prefs[REFRESH_TOKEN] ?: return@map null
            val expires = prefs[EXPIRES_AT] ?: return@map null
            AuthTokens(access, refresh, expires)
        }.first()
    }

    suspend fun saveUser(user: User) {
        context.dataStore.edit { prefs ->
            prefs[USER_DATA] = gson.toJson(user)
        }
    }

    suspend fun getUser(): User? {
        return context.dataStore.data.map { prefs ->
            prefs[USER_DATA]?.let { gson.fromJson(it, User::class.java) }
        }.first()
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
