package com.aitrade.app.domain.repository

import com.aitrade.app.domain.model.Coin
import com.aitrade.app.domain.model.Dashboard
import com.aitrade.app.domain.model.MarketDetail
import com.aitrade.app.util.Resource

interface MarketRepository {
    suspend fun getDashboardSummary(): Resource<Dashboard>
    suspend fun getMarketList(limit: Int = 50): Resource<List<Coin>>
    suspend fun getMarketDetail(symbol: String, interval: String = "1h"): Resource<MarketDetail>
    suspend fun searchCoins(query: String): Resource<List<Coin>>
}
