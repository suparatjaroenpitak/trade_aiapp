package com.aitrade.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_coins")
data class CachedCoinEntity(
    @PrimaryKey val symbol: String,
    val name: String,
    val price: Double,
    val priceChangePercent: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24h: Double,
    val marketCap: Double,
    val lastUpdated: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cached_candles")
data class CachedCandleEntity(
    @PrimaryKey val id: String, // symbol_interval_time
    val symbol: String,
    val interval: String,
    val time: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double,
    val lastUpdated: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cached_news")
data class CachedNewsEntity(
    @PrimaryKey val url: String,
    val title: String,
    val source: String,
    val summary: String?,
    val publishedAt: String,
    val lastUpdated: Long = System.currentTimeMillis(),
)
