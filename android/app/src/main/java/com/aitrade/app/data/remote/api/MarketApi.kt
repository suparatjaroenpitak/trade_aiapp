package com.aitrade.app.data.remote.api

import com.aitrade.app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MarketApi {

    @GET("market/list")
    suspend fun getMarketList(
        @Query("sort") sort: String = "volume",
        @Query("limit") limit: Int = 50,
    ): Response<List<CoinDto>>

    @GET("market/detail/{symbol}")
    suspend fun getMarketDetail(
        @Path("symbol") symbol: String,
        @Query("interval") interval: String = "1h",
        @Query("limit") limit: Int = 100,
    ): Response<MarketDetailDto>

    @GET("market/klines/{symbol}")
    suspend fun getKlines(
        @Path("symbol") symbol: String,
        @Query("interval") interval: String = "1h",
        @Query("limit") limit: Int = 100,
    ): Response<List<CandlestickDto>>

    @GET("market/search")
    suspend fun searchCoins(@Query("q") query: String): Response<MarketSearchDto>
}
