package com.aitrade.app.domain.repository

import com.aitrade.app.domain.model.Portfolio
import com.aitrade.app.domain.model.TradeItem
import com.aitrade.app.util.Resource

interface TradeRepository {
    suspend fun getPortfolio(): Resource<Portfolio>
    suspend fun getTrades(symbol: String? = null, status: String? = null): Resource<List<TradeItem>>
    suspend fun addTrade(symbol: String, side: String, quantity: Double, entryPrice: Double, exitPrice: Double?): Resource<TradeItem>
    suspend fun closeTrade(id: String, exitPrice: Double): Resource<Unit>
}
