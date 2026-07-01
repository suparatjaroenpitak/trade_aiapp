package com.aitrade.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PortfolioSummaryDto(
    @SerializedName("totalBalance") val totalBalance: Double,
    @SerializedName("totalPnl") val totalPnl: Double,
    @SerializedName("totalPnlPercent") val totalPnlPercent: Double,
    @SerializedName("totalInvested") val totalInvested: Double,
    @SerializedName("holdingsCount") val holdingsCount: Int,
    @SerializedName("holdings") val holdings: List<HoldingDto>,
)

data class HoldingDto(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("averagePrice") val averagePrice: Double,
    @SerializedName("currentPrice") val currentPrice: Double,
    @SerializedName("pnl") val pnl: Double,
    @SerializedName("pnlPercent") val pnlPercent: Double,
    @SerializedName("allocationPercent") val allocationPercent: Double,
    @SerializedName("currentValue") val currentValue: Double,
)

data class TradeDto(
    @SerializedName("id") val id: String,
    @SerializedName("symbol") val symbol: String,
    @SerializedName("side") val side: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("entryPrice") val entryPrice: Double,
    @SerializedName("exitPrice") val exitPrice: Double?,
    @SerializedName("total") val total: Double,
    @SerializedName("fee") val fee: Double,
    @SerializedName("pnl") val pnl: Double?,
    @SerializedName("pnlPercent") val pnlPercent: Double?,
    @SerializedName("status") val status: String,
    @SerializedName("entryDate") val entryDate: String,
    @SerializedName("exitDate") val exitDate: String?,
    @SerializedName("notes") val notes: String?,
)

data class TradeCreateRequest(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("side") val side: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("entryPrice") val entryPrice: Double,
    @SerializedName("exitPrice") val exitPrice: Double?,
    @SerializedName("fee") val fee: Double = 0.0,
    @SerializedName("notes") val notes: String? = null,
)
