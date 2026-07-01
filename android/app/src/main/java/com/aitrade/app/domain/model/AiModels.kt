package com.aitrade.app.domain.model

data class AiAnalysis(
    val success: Boolean,
    val message: String,
    val symbol: String,
    val trend: String?,
    val momentum: String?,
    val support: Double?,
    val resistance: Double?,
    val riskAssessment: String?,
    val entryPrice: Double?,
    val exitPrice: Double?,
    val takeProfit: Double?,
    val stopLoss: Double?,
    val reason: String?,
    val confidence: Int,
    val signal: Signal?,
    val aiProvider: String?,
)

data class Signal(
    val action: String,
    val riskScore: Int,
    val expectedRr: Double,
    val strength: String,
)
