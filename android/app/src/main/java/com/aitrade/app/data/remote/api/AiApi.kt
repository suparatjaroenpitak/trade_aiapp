package com.aitrade.app.data.remote.api

import com.aitrade.app.data.remote.dto.AiAnalysisRequest
import com.aitrade.app.data.remote.dto.AiAnalysisResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AiApi {

    @POST("ai/analyze")
    suspend fun analyze(@Body request: AiAnalysisRequest): Response<AiAnalysisResponse>
}
