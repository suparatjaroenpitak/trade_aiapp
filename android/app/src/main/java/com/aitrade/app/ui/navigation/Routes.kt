package com.aitrade.app.ui.navigation

object Routes {
    const val AUTH_GRAPH = "auth"
    const val MAIN_GRAPH = "main"

    // Auth
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Main
    const val DASHBOARD = "dashboard"
    const val MARKET = "market"
    const val MARKET_DETAIL = "market/{symbol}"
    const val PORTFOLIO = "portfolio"
    const val SETTINGS = "settings"
    const val AI_ANALYSIS = "ai_analysis"
    const val AI_ANALYSIS_SYMBOL = "ai_analysis/{symbol}"

    fun aiAnalysis(symbol: String) = "ai_analysis/$symbol"

    fun marketDetail(symbol: String) = "market/$symbol"
}
