package com.aitrade.app.data.local.db.dao

import androidx.room.*
import com.aitrade.app.data.local.entity.CachedNewsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Query("SELECT * FROM cached_news ORDER BY publishedAt DESC LIMIT :limit")
    fun getNews(limit: Int = 20): Flow<List<CachedNewsEntity>>

    @Upsert
    suspend fun insertAll(news: List<CachedNewsEntity>)

    @Query("DELETE FROM cached_news WHERE lastUpdated < :expiry")
    suspend fun deleteOld(expiry: Long)
}
