package com.aitrade.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CoinDto(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("name") val name: String,
    @SerializedName("price") val price: Double,
    @SerializedName("priceChangePercent") val priceChangePercent: Double,
    @SerializedName("high24h") val high24h: Double,
    @SerializedName("low24h") val low24h: Double,
    @SerializedName("volume24h") val volume24h: Double,
    @SerializedName("marketCap") val marketCap: Double,
    @SerializedName("isPositive") val isPositive: Boolean,
)

data class MarketDetailDto(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("name") val name: String,
    @SerializedName("price") val price: Double,
    @SerializedName("priceChangePercent") val priceChangePercent: Double,
    @SerializedName("high24h") val high24h: Double,
    @SerializedName("low24h") val low24h: Double,
    @SerializedName("volume24h") val volume24h: Double,
    @SerializedName("marketCap") val marketCap: Double,
    @SerializedName("candles") val candles: List<CandlestickDto>,
    @SerializedName("indicators") val indicators: IndicatorDto?,
)

data class CandlestickDto(
    @SerializedName("time") val time: Long,
    @SerializedName("open") val open: Double,
    @SerializedName("high") val high: Double,
    @SerializedName("low") val low: Double,
    @SerializedName("close") val close: Double,
    @SerializedName("volume") val volume: Double,
)

data class IndicatorDto(
    @SerializedName("ema7") val ema7: List<LinePointDto>?,
    @SerializedName("ema25") val ema25: List<LinePointDto>?,
    @SerializedName("sma7") val sma7: List<LinePointDto>?,
    @SerializedName("sma25") val sma25: List<LinePointDto>?,
    @SerializedName("macd") val macd: MacdDto?,
    @SerializedName("rsi") val rsi: List<LinePointDto>?,
    @SerializedName("bollinger") val bollinger: BollingerDto?,
)

data class LinePointDto(
    @SerializedName("time") val time: Long,
    @SerializedName("value") val value: Double,
)

data class MacdDto(
    @SerializedName("macdLine") val macdLine: List<LinePointDto>?,
    @SerializedName("signalLine") val signalLine: List<LinePointDto>?,
    @SerializedName("histogram") val histogram: List<HistogramPointDto>?,
)

data class HistogramPointDto(
    @SerializedName("time") val time: Long,
    @SerializedName("value") val value: Double,
    @SerializedName("isPositive") val isPositive: Boolean,
)

data class BollingerDto(
    @SerializedName("upper") val upper: List<LinePointDto>?,
    @SerializedName("middle") val middle: List<LinePointDto>?,
    @SerializedName("lower") val lower: List<LinePointDto>?,
)

data class MarketSearchDto(
    @SerializedName("query") val query: String,
    @SerializedName("results") val results: List<CoinDto>,
)
