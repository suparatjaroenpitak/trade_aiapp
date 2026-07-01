package com.aitrade.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.aitrade.app.presentation.ai.AnalysisScreen
import com.aitrade.app.presentation.dashboard.DashboardScreen
import com.aitrade.app.presentation.market.MarketDetailScreen
import com.aitrade.app.presentation.market.MarketListScreen
import com.aitrade.app.presentation.portfolio.PortfolioScreen
import com.aitrade.app.presentation.settings.SettingsScreen

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String,
)

val bottomNavItems = listOf(
    BottomNavItem("Dashboard", Icons.Default.Home, Routes.DASHBOARD),
    BottomNavItem("Market", Icons.Default.ShowChart, Routes.MARKET),
    BottomNavItem("AI", Icons.Default.Analytics, Routes.AI_ANALYSIS),
    BottomNavItem("Portfolio", Icons.Default.AccountBalance, Routes.PORTFOLIO),
    BottomNavItem("Settings", Icons.Default.Settings, Routes.SETTINGS),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = androidx.compose.ui.unit.dp.times(0),
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.route
                        } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                    }
                }
            }
        },
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(paddingValues),
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen()
            }
            composable(Routes.MARKET) {
                MarketListScreen(
                    onCoinClick = { symbol ->
                        navController.navigate(Routes.marketDetail(symbol))
                    },
                )
            }
            composable(Routes.MARKET_DETAIL) { backStackEntry ->
                val symbol = backStackEntry.arguments?.getString("symbol") ?: ""
                MarketDetailScreen(symbol = symbol)
            }
            composable(Routes.AI_ANALYSIS) {
                AnalysisScreen()
            }
            composable(Routes.AI_ANALYSIS_SYMBOL) { backStackEntry ->
                val symbol = backStackEntry.arguments?.getString("symbol") ?: "BTC"
                AnalysisScreen(initialSymbol = symbol)
            }
            composable(Routes.PORTFOLIO) {
                PortfolioScreen()
            }
            composable(Routes.SETTINGS) {
                SettingsScreen()
            }
        }
    }
}
