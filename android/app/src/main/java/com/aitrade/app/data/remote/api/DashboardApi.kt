package com.aitrade.app.data.remote.api

import com.aitrade.app.data.remote.dto.DashboardResponse
import com.aitrade.app.data.remote.dto.FearGreedDto
import com.aitrade.app.data.remote.dto.MoverDto
import com.aitrade.app.data.remote.dto.NewsItemDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface DashboardApi {

    @GET("dashboard/summary")
    suspend fun getDashboardSummary(): Response<DashboardResponse>

    @GET("dashboard/movers")
    suspend fun getTopMovers(@Query("limit") limit: Int = 10): Response<List<MoverDto>>

    @GET("dashboard/fear-greed")
    suspend fun getFearGreed(): Response<FearGreedDto>

    @GET("dashboard/news")
    suspend fun getNews(@Query("limit") limit: Int = 10): Response<List<NewsItemDto>>
}
