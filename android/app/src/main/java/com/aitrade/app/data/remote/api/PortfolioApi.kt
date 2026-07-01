package com.aitrade.app.data.remote.api

import com.aitrade.app.data.remote.dto.PortfolioSummaryDto
import com.aitrade.app.data.remote.dto.TradeCreateRequest
import com.aitrade.app.data.remote.dto.TradeDto
import retrofit2.Response
import retrofit2.http.*

interface PortfolioApi {

    @GET("portfolio/summary")
    suspend fun getPortfolio(): Response<PortfolioSummaryDto>

    @GET("trades")
    suspend fun getTrades(
        @Query("symbol") symbol: String? = null,
        @Query("status") status: String? = null,
    ): Response<List<TradeDto>>

    @POST("trades")
    suspend fun addTrade(@Body request: TradeCreateRequest): Response<TradeDto>

    @POST("trades/{id}/close")
    suspend fun closeTrade(
        @Path("id") id: String,
        @Body request: CloseTradeRequest,
    ): Response<Unit>
}

data class CloseTradeRequest(val exitPrice: Double)
