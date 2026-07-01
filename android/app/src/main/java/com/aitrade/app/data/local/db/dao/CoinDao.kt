package com.aitrade.app.data.local.db.dao

import androidx.room.*
import com.aitrade.app.data.local.entity.CachedCoinEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CoinDao {
    @Query("SELECT * FROM cached_coins ORDER BY volume24h DESC")
    fun getAllCoins(): Flow<List<CachedCoinEntity>>

    @Query("SELECT * FROM cached_coins WHERE symbol LIKE '%' || :query || '%' OR name LIKE '%' || :query || '%'")
    fun searchCoins(query: String): Flow<List<CachedCoinEntity>>

    @Upsert
    suspend fun insertAll(coins: List<CachedCoinEntity>)

    @Query("DELETE FROM cached_coins WHERE lastUpdated < :expiry")
    suspend fun deleteOld(expiry: Long)
}
