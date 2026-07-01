package com.aitrade.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.aitrade.app.data.local.entity.CachedCandleEntity
import com.aitrade.app.data.local.entity.CachedCoinEntity
import com.aitrade.app.data.local.entity.CachedNewsEntity
import com.aitrade.app.data.local.db.dao.CoinDao
import com.aitrade.app.data.local.db.dao.CandleDao
import com.aitrade.app.data.local.db.dao.NewsDao

@Database(
    entities = [
        CachedCoinEntity::class,
        CachedCandleEntity::class,
        CachedNewsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun coinDao(): CoinDao
    abstract fun candleDao(): CandleDao
    abstract fun newsDao(): NewsDao
}
