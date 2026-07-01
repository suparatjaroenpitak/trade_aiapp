package com.aitrade.app.data.repository

import com.aitrade.app.data.remote.api.AiApi
import com.aitrade.app.data.remote.dto.AiAnalysisRequest
import com.aitrade.app.domain.model.AiAnalysis
import com.aitrade.app.domain.model.Signal
import com.aitrade.app.domain.repository.AiRepository
import com.aitrade.app.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepositoryImpl @Inject constructor(
    private val aiApi: AiApi,
) : AiRepository {

    override suspend fun analyze(
        symbol: String,
        interval: String,
    ): Resource<AiAnalysis> {
        return try {
            val response = aiApi.analyze(AiAnalysisRequest(symbol, interval))
            if (response.isSuccessful) {
                val body = response.body() ?: return Resource.Error("Empty response")
                if (body.success) {
                    Resource.Success(
                        AiAnalysis(
                            success = body.success,
                            message = body.message,
                            symbol = body.symbol,
                            trend = body.trend,
                            momentum = body.momentum,
                            support = body.support,
                            resistance = body.resistance,
                            riskAssessment = body.riskAssessment,
                            entryPrice = body.entryPrice,
                            exitPrice = body.exitPrice,
                            takeProfit = body.takeProfit,
                            stopLoss = body.stopLoss,
                            reason = body.reason,
                            confidence = body.confidence,
                            signal = body.signal?.let {
                                Signal(it.action, it.riskScore, it.expectedRr, it.strength)
                            },
                            aiProvider = body.aiProvider,
                        )
                    )
                } else {
                    Resource.Error(body.message)
                }
            } else {
                Resource.Error("Analysis failed: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error")
        }
    }
}
