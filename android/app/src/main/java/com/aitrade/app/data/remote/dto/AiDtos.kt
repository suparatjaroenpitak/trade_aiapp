package com.aitrade.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AiAnalysisRequest(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("interval") val interval: String = "1h",
)

data class AiAnalysisResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("symbol") val symbol: String,
    @SerializedName("trend") val trend: String?,
    @SerializedName("momentum") val momentum: String?,
    @SerializedName("support") val support: Double?,
    @SerializedName("resistance") val resistance: Double?,
    @SerializedName("riskAssessment") val riskAssessment: String?,
    @SerializedName("entryPrice") val entryPrice: Double?,
    @SerializedName("exitPrice") val exitPrice: Double?,
    @SerializedName("takeProfit") val takeProfit: Double?,
    @SerializedName("stopLoss") val stopLoss: Double?,
    @SerializedName("reason") val reason: String?,
    @SerializedName("confidence") val confidence: Int,
    @SerializedName("signal") val signal: SignalDto?,
    @SerializedName("aiProvider") val aiProvider: String?,
)

data class SignalDto(
    @SerializedName("action") val action: String,
    @SerializedName("riskScore") val riskScore: Int,
    @SerializedName("expectedRr") val expectedRr: Double,
    @SerializedName("strength") val strength: String,
)
