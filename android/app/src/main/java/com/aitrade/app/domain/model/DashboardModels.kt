package com.aitrade.app.domain.model

data class Dashboard(
    val portfolio: Portfolio?,
    val topMovers: List<Mover>,
    val fearGreed: FearGreed?,
    val marketSummary: MarketSummary?,
    val news: List<NewsItem>,
    val aiRecommendation: AiRecommendation?,
)

data class Portfolio(
    val currentBalance: Double,
    val todayPnl: Double,
    val todayPnlPercent: Double,
    val totalPnl: Double,
    val totalPnlPercent: Double,
    val holdingsCount: Int,
)

data class Mover(
    val symbol: String,
    val price: Double,
    val changePercent: Double,
    val volume: Double,
    val isPositive: Boolean,
)

data class FearGreed(
    val value: Int,
    val classification: String,
)

data class MarketSummary(
    val btcDominance: Double,
    val totalMarketCap: Double,
    val totalVolume: Double,
)

data class NewsItem(
    val title: String,
    val source: String,
    val url: String,
    val publishedAt: String,
    val summary: String?,
)

data class AiRecommendation(
    val action: String,
    val coin: String,
    val confidence: Double,
    val reason: String,
)
