package com.aitrade.app.data.repository

import com.aitrade.app.data.remote.api.DashboardApi
import com.aitrade.app.data.remote.api.MarketApi
import com.aitrade.app.domain.model.*
import com.aitrade.app.domain.repository.MarketRepository
import com.aitrade.app.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketRepositoryImpl @Inject constructor(
    private val dashboardApi: DashboardApi,
    private val marketApi: MarketApi,
) : MarketRepository {

    override suspend fun getDashboardSummary(): Resource<Dashboard> {
        return try {
            val response = dashboardApi.getDashboardSummary()
            if (response.isSuccessful) {
                val body = response.body() ?: return Resource.Error("Empty response")
                Resource.Success(mapToDashboard(body))
            } else {
                Resource.Error("Failed to load dashboard")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error")
        }
    }

    override suspend fun getMarketList(limit: Int): Resource<List<Coin>> {
        return try {
            val response = marketApi.getMarketList(limit = limit)
            if (response.isSuccessful) {
                val coins = response.body()?.map {
                    Coin(
                        symbol = it.symbol,
                        name = it.name,
                        price = it.price,
                        priceChangePercent = it.priceChangePercent,
                        high24h = it.high24h,
                        low24h = it.low24h,
                        volume24h = it.volume24h,
                        marketCap = it.marketCap,
                        isPositive = it.isPositive,
                    )
                } ?: emptyList()
                Resource.Success(coins)
            } else {
                Resource.Error("Failed to load market list")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error")
        }
    }

    override suspend fun getMarketDetail(
        symbol: String,
        interval: String,
    ): Resource<MarketDetail> {
        return try {
            val response = marketApi.getMarketDetail(symbol, interval)
            if (response.isSuccessful) {
                val body = response.body() ?: return Resource.Error("Empty response")
                val detail = MarketDetail(
                    symbol = body.symbol,
                    name = body.name,
                    price = body.price,
                    priceChangePercent = body.priceChangePercent,
                    high24h = body.high24h,
                    low24h = body.low24h,
                    volume24h = body.volume24h,
                    marketCap = body.marketCap,
                    candles = body.candles.map {
                        Candle(it.time, it.open, it.high, it.low, it.close, it.volume)
                    },
                    indicators = body.indicators?.let { ind ->
                        Indicators(
                            ema7 = ind.ema7?.map { LinePoint(it.time, it.value) },
                            ema25 = ind.ema25?.map { LinePoint(it.time, it.value) },
                            sma7 = ind.sma7?.map { LinePoint(it.time, it.value) },
                            sma25 = ind.sma25?.map { LinePoint(it.time, it.value) },
                            macd = ind.macd?.let { m ->
                                Macd(
                                    macdLine = m.macdLine?.map { LinePoint(it.time, it.value) },
                                    signalLine = m.signalLine?.map { LinePoint(it.time, it.value) },
                                    histogram = m.histogram?.map {
                                        HistogramPoint(it.time, it.value, it.isPositive)
                                    },
                                )
                            },
                            rsi = ind.rsi?.map { LinePoint(it.time, it.value) },
                            bollinger = ind.bollinger?.let { b ->
                                Bollinger(
                                    upper = b.upper?.map { LinePoint(it.time, it.value) },
                                    middle = b.middle?.map { LinePoint(it.time, it.value) },
                                    lower = b.lower?.map { LinePoint(it.time, it.value) },
                                )
                            },
                        )
                    },
                )
                Resource.Success(detail)
            } else {
                Resource.Error("Failed to load market detail")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error")
        }
    }

    override suspend fun searchCoins(query: String): Resource<List<Coin>> {
        return try {
            val response = marketApi.searchCoins(query)
            if (response.isSuccessful) {
                val coins = response.body()?.results?.map {
                    Coin(it.symbol, it.name, it.price, it.priceChangePercent,
                        it.high24h, it.low24h, it.volume24h, it.marketCap, it.isPositive)
                } ?: emptyList()
                Resource.Success(coins)
            } else {
                Resource.Error("Search failed")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error")
        }
    }

    private fun mapToDashboard(body: com.aitrade.app.data.remote.dto.DashboardResponse) = Dashboard(
        portfolio = body.portfolio?.let {
            Portfolio(it.currentBalance, it.todayPnl, it.todayPnlPercent,
                it.totalPnl, it.totalPnlPercent, it.holdingsCount)
        },
        topMovers = body.topMovers.map {
            Mover(it.symbol, it.price, it.changePercent, it.volume, it.isPositive)
        },
        fearGreed = body.fearGreed?.let { FearGreed(it.value, it.classification) },
        marketSummary = body.marketSummary?.let {
            MarketSummary(it.btcDominance, it.totalMarketCap, it.totalVolume)
        },
        news = body.news.map {
            NewsItem(it.title, it.source, it.url, it.publishedAt, it.summary)
        },
        aiRecommendation = body.aiRecommendation?.let {
            AiRecommendation(it.action, it.coin, it.confidence, it.reason)
        },
    )
}
