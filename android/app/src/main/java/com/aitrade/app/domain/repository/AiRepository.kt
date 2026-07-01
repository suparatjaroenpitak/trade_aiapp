package com.aitrade.app.domain.repository

import com.aitrade.app.domain.model.AiAnalysis
import com.aitrade.app.util.Resource

interface AiRepository {
    suspend fun analyze(symbol: String, interval: String = "1h"): Resource<AiAnalysis>
}
