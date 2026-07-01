package com.aitrade.app.domain.model

data class Portfolio(
    val totalBalance: Double,
    val totalPnl: Double,
    val totalPnlPercent: Double,
    val totalInvested: Double,
    val holdingsCount: Int,
    val holdings: List<Holding>,
)

data class Holding(
    val symbol: String,
    val quantity: Double,
    val averagePrice: Double,
    val currentPrice: Double,
    val pnl: Double,
    val pnlPercent: Double,
    val allocationPercent: Double,
    val currentValue: Double,
)

data class TradeItem(
    val id: String,
    val symbol: String,
    val side: String,
    val quantity: Double,
    val entryPrice: Double,
    val exitPrice: Double?,
    val total: Double,
    val fee: Double,
    val pnl: Double?,
    val pnlPercent: Double?,
    val status: String,
    val entryDate: String,
    val exitDate: String?,
)
