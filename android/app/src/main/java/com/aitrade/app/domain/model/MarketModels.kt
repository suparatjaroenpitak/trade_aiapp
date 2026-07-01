package com.aitrade.app.domain.model

data class Coin(
    val symbol: String,
    val name: String,
    val price: Double,
    val priceChangePercent: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24h: Double,
    val marketCap: Double,
    val isPositive: Boolean,
)

data class MarketDetail(
    val symbol: String,
    val name: String,
    val price: Double,
    val priceChangePercent: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24h: Double,
    val marketCap: Double,
    val candles: List<Candle>,
    val indicators: Indicators?,
)

data class Candle(
    val time: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double,
)

data class Indicators(
    val ema7: List<LinePoint>?,
    val ema25: List<LinePoint>?,
    val sma7: List<LinePoint>?,
    val sma25: List<LinePoint>?,
    val macd: Macd?,
    val rsi: List<LinePoint>?,
    val bollinger: Bollinger?,
)

data class LinePoint(val time: Long, val value: Double)

data class Macd(
    val macdLine: List<LinePoint>?,
    val signalLine: List<LinePoint>?,
    val histogram: List<HistogramPoint>?,
)

data class HistogramPoint(val time: Long, val value: Double, val isPositive: Boolean)

data class Bollinger(
    val upper: List<LinePoint>?,
    val middle: List<LinePoint>?,
    val lower: List<LinePoint>?,
)
