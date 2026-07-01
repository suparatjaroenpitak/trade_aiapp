package com.aitrade.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DashboardResponse(
    @SerializedName("portfolio") val portfolio: PortfolioDto?,
    @SerializedName("topMovers") val topMovers: List<MoverDto>,
    @SerializedName("fearGreed") val fearGreed: FearGreedDto?,
    @SerializedName("marketSummary") val marketSummary: MarketSummaryDto?,
    @SerializedName("news") val news: List<NewsItemDto>,
    @SerializedName("aiRecommendation") val aiRecommendation: AiRecommendationDto?,
)

data class PortfolioDto(
    @SerializedName("currentBalance") val currentBalance: Double,
    @SerializedName("todayPnl") val todayPnl: Double,
    @SerializedName("todayPnlPercent") val todayPnlPercent: Double,
    @SerializedName("totalPnl") val totalPnl: Double,
    @SerializedName("totalPnlPercent") val totalPnlPercent: Double,
    @SerializedName("holdingsCount") val holdingsCount: Int,
)

data class MoverDto(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("price") val price: Double,
    @SerializedName("changePercent") val changePercent: Double,
    @SerializedName("volume") val volume: Double,
    @SerializedName("isPositive") val isPositive: Boolean,
)

data class FearGreedDto(
    @SerializedName("value") val value: Int,
    @SerializedName("classification") val classification: String,
    @SerializedName("updatedAt") val updatedAt: String,
)

data class MarketSummaryDto(
    @SerializedName("btcDominance") val btcDominance: Double,
    @SerializedName("totalMarketCap") val totalMarketCap: Double,
    @SerializedName("totalVolume") val totalVolume: Double,
)

data class NewsItemDto(
    @SerializedName("title") val title: String,
    @SerializedName("source") val source: String,
    @SerializedName("url") val url: String,
    @SerializedName("publishedAt") val publishedAt: String,
    @SerializedName("summary") val summary: String?,
)

data class AiRecommendationDto(
    @SerializedName("action") val action: String,
    @SerializedName("coin") val coin: String,
    @SerializedName("confidence") val confidence: Double,
    @SerializedName("reason") val reason: String,
)
