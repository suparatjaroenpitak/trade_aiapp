package com.aitrade.app.data.local.db.dao

import androidx.room.*
import com.aitrade.app.data.local.entity.CachedCandleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CandleDao {
    @Query("SELECT * FROM cached_candles WHERE symbol = :symbol AND interval = :interval ORDER BY time ASC")
    fun getCandles(symbol: String, interval: String): Flow<List<CachedCandleEntity>>

    @Upsert
    suspend fun insertAll(candles: List<CachedCandleEntity>)

    @Query("DELETE FROM cached_candles WHERE symbol = :symbol AND interval = :interval")
    suspend fun deleteBySymbol(symbol: String, interval: String)
}
