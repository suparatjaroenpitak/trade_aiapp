package com.aitrade.app.data.repository

import com.aitrade.app.data.remote.api.CloseTradeRequest
import com.aitrade.app.data.remote.api.PortfolioApi
import com.aitrade.app.data.remote.dto.TradeCreateRequest
import com.aitrade.app.domain.model.*
import com.aitrade.app.domain.repository.TradeRepository
import com.aitrade.app.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TradeRepositoryImpl @Inject constructor(
    private val api: PortfolioApi,
) : TradeRepository {

    override suspend fun getPortfolio(): Resource<Portfolio> = runCatch {
        val response = api.getPortfolio()
        if (response.isSuccessful) {
            val b = response.body() ?: return@runCatch Resource.Error("Empty")
            Resource.Success(Portfolio(
                totalBalance = b.totalBalance,
                totalPnl = b.totalPnl,
                totalPnlPercent = b.totalPnlPercent,
                totalInvested = b.totalInvested,
                holdingsCount = b.holdingsCount,
                holdings = b.holdings.map {
                    Holding(it.symbol, it.quantity, it.averagePrice, it.currentPrice,
                        it.pnl, it.pnlPercent, it.allocationPercent, it.currentValue)
                },
            ))
        } else Resource.Error("Failed to load portfolio")
    }

    override suspend fun getTrades(symbol: String?, status: String?): Resource<List<TradeItem>> = runCatch {
        val response = api.getTrades(symbol, status)
        if (response.isSuccessful) {
            val list = response.body()?.map {
                TradeItem(it.id, it.symbol, it.side, it.quantity, it.entryPrice,
                    it.exitPrice, it.total, it.fee, it.pnl, it.pnlPercent, it.status, it.entryDate, it.exitDate)
            } ?: emptyList()
            Resource.Success(list)
        } else Resource.Error("Failed to load trades")
    }

    override suspend fun addTrade(
        symbol: String, side: String, quantity: Double, entryPrice: Double, exitPrice: Double?,
    ): Resource<TradeItem> = runCatch {
        val response = api.addTrade(TradeCreateRequest(symbol.uppercase(), side, quantity, entryPrice, exitPrice))
        if (response.isSuccessful) {
            val t = response.body() ?: return@runCatch Resource.Error("Empty")
            Resource.Success(TradeItem(t.id, t.symbol, t.side, t.quantity, t.entryPrice,
                t.exitPrice, t.total, t.fee, t.pnl, t.pnlPercent, t.status, t.entryDate, t.exitDate))
        } else Resource.Error("Failed to add trade")
    }

    override suspend fun closeTrade(id: String, exitPrice: Double): Resource<Unit> = runCatch {
        val response = api.closeTrade(id, CloseTradeRequest(exitPrice))
        if (response.isSuccessful) Resource.Success(Unit)
        else Resource.Error("Failed to close trade")
    }

    private suspend fun <T> runCatch(block: suspend () -> Resource<T>): Resource<T> {
        return try { block() } catch (e: Exception) { Resource.Error(e.message ?: "Error") }
    }
}
